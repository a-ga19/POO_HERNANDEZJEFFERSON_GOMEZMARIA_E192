package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.Colaborador;

/**
 * Acceso a datos de Colaborador. Un colaborador se guarda en dos tablas:
 * persona (datos generales) y colaborador (horas del mes y meta).
 */
public class ColaboradorDAO {

    private static final String SELECT_BASE
            = "SELECT p.documento, p.nombre, p.apellido, p.edad, p.direccion, c.horas_mes, c.meta "
            + "FROM persona p INNER JOIN colaborador c ON c.documento = p.documento";

    // CREATE
    public void insertar(Colaborador c) throws SQLException {
        String sqlColaborador = "INSERT INTO colaborador (documento, horas_mes, meta) VALUES (?, ?, ?)";

        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sqlColaborador)) {

                PersonaDAO.insertar(con, c);

                ps.setString(1, c.getDocumento());
                ps.setInt(2, c.getHorasMes());
                ps.setInt(3, c.getMeta());
                ps.executeUpdate();

                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    // READ (uno)
    public Colaborador buscarPorDocumento(String documento) throws SQLException {
        String sql = SELECT_BASE + " WHERE p.documento = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, documento);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    // READ (todos)
    public List<Colaborador> listar() throws SQLException {
        String sql = SELECT_BASE + " ORDER BY p.apellido, p.nombre";
        List<Colaborador> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    // UPDATE
    public boolean actualizar(Colaborador c) throws SQLException {
        String sqlColaborador = "UPDATE colaborador SET horas_mes = ?, meta = ? WHERE documento = ?";

        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sqlColaborador)) {

                ps.setInt(1, c.getHorasMes());
                ps.setInt(2, c.getMeta());
                ps.setString(3, c.getDocumento());
                int filas = ps.executeUpdate();

                PersonaDAO.actualizar(con, c);

                con.commit();
                return filas > 0 || existe(con, c.getDocumento());
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    // DELETE
    public boolean eliminar(String documento) throws SQLException {
        String sqlColaborador = "DELETE FROM colaborador WHERE documento = ?";

        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sqlColaborador)) {

                ps.setString(1, documento);
                int filas = ps.executeUpdate();

                // La persona solo se borra si no le queda otro rol
                PersonaDAO.eliminarSiNoTieneRol(con, documento);

                con.commit();
                return filas > 0;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    private boolean existe(Connection con, String documento) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT 1 FROM colaborador WHERE documento = ?")) {
            ps.setString(1, documento);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Colaborador mapear(ResultSet rs) throws SQLException {
        return new Colaborador(
                rs.getString("documento"),
                rs.getString("nombre"),
                rs.getString("apellido"),
                rs.getInt("edad"),
                rs.getString("direccion"),
                rs.getInt("horas_mes"),
                rs.getInt("meta"));
    }
}
