package Paneles;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;

import javax.swing.BorderFactory;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.table.DefaultTableCellRenderer;

import Interfaz.VentanaPrincipal;

/** Estilo común de todas las tablas de la aplicación (registros, inventario, sugerencias...). */
public final class EstiloTabla {

    public static final Color LINEA = new Color(222, 226, 230);
    private static final Color TEXTO_ENCABEZADO = new Color(73, 80, 87);

    private EstiloTabla() {
    }

    public static void aplicar(JTable tabla, JScrollPane desplazable) {
        tabla.setRowHeight(34);
        tabla.setFont(tabla.getFont().deriveFont(14f));
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(LINEA);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setSelectionBackground(VentanaPrincipal.AZUL_CLARO);
        tabla.setSelectionForeground(Color.BLACK);
        tabla.setFillsViewportHeight(true);
        tabla.setAutoCreateRowSorter(true); // clic en un encabezado = ordenar por esa columna

        // Encabezado claro, como las tablas de una página web, con indicador de orden
        tabla.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean seleccionada,
                    boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(t, valor + "   " + flecha(t, columna), false, false, fila, columna);
                setBackground(Color.WHITE);
                setForeground(TEXTO_ENCABEZADO);
                setFont(t.getFont().deriveFont(13f));
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, LINEA),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                return this;
            }
        });
        tabla.getTableHeader().setPreferredSize(new Dimension(0, 42));
        tabla.getTableHeader().setReorderingAllowed(false);

        // Celdas: fondo blanco, margen interno y enum legibles
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean seleccionada,
                    boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(t, legible(valor), seleccionada, false, fila, columna);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                if (!seleccionada) {
                    setBackground(Color.WHITE);
                }
                return this;
            }
        });
        desplazable.setBorder(BorderFactory.createLineBorder(LINEA));
        desplazable.getViewport().setBackground(Color.WHITE);
    }

    /** Cada columna toma el ancho de su texto más largo, para que no se corte. */
    public static void ajustarAnchos(JTable tabla) {
        FontMetrics fm = tabla.getFontMetrics(tabla.getFont().deriveFont(Font.BOLD));
        for (int c = 0; c < tabla.getColumnCount(); c++) {
            int ancho = fm.stringWidth(tabla.getColumnName(c) + "   ↕");
            for (int f = 0; f < tabla.getRowCount(); f++) {
                ancho = Math.max(ancho, fm.stringWidth(String.valueOf(legible(tabla.getValueAt(f, c)))));
            }
            tabla.getColumnModel().getColumn(c).setPreferredWidth(ancho + 30);
        }
    }

    /** EN_INSCRIPCION -> "En inscripcion". */
    public static Object legible(Object valor) {
        if (!(valor instanceof Enum)) {
            return valor;
        }
        String texto = ((Enum<?>) valor).name().replace('_', ' ').toLowerCase();
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }

    /** ▲ / ▼ si la columna está ordenada; ↕ si se puede ordenar. */
    private static String flecha(JTable t, int columna) {
        RowSorter<?> sorter = t.getRowSorter();
        if (sorter == null) {
            return ""; // la tabla no se puede ordenar: no se muestra flecha
        }
        if (!sorter.getSortKeys().isEmpty()) {
            RowSorter.SortKey clave = sorter.getSortKeys().get(0);
            if (clave.getColumn() == t.convertColumnIndexToModel(columna)) {
                return clave.getSortOrder() == SortOrder.ASCENDING ? "▲" : "▼";
            }
        }
        return "↕";
    }
}