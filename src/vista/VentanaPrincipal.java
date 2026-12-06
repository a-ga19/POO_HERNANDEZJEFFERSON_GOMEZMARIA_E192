package vista;

import controlador.ErrorDeDatos;
import controlador.Funciones;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Ventana principal: menu lateral + zona de contenido (CardLayout).
 */
public class VentanaPrincipal extends JFrame {

    static final Color AZUL_OSCURO = new Color(0x1F2A44);
    static final Color AZUL_HOVER = new Color(0x2F3E63);
    static final Color AZUL_ACTIVO = new Color(0x3B82F6);
    static final Color FONDO = new Color(0xF4F6FA);
    static final Color TEXTO = new Color(0x1F2937);

    private static final String CARD_INICIO = "inicio";
    private static final String CARD_EMPLEADOS = "empleados";
    private static final String CARD_COLABORADORES = "colaboradores";
    private static final String CARD_BENEFICIARIOS = "beneficiarios";

    private final Funciones controlador;
    private final CardLayout cartas = new CardLayout();
    private final JPanel contenido = new JPanel(cartas);
    private final PanelEmpleados panelEmpleados;
    private final PanelColaboradores panelColaboradores;
    private final PanelBeneficiarios panelBeneficiarios;
    private final JLabel lblTotalEmpleados = new JLabel("-");
    private final JLabel lblTotalColaboradores = new JLabel("-");
    private final JLabel lblTotalBeneficiarios = new JLabel("-");
    private ItemMenu itemInicio;
    private ItemMenu itemEmpleados;
    private ItemMenu itemColaboradores;
    private ItemMenu itemBeneficiarios;

    public VentanaPrincipal(Funciones controlador, modelo.Usuario usuario) {
        super("Sistema de Gestión de una Fundación - Usuario: " + usuario.getNombre());
        this.controlador = controlador;
        this.panelEmpleados = new PanelEmpleados(controlador);
        this.panelColaboradores = new PanelColaboradores(controlador);
        this.panelBeneficiarios = new PanelBeneficiarios(controlador);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 700);
        setMinimumSize(new Dimension(1000, 620));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(crearMenuLateral(), BorderLayout.WEST);

        contenido.setBackground(FONDO);
        contenido.add(crearPanelInicio(), CARD_INICIO);
        contenido.add(panelEmpleados, CARD_EMPLEADOS);
        contenido.add(panelColaboradores, CARD_COLABORADORES);
        contenido.add(panelBeneficiarios, CARD_BENEFICIARIOS);
        add(contenido, BorderLayout.CENTER);

        mostrarInicio();
    }

    // ---------------------------------------------------------------- menu

    private JPanel crearMenuLateral() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(AZUL_OSCURO);
        menu.setPreferredSize(new Dimension(230, 0));

        JPanel cabecera = new JPanel(new GridBagLayout());
        cabecera.setOpaque(false);
        cabecera.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        cabecera.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.insets = new Insets(24, 0, 6, 0);
        cabecera.add(new JLabel(new LogoIcon(64)), g);

        JLabel titulo = new JLabel("FUNDACIÓN");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        g.gridy = 1;
        g.insets = new Insets(0, 0, 0, 0);
        cabecera.add(titulo, g);

        JLabel subtitulo = new JLabel("Panel Administrativo");
        subtitulo.setForeground(new Color(0xA9B4CF));
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g.gridy = 2;
        g.insets = new Insets(0, 0, 18, 0);
        cabecera.add(subtitulo, g);
        menu.add(cabecera);

        itemInicio = new ItemMenu("Inicio");
        itemInicio.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                mostrarInicio();
            }
        });
        menu.add(itemInicio);

        itemEmpleados = new ItemMenu("Empleados");
        itemEmpleados.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                mostrarEmpleados();
            }
        });
        menu.add(itemEmpleados);

        itemColaboradores = new ItemMenu("Colaboradores");
        itemColaboradores.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                mostrarColaboradores();
            }
        });
        menu.add(itemColaboradores);

        itemBeneficiarios = new ItemMenu("Beneficiarios");
        itemBeneficiarios.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                mostrarBeneficiarios();
            }
        });
        menu.add(itemBeneficiarios);

        menu.add(javax.swing.Box.createVerticalGlue());

        ItemMenu itemCerrarSesion = new ItemMenu("Cerrar sesión");
        itemCerrarSesion.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cerrarSesion();
            }
        });
        menu.add(itemCerrarSesion);

        ItemMenu itemSalir = new ItemMenu("Salir");
        itemSalir.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                salir();
            }
        });
        menu.add(itemSalir);
        menu.add(javax.swing.Box.createVerticalStrut(16));
        return menu;
    }

    private void mostrarInicio() {
        marcarActivo(itemInicio);
        actualizarTotales();
        cartas.show(contenido, CARD_INICIO);
    }

    private void mostrarEmpleados() {
        marcarActivo(itemEmpleados);
        panelEmpleados.recargar();
        cartas.show(contenido, CARD_EMPLEADOS);
    }

    private void mostrarColaboradores() {
        marcarActivo(itemColaboradores);
        panelColaboradores.recargar();
        cartas.show(contenido, CARD_COLABORADORES);
    }

    private void mostrarBeneficiarios() {
        marcarActivo(itemBeneficiarios);
        panelBeneficiarios.recargar();
        cartas.show(contenido, CARD_BENEFICIARIOS);
    }

    private void marcarActivo(ItemMenu activo) {
        itemInicio.setActivo(itemInicio == activo);
        itemEmpleados.setActivo(itemEmpleados == activo);
        itemColaboradores.setActivo(itemColaboradores == activo);
        itemBeneficiarios.setActivo(itemBeneficiarios == activo);
    }

    // Vuelve a la ventana de login sin cerrar la aplicacion
    private void cerrarSesion() {
        dispose();
        new VentanaLogin(controlador).setVisible(true);
    }

    private void salir() {
        JOptionPane.showMessageDialog(this, "Has salido del sistema.\n¡Hasta pronto!",
                "Salir", JOptionPane.INFORMATION_MESSAGE);
        dispose();
        System.exit(0);
    }

    // -------------------------------------------------------------- inicio

    private JPanel crearPanelInicio() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(FONDO);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.anchor = GridBagConstraints.WEST;

        JLabel titulo = new JLabel("Bienvenido al Panel Administrativo");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titulo.setForeground(TEXTO);
        g.gridy = 0;
        g.insets = new Insets(0, 0, 8, 0);
        p.add(titulo, g);

        JLabel desc = new JLabel("<html>Sistema de gestión de una fundación: administra el personal<br>"
                + "registrado, con los datos guardados en una base de datos MySQL.</html>");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        desc.setForeground(new Color(0x4B5563));
        g.gridy = 1;
        g.insets = new Insets(0, 0, 28, 0);
        p.add(desc, g);

        JPanel tarjetas = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tarjetas.setOpaque(false);
        tarjetas.add(crearTarjeta("Empleados registrados", lblTotalEmpleados));
        tarjetas.add(javax.swing.Box.createHorizontalStrut(16));
        tarjetas.add(crearTarjeta("Colaboradores registrados", lblTotalColaboradores));
        tarjetas.add(javax.swing.Box.createHorizontalStrut(16));
        tarjetas.add(crearTarjeta("Beneficiarios registrados", lblTotalBeneficiarios));

        g.gridy = 2;
        g.insets = new Insets(0, 0, 0, 0);
        p.add(tarjetas, g);
        return p;
    }

    private JPanel crearTarjeta(String texto, JLabel lblTotal) {
        JPanel tarjeta = new JPanel(new GridBagLayout());
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE5E7EB)),
                BorderFactory.createEmptyBorder(18, 26, 18, 26)));
        GridBagConstraints t = new GridBagConstraints();
        t.gridx = 0;
        t.anchor = GridBagConstraints.WEST;

        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        etiqueta.setForeground(new Color(0x6B7280));
        t.gridy = 0;
        tarjeta.add(etiqueta, t);

        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 40));
        lblTotal.setForeground(AZUL_ACTIVO);
        t.gridy = 1;
        tarjeta.add(lblTotal, t);
        return tarjeta;
    }

    private void actualizarTotales() {
        try {
            lblTotalEmpleados.setText(String.valueOf(controlador.listarEmpleados().size()));
            lblTotalColaboradores.setText(String.valueOf(controlador.listarColaboradores().size()));
            lblTotalBeneficiarios.setText(String.valueOf(controlador.listarBeneficiarios().size()));
        } catch (ErrorDeDatos ex) {
            lblTotalEmpleados.setText("-");
            lblTotalColaboradores.setText("-");
            lblTotalBeneficiarios.setText("-");
            JOptionPane.showMessageDialog(this, "No se pudo consultar la base de datos:\n" + ex.getMessage(),
                    "Error de base de datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    // -------------------------------------------------------- componentes

    /** Opcion del menu lateral (se dibuja con un JPanel para que se vea igual en todos los sistemas). */
    private static class ItemMenu extends JPanel {

        private boolean activo;
        private boolean encima;

        ItemMenu(String texto) {
            setLayout(new BorderLayout());
            setOpaque(true);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            setPreferredSize(new Dimension(230, 48));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            JLabel etiqueta = new JLabel(texto);
            etiqueta.setForeground(Color.WHITE);
            etiqueta.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            etiqueta.setBorder(BorderFactory.createEmptyBorder(0, 28, 0, 0));
            add(etiqueta, BorderLayout.CENTER);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    encima = true;
                    pintarFondo();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    encima = false;
                    pintarFondo();
                }
            });
            pintarFondo();
        }

        void setActivo(boolean activo) {
            this.activo = activo;
            pintarFondo();
        }

        private void pintarFondo() {
            setBackground(activo ? AZUL_ACTIVO : (encima ? AZUL_HOVER : AZUL_OSCURO));
            repaint();
        }
    }

    /** Logo sencillo: circulo azul con un corazon blanco. */
    private static class LogoIcon implements Icon {

        private final int tam;

        LogoIcon(int tam) {
            this.tam = tam;
        }

        @Override
        public void paintIcon(Component c, Graphics g0, int x, int y) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(AZUL_ACTIVO);
            g.fill(new Ellipse2D.Double(x, y, tam, tam));

            double cx = x + tam / 2.0;
            double cy = y + tam / 2.0;
            double s = tam * 0.30;
            Path2D corazon = new Path2D.Double();
            corazon.moveTo(cx, cy + s * 1.0);
            corazon.curveTo(cx - s * 2.0, cy - s * 0.2, cx - s * 1.0, cy - s * 1.6, cx, cy - s * 0.5);
            corazon.curveTo(cx + s * 1.0, cy - s * 1.6, cx + s * 2.0, cy - s * 0.2, cx, cy + s * 1.0);
            g.setColor(Color.WHITE);
            g.fill(corazon);
            g.dispose();
        }

        @Override
        public int getIconWidth() {
            return tam;
        }

        @Override
        public int getIconHeight() {
            return tam;
        }
    }
}
