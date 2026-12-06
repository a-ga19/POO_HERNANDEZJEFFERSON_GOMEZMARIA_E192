package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import modelo.Persona;

/**
 * Tarjeta con la informacion de una persona: encabezado con iniciales, el mensaje con el que se
 * presenta (presentarse(), distinto para cada tipo de persona) y sus datos.
 */
final class TarjetaPersona {

    private static final Color GRIS = new Color(0x6B7280);
    private static final Color BORDE = new Color(0xE5E7EB);

    private TarjetaPersona() {
    }

    /**
     * @param rol   "Empleado", "Colaborador" o "Beneficiario"
     * @param datos filas {etiqueta, valor} que cada panel arma con los datos propios de su tipo
     */
    static void mostrar(Component padre, Persona persona, String rol, String[][] datos) {
        JDialog dialogo = new JDialog(SwingUtilities.getWindowAncestor(padre), "Tarjeta de " + rol.toLowerCase(),
                JDialog.ModalityType.APPLICATION_MODAL);
        dialogo.setLayout(new BorderLayout());
        dialogo.add(crearEncabezado(persona, rol), BorderLayout.NORTH);
        dialogo.add(crearCuerpo(persona, datos), BorderLayout.CENTER);
        dialogo.add(crearPie(dialogo), BorderLayout.SOUTH);

        dialogo.getRootPane().registerKeyboardAction(e -> dialogo.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialogo.setResizable(false);
        dialogo.pack();
        dialogo.setLocationRelativeTo(padre);
        dialogo.setVisible(true);
    }

    private static JPanel crearEncabezado(Persona persona, String rol) {
        JPanel p = new JPanel(new BorderLayout(16, 0));
        p.setBackground(VentanaPrincipal.AZUL_OSCURO);
        p.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        p.add(new Avatar(iniciales(persona)), BorderLayout.WEST);

        JPanel textos = new JPanel(new GridBagLayout());
        textos.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.anchor = GridBagConstraints.WEST;

        JLabel nombre =new JLabel(persona.getNombre() + " " + persona.getApellido());
        nombre.setFont(new Font("Segoe UI", Font.BOLD, 20));
        nombre.setForeground(Color.WHITE);
        g.gridy = 0;
        textos.add(nombre, g);

        JLabel etiquetaRol = new JLabel(rol);
        etiquetaRol.setOpaque(true);
        etiquetaRol.setBackground(VentanaPrincipal.AZUL_ACTIVO);
        etiquetaRol.setForeground(Color.WHITE);
        etiquetaRol.setFont(new Font("Segoe UI", Font.BOLD, 11));
        etiquetaRol.setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10));
        g.gridy = 1;
        g.insets = new Insets(6, 0, 0, 0);
        textos.add(etiquetaRol, g);

        p.add(textos, BorderLayout.CENTER);
        return p;
    }

    private static JPanel crearCuerpo(Persona persona, String[][] datos) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(20, 24, 8, 24));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridwidth = 2;
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        // El mensaje lo arma el Modelo: cada tipo de persona se presenta distinto
        JLabel mensaje = new JLabel("<html><div style='width:320px'>&ldquo;" + escaparHtml(persona.presentarse()) + "&rdquo;</div></html>");
        mensaje.setFont(new Font("Segoe UI", Font.ITALIC, 15));
        mensaje.setForeground(VentanaPrincipal.TEXTO);
        mensaje.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, VentanaPrincipal.AZUL_ACTIVO),
                BorderFactory.createEmptyBorder(4, 12, 4, 4)));
        g.gridy = 0;
        g.insets = new Insets(0, 0, 18, 0);
        p.add(mensaje, g);

        g.gridwidth = 1;
        for (int i = 0; i < datos.length; i++) {
            g.gridy = i + 1;
            g.insets = new Insets(5, 0, 5, 16);

            JLabel etiqueta = new JLabel(datos[i][0]);
            etiqueta.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            etiqueta.setForeground(GRIS);
            g.gridx = 0;
            g.weightx = 0;
            p.add(etiqueta, g);

            JLabel valor = new JLabel(datos[i][1]);
            valor.setFont(new Font("Segoe UI", Font.BOLD, 13));
            valor.setForeground(VentanaPrincipal.TEXTO);
            g.gridx = 1;
            g.weightx = 1;
            p.add(valor, g);
        }
        return p;
    }

    private static JPanel crearPie(JDialog dialogo) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDE),
                BorderFactory.createEmptyBorder(12, 24, 12, 24)));
        JButton cerrar = new JButton(new AbstractAction("Cerrar") {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialogo.dispose();
            }
        });
        p.add(cerrar);
        dialogo.getRootPane().setDefaultButton(cerrar);
        return p;
    }

    private static String escaparHtml(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String iniciales(Persona persona) {
        String n = persona.getNombre().trim();
        String a = persona.getApellido().trim();
        return ((n.isEmpty() ? "" : n.substring(0, 1)) + (a.isEmpty() ? "" : a.substring(0, 1))).toUpperCase();
    }

    /** Circulo azul con las iniciales de la persona. */
    private static class Avatar extends JComponent {

        private final String texto;

        Avatar(String texto) {
            this.texto = texto;
            setPreferredSize(new Dimension(64, 64));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setColor(VentanaPrincipal.AZUL_ACTIVO);
            g.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Segoe UI", Font.BOLD, 24));
            int x = (getWidth() - g.getFontMetrics().stringWidth(texto)) / 2;
            int y = (getHeight() + g.getFontMetrics().getAscent() - g.getFontMetrics().getDescent()) / 2;
            g.drawString(texto, x, y);
            g.dispose();
        }
    }
}
