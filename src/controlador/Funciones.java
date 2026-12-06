package controlador;

import java.util.List;
import modelo.Beneficiario;
import modelo.Colaborador;
import modelo.Empleado;
import modelo.Usuario;

public abstract class Funciones {

    public abstract void probarConexion() throws ErrorDeDatos;

    /** Devuelve el usuario si las credenciales son correctas; null si no lo son. */
    public abstract Usuario iniciarSesion(String usuario, String clave) throws ErrorDeDatos;

    // Empleado
    public abstract void registrarEmpleado(Empleado e) throws ErrorDeDatos;

    public abstract boolean actualizarEmpleado(Empleado e) throws ErrorDeDatos;

    public abstract boolean eliminarEmpleado(String documento) throws ErrorDeDatos;

    public abstract Empleado buscarEmpleado(String documento) throws ErrorDeDatos;

    public abstract List<Empleado> listarEmpleados() throws ErrorDeDatos;

    // Colaborador
    public abstract void registrarColaborador(Colaborador c) throws ErrorDeDatos;

    public abstract boolean actualizarColaborador(Colaborador c) throws ErrorDeDatos;

    public abstract boolean eliminarColaborador(String documento) throws ErrorDeDatos;

    public abstract Colaborador buscarColaborador(String documento) throws ErrorDeDatos;

    public abstract List<Colaborador> listarColaboradores() throws ErrorDeDatos;

    // Beneficiario
    public abstract void registrarBeneficiario(Beneficiario b) throws ErrorDeDatos;

    public abstract boolean actualizarBeneficiario(Beneficiario b) throws ErrorDeDatos;

    public abstract boolean eliminarBeneficiario(String documento) throws ErrorDeDatos;

    public abstract Beneficiario buscarBeneficiario(String documento) throws ErrorDeDatos;

    public abstract List<Beneficiario> listarBeneficiarios() throws ErrorDeDatos;
}
