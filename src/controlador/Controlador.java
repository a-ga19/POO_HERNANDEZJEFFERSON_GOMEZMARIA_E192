package controlador;

import dao.BeneficiarioDAO;
import dao.ColaboradorDAO;
import dao.ConexionBD;
import dao.EmpleadoDAO;
import dao.UsuarioDAO;
import java.sql.Connection;
import java.sql.SQLException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import modelo.Beneficiario;
import modelo.Colaborador;
import modelo.Empleado;
import modelo.Persona;
import modelo.Usuario;

/**
 * Controlador: valida las reglas de negocio y delega el guardado en los DAO.
 * La vista solo habla con esta clase (a traves de Funciones) y solo ve ErrorDeDatos:
 * las SQLException de los DAO se traducen aqui.
 */
public class Controlador extends Funciones {

    private final EmpleadoDAO empleadoDAO = new EmpleadoDAO();
    private final ColaboradorDAO colaboradorDAO = new ColaboradorDAO();
    private final BeneficiarioDAO beneficiarioDAO = new BeneficiarioDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FunctionalInterface
    private interface Consulta<T> {
        T ejecutar() throws SQLException;
    }

    @FunctionalInterface
    private interface Operacion {
        void ejecutar() throws SQLException;
    }

    /** Ejecuta un acceso a datos que devuelve un valor, traduciendo SQLException a ErrorDeDatos. */
    private <T> T consultar(Consulta<T> consulta) throws ErrorDeDatos {
        try {
            return consulta.ejecutar();
        } catch (SQLException ex) {
            throw new ErrorDeDatos(ex.getMessage(), ex);
        }
    }

    /** Igual que consultar, para accesos a datos que no devuelven nada. */
    private void ejecutar(Operacion operacion) throws ErrorDeDatos {
        consultar(() -> {
            operacion.ejecutar();
            return null;
        });
    }

    @Override
    public void probarConexion() throws ErrorDeDatos {
        ejecutar(() -> {
            try (Connection con = ConexionBD.obtener()) {
                // basta con poder abrirla y cerrarla
            }
        });
    }

    // ---------------------------------------------------------------- login

    @Override
    public Usuario iniciarSesion(String usuario, String clave) throws ErrorDeDatos {
        if (usuario.isEmpty() || clave.isEmpty()) {
            throw new IllegalArgumentException("Escribe el usuario y la contraseña.");
        }
        // La clave nunca viaja ni se guarda en texto plano: se compara su hash SHA-256
        return consultar(() -> usuarioDAO.autenticar(usuario, hashSha256(clave)));
    }

    private static String hashSha256(String texto) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 no disponible", ex);
        }
    }

    // ------------------------------------------------------------- Empleado

    @Override
    public void registrarEmpleado(Empleado e) throws ErrorDeDatos {
        validar(e);
        ejecutar(() -> {
            try {
                empleadoDAO.insertar(e);
            } catch (SQLIntegrityConstraintViolationException ex) {
                throw documentoRepetido(e);
            }
        });
    }

    @Override
    public boolean actualizarEmpleado(Empleado e) throws ErrorDeDatos {
        validar(e);
        return consultar(() -> empleadoDAO.actualizar(e));
    }

    @Override
    public boolean eliminarEmpleado(String documento) throws ErrorDeDatos {
        return consultar(() -> empleadoDAO.eliminar(documento));
    }

    @Override
    public Empleado buscarEmpleado(String documento) throws ErrorDeDatos {
        return consultar(() -> empleadoDAO.buscarPorDocumento(documento));
    }

    @Override
    public List<Empleado> listarEmpleados() throws ErrorDeDatos {
        return consultar(empleadoDAO::listar);
    }

    // ---------------------------------------------------------- Colaborador

    @Override
    public void registrarColaborador(Colaborador c) throws ErrorDeDatos {
        validar(c);
        ejecutar(() -> {
            try {
                colaboradorDAO.insertar(c);
            } catch (SQLIntegrityConstraintViolationException ex) {
                throw documentoRepetido(c);
            }
        });
    }

    @Override
    public boolean actualizarColaborador(Colaborador c) throws ErrorDeDatos {
        validar(c);
        return consultar(() -> colaboradorDAO.actualizar(c));
    }

    @Override
    public boolean eliminarColaborador(String documento) throws ErrorDeDatos {
        return consultar(() -> colaboradorDAO.eliminar(documento));
    }

    @Override
    public Colaborador buscarColaborador(String documento) throws ErrorDeDatos {
        return consultar(() -> colaboradorDAO.buscarPorDocumento(documento));
    }

    @Override
    public List<Colaborador> listarColaboradores() throws ErrorDeDatos {
        return consultar(colaboradorDAO::listar);
    }

    // --------------------------------------------------------- Beneficiario

    @Override
    public void registrarBeneficiario(Beneficiario b) throws ErrorDeDatos {
        validar(b);
        ejecutar(() -> {
            try {
                beneficiarioDAO.insertar(b);
            } catch (SQLIntegrityConstraintViolationException ex) {
                throw documentoRepetido(b);
            }
        });
    }

    @Override
    public boolean actualizarBeneficiario(Beneficiario b) throws ErrorDeDatos {
        validar(b);
        return consultar(() -> beneficiarioDAO.actualizar(b));
    }

    @Override
    public boolean eliminarBeneficiario(String documento) throws ErrorDeDatos {
        return consultar(() -> beneficiarioDAO.eliminar(documento));
    }

    @Override
    public Beneficiario buscarBeneficiario(String documento) throws ErrorDeDatos {
        return consultar(() -> beneficiarioDAO.buscarPorDocumento(documento));
    }

    @Override
    public List<Beneficiario> listarBeneficiarios() throws ErrorDeDatos {
        return consultar(beneficiarioDAO::listar);
    }

    // ------------------------------------------------------------ validacion

    private IllegalArgumentException documentoRepetido(Persona p) {
        return new IllegalArgumentException("Ya existe una persona registrada con el documento " + p.getDocumento());
    }

    private void validar(Empleado e) {
        validarPersona(e, 18, 100, "empleado");
        if (e.getSalario() <= 0 || e.getSalario() > 9999999999.99) {
            throw new IllegalArgumentException("El salario debe ser mayor que cero.");
        }
        if (e.getCargo().isEmpty() || e.getCargo().length() > 50) {
            throw new IllegalArgumentException("El cargo es obligatorio (máximo 50 caracteres).");
        }
        boolean horarioValido = false;
        for (String h : Empleado.HORARIOS) {
            if (h.equals(e.getHorario())) {
                horarioValido = true;
            }
        }
        if (!horarioValido) {
            throw new IllegalArgumentException("El horario debe ser 8-5 pm o 2-11 pm.");
        }
    }

    // Las horas ya llegan recortadas a 0..25 por el Modelo; aqui solo se valida la meta.
    private void validar(Colaborador c) {
        validarPersona(c, 18, 100, "colaborador");
        if (c.getMeta() < 0) {
            throw new IllegalArgumentException("La meta no puede ser negativa.");
        }
    }

    // Las ayudas ya llegan recortadas a 0..5 por el Modelo.
    private void validar(Beneficiario b) {
        validarPersona(b, 0, 100, "beneficiario");
    }

    private void validarPersona(Persona p, int edadMinima, int edadMaxima, String rol) {
        if (!p.getDocumento().matches("\\d{5,20}")) {
            throw new IllegalArgumentException("El documento debe tener solo números (entre 5 y 20 dígitos).");
        }
        if (p.getNombre().isEmpty() || p.getNombre().length() > 50) {
            throw new IllegalArgumentException("El nombre es obligatorio (máximo 50 caracteres).");
        }
        if (p.getApellido().isEmpty() || p.getApellido().length() > 50) {
            throw new IllegalArgumentException("El apellido es obligatorio (máximo 50 caracteres).");
        }
        if (p.getEdad() < edadMinima || p.getEdad() > edadMaxima) {
            throw new IllegalArgumentException("La edad de un " + rol + " debe estar entre "
                    + edadMinima + " y " + edadMaxima + " años.");
        }
        if (p.getDireccion().isEmpty() || p.getDireccion().length() > 100) {
            throw new IllegalArgumentException("La dirección es obligatoria (máximo 100 caracteres).");
        }
    }
}
