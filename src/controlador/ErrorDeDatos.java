package controlador;

/**
 * Error al leer o guardar los datos. Oculta a la vista el detalle de la tecnologia de
 * almacenamiento (hoy MySQL por JDBC): la vista solo conoce esta excepcion.
 */
public class ErrorDeDatos extends Exception {

    public ErrorDeDatos(String detalle, Throwable causa) {
        super(detalle, causa);
    }
}
