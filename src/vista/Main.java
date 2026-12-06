package vista;

import controlador.Controlador;
import controlador.ErrorDeDatos;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            // si falla, Swing usa el aspecto por defecto
        }

        // Se comprueba la conexion (a traves del controlador) antes de abrir la ventana
        Controlador controlador = new Controlador();
        try {
            controlador.probarConexion();
            System.out.println("Conexion a MySQL correcta.");
        } catch (ErrorDeDatos ex) {
            String detalle = ex.getMessage();
            String ayuda;
            if (detalle != null && detalle.contains("No suitable driver")) {
                ayuda = "Falta el conector JDBC de MySQL (carpeta lib/). Agrégalo en Libraries del proyecto.";
            } else {
                ayuda = "Revisa que MySQL esté encendido, que la base 'fundacion' exista\n"
                        + "y que el usuario y la clave en dao/ConexionBD.java sean correctos.";
            }
            JOptionPane.showMessageDialog(null,
                    "No se pudo conectar a la base de datos.\n\n" + ayuda + "\n\nDetalle: " + detalle,
                    "Error de conexión", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
            return;
        }

        SwingUtilities.invokeLater(() -> new VentanaLogin(controlador).setVisible(true));
    }
}
