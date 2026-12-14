package modelos;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import database.MysqlConexion;
import entidades.Lector;
import entidades.Prestamo;
import entidades.PrestamoDetalle;
import interfaces.PrestamoInterface;
import util.NegocioException;

/**
 * Implementacion JDBC pura del caso de uso transaccional maestro-detalle de Prestamos.
 *
 * Garantiza atomicidad en una unica Connection con setAutoCommit(false):
 * 1. Bloqueo FOR UPDATE sobre el lector y validacion de estado ACTIVO y sin vencidos.
 * 2. Ordenamiento deterministico por libro_id ASC para reducir riesgos de deadlock.
 * 3. Bloqueo FOR UPDATE sobre cada libro, validacion activo/stock y descuento condicional.
 * 4. Insercion de cabecera prestamo con RETURN_GENERATED_KEYS y codigo canonico PRE-YYYY-NNNN.
 * 5. Insercion de detalles prestamo_detalle (cantidad = 1, estado_detalle = PRESTADO).
 * 6. commit() al completar todos los pasos o rollback() ante cualquier fallo.
 */
public class PrestamoModel implements PrestamoInterface {

    @Override
    public int registrarPrestamo(Prestamo prestamo) throws NegocioException {
        validarEstructuraEntrada(prestamo);

        // Ordenar detalles por libro_id ASC para adquirir bloqueos FOR UPDATE en orden consistente
        List<PrestamoDetalle> detallesOrdenados = new ArrayList<>(prestamo.getDetalles());
        detallesOrdenados.sort(Comparator.comparingInt(PrestamoDetalle::getLibroId));

        Connection cn = null;
        try {
            cn = abrirConexion();
            if (cn == null) {
                throw new NegocioException("No se pudo establecer conexion con la base de datos.");
            }
            return registrarPrestamoEnConexion(cn, prestamo, detallesOrdenados);
        } catch (NegocioException e) {
            rollbackSeguro(cn);
            throw e;
        } catch (SQLException e) {
            rollbackSeguro(cn);
            System.err.println("[PrestamoModel.registrarPrestamo] Error SQL (" + e.getSQLState() + " / "
                    + e.getErrorCode() + "): " + e.getMessage());
            throw new NegocioException("No se pudo completar el registro del prestamo en la base de datos.", e);
        } finally {
            cerrarConexionTransaccional(cn);
        }
    }

    /**
     * Ejecuta la secuencia transaccional sobre la conexion provista.
     * Visibilidad package-private/protected para pruebas controladas sobre BD aislada.
     */
    protected int registrarPrestamoEnConexion(Connection cn, Prestamo prestamo,
                                              List<PrestamoDetalle> detallesOrdenados)
            throws SQLException, NegocioException {
        cn.setAutoCommit(false);

        // Paso 1: Bloquear y validar usuario operador activo
        validarUsuarioOperador(cn, prestamo.getUsuarioId());

        // Paso 2: Bloquear fila del lector (FOR UPDATE) y validar estado ACTIVO sin prestamos vencidos
        validarYBloquearLector(cn, prestamo.getLectorId());

        // Paso 3: Bloquear cada libro en orden ascendente de id_libro, validar y descontar stock
        validarYBloquearYDescontarLibros(cn, detallesOrdenados);

        // Paso 4: Insertar cabecera prestamo recuperando clave autogenerada y asignar codigo canonico
        int idPrestamo = insertarCabeceraPrestamo(cn, prestamo, detallesOrdenados.size());

        // Paso 5: Insertar detalles en la misma transaccion
        insertarDetallesPrestamo(cn, idPrestamo, detallesOrdenados);

        // Paso 6: Confirmar atomicamente toda la operacion
        cn.commit();
        return idPrestamo;
    }

    private void validarEstructuraEntrada(Prestamo prestamo) throws NegocioException {
        if (prestamo == null) {
            throw new NegocioException("Los datos del prestamo son obligatorios.");
        }
        if (prestamo.getLectorId() <= 0) {
            throw new NegocioException("Debe seleccionar un lector valido.");
        }
        if (prestamo.getUsuarioId() <= 0) {
            throw new NegocioException("No se identifico al usuario autenticado que registra el prestamo.");
        }
        LocalDate fechaPrestamo = (prestamo.getFechaPrestamo() != null) ? prestamo.getFechaPrestamo() : LocalDate.now();
        prestamo.setFechaPrestamo(fechaPrestamo);

        LocalDate fechaVencimiento = prestamo.getFechaVencimiento();
        if (fechaVencimiento == null || !fechaVencimiento.isAfter(fechaPrestamo)) {
            throw new NegocioException("La fecha de vencimiento debe ser estrictamente posterior a la fecha de prestamo ("
                    + fechaPrestamo + ").");
        }
        if (prestamo.getObservacion() != null && prestamo.getObservacion().length() > 255) {
            throw new NegocioException("La observacion no puede superar los 255 caracteres.");
        }

        List<PrestamoDetalle> detalles = prestamo.getDetalles();
        if (detalles == null || detalles.isEmpty()) {
            throw new NegocioException("Debe agregar al menos 1 libro al detalle del prestamo.");
        }
        if (detalles.size() > MAX_EJEMPLARES_POR_PRESTAMO) {
            throw new NegocioException("Solo se permiten como maximo " + MAX_EJEMPLARES_POR_PRESTAMO
                    + " ejemplares por prestamo.");
        }

        Set<Integer> librosVistos = new HashSet<>();
        for (PrestamoDetalle det : detalles) {
            if (det == null || det.getLibroId() <= 0) {
                throw new NegocioException("Todos los libros del detalle deben ser validos.");
            }
            if (det.getCantidad() != 1) {
                throw new NegocioException("Solo se permite 1 ejemplar por titulo en cada prestamo.");
            }
            if (!librosVistos.add(det.getLibroId())) {
                throw new NegocioException("No se puede repetir el mismo libro dentro de un mismo prestamo.");
            }
        }
    }

    private void validarUsuarioOperador(Connection cn, int usuarioId) throws SQLException, NegocioException {
        String sql = "SELECT activo FROM usuario WHERE id_usuario = ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !rs.getBoolean("activo")) {
                    throw new NegocioException("La cuenta de usuario operador no existe o se encuentra inactiva.");
                }
            }
        }
    }

    private void validarYBloquearLector(Connection cn, int lectorId) throws SQLException, NegocioException {
        String sqlLockLector = "SELECT id_lector, codigo_lector, nombres, apellidos, estado "
                + "FROM lector WHERE id_lector = ? FOR UPDATE";
        String estadoLector;
        String nombreLector;
        try (PreparedStatement ps = cn.prepareStatement(sqlLockLector)) {
            ps.setInt(1, lectorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new NegocioException("El lector seleccionado no existe en el padron.");
                }
                estadoLector = rs.getString("estado");
                nombreLector = rs.getString("nombres") + " " + rs.getString("apellidos");
            }
        }

        if (!Lector.ESTADO_ACTIVO.equals(estadoLector)) {
            throw new NegocioException("El lector '" + nombreLector + "' se encuentra en estado "
                    + estadoLector + " y no esta habilitado para solicitar prestamos.");
        }

        String sqlVencidos = "SELECT COUNT(1) FROM prestamo "
                + "WHERE lector_id = ? AND estado IN ('ACTIVO', 'PARCIAL') AND fecha_vencimiento < CURDATE()";
        try (PreparedStatement ps = cn.prepareStatement(sqlVencidos)) {
            ps.setInt(1, lectorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new NegocioException("El lector '" + nombreLector
                            + "' mantiene prestamo(s) vencido(s) pendiente(s) de devolucion.");
                }
            }
        }
    }

    private void validarYBloquearYDescontarLibros(Connection cn, List<PrestamoDetalle> detallesOrdenados)
            throws SQLException, NegocioException {
        String sqlLockLibro = "SELECT id_libro, titulo, stock_total, stock_disponible, activo "
                + "FROM libro WHERE id_libro = ? FOR UPDATE";
        String sqlDescontar = "UPDATE libro SET stock_disponible = stock_disponible - ? "
                + "WHERE id_libro = ? AND activo = TRUE AND stock_disponible >= ?";

        try (PreparedStatement psLock = cn.prepareStatement(sqlLockLibro);
             PreparedStatement psDesc = cn.prepareStatement(sqlDescontar)) {

            for (PrestamoDetalle det : detallesOrdenados) {
                psLock.setInt(1, det.getLibroId());
                String titulo;
                int stockDisponible;
                boolean activo;

                try (ResultSet rs = psLock.executeQuery()) {
                    if (!rs.next()) {
                        throw new NegocioException("El libro con ID #" + det.getLibroId() + " no existe en el catalogo.");
                    }
                    titulo = rs.getString("titulo");
                    stockDisponible = rs.getInt("stock_disponible");
                    activo = rs.getBoolean("activo");
                }

                if (!activo) {
                    throw new NegocioException("El libro '" + titulo + "' se encuentra inactivo y no puede prestarse.");
                }
                if (stockDisponible < det.getCantidad()) {
                    throw new NegocioException("Stock insuficiente para el libro '" + titulo
                            + "' (disponible: " + stockDisponible + ").");
                }

                psDesc.setInt(1, det.getCantidad());
                psDesc.setInt(2, det.getLibroId());
                psDesc.setInt(3, det.getCantidad());
                if (psDesc.executeUpdate() != 1) {
                    throw new NegocioException("No se pudo descontar el stock disponible del libro '" + titulo + "'.");
                }
            }
        }
    }

    private int insertarCabeceraPrestamo(Connection cn, Prestamo prestamo, int totalEjemplares)
            throws SQLException, NegocioException {
        // Codigo temporal unico para evitar colisiones de uq_prestamo_codigo bajo concurrencia
        String codigoTemporal = "TMP-" + UUID.randomUUID().toString().replace("-", "").substring(0, 18);

        String sqlInsert = "INSERT INTO prestamo "
                + "(codigo_prestamo, lector_id, usuario_id, fecha_prestamo, fecha_vencimiento, "
                + "fecha_cierre, total_ejemplares, estado, observacion) "
                + "VALUES (?, ?, ?, ?, ?, NULL, ?, ?, ?)";

        int idGenerado;
        try (PreparedStatement ps = cn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, codigoTemporal);
            ps.setInt(2, prestamo.getLectorId());
            ps.setInt(3, prestamo.getUsuarioId());
            ps.setDate(4, Date.valueOf(prestamo.getFechaPrestamo()));
            ps.setDate(5, Date.valueOf(prestamo.getFechaVencimiento()));
            ps.setInt(6, totalEjemplares);
            ps.setString(7, Prestamo.ESTADO_ACTIVO);
            if (prestamo.getObservacion() != null && !prestamo.getObservacion().isBlank()) {
                ps.setString(8, prestamo.getObservacion().trim());
            } else {
                ps.setNull(8, Types.VARCHAR);
            }

            if (ps.executeUpdate() != 1) {
                throw new NegocioException("No se pudo registrar la cabecera del prestamo.");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new NegocioException("No se obtuvo el identificador generado del prestamo.");
                }
                idGenerado = keys.getInt(1);
            }
        }

        String codigoCanonico = String.format("PRE-%d-%04d", prestamo.getFechaPrestamo().getYear(), idGenerado);
        String sqlCodigo = "UPDATE prestamo SET codigo_prestamo = ? WHERE id_prestamo = ?";
        try (PreparedStatement psCod = cn.prepareStatement(sqlCodigo)) {
            psCod.setString(1, codigoCanonico);
            psCod.setInt(2, idGenerado);
            if (psCod.executeUpdate() != 1) {
                throw new NegocioException("No se pudo asignar el codigo correlativo del prestamo.");
            }
        }

        prestamo.setIdPrestamo(idGenerado);
        prestamo.setCodigoPrestamo(codigoCanonico);
        prestamo.setTotalEjemplares(totalEjemplares);
        prestamo.setEstado(Prestamo.ESTADO_ACTIVO);
        return idGenerado;
    }

    protected void insertarDetallesPrestamo(Connection cn, int idPrestamo, List<PrestamoDetalle> detallesOrdenados)
            throws SQLException, NegocioException {
        String sqlDetalle = "INSERT INTO prestamo_detalle "
                + "(prestamo_id, libro_id, cantidad, estado_detalle, fecha_devolucion_real, observacion_devolucion) "
                + "VALUES (?, ?, ?, ?, NULL, NULL)";

        try (PreparedStatement psDet = cn.prepareStatement(sqlDetalle)) {
            for (PrestamoDetalle det : detallesOrdenados) {
                psDet.setInt(1, idPrestamo);
                psDet.setInt(2, det.getLibroId());
                psDet.setInt(3, det.getCantidad());
                psDet.setString(4, PrestamoDetalle.ESTADO_PRESTADO);
                if (psDet.executeUpdate() != 1) {
                    throw new NegocioException("No se pudo registrar una linea de detalle del prestamo.");
                }
            }
        }
    }

    @Override
    public Prestamo registrarDevolucion(int idPrestamo, List<Integer> idsDetalle, String observacionDevolucion)
            throws NegocioException {
        if (idPrestamo <= 0) {
            throw new NegocioException("Identificador de prestamo invalido.");
        }
        if (idsDetalle == null || idsDetalle.isEmpty()) {
            throw new NegocioException("Debe seleccionar al menos un ejemplar pendiente para registrar la devolucion.");
        }

        Set<Integer> idsSolicitados = new HashSet<>();
        for (Integer idDet : idsDetalle) {
            if (idDet == null || idDet <= 0) {
                throw new NegocioException("Se encontro un identificador de detalle invalido.");
            }
            if (!idsSolicitados.add(idDet)) {
                throw new NegocioException("No se puede enviar el mismo detalle duplicado en una devolucion.");
            }
        }

        String obsLimpia = (observacionDevolucion == null) ? null : observacionDevolucion.trim();
        if (obsLimpia != null && obsLimpia.isEmpty()) {
            obsLimpia = null;
        }
        if (obsLimpia != null && obsLimpia.length() > 200) {
            throw new NegocioException("La observacion de devolucion no puede superar los 200 caracteres.");
        }

        Connection cn = null;
        try {
            cn = abrirConexion();
            if (cn == null) {
                throw new NegocioException("No se pudo establecer conexion con la base de datos.");
            }
            registrarDevolucionEnConexion(cn, idPrestamo, idsSolicitados, obsLimpia);
        } catch (NegocioException e) {
            rollbackSeguro(cn);
            throw e;
        } catch (SQLException e) {
            rollbackSeguro(cn);
            System.err.println("[PrestamoModel.registrarDevolucion] Error SQL (" + e.getSQLState() + " / "
                    + e.getErrorCode() + "): " + e.getMessage());
            throw new NegocioException("No se pudo completar el registro de la devolucion en la base de datos.", e);
        } finally {
            cerrarConexionTransaccional(cn);
        }

        return obtenerPorId(idPrestamo);
    }

    protected void registrarDevolucionEnConexion(Connection cn, int idPrestamo, Set<Integer> idsSolicitados,
                                                 String observacionDevolucion)
            throws SQLException, NegocioException {
        cn.setAutoCommit(false);

        // Paso 1: Bloquear cabecera del prestamo (FOR UPDATE)
        String sqlLockPrestamo = "SELECT id_prestamo, codigo_prestamo, estado, fecha_prestamo "
                + "FROM prestamo WHERE id_prestamo = ? FOR UPDATE";
        String codigoPrestamo;
        String estadoActual;
        LocalDate fechaPrestamo;

        try (PreparedStatement ps = cn.prepareStatement(sqlLockPrestamo)) {
            ps.setInt(1, idPrestamo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new NegocioException("El prestamo seleccionado no existe.");
                }
                codigoPrestamo = rs.getString("codigo_prestamo");
                estadoActual = rs.getString("estado");
                Date fp = rs.getDate("fecha_prestamo");
                fechaPrestamo = (fp != null) ? fp.toLocalDate() : LocalDate.now();
            }
        }

        if (!Prestamo.ESTADO_ACTIVO.equals(estadoActual) && !Prestamo.ESTADO_PARCIAL.equals(estadoActual)) {
            throw new NegocioException("El prestamo " + codigoPrestamo + " se encuentra en estado "
                    + estadoActual + " y no admite nuevas devoluciones.");
        }

        // Paso 2: Bloquear detalles del prestamo ordenados por libro_id ASC (mismo orden que registrarPrestamo)
        String sqlLockDetalles = "SELECT id_detalle, prestamo_id, libro_id, cantidad, estado_detalle "
                + "FROM prestamo_detalle WHERE prestamo_id = ? "
                + "ORDER BY libro_id ASC, id_detalle ASC FOR UPDATE";
        Map<Integer, PrestamoDetalle> mapaDetalles = new HashMap<>();
        List<PrestamoDetalle> detallesOrdenados = new ArrayList<>();

        try (PreparedStatement ps = cn.prepareStatement(sqlLockDetalles)) {
            ps.setInt(1, idPrestamo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PrestamoDetalle d = new PrestamoDetalle();
                    d.setIdDetalle(rs.getInt("id_detalle"));
                    d.setPrestamoId(rs.getInt("prestamo_id"));
                    d.setLibroId(rs.getInt("libro_id"));
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setEstadoDetalle(rs.getString("estado_detalle"));
                    mapaDetalles.put(d.getIdDetalle(), d);
                    if (idsSolicitados.contains(d.getIdDetalle())) {
                        detallesOrdenados.add(d);
                    }
                }
            }
        }

        for (Integer idSol : idsSolicitados) {
            PrestamoDetalle encontrado = mapaDetalles.get(idSol);
            if (encontrado == null) {
                throw new NegocioException("El detalle #" + idSol + " no pertenece al prestamo " + codigoPrestamo + ".");
            }
            if (!PrestamoDetalle.ESTADO_PRESTADO.equals(encontrado.getEstadoDetalle())) {
                throw new NegocioException("El ejemplar del detalle #" + idSol
                        + " ya fue devuelto o no se encuentra en estado PRESTADO.");
            }
        }

        LocalDate fechaDevolucion = LocalDate.now();
        if (fechaDevolucion.isBefore(fechaPrestamo)) {
            fechaDevolucion = fechaPrestamo;
        }
        Date sqlFechaDevolucion = Date.valueOf(fechaDevolucion);

        // Paso 3: Bloquear libros en orden libro_id ASC, validar invariante stock_disponible <= stock_total,
        // reponer stock y actualizar estado de cada detalle devuelto
        String sqlLockLibro = "SELECT id_libro, titulo, stock_total, stock_disponible FROM libro WHERE id_libro = ? FOR UPDATE";
        String sqlReponer = "UPDATE libro SET stock_disponible = stock_disponible + ? "
                + "WHERE id_libro = ? AND (stock_disponible + ?) <= stock_total";
        String sqlUpdDetalle = "UPDATE prestamo_detalle "
                + "SET estado_detalle = ?, fecha_devolucion_real = ?, observacion_devolucion = ? "
                + "WHERE id_detalle = ? AND prestamo_id = ? AND estado_detalle = 'PRESTADO'";

        try (PreparedStatement psLockLib = cn.prepareStatement(sqlLockLibro);
             PreparedStatement psReponer = cn.prepareStatement(sqlReponer);
             PreparedStatement psUpdDet = cn.prepareStatement(sqlUpdDetalle)) {

            for (PrestamoDetalle det : detallesOrdenados) {
                psLockLib.setInt(1, det.getLibroId());
                String titulo;
                int stockTotal;
                int stockDisponible;
                try (ResultSet rs = psLockLib.executeQuery()) {
                    if (!rs.next()) {
                        throw new NegocioException("El libro #" + det.getLibroId() + " asociado al prestamo no existe.");
                    }
                    titulo = rs.getString("titulo");
                    stockTotal = rs.getInt("stock_total");
                    stockDisponible = rs.getInt("stock_disponible");
                }

                if (stockDisponible + det.getCantidad() > stockTotal) {
                    throw new NegocioException("No se puede reponer el stock de '" + titulo
                            + "' porque superaria su stock total (" + stockTotal + ").");
                }

                psReponer.setInt(1, det.getCantidad());
                psReponer.setInt(2, det.getLibroId());
                psReponer.setInt(3, det.getCantidad());
                if (psReponer.executeUpdate() != 1) {
                    throw new NegocioException("No se pudo reponer el stock disponible del libro '" + titulo + "'.");
                }

                psUpdDet.setString(1, PrestamoDetalle.ESTADO_DEVUELTO);
                psUpdDet.setDate(2, sqlFechaDevolucion);
                if (observacionDevolucion != null) {
                    psUpdDet.setString(3, observacionDevolucion);
                } else {
                    psUpdDet.setNull(3, Types.VARCHAR);
                }
                psUpdDet.setInt(4, det.getIdDetalle());
                psUpdDet.setInt(5, idPrestamo);
                if (psUpdDet.executeUpdate() != 1) {
                    throw new NegocioException("No se pudo marcar como devuelto el detalle #" + det.getIdDetalle()
                            + " (posible devolucion concurrente).");
                }
            }
        }

        // Paso 4: Derivar el estado final de la cabecera a partir de los detalles pendientes
        int pendientes = 0;
        String sqlPendientes = "SELECT COUNT(1) FROM prestamo_detalle "
                + "WHERE prestamo_id = ? AND estado_detalle = 'PRESTADO'";
        try (PreparedStatement psPend = cn.prepareStatement(sqlPendientes)) {
            psPend.setInt(1, idPrestamo);
            try (ResultSet rs = psPend.executeQuery()) {
                if (rs.next()) {
                    pendientes = rs.getInt(1);
                }
            }
        }

        String nuevoEstado = (pendientes == 0) ? Prestamo.ESTADO_DEVUELTO : Prestamo.ESTADO_PARCIAL;
        Date fechaCierre = (pendientes == 0) ? sqlFechaDevolucion : null;
        actualizarCabeceraDevolucion(cn, idPrestamo, nuevoEstado, fechaCierre);

        // Paso 5: Confirmar toda la devolucion de forma atomica
        cn.commit();
    }

    protected void actualizarCabeceraDevolucion(Connection cn, int idPrestamo, String nuevoEstado, Date fechaCierre)
            throws SQLException, NegocioException {
        String sqlUpdCab = "UPDATE prestamo SET estado = ?, fecha_cierre = ? WHERE id_prestamo = ?";
        try (PreparedStatement psCab = cn.prepareStatement(sqlUpdCab)) {
            psCab.setString(1, nuevoEstado);
            if (fechaCierre != null) {
                psCab.setDate(2, fechaCierre);
            } else {
                psCab.setNull(2, Types.DATE);
            }
            psCab.setInt(3, idPrestamo);
            if (psCab.executeUpdate() != 1) {
                throw new NegocioException("No se pudo actualizar el estado del prestamo.");
            }
        }
    }

    @Override
    public List<Prestamo> listarAbiertos(String filtroTexto) {
        List<Prestamo> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT p.id_prestamo, p.codigo_prestamo, p.lector_id, p.usuario_id, "
                + "p.fecha_prestamo, p.fecha_vencimiento, p.fecha_cierre, p.total_ejemplares, "
                + "p.estado, p.observacion, p.fecha_registro, "
                + "lec.codigo_lector, lec.dni AS lector_dni, CONCAT(lec.nombres, ' ', lec.apellidos) AS lector_nombre, "
                + "CONCAT(per.nombres, ' ', per.apellidos) AS usuario_nombre "
                + "FROM prestamo AS p "
                + "INNER JOIN lector AS lec ON p.lector_id = lec.id_lector "
                + "INNER JOIN usuario AS u ON p.usuario_id = u.id_usuario "
                + "INNER JOIN persona AS per ON u.persona_id = per.id_persona "
                + "WHERE p.estado IN ('ACTIVO', 'PARCIAL')");
        List<Object> params = new ArrayList<>();

        if (filtroTexto != null && !filtroTexto.trim().isEmpty()) {
            sql.append(" AND (p.codigo_prestamo LIKE ? OR lec.codigo_lector LIKE ? OR lec.dni LIKE ? "
                    + "OR CONCAT(lec.nombres, ' ', lec.apellidos) LIKE ?)");
            String like = "%" + filtroTexto.trim() + "%";
            for (int i = 0; i < 4; i++) {
                params.add(like);
            }
        }
        sql.append(" ORDER BY p.fecha_vencimiento ASC, p.id_prestamo ASC");

        try (Connection cn = abrirConexion()) {
            if (cn == null) {
                return lista;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    ps.setObject(i + 1, params.get(i));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapearCabecera(rs));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[PrestamoModel.listarAbiertos] " + e.getMessage());
        }
        return lista;
    }

    @Override
    public List<Lector> buscarLectoresElegibles(String filtroTexto, int limite) {
        List<Lector> lista = new ArrayList<>();
        int max = Math.max(1, Math.min(limite, 30));
        StringBuilder sql = new StringBuilder(
                "SELECT l.id_lector, l.codigo_lector, l.dni, l.nombres, l.apellidos, "
                + "l.email, l.telefono, l.direccion, l.estado "
                + "FROM lector AS l "
                + "WHERE l.estado = 'ACTIVO' "
                + "AND NOT EXISTS ("
                + "    SELECT 1 FROM prestamo AS p "
                + "    WHERE p.lector_id = l.id_lector "
                + "      AND p.estado IN ('ACTIVO', 'PARCIAL') "
                + "      AND p.fecha_vencimiento < CURDATE()"
                + ")");
        List<Object> params = new ArrayList<>();

        if (filtroTexto != null && !filtroTexto.trim().isEmpty()) {
            sql.append(" AND (l.codigo_lector LIKE ? OR l.dni LIKE ? OR l.nombres LIKE ? "
                    + "OR l.apellidos LIKE ? OR CONCAT(l.nombres, ' ', l.apellidos) LIKE ? OR l.email LIKE ?)");
            String like = "%" + filtroTexto.trim() + "%";
            for (int i = 0; i < 6; i++) {
                params.add(like);
            }
        }
        sql.append(" ORDER BY l.apellidos ASC, l.nombres ASC LIMIT ?");
        params.add(max);

        try (Connection cn = abrirConexion()) {
            if (cn == null) {
                return lista;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    ps.setObject(i + 1, params.get(i));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Lector l = new Lector();
                        l.setIdLector(rs.getInt("id_lector"));
                        l.setCodigoLector(rs.getString("codigo_lector"));
                        l.setDni(rs.getString("dni"));
                        l.setNombres(rs.getString("nombres"));
                        l.setApellidos(rs.getString("apellidos"));
                        l.setEmail(rs.getString("email"));
                        l.setTelefono(rs.getString("telefono"));
                        l.setDireccion(rs.getString("direccion"));
                        l.setEstado(rs.getString("estado"));
                        lista.add(l);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[PrestamoModel.buscarLectoresElegibles] " + e.getMessage());
        }
        return lista;
    }

    @Override
    public Prestamo obtenerPorId(int idPrestamo) {
        String sqlCab = "SELECT p.id_prestamo, p.codigo_prestamo, p.lector_id, p.usuario_id, "
                + "p.fecha_prestamo, p.fecha_vencimiento, p.fecha_cierre, p.total_ejemplares, "
                + "p.estado, p.observacion, p.fecha_registro, "
                + "lec.codigo_lector, lec.dni AS lector_dni, CONCAT(lec.nombres, ' ', lec.apellidos) AS lector_nombre, "
                + "CONCAT(per.nombres, ' ', per.apellidos) AS usuario_nombre "
                + "FROM prestamo AS p "
                + "INNER JOIN lector AS lec ON p.lector_id = lec.id_lector "
                + "INNER JOIN usuario AS u ON p.usuario_id = u.id_usuario "
                + "INNER JOIN persona AS per ON u.persona_id = per.id_persona "
                + "WHERE p.id_prestamo = ?";

        String sqlDet = "SELECT pd.id_detalle, pd.prestamo_id, pd.libro_id, pd.cantidad, "
                + "pd.estado_detalle, pd.fecha_devolucion_real, pd.observacion_devolucion, "
                + "l.isbn AS libro_isbn, l.titulo AS libro_titulo, l.autor AS libro_autor "
                + "FROM prestamo_detalle AS pd "
                + "INNER JOIN libro AS l ON pd.libro_id = l.id_libro "
                + "WHERE pd.prestamo_id = ? "
                + "ORDER BY pd.id_detalle ASC";

        try (Connection cn = abrirConexion()) {
            if (cn == null) {
                return null;
            }
            Prestamo p = null;
            try (PreparedStatement ps = cn.prepareStatement(sqlCab)) {
                ps.setInt(1, idPrestamo);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        p = mapearCabecera(rs);
                    }
                }
            }
            if (p == null) {
                return null;
            }

            List<PrestamoDetalle> detalles = new ArrayList<>();
            try (PreparedStatement psDet = cn.prepareStatement(sqlDet)) {
                psDet.setInt(1, idPrestamo);
                try (ResultSet rs = psDet.executeQuery()) {
                    while (rs.next()) {
                        detalles.add(mapearDetalle(rs));
                    }
                }
            }
            p.setDetalles(detalles);
            return p;
        } catch (SQLException e) {
            System.err.println("[PrestamoModel.obtenerPorId] " + e.getMessage());
            return null;
        }
    }

    @Override
    public List<Prestamo> listarRecientes(int limite) {
        List<Prestamo> lista = new ArrayList<>();
        int max = Math.max(1, Math.min(limite, 50));
        String sql = "SELECT p.id_prestamo, p.codigo_prestamo, p.lector_id, p.usuario_id, "
                + "p.fecha_prestamo, p.fecha_vencimiento, p.fecha_cierre, p.total_ejemplares, "
                + "p.estado, p.observacion, p.fecha_registro, "
                + "lec.codigo_lector, lec.dni AS lector_dni, CONCAT(lec.nombres, ' ', lec.apellidos) AS lector_nombre, "
                + "CONCAT(per.nombres, ' ', per.apellidos) AS usuario_nombre "
                + "FROM prestamo AS p "
                + "INNER JOIN lector AS lec ON p.lector_id = lec.id_lector "
                + "INNER JOIN usuario AS u ON p.usuario_id = u.id_usuario "
                + "INNER JOIN persona AS per ON u.persona_id = per.id_persona "
                + "ORDER BY p.id_prestamo DESC "
                + "LIMIT ?";

        try (Connection cn = abrirConexion()) {
            if (cn == null) {
                return lista;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, max);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapearCabecera(rs));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[PrestamoModel.listarRecientes] " + e.getMessage());
        }
        return lista;
    }

    private Prestamo mapearCabecera(ResultSet rs) throws SQLException {
        Prestamo p = new Prestamo();
        p.setIdPrestamo(rs.getInt("id_prestamo"));
        p.setCodigoPrestamo(rs.getString("codigo_prestamo"));
        p.setLectorId(rs.getInt("lector_id"));
        p.setUsuarioId(rs.getInt("usuario_id"));
        Date fp = rs.getDate("fecha_prestamo");
        if (fp != null) {
            p.setFechaPrestamo(fp.toLocalDate());
        }
        Date fv = rs.getDate("fecha_vencimiento");
        if (fv != null) {
            p.setFechaVencimiento(fv.toLocalDate());
        }
        Date fc = rs.getDate("fecha_cierre");
        if (fc != null) {
            p.setFechaCierre(fc.toLocalDate());
        }
        p.setTotalEjemplares(rs.getInt("total_ejemplares"));
        p.setEstado(rs.getString("estado"));
        p.setObservacion(rs.getString("observacion"));
        Timestamp reg = rs.getTimestamp("fecha_registro");
        if (reg != null) {
            p.setFechaRegistro(reg.toLocalDateTime());
        }
        p.setLectorCodigo(rs.getString("codigo_lector"));
        p.setLectorDni(rs.getString("lector_dni"));
        p.setLectorNombre(rs.getString("lector_nombre"));
        p.setUsuarioNombre(rs.getString("usuario_nombre"));
        return p;
    }

    private PrestamoDetalle mapearDetalle(ResultSet rs) throws SQLException {
        PrestamoDetalle d = new PrestamoDetalle();
        d.setIdDetalle(rs.getInt("id_detalle"));
        d.setPrestamoId(rs.getInt("prestamo_id"));
        d.setLibroId(rs.getInt("libro_id"));
        d.setCantidad(rs.getInt("cantidad"));
        d.setEstadoDetalle(rs.getString("estado_detalle"));
        Date fdev = rs.getDate("fecha_devolucion_real");
        if (fdev != null) {
            d.setFechaDevolucionReal(fdev.toLocalDate());
        }
        d.setObservacionDevolucion(rs.getString("observacion_devolucion"));
        d.setLibroIsbn(rs.getString("libro_isbn"));
        d.setLibroTitulo(rs.getString("libro_titulo"));
        d.setLibroAutor(rs.getString("libro_autor"));
        return d;
    }

    protected Connection abrirConexion() {
        return MysqlConexion.getConexion();
    }

    private void rollbackSeguro(Connection cn) {
        if (cn != null) {
            try {
                cn.rollback();
            } catch (SQLException ex) {
                System.err.println("[PrestamoModel.rollback] " + ex.getMessage());
            }
        }
    }

    private void cerrarConexionTransaccional(Connection cn) {
        if (cn != null) {
            try {
                cn.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("[PrestamoModel.autoCommit] " + e.getMessage());
            }
            try {
                cn.close();
            } catch (SQLException e) {
                System.err.println("[PrestamoModel.close] " + e.getMessage());
            }
        }
    }
}
