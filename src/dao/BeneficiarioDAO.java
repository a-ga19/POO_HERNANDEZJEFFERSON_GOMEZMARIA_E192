package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.Beneficiario;

/**
 * Acceso a datos de Beneficiario. Un beneficiario se guarda en dos tablas:
 * persona (datos generales) y beneficiario (ayudas del mes).
 */
public class BeneficiarioDAO {

    private static final String SELECT_BASE
            = "SELECT p.documento, p.nombre, p.apellido, p.edad, p.direccion, b.ayudas_mes "
            + "FROM persona p INNER JOIN beneficiario b ON b.documento = p.documento";

    // CREATE
    public void insertar(Beneficiario b) throws SQLException {
        String sqlBeneficiario = "INSERT INTO beneficiario (documento, ayudas_mes) VALUES (?, ?)";

        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sqlBeneficiario)) {

                PersonaDAO.insertar(con, b);

                ps.setString(1, b.getDocumento());
                ps.setInt(2, b.getAyudasMes());
                ps.executeUpdate();

                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    // READ (uno)
    public Beneficiario buscarPorDocumento(String documento) throws SQLException {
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
    public List<Beneficiario> listar() throws SQLException {
        String sql = SELECT_BASE + " ORDER BY p.apellido, p.nombre";
        List<Beneficiario> lista = new ArrayList<>();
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
    public boolean actualizar(Beneficiario b) throws SQLException {
        String sqlBeneficiario = "UPDATE beneficiario SET ayudas_mes = ? WHERE documento = ?";

        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sqlBeneficiario)) {

                ps.setInt(1, b.getAyudasMes());
                ps.setString(2, b.getDocumento());
                int filas = ps.executeUpdate();

                PersonaDAO.actualizar(con, b);

                con.commit();
                return filas > 0 || existe(con, b.getDocumento());
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    // DELETE
    public boolean eliminar(String documento) throws SQLException {
        String sqlBeneficiario = "DELETE FROM beneficiario WHERE documento = ?";

        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sqlBeneficiario)) {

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
        try (PreparedStatement ps = con.prepareStatement("SELECT 1 FROM beneficiario WHERE documento = ?")) {
            ps.setString(1, documento);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Beneficiario mapear(ResultSet rs) throws SQLException {
        return new Beneficiario(
                rs.getString("documento"),
                rs.getString("nombre"),
                rs.getString("apellido"),
                rs.getInt("edad"),
                rs.getString("direccion"),
                rs.getInt("ayudas_mes"));
    }
}
