package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import modelo.Persona;

/**
 * SQL de la tabla persona (datos generales), compartido por los DAO de cada rol.
 * Todos los metodos reciben la conexion del DAO que los llama para participar en su transaccion.
 */
class PersonaDAO {

    static void insertar(Connection con, Persona p) throws SQLException {
        String sql = "INSERT INTO persona (documento, nombre, apellido, edad, direccion) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getDocumento());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getApellido());
            ps.setInt(4, p.getEdad());
            ps.setString(5, p.getDireccion());
            ps.executeUpdate();
        }
    }

    static void actualizar(Connection con, Persona p) throws SQLException {
        String sql = "UPDATE persona SET nombre = ?, apellido = ?, edad = ?, direccion = ? WHERE documento = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getApellido());
            ps.setInt(3, p.getEdad());
            ps.setString(4, p.getDireccion());
            ps.setString(5, p.getDocumento());
            ps.executeUpdate();
        }
    }

    /** Borra la persona solo si no tiene ningun rol (empleado, colaborador o beneficiario). */
    static void eliminarSiNoTieneRol(Connection con, String documento) throws SQLException {
        String sql = "DELETE FROM persona WHERE documento = ? "
                + "AND NOT EXISTS (SELECT 1 FROM empleado e WHERE e.documento = persona.documento) "
                + "AND NOT EXISTS (SELECT 1 FROM colaborador c WHERE c.documento = persona.documento) "
                + "AND NOT EXISTS (SELECT 1 FROM beneficiario b WHERE b.documento = persona.documento)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, documento);
            ps.executeUpdate();
        }
    }
}
