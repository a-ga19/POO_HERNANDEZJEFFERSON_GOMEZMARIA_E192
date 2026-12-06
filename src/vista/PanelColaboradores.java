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
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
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
import modelo.Colaborador;

/**
 * Vista CRUD de Colaboradores (crear, consultar, actualizar, eliminar) sobre MySQL.
 */
public class PanelColaboradores extends JPanel {

    private static final String[] COLUMNAS = {ColumnaVer.TITULO, "Documento", "Nombre", "Apellido", "Edad", "Dirección", "Horas mes", "Meta", "Bonificación"};

    private final Funciones controlador;

    private final JTextField txtDocumento = new JTextField(14);
    private final JTextField txtNombre = new JTextField(14);
    private final JTextField txtApellido = new JTextField(14);
    private final JTextField txtEdad = new JTextField(6);
    private final JTextField txtDireccion = new JTextField(26);
    private final JTextField txtHoras = new JTextField(6);
    private final JTextField txtMeta = new JTextField(8);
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
    private List<Colaborador> filas = new ArrayList<>();
    private boolean rellenando = false;

    private final DecimalFormat formatoDinero;

    @FunctionalInterface
    private interface Accion {
        void ejecutar() throws ErrorDeDatos;
    }

    public PanelColaboradores(Funciones controlador) {
        this.controlador = controlador;

        DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
        simbolos.setGroupingSeparator('.');
        simbolos.setDecimalSeparator(',');
        formatoDinero = new DecimalFormat("$ #,##0.##", simbolos);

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

        JLabel titulo = new JLabel("Gestión de Colaboradores");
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

        agregarCampo(p, g, 2, 0, "Horas del mes (máx. " + Colaborador.MAX_HORAS_MES + ")", txtHoras, 1);
        agregarCampo(p, g, 2, 2, "Meta", txtMeta, 1);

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
        int[] anchos = {64, 110, 140, 140, 50, 240, 80, 80, 130};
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
        int horas = leerEntero(txtHoras, "Las horas del mes");
        Colaborador c = leerFormulario(horas);
        controlador.registrarColaborador(c);
        info("Colaborador registrado correctamente." + avisoTope(horas, c));
        modoNuevo();
        cargarTodos();
    }

    private void actualizar() throws ErrorDeDatos {
        int horas = leerEntero(txtHoras, "Las horas del mes");
        Colaborador c = leerFormulario(horas);
        if (controlador.actualizarColaborador(c)) {
            info("Colaborador actualizado correctamente." + avisoTope(horas, c));
            modoNuevo();
            cargarTodos();
        } else {
            error("El colaborador ya no existe en la base de datos.");
            cargarTodos();
        }
    }

    private void eliminar() throws ErrorDeDatos {
        String doc = txtDocumento.getText().trim();
        int r = JOptionPane.showConfirmDialog(this,
                "¿Seguro que deseas eliminar al colaborador con documento " + doc + "?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        if (controlador.eliminarColaborador(doc)) {
            info("Colaborador eliminado correctamente.");
        } else {
            error("El colaborador ya no existe en la base de datos.");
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
        Colaborador c = controlador.buscarColaborador(doc);
        if (c == null) {
            info("No se encontró ningún colaborador con el documento " + doc + ".");
            return;
        }
        List<Colaborador> uno = new ArrayList<>();
        uno.add(c);
        mostrarEnTabla(uno);
        tabla.setRowSelectionInterval(0, 0);
    }

    private void cargarTodos() throws ErrorDeDatos {
        mostrarEnTabla(controlador.listarColaboradores());
        modoNuevo();
    }

    private void mostrarEnTabla(List<Colaborador> lista) {
        rellenando = true;
        filas = lista;
        modeloTabla.setRowCount(0);
        for (Colaborador c : lista) {
            modeloTabla.addRow(new Object[]{
                ColumnaVer.TEXTO, c.getDocumento(), c.getNombre(), c.getApellido(), c.getEdad(), c.getDireccion(),
                c.getHorasMes(), c.getMeta(), formatoDinero.format(c.calcularBonificacion())});
        }
        rellenando = false;
    }

    /** Abre la tarjeta de la persona de la fila (boton "Ver"). */
    private void verTarjeta(int fila) {
        if (fila < 0 || fila >= filas.size()) {
            return;
        }
        Colaborador c = filas.get(fila);
        TarjetaPersona.mostrar(this, c, "Colaborador", new String[][]{
            {"Documento", c.getDocumento()},
            {"Edad", c.getEdad() + " años"},
            {"Dirección", c.getDireccion()},
            {"Horas del mes", c.getHorasMes() + " de " + Colaborador.MAX_HORAS_MES},
            {"Meta", String.valueOf(c.getMeta())},
            {"Bonificación", formatoDinero.format(c.calcularBonificacion())}});
    }

    // ------------------------------------------------------------- formulario

    private Colaborador leerFormulario(int horas) {
        return new Colaborador(
                txtDocumento.getText().trim(),
                txtNombre.getText().trim(),
                txtApellido.getText().trim(),
                leerEntero(txtEdad, "La edad"),
                txtDireccion.getText().trim(),
                horas,
                leerEntero(txtMeta, "La meta"));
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

    /** El Modelo recorta las horas al maximo permitido; aqui se le avisa al usuario. */
    private String avisoTope(int pedidas, Colaborador c) {
        if (pedidas == c.getHorasMes()) {
            return "";
        }
        return "\nLas horas del mes se ajustaron a " + c.getHorasMes() + " (máximo permitido).";
    }

    private void modoNuevo() {
        txtDocumento.setText("");
        txtNombre.setText("");
        txtApellido.setText("");
        txtEdad.setText("");
        txtDireccion.setText("");
        txtHoras.setText("");
        txtMeta.setText("");
        txtDocumento.setEditable(true);
        btnGuardar.setEnabled(true);
        btnActualizar.setEnabled(false);
        btnEliminar.setEnabled(false);
        txtDocumento.requestFocusInWindow();
    }

    private void modoEdicion(Colaborador c) {
        txtDocumento.setText(c.getDocumento());
        txtNombre.setText(c.getNombre());
        txtApellido.setText(c.getApellido());
        txtEdad.setText(String.valueOf(c.getEdad()));
        txtDireccion.setText(c.getDireccion());
        txtHoras.setText(String.valueOf(c.getHorasMes()));
        txtMeta.setText(String.valueOf(c.getMeta()));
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
        JOptionPane.showMessageDialog(this, mensaje, "Colaboradores", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
