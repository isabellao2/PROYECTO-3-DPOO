package Graficas;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import DeporteConjunto.Equipo;
import Estadisticas.Estadisticas;
import Interfaz.Actualizar;
import Interfaz.Opciones;

/** Líneas: evolución semanal del % de asistencia de un equipo a los entrenamientos. */
public class PanelLineas extends JPanel implements Actualizar {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO_SEMANA = DateTimeFormatter.ofPattern("dd/MM");

    private final Estadisticas estadisticas;
    private final JComboBox<Opciones> comboEquipos = new JComboBox<>();
    private final JPanel zonaGrafica = new JPanel(new BorderLayout());

    public PanelLineas(Estadisticas estadisticas) {
        this.estadisticas = estadisticas;
        setLayout(new BorderLayout());

        for (Opciones opcion : Opciones.de(estadisticas.getEquipos(), Equipo::getNombre)) {
            comboEquipos.addItem(opcion);
        }

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtros.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        filtros.setBackground(EstiloGraficas.FONDO);
        filtros.add(new JLabel("Equipo:"));
        filtros.add(comboEquipos);

        add(filtros, BorderLayout.NORTH);
        add(zonaGrafica, BorderLayout.CENTER);
        setBackground(EstiloGraficas.FONDO);
        zonaGrafica.setBackground(EstiloGraficas.FONDO);

        comboEquipos.addActionListener(e -> actualizar());
        actualizar();
    }

    public void actualizar() {
 
        Opciones elegida = (Opciones) comboEquipos.getSelectedItem();
        Equipo equipo = (elegida == null) ? null : (Equipo) elegida.getValor();

        Map<LocalDate, Double> datos = estadisticas.asistenciaSemanalEquipo(equipo);

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<LocalDate, Double> d : datos.entrySet()) {
            String semana = "Sem. " + d.getKey().format(FORMATO_SEMANA);
            dataset.addValue(d.getValue(), "% asistencia", semana);
        }

        String titulo = "Asistencia a entrenamientos - " + (equipo == null ? "-" : equipo.getNombre());
        JFreeChart grafica = ChartFactory.createLineChart(titulo, "Semana (lunes)", "% asistencia",
                dataset, PlotOrientation.VERTICAL, false, true, false);
        EstiloGraficas.estilizarLineasPorcentaje(grafica);

        zonaGrafica.removeAll();
        zonaGrafica.add(new ChartPanel(grafica), BorderLayout.CENTER);
        zonaGrafica.revalidate();
        zonaGrafica.repaint();
    }
}