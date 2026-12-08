package interfaces;

import entidades.Usuario;

/**
 * Contrato DAO para autenticacion de usuarios del sistema.
 */
public interface LoginInterface {

    /**
     * Busca una cuenta por correo electronico junto a sus datos de persona y rol.
     * La verificacion PBKDF2 se realiza en Java, nunca en el WHERE SQL.
     */
    Usuario buscarPorEmail(String email);

    /**
     * Registra la fecha/hora del ultimo acceso exitoso.
     */
    void actualizarUltimoAcceso(int idUsuario);
}
