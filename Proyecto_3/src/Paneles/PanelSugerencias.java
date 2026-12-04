package Paneles;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import Interfaz.Actualizar;
import Interfaz.Descripcion;
import Usuarios.Administrador;
import Usuarios.SugerenciaProducto;

/**
 * Bandeja de sugerencias pendientes: el administrador decide en la columna "Decisión"
 * (Aprobar / Rechazar / Dejar pendiente) y al presionar Guardar se aplican todas.
 */
public class PanelSugerencias extends JPanel implements Actualizar {

    private static final long serialVersionUID = 1L;
    private static final String PENDIENTE = "Dejar pendiente";
    private static final String APROBAR = "Aprobar";
    private static final String RECHAZAR = "Rechazar";
    private static final int COLUMNA_DECISION = 5;

    private final Administrador admin;
    private final List<SugerenciaProducto> pendientes = new ArrayList<>();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[] { "Producto", "Tipo", "Precio", "Detalle", "Sugerida por", "Decisión" }, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return columna == COLUMNA_DECISION; // solo se puede cambiar la decisión
        }
    };
    private final JTable tabla = new JTable(modelo);
    private final JScrollPane desplazable = new JScrollPane(tabla);
    private final JLabel vacio = new JLabel("No hay sugerencias pendientes por revisar.", SwingConstants.CENTER);
    private final JPanel centro = new JPanel(new BorderLayout());
    private final JLabel nota = new JLabel();

    public PanelSugerencias(Administrador admin) {
        this.admin = admin;
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel titulo = new JLabel("Revisar sugerencias de productos");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));
        JPanel arriba = new JPanel(new BorderLayout(0, 4));
        arriba.add(titulo, BorderLayout.NORTH);
        arriba.add(new JLabel("Elige Aprobar o Rechazar en cada fila y presiona Guardar. "
                + "Lo aprobado se agrega a la cafetería."), BorderLayout.CENTER);
        add(arriba, BorderLayout.NORTH);

        EstiloTabla.aplicar(tabla, desplazable);
        tabla.setAutoCreateRowSorter(false); // el orden debe coincidir con la lista de pendientes
        tabla.setRowSorter(null);
        JComboBox<String> decisiones = new JComboBox<>(new String[] { PENDIENTE, APROBAR, RECHAZAR });
        tabla.getColumnModel().getColumn(COLUMNA_DECISION).setCellEditor(new DefaultCellEditor(decisiones));
        tabla.getColumnModel().getColumn(COLUMNA_DECISION).setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean seleccionada,
                    boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(t, valor + "   \u25BE", seleccionada, false, fila, columna);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                setFont(t.getFont().deriveFont(Font.BOLD));
                if (APROBAR.equals(valor)) {
                    setForeground(new Color(20, 110, 80));
                } else if (RECHAZAR.equals(valor)) {
                    setForeground(new Color(170, 40, 40));
                } else {
                    setForeground(Color.GRAY);
                }
                if (!seleccionada) {
                    setBackground(Color.WHITE);
                }
                return this;
            }
        });
        vacio.setForeground(Color.GRAY);
        add(centro, BorderLayout.CENTER);

        JButton guardar = new JButton("Guardar");
        guardar.addActionListener(e -> guardar());
        nota.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pie.add(nota);
        pie.add(guardar);
        add(pie, BorderLayout.SOUTH);
    }

    @Override
    public void actualizar() {
        pendientes.clear();
        pendientes.addAll(admin.consultarSugerenciasPendientes());
        modelo.setRowCount(0);
        for (SugerenciaProducto s : pendientes) {
            String detalle;
            if (s.esBebida()) {
                detalle = s.esCaliente() ? "Caliente" : "Fría";
            } else {
                detalle = s.getAlergenos().isEmpty() ? "Sin alérgenos" : "Alérgenos: " + String.join(", ", s.getAlergenos());
            }
            modelo.addRow(new Object[] { s.getNombre(), s.esBebida() ? "Bebida" : "Snack",
                    Descripcion.pesos(s.getPrecio()), detalle, s.getEmpleado().getLogin(), PENDIENTE });
        }
        EstiloTabla.ajustarAnchos(tabla);
        tabla.getColumnModel().getColumn(COLUMNA_DECISION).setPreferredWidth(160);
        centro.removeAll();
        centro.add(pendientes.isEmpty() ? vacio : desplazable, BorderLayout.CENTER);
        centro.revalidate();
        centro.repaint();
    }

    /** Aplica todas las decisiones de la tabla y muestra cuántas se aprobaron y rechazaron. */
    private void guardar() {
        if (tabla.isEditing()) {
            tabla.getCellEditor().stopCellEditing(); // toma también la última fila que se estaba editando
        }
        int aprobadas = 0;
        int rechazadas = 0;
        List<String> errores = new ArrayList<>();
        for (int i = 0; i < pendientes.size(); i++) {
            Object decision = modelo.getValueAt(i, COLUMNA_DECISION);
            SugerenciaProducto s = pendientes.get(i);
            try {
                if (APROBAR.equals(decision)) {
                    admin.gestionarSugerencia(s, true);
                    aprobadas++;
                } else if (RECHAZAR.equals(decision)) {
                    admin.gestionarSugerencia(s, false);
                    rechazadas++;
                }
            } catch (RuntimeException ex) {
                errores.add(s.getNombre() + ": " + ex.getMessage());
            }
        }
        if (!errores.isEmpty()) {
            nota.setForeground(new Color(170, 40, 40));
            nota.setText("No se pudo guardar " + String.join("; ", errores));
        } else if (aprobadas + rechazadas == 0) {
            nota.setForeground(Color.GRAY);
            nota.setText("No cambiaste ninguna decisión.");
        } else {
            nota.setForeground(new Color(20, 110, 80));
            nota.setText("Se guardaron " + aprobadas + " aprobada(s) y " + rechazadas + " rechazada(s).");
        }
        actualizar();
    }
}