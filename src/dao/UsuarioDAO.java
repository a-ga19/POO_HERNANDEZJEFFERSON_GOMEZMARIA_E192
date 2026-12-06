package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import modelo.Usuario;

/** Acceso a datos de la tabla usuario (login). */
public class UsuarioDAO {

    /**
     * Busca un usuario con ese nombre y ese hash de clave.
     * Devuelve null si no existe o si la clave no coincide.
     */
    public Usuario autenticar(String usuario, String claveHash) throws SQLException {
        String sql = "SELECT usuario, nombre FROM usuario WHERE usuario = ? AND clave_hash = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, claveHash);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Usuario(rs.getString("usuario"), rs.getString("nombre")) : null;
            }
        }
    }
}
