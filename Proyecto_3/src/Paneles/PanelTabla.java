package Paneles;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import Interfaz.Actualizar;

/**
 * Tabla de solo lectura para mostrar registros del dominio (jugadores, inventario, ventas...).
 *  - Dentro de un formulario: se usa con conRegistro(...).
 *  - Como página propia: .comoPagina("descripción") agrega título grande y botón Actualizar abajo a la derecha.
 */
public class PanelTabla<T> extends JPanel implements Actualizar {

    private static final long serialVersionUID = 1L;

    private final Supplier<? extends Collection<T>> origen;
    private final List<String> nombresColumnas = new ArrayList<>();
    private final List<Function<T, Object>> valoresColumnas = new ArrayList<>();
    private final List<T> filas = new ArrayList<>();
    private final DefaultTableModel modelo = new DefaultTableModel() {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false; // es un registro: se consulta, no se edita
        }
    };
    private final JTable tabla = new JTable(modelo);
    private final JLabel titulo = new JLabel();
    private final JLabel contador = new JLabel();
    private final JLabel vacio = new JLabel("Todavía no hay registros.", SwingConstants.CENTER);
    private final JScrollPane desplazable = new JScrollPane(tabla);
    private final JPanel arriba = new JPanel(new BorderLayout(0, 4));
    private final JPanel centro = new JPanel(new BorderLayout());
    private T porMarcar;

    public PanelTabla(String nombre, Supplier<? extends Collection<T>> origen) {
        this.origen = origen;
        setLayout(new BorderLayout(0, 6));
        setOpaque(false);

        titulo.setText(nombre);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 15f));
        contador.setForeground(Color.GRAY);
        arriba.setOpaque(false);
        arriba.add(titulo, BorderLayout.WEST);
        arriba.add(contador, BorderLayout.EAST);
        add(arriba, BorderLayout.NORTH);

        EstiloTabla.aplicar(tabla, desplazable);
        vacio.setForeground(Color.GRAY);
        add(centro, BorderLayout.CENTER);
    }

    /** Agrega una columna: su título y cómo sacar el dato de cada objeto. */
    public PanelTabla<T> columna(String nombre, Function<T, Object> valor) {
        nombresColumnas.add(nombre);
        valoresColumnas.add(valor);
        return this;
    }

    /** La convierte en una página completa: título grande, descripción y botón Actualizar abajo a la derecha. */
    public PanelTabla<T> comoPagina(String descripcion) {
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));
        if (descripcion != null && !descripcion.isEmpty()) {
            arriba.add(new JLabel(descripcion), BorderLayout.SOUTH);
        }
        JButton actualizar = new JButton("Actualizar");
        actualizar.addActionListener(e -> actualizar());
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pie.setOpaque(false);
        pie.add(actualizar);
        add(pie, BorderLayout.SOUTH);
        return this;
    }

    /** En la próxima actualización, la fila de este objeto queda seleccionada (por ejemplo, el recién creado). */
    public void marcar(T objeto) {
        this.porMarcar = objeto;
    }

    /** Vuelve a pedir los datos y redibuja la tabla. */
    @Override
    public void actualizar() {
        modelo.setColumnIdentifiers(nombresColumnas.toArray());
        modelo.setRowCount(0);
        filas.clear();
        for (T objeto : origen.get()) {
            Object[] fila = new Object[valoresColumnas.size()];
            for (int i = 0; i < fila.length; i++) {
                fila[i] = valoresColumnas.get(i).apply(objeto);
            }
            modelo.addRow(fila);
            filas.add(objeto);
        }
        contador.setText(filas.size() + (filas.size() == 1 ? " registro" : " registros"));
        EstiloTabla.ajustarAnchos(tabla);
        seleccionarMarcado();

        centro.removeAll();
        centro.add(filas.isEmpty() ? vacio : desplazable, BorderLayout.CENTER);
        centro.revalidate();
        centro.repaint();
    }

    private void seleccionarMarcado() {
        if (porMarcar == null) {
            return;
        }
        int indice = filas.indexOf(porMarcar);
        if (indice >= 0) {
            int vista = tabla.convertRowIndexToView(indice);
            tabla.setRowSelectionInterval(vista, vista);
            tabla.scrollRectToVisible(tabla.getCellRect(vista, 0, true));
        }
        porMarcar = null;
    }
}