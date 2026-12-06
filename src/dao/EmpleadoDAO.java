package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.Empleado;

/**
 * Acceso a datos de Empleado. Un empleado se guarda en dos tablas:
 * persona (datos generales) y empleado (salario, cargo, horario).
 */
public class EmpleadoDAO {

    private static final String SELECT_BASE
            = "SELECT p.documento, p.nombre, p.apellido, p.edad, p.direccion, e.salario, e.cargo, e.horario "
            + "FROM persona p INNER JOIN empleado e ON e.documento = p.documento";

    // CREATE
    public void insertar(Empleado e) throws SQLException {
        String sqlEmpleado = "INSERT INTO empleado (documento, salario, cargo, horario) VALUES (?, ?, ?, ?)";

        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try (PreparedStatement psE = con.prepareStatement(sqlEmpleado)) {

                PersonaDAO.insertar(con, e);

                psE.setString(1, e.getDocumento());
                psE.setDouble(2, e.getSalario());
                psE.setString(3, e.getCargo());
                psE.setString(4, e.getHorario());
                psE.executeUpdate();

                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    // READ (uno)
    public Empleado buscarPorDocumento(String documento) throws SQLException {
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
    public List<Empleado> listar() throws SQLException {
        String sql = SELECT_BASE + " ORDER BY p.apellido, p.nombre";
        List<Empleado> lista = new ArrayList<>();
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
    public boolean actualizar(Empleado e) throws SQLException {
        String sqlEmpleado = "UPDATE empleado SET salario = ?, cargo = ?, horario = ? WHERE documento = ?";

        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try (PreparedStatement psE = con.prepareStatement(sqlEmpleado)) {

                psE.setDouble(1, e.getSalario());
                psE.setString(2, e.getCargo());
                psE.setString(3, e.getHorario());
                psE.setString(4, e.getDocumento());
                int filasEmpleado = psE.executeUpdate();

                PersonaDAO.actualizar(con, e);

                con.commit();
                return filasEmpleado > 0 || existe(con, e.getDocumento());
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    // DELETE
    public boolean eliminar(String documento) throws SQLException {
        String sqlEmpleado = "DELETE FROM empleado WHERE documento = ?";

        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try (PreparedStatement psE = con.prepareStatement(sqlEmpleado)) {

                psE.setString(1, documento);
                int filas = psE.executeUpdate();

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
        try (PreparedStatement ps = con.prepareStatement("SELECT 1 FROM empleado WHERE documento = ?")) {
            ps.setString(1, documento);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Empleado mapear(ResultSet rs) throws SQLException {
        return new Empleado(
                rs.getString("documento"),
                rs.getString("nombre"),
                rs.getString("apellido"),
                rs.getInt("edad"),
                rs.getString("direccion"),
                rs.getDouble("salario"),
                rs.getString("cargo"),
                rs.getString("horario"));
    }
}
