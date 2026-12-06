package vista;

import controlador.ErrorDeDatos;
import controlador.Funciones;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import modelo.Usuario;

/** Ventana de inicio de sesion. Solo habla con el Controlador (a traves de Funciones). */
public class VentanaLogin extends JFrame {

    private final Funciones controlador;
    private final JTextField txtUsuario = new JTextField();
    private final JPasswordField txtClave = new JPasswordField();
    private final JLabel lblError = new JLabel(" ");

    public VentanaLogin(Funciones controlador) {
        super("Iniciar sesión - Fundación");
        this.controlador = controlador;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(760, 420);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel raiz = new JPanel(new GridLayout(1, 2));
        raiz.add(crearLado());
        raiz.add(crearFormulario());
        setContentPane(raiz);

        getRootPane().setDefaultButton(botonIngresar);
        txtUsuario.requestFocusInWindow();
    }

    private final JButton botonIngresar = new JButton("Ingresar");

    // Lado izquierdo: nombre del sistema
    private JPanel crearLado() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(VentanaPrincipal.AZUL_OSCURO);

        JLabel titulo = new JLabel("<html><div style='text-align:center'>Sistema de Gestión<br>de una Fundación</div></html>",
                SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Empleados · Colaboradores · Beneficiarios", SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(0xA9B4CF));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.insets = new Insets(0, 20, 8, 20);
        p.add(titulo, g);
        g.gridy = 1;
        g.insets = new Insets(0, 20, 0, 20);
        p.add(sub, g);
        return p;
    }

    // Lado derecho: formulario
    private JPanel crearFormulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel bienvenida = new JLabel("Iniciar sesión");
        bienvenida.setFont(new Font("Segoe UI", Font.BOLD, 22));
        bienvenida.setForeground(VentanaPrincipal.TEXTO);

        JLabel lblUsuario = etiqueta("Usuario");
        JLabel lblClave = etiqueta("Contraseña");

        Dimension campo = new Dimension(260, 34);
        txtUsuario.setPreferredSize(campo);
        txtClave.setPreferredSize(campo);

        botonIngresar.setPreferredSize(new Dimension(260, 38));
        botonIngresar.setBackground(VentanaPrincipal.AZUL_ACTIVO);
        botonIngresar.setForeground(Color.WHITE);
        botonIngresar.setFocusPainted(false);
        botonIngresar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        botonIngresar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botonIngresar.addActionListener(e -> ingresar());

        lblError.setForeground(new Color(0xB91C1C));
        lblError.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        g.gridy = 0;
        g.insets = new Insets(0, 0, 18, 0);
        p.add(bienvenida, g);
        g.gridy = 1;
        g.insets = new Insets(0, 0, 4, 0);
        p.add(lblUsuario, g);
        g.gridy = 2;
        g.insets = new Insets(0, 0, 12, 0);
        p.add(txtUsuario, g);
        g.gridy = 3;
        g.insets = new Insets(0, 0, 4, 0);
        p.add(lblClave, g);
        g.gridy = 4;
        g.insets = new Insets(0, 0, 8, 0);
        p.add(txtClave, g);
        g.gridy = 5;
        g.insets = new Insets(0, 0, 10, 0);
        p.add(lblError, g);
        g.gridy = 6;
        g.insets = new Insets(0, 0, 0, 0);
        p.add(botonIngresar, g);
        return p;
    }

    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(new Color(0x4B5563));
        return l;
    }

    private void ingresar() {
        lblError.setText(" ");
        String usuario = txtUsuario.getText().trim();
        String clave = new String(txtClave.getPassword());
        try {
            Usuario u = controlador.iniciarSesion(usuario, clave);
            if (u == null) {
                lblError.setText("Usuario o contraseña incorrectos.");
                txtClave.setText("");
                txtClave.requestFocusInWindow();
                return;
            }
            dispose();
            new VentanaPrincipal(controlador, u).setVisible(true);
        } catch (IllegalArgumentException ex) {
            lblError.setText(ex.getMessage());
        } catch (ErrorDeDatos ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo verificar el usuario.\n"
                    + "Revisa que MySQL esté encendido y que hayas ejecutado sql/usuario.sql.\n\nDetalle: " + ex.getMessage(),
                    "Error de datos", JOptionPane.ERROR_MESSAGE);
        }
    }
}
