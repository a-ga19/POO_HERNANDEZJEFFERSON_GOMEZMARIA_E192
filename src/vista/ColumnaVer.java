package vista;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;

/**
 * Primera columna de las tablas: un boton "Ver" en cada fila que abre la tarjeta de la persona.
 * Las tablas deben reservar la columna 0 para el boton.
 */
final class ColumnaVer {

    static final String TITULO = "";
    static final String TEXTO = "Ver";
    private static final int ANCHO = 64;

    private ColumnaVer() {
    }

    static void instalar(JTable tabla, IntConsumer alVer) {
        TableColumn columna = tabla.getColumnModel().getColumn(0);
        columna.setCellRenderer(new Boton());
        columna.setMinWidth(ANCHO);
        columna.setMaxWidth(ANCHO);
        columna.setPreferredWidth(ANCHO);

        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = tabla.rowAtPoint(e.getPoint());
                if (fila >= 0 && tabla.columnAtPoint(e.getPoint()) == 0) {
                    alVer.accept(fila);
                }
            }
        });
        tabla.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                boolean encimaDelBoton = tabla.rowAtPoint(e.getPoint()) >= 0 && tabla.columnAtPoint(e.getPoint()) == 0;
                tabla.setCursor(Cursor.getPredefinedCursor(encimaDelBoton ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        });
    }

    /** Dibuja el boton con un JLabel de color (se ve igual en todos los sistemas). */
    private static class Boton extends JPanel implements TableCellRenderer {

        private final JLabel etiqueta = new JLabel(TEXTO, JLabel.CENTER);

        Boton() {
            super(new FlowLayout(FlowLayout.CENTER, 0, 3));
            etiqueta.setOpaque(true);
            etiqueta.setBackground(VentanaPrincipal.AZUL_ACTIVO);
            etiqueta.setForeground(Color.WHITE);
            etiqueta.setFont(new Font("Segoe UI", Font.BOLD, 12));
            etiqueta.setBorder(BorderFactory.createEmptyBorder(3, 14, 3, 14));
            add(etiqueta);
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                       boolean enfoque, int fila, int columna) {
            setBackground(seleccionada ? tabla.getSelectionBackground() : tabla.getBackground());
            return this;
        }
    }
}
