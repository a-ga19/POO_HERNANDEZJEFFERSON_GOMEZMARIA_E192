package modelo;

/** Usuario que puede iniciar sesion en el sistema. */
public class Usuario {

    private final String usuario;
    private final String nombre;

    public Usuario(String usuario, String nombre) {
        this.usuario = usuario;
        this.nombre = nombre;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getNombre() {
        return nombre;
    }
}
