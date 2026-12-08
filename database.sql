-- ============================================================================
-- BiblioSystem — Sistema de Gestion Bibliotecaria (Instituto de Educacion Superior)
-- Proyecto Final - Lenguaje de Programacion I (Cibertec, 3.er ciclo)
-- Motor: MySQL 8.0 (InnoDB, utf8mb4)
-- Script idempotente: no elimina ni sobrescribe bases de datos existentes.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS bd_bibliosystem
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE bd_bibliosystem;

-- ----------------------------------------------------------------------------
-- 1. Catalogo de roles del personal del sistema
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS rol (
    id_rol INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(40) NOT NULL,
    descripcion VARCHAR(150) NULL,
    CONSTRAINT uq_rol_nombre UNIQUE (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 2. Datos personales del personal bibliotecario (1:1 con usuario)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS persona (
    id_persona INT AUTO_INCREMENT PRIMARY KEY,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    dni CHAR(8) NOT NULL,
    telefono VARCHAR(15) NULL,
    CONSTRAINT uq_persona_dni UNIQUE (dni)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 3. Cuentas de acceso al sistema (Administrador y Bibliotecario)
--    password_hash almacena PBKDF2WithHmacSHA256 con salt individual.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS usuario (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    persona_id INT NOT NULL,
    rol_id INT NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    ultimo_acceso DATETIME NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_usuario_email UNIQUE (email),
    CONSTRAINT uq_usuario_persona UNIQUE (persona_id),
    CONSTRAINT fk_usuario_persona FOREIGN KEY (persona_id) REFERENCES persona (id_persona)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT fk_usuario_rol FOREIGN KEY (rol_id) REFERENCES rol (id_rol)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    INDEX idx_usuario_rol_activo (rol_id, activo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 4. Categorias bibliograficas (Mantenimiento 1)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS categoria (
    id_categoria INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL,
    nombre VARCHAR(80) NOT NULL,
    descripcion VARCHAR(255) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_categoria_codigo UNIQUE (codigo),
    CONSTRAINT uq_categoria_nombre UNIQUE (nombre),
    INDEX idx_categoria_activo (activo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 5. Catalogo de libros (Mantenimiento 2)
--    Invariante de stock: 0 <= stock_disponible <= stock_total
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS libro (
    id_libro INT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(20) NOT NULL,
    titulo VARCHAR(180) NOT NULL,
    autor VARCHAR(120) NOT NULL,
    editorial VARCHAR(100) NOT NULL,
    anio_publicacion SMALLINT NULL,
    categoria_id INT NOT NULL,
    stock_total INT NOT NULL DEFAULT 1,
    stock_disponible INT NOT NULL DEFAULT 1,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_libro_isbn UNIQUE (isbn),
    CONSTRAINT fk_libro_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id_categoria)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT chk_libro_stock_total CHECK (stock_total >= 0),
    CONSTRAINT chk_libro_stock_disponible CHECK (stock_disponible >= 0 AND stock_disponible <= stock_total),
    CONSTRAINT chk_libro_anio CHECK (anio_publicacion IS NULL OR (anio_publicacion BETWEEN 1450 AND 2100)),
    INDEX idx_libro_categoria (categoria_id),
    INDEX idx_libro_titulo (titulo),
    INDEX idx_libro_autor (autor),
    INDEX idx_libro_activo_disponible (activo, stock_disponible)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 6. Lectores de la biblioteca (Mantenimiento 3 - entidad de negocio sin login)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS lector (
    id_lector INT AUTO_INCREMENT PRIMARY KEY,
    codigo_lector VARCHAR(20) NOT NULL,
    dni CHAR(8) NOT NULL,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    telefono VARCHAR(15) NOT NULL,
    direccion VARCHAR(200) NULL,
    estado ENUM('ACTIVO', 'SUSPENDIDO', 'INACTIVO') NOT NULL DEFAULT 'ACTIVO',
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_lector_codigo UNIQUE (codigo_lector),
    CONSTRAINT uq_lector_dni UNIQUE (dni),
    CONSTRAINT uq_lector_email UNIQUE (email),
    INDEX idx_lector_estado (estado),
    INDEX idx_lector_apellidos (apellidos, nombres)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 7. Cabecera de prestamos (Transaccion maestro-detalle)
--    fecha_vencimiento debe ser estrictamente posterior a fecha_prestamo.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS prestamo (
    id_prestamo INT AUTO_INCREMENT PRIMARY KEY,
    codigo_prestamo VARCHAR(25) NOT NULL,
    lector_id INT NOT NULL,
    usuario_id INT NOT NULL,
    fecha_prestamo DATE NOT NULL,
    fecha_vencimiento DATE NOT NULL,
    fecha_cierre DATE NULL,
    total_ejemplares INT NOT NULL DEFAULT 1,
    estado ENUM('ACTIVO', 'PARCIAL', 'DEVUELTO', 'ANULADO') NOT NULL DEFAULT 'ACTIVO',
    observacion VARCHAR(255) NULL,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_prestamo_codigo UNIQUE (codigo_prestamo),
    CONSTRAINT fk_prestamo_lector FOREIGN KEY (lector_id) REFERENCES lector (id_lector)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT fk_prestamo_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id_usuario)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT chk_prestamo_fechas CHECK (fecha_vencimiento > fecha_prestamo),
    CONSTRAINT chk_prestamo_cierre CHECK (fecha_cierre IS NULL OR fecha_cierre >= fecha_prestamo),
    CONSTRAINT chk_prestamo_total CHECK (total_ejemplares BETWEEN 1 AND 3),
    INDEX idx_prestamo_lector_estado (lector_id, estado),
    INDEX idx_prestamo_usuario (usuario_id),
    INDEX idx_prestamo_fechas (fecha_prestamo, fecha_vencimiento),
    INDEX idx_prestamo_estado_venc (estado, fecha_vencimiento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 8. Detalle de prestamos (1 ejemplar por titulo en cada prestamo)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS prestamo_detalle (
    id_detalle INT AUTO_INCREMENT PRIMARY KEY,
    prestamo_id INT NOT NULL,
    libro_id INT NOT NULL,
    cantidad INT NOT NULL DEFAULT 1,
    estado_detalle ENUM('PRESTADO', 'DEVUELTO', 'ANULADO') NOT NULL DEFAULT 'PRESTADO',
    fecha_devolucion_real DATE NULL,
    observacion_devolucion VARCHAR(200) NULL,
    CONSTRAINT uq_detalle_prestamo_libro UNIQUE (prestamo_id, libro_id),
    CONSTRAINT fk_detalle_prestamo FOREIGN KEY (prestamo_id) REFERENCES prestamo (id_prestamo)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT fk_detalle_libro FOREIGN KEY (libro_id) REFERENCES libro (id_libro)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT chk_detalle_cantidad CHECK (cantidad = 1),
    INDEX idx_detalle_libro_estado (libro_id, estado_detalle),
    INDEX idx_detalle_prestamo_estado (prestamo_id, estado_detalle)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- DATOS SEMILLA DE DEMOSTRACION (IDEMPOTENTES)
-- Nota: Las contraseñas estan protegidas con PBKDF2WithHmacSHA256 (600,000
-- iteraciones y salt individual). Para regenerar hashes usar util.PasswordUtil.
-- ============================================================================

INSERT IGNORE INTO rol (id_rol, nombre, descripcion) VALUES
    (1, 'ADMINISTRADOR', 'Control total del sistema, catalogos, parametros y supervision'),
    (2, 'BIBLIOTECARIO', 'Operacion diaria de prestamos, devoluciones, lectores y gestion operativa de libros');

INSERT IGNORE INTO persona (id_persona, nombres, apellidos, dni, telefono) VALUES
    (1, 'Leonardo', 'Leon Arias', '70412589', '987654321'),
    (2, 'Carlos', 'Quispe Paredes', '71528934', '986543210'),
    (3, 'Lucia', 'Fernandez Rojas', '72639145', '985432109');

INSERT IGNORE INTO usuario (id_usuario, email, password_hash, persona_id, rol_id, activo) VALUES
    (1, 'admin@bibliosystem.edu.pe',
        'pbkdf2_sha256$600000$ymtGJ/qMHxa/I17fLxBxEg==$k28BD3vB9gAMhASfO2HCUTeMdaqpu7pqaaEIU4LTO9I=',
        1, 1, TRUE),
    (2, 'biblio1@bibliosystem.edu.pe',
        'pbkdf2_sha256$600000$fFejotMM5vz+NLkcwlEQfg==$ARAyEl3b5AhhSSLIzUJvn/WV8Hd1bp7ajXzfv6byjmc=',
        2, 2, TRUE),
    (3, 'biblio2@bibliosystem.edu.pe',
        'pbkdf2_sha256$600000$Wqpena1OIM9r3+CmVlLDgQ==$3k+EEi3HyvC/cEEOL0sbzDGQ/bpY7BmQerypuOJ4LHQ=',
        3, 2, TRUE);

INSERT IGNORE INTO categoria (id_categoria, codigo, nombre, descripcion, activo) VALUES
    (1, 'PROG', 'Programacion y Desarrollo', 'Lenguajes de programacion, algoritmos y desarrollo web', TRUE),
    (2, 'BDAT', 'Bases de Datos', 'Modelado relacional, SQL, administracion y rendimiento de BD', TRUE),
    (3, 'INGS', 'Ingenieria de Software', 'Metodologias, arquitectura, RUP, UML y calidad de software', TRUE),
    (4, 'REDS', 'Redes y Seguridad', 'Infraestructura de redes, protocolos y seguridad informatica', TRUE),
    (5, 'MATC', 'Matematica Aplicada', 'Matematica discreta, estadistica y logica computacional', TRUE),
    (6, 'GEST', 'Gestion de Proyectos TI', 'Planificacion, liderazgo y gestion de proyectos tecnologicos', TRUE);

-- Stocks cuadrados con los prestamos abiertos semilla:
-- Libro 1: 1 prestado (PRE-2026-0002) -> 4 de 5 disponibles
-- Libro 3: 1 prestado (PRE-2026-0002) -> 3 de 4 disponibles
-- Libro 4: 1 prestado (PRE-2026-0003) -> 2 de 3 disponibles
-- Libro 5: 1 prestado (PRE-2026-0004) -> 0 de 1 disponibles (agotado)
-- Libro 10: inactivo de demostracion
INSERT IGNORE INTO libro (
    id_libro, isbn, titulo, autor, editorial, anio_publicacion,
    categoria_id, stock_total, stock_disponible, activo
) VALUES
    (1,  '978-0134685991', 'Effective Java', 'Joshua Bloch', 'Addison-Wesley', 2018, 1, 5, 4, TRUE),
    (2,  '978-0132350884', 'Clean Code', 'Robert C. Martin', 'Prentice Hall', 2008, 3, 4, 4, TRUE),
    (3,  '978-1492080510', 'Learning SQL', 'Alan Beaulieu', 'OReilly Media', 2020, 2, 4, 3, TRUE),
    (4,  '978-0321125217', 'Domain-Driven Design', 'Eric Evans', 'Addison-Wesley', 2003, 3, 3, 2, TRUE),
    (5,  '978-0133594140', 'Computer Networking: A Top-Down Approach', 'James F. Kurose', 'Pearson', 2021, 4, 1, 0, TRUE),
    (6,  '978-0262046305', 'Introduction to Algorithms', 'Thomas H. Cormen', 'MIT Press', 2022, 5, 3, 3, TRUE),
    (7,  '978-1491950357', 'Designing Data-Intensive Applications', 'Martin Kleppmann', 'OReilly Media', 2017, 2, 2, 2, TRUE),
    (8,  '978-0135957059', 'The Pragmatic Programmer', 'David Thomas y Andrew Hunt', 'Addison-Wesley', 2019, 1, 4, 4, TRUE),
    (9,  '978-1628256642', 'Guia del PMBOK 7ma Edicion', 'Project Management Institute', 'PMI', 2021, 6, 3, 3, TRUE),
    (10, '978-8441538108', 'Manual Basico de Servlet 2.4 (Edicion Descontinuada)', 'Varios Autores', 'Anaya Multimedia', 2006, 1, 2, 2, FALSE);

INSERT IGNORE INTO lector (
    id_lector, codigo_lector, dni, nombres, apellidos, email, telefono, direccion, estado
) VALUES
    (1, 'LEC-2026-001', '74125896', 'Mateo', 'Vargas Huaman', 'mateo.vargas@instituto.edu.pe', '941258963', 'Av. Primavera 450, Surco', 'ACTIVO'),
    (2, 'LEC-2026-002', '75236981', 'Valeria', 'Torres Campos', 'valeria.torres@instituto.edu.pe', '952369814', 'Jr. Las Flores 218, San Borja', 'ACTIVO'),
    (3, 'LEC-2026-003', '76347892', 'Diego', 'Castillo Navarro', 'diego.castillo@instituto.edu.pe', '963478925', 'Av. Arequipa 1520, Lince', 'ACTIVO'),
    (4, 'LEC-2026-004', '77458913', 'Camila', 'Ramos Espinoza', 'camila.ramos@instituto.edu.pe', '974589136', 'Calle Los Cedros 105, Miraflores', 'ACTIVO'),
    (5, 'LEC-2026-005', '78569124', 'Sebastian', 'Morales Silva', 'sebastian.morales@instituto.edu.pe', '985691247', 'Av. Brasil 2340, Pueblo Libre', 'SUSPENDIDO'),
    (6, 'LEC-2026-006', '79671235', 'Fernanda', 'Chavez Diaz', 'fernanda.chavez@instituto.edu.pe', '996712358', 'Jr. Ica 380, Lima', 'INACTIVO');

-- Prestamos de demostracion:
-- 1) DEVUELTO a tiempo
-- 2) ACTIVO vigente (2 ejemplares)
-- 3) PARCIAL (1 devuelto, 1 pendiente)
-- 4) ACTIVO vencido (1 ejemplar, fecha_vencimiento pasada)
INSERT IGNORE INTO prestamo (
    id_prestamo, codigo_prestamo, lector_id, usuario_id,
    fecha_prestamo, fecha_vencimiento, fecha_cierre,
    total_ejemplares, estado, observacion
) VALUES
    (1, 'PRE-2026-0001', 1, 2,
        DATE_SUB(CURDATE(), INTERVAL 18 DAY), DATE_SUB(CURDATE(), INTERVAL 11 DAY), DATE_SUB(CURDATE(), INTERVAL 12 DAY),
        2, 'DEVUELTO', 'Devolucion completa dentro del plazo'),
    (2, 'PRE-2026-0002', 2, 2,
        DATE_SUB(CURDATE(), INTERVAL 2 DAY), DATE_ADD(CURDATE(), INTERVAL 5 DAY), NULL,
        2, 'ACTIVO', 'Prestamo regular de 7 dias'),
    (3, 'PRE-2026-0003', 3, 3,
        DATE_SUB(CURDATE(), INTERVAL 4 DAY), DATE_ADD(CURDATE(), INTERVAL 3 DAY), NULL,
        2, 'PARCIAL', 'Lector devolvio un titulo y mantiene otro pendiente'),
    (4, 'PRE-2026-0004', 4, 3,
        DATE_SUB(CURDATE(), INTERVAL 12 DAY), DATE_SUB(CURDATE(), INTERVAL 5 DAY), NULL,
        1, 'ACTIVO', 'Prestamo vencido para prueba de alertas y bloqueo');

INSERT IGNORE INTO prestamo_detalle (
    id_detalle, prestamo_id, libro_id, cantidad, estado_detalle, fecha_devolucion_real, observacion_devolucion
) VALUES
    (1, 1, 1, 1, 'DEVUELTO', DATE_SUB(CURDATE(), INTERVAL 12 DAY), 'Buen estado'),
    (2, 1, 8, 1, 'DEVUELTO', DATE_SUB(CURDATE(), INTERVAL 12 DAY), 'Buen estado'),
    (3, 2, 1, 1, 'PRESTADO', NULL, NULL),
    (4, 2, 3, 1, 'PRESTADO', NULL, NULL),
    (5, 3, 2, 1, 'DEVUELTO', DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'Devuelto en buen estado'),
    (6, 3, 4, 1, 'PRESTADO', NULL, NULL),
    (7, 4, 5, 1, 'PRESTADO', NULL, NULL);
