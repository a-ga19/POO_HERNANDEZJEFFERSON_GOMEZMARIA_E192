package vista;

import controlador.ErrorDeDatos;
import controlador.Funciones;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import modelo.Beneficiario;

/**
 * Vista CRUD de Beneficiarios (crear, consultar, actualizar, eliminar) sobre MySQL.
 */
public class PanelBeneficiarios extends JPanel {

    private static final String[] COLUMNAS = {ColumnaVer.TITULO, "Documento", "Nombre", "Apellido", "Edad", "Dirección", "Ayudas mes"};

    private final Funciones controlador;

    private final JTextField txtDocumento = new JTextField(14);
    private final JTextField txtNombre = new JTextField(14);
    private final JTextField txtApellido = new JTextField(14);
    private final JTextField txtEdad = new JTextField(6);
    private final JTextField txtDireccion = new JTextField(26);
    private final JTextField txtAyudas = new JTextField(6);
    private final JTextField txtBuscar = new JTextField(14);

    private final JButton btnGuardar = new JButton("Guardar");
    private final JButton btnActualizar = new JButton("Actualizar");
    private final JButton btnEliminar = new JButton("Eliminar");
    private final JButton btnLimpiar = new JButton("Limpiar");
    private final JButton btnBuscar = new JButton("Buscar");
    private final JButton btnTodos = new JButton("Ver todos");

    private final DefaultTableModel modeloTabla = new DefaultTableModel(COLUMNAS, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modeloTabla);
    private List<Beneficiario> filas = new ArrayList<>();
    private boolean rellenando = false;

    @FunctionalInterface
    private interface Accion {
        void ejecutar() throws ErrorDeDatos;
    }

    public PanelBeneficiarios(Funciones controlador) {
        this.controlador = controlador;

        setLayout(new BorderLayout(0, 14));
        setBackground(VentanaPrincipal.FONDO);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        add(crearEncabezado(), BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(0, 14));
        centro.setOpaque(false);
        centro.add(crearFormulario(), BorderLayout.NORTH);
        centro.add(crearTabla(), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        conectarEventos();
        modoNuevo();
    }

    // ------------------------------------------------------ construccion UI

    private JPanel crearEncabezado() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);

        JLabel titulo = new JLabel("Gestión de Beneficiarios");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(VentanaPrincipal.TEXTO);
        p.add(titulo, BorderLayout.WEST);

        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        busqueda.setOpaque(false);
        busqueda.add(new JLabel("Buscar por documento:"));
        busqueda.add(txtBuscar);
        busqueda.add(btnBuscar);
        busqueda.add(btnTodos);
        p.add(busqueda, BorderLayout.EAST);
        return p;
    }

    private JPanel crearFormulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE5E7EB)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 6, 5, 6);
        g.anchor = GridBagConstraints.WEST;

        agregarCampo(p, g, 0, 0, "Documento", txtDocumento, 1);
        agregarCampo(p, g, 0, 2, "Nombre", txtNombre, 1);
        agregarCampo(p, g, 0, 4, "Apellido", txtApellido, 1);

        agregarCampo(p, g, 1, 0, "Edad", txtEdad, 1);
        agregarCampo(p, g, 1, 2, "Dirección", txtDireccion, 3);

        agregarCampo(p, g, 2, 0, "Ayudas del mes (máx. " + Beneficiario.MAX_AYUDAS_MES + ")", txtAyudas, 1);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botones.setOpaque(false);
        botones.add(btnGuardar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);
        g.gridx = 0;
        g.gridy = 3;
        g.gridwidth = 6;
        g.insets = new Insets(12, 6, 0, 6);
        p.add(botones, g);
        return p;
    }

    private void agregarCampo(JPanel p, GridBagConstraints g, int fila, int col, String texto,
                              java.awt.Component campo, int ancho) {
        g.gridy = fila;
        g.gridx = col;
        g.gridwidth = 1;
        g.weightx = 0;
        g.fill = GridBagConstraints.NONE;
        p.add(new JLabel(texto), g);

        g.gridx = col + 1;
        g.gridwidth = ancho;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        p.add(campo, g);

        g.gridwidth = 1;
        g.weightx = 0;
        g.fill = GridBagConstraints.NONE;
    }

    private JScrollPane crearTabla() {
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(26);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        int[] anchos = {64, 110, 140, 140, 50, 280, 90};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        ColumnaVer.instalar(tabla, this::verTarjeta);
        JScrollPane sp = new JScrollPane(tabla);
        sp.setBorder(BorderFactory.createLineBorder(new Color(0xE5E7EB)));
        return sp;
    }

    // --------------------------------------------------------------- eventos

    private void conectarEventos() {
        btnGuardar.addActionListener(e -> ejecutar(this::guardar));
        btnActualizar.addActionListener(e -> ejecutar(this::actualizar));
        btnEliminar.addActionListener(e -> ejecutar(this::eliminar));
        btnLimpiar.addActionListener(e -> {
            tabla.clearSelection();
            modoNuevo();
        });
        btnBuscar.addActionListener(e -> ejecutar(this::buscar));
        txtBuscar.addActionListener(e -> ejecutar(this::buscar));
        btnTodos.addActionListener(e -> {
            txtBuscar.setText("");
            ejecutar(this::cargarTodos);
        });

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || rellenando) {
                return;
            }
            int fila = tabla.getSelectedRow();
            if (fila >= 0 && fila < filas.size()) {
                modoEdicion(filas.get(fila));
            }
        });
    }

    /** Carga la lista completa desde la base de datos. Se llama al abrir la pantalla. */
    public void recargar() {
        ejecutar(this::cargarTodos);
    }

    // ----------------------------------------------------------- operaciones

    private void guardar() throws ErrorDeDatos {
        int ayudas = leerEntero(txtAyudas, "Las ayudas del mes");
        Beneficiario b = leerFormulario(ayudas);
        controlador.registrarBeneficiario(b);
        info("Beneficiario registrado correctamente." + avisoTope(ayudas, b));
        modoNuevo();
        cargarTodos();
    }

    private void actualizar() throws ErrorDeDatos {
        int ayudas = leerEntero(txtAyudas, "Las ayudas del mes");
        Beneficiario b = leerFormulario(ayudas);
        if (controlador.actualizarBeneficiario(b)) {
            info("Beneficiario actualizado correctamente." + avisoTope(ayudas, b));
            modoNuevo();
            cargarTodos();
        } else {
            error("El beneficiario ya no existe en la base de datos.");
            cargarTodos();
        }
    }

    private void eliminar() throws ErrorDeDatos {
        String doc = txtDocumento.getText().trim();
        int r = JOptionPane.showConfirmDialog(this,
                "¿Seguro que deseas eliminar al beneficiario con documento " + doc + "?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        if (controlador.eliminarBeneficiario(doc)) {
            info("Beneficiario eliminado correctamente.");
        } else {
            error("El beneficiario ya no existe en la base de datos.");
        }
        modoNuevo();
        cargarTodos();
    }

    private void buscar() throws ErrorDeDatos {
        String doc = txtBuscar.getText().trim();
        if (doc.isEmpty()) {
            cargarTodos();
            return;
        }
        Beneficiario b = controlador.buscarBeneficiario(doc);
        if (b == null) {
            info("No se encontró ningún beneficiario con el documento " + doc + ".");
            return;
        }
        List<Beneficiario> uno = new ArrayList<>();
        uno.add(b);
        mostrarEnTabla(uno);
        tabla.setRowSelectionInterval(0, 0);
    }

    private void cargarTodos() throws ErrorDeDatos {
        mostrarEnTabla(controlador.listarBeneficiarios());
        modoNuevo();
    }

    private void mostrarEnTabla(List<Beneficiario> lista) {
        rellenando = true;
        filas = lista;
        modeloTabla.setRowCount(0);
        for (Beneficiario b : lista) {
            modeloTabla.addRow(new Object[]{
                ColumnaVer.TEXTO, b.getDocumento(), b.getNombre(), b.getApellido(), b.getEdad(), b.getDireccion(),
                b.getAyudasMes()});
        }
        rellenando = false;
    }

    /** Abre la tarjeta de la persona de la fila (boton "Ver"). */
    private void verTarjeta(int fila) {
        if (fila < 0 || fila >= filas.size()) {
            return;
        }
        Beneficiario b = filas.get(fila);
        TarjetaPersona.mostrar(this, b, "Beneficiario", new String[][]{
            {"Documento", b.getDocumento()},
            {"Edad", b.getEdad() + " años"},
            {"Dirección", b.getDireccion()},
            {"Ayudas del mes", b.getAyudasMes() + " de " + Beneficiario.MAX_AYUDAS_MES}});
    }

    // ------------------------------------------------------------- formulario

    private Beneficiario leerFormulario(int ayudas) {
        return new Beneficiario(
                txtDocumento.getText().trim(),
                txtNombre.getText().trim(),
                txtApellido.getText().trim(),
                leerEntero(txtEdad, "La edad"),
                txtDireccion.getText().trim(),
                ayudas);
    }

    /** Lee un entero que no puede ser negativo; si no es valido lanza un mensaje para el usuario. */
    private int leerEntero(JTextField campo, String nombre) {
        int valor;
        try {
            valor = Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(nombre + " debe ser un número entero.");
        }
        if (valor < 0) {
            throw new IllegalArgumentException(nombre + " no puede ser negativo.");
        }
        return valor;
    }

    /** El Modelo recorta las ayudas al maximo permitido; aqui se le avisa al usuario. */
    private String avisoTope(int pedidas, Beneficiario b) {
        if (pedidas == b.getAyudasMes()) {
            return "";
        }
        return "\nLas ayudas del mes se ajustaron a " + b.getAyudasMes() + " (máximo permitido).";
    }

    private void modoNuevo() {
        txtDocumento.setText("");
        txtNombre.setText("");
        txtApellido.setText("");
        txtEdad.setText("");
        txtDireccion.setText("");
        txtAyudas.setText("");
        txtDocumento.setEditable(true);
        btnGuardar.setEnabled(true);
        btnActualizar.setEnabled(false);
        btnEliminar.setEnabled(false);
        txtDocumento.requestFocusInWindow();
    }

    private void modoEdicion(Beneficiario b) {
        txtDocumento.setText(b.getDocumento());
        txtNombre.setText(b.getNombre());
        txtApellido.setText(b.getApellido());
        txtEdad.setText(String.valueOf(b.getEdad()));
        txtDireccion.setText(b.getDireccion());
        txtAyudas.setText(String.valueOf(b.getAyudasMes()));
        txtDocumento.setEditable(false); // el documento es la llave, no se cambia
        btnGuardar.setEnabled(false);
        btnActualizar.setEnabled(true);
        btnEliminar.setEnabled(true);
    }

    // --------------------------------------------------------------- mensajes

    private void ejecutar(Accion accion) {
        try {
            accion.ejecutar();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Datos no válidos", JOptionPane.WARNING_MESSAGE);
        } catch (ErrorDeDatos ex) {
            error("Error de base de datos:\n" + ex.getMessage());
        }
    }

    private void info(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Beneficiarios", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
