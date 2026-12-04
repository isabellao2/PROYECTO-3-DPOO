package Graficas;

import java.awt.BorderLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import javax.swing.JPanel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import DeporteConjunto.Equipo;
import Estadisticas.Estadisticas;
import Interfaz.Actualizar;

/**
 * Líneas: evolución semanal del % de asistencia a entrenamientos de un equipo o de un jugador.
 * Filtros: equipo, jugador y rango de fechas (el tipo de partido no aplica a entrenamientos).
 */
public class PanelLineas extends JPanel implements Actualizar {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO_SEMANA = DateTimeFormatter.ofPattern("dd/MM");

    private final Estadisticas estadisticas;
    private final FiltrosGrafica filtros;
    private final JPanel zonaGrafica = new JPanel(new BorderLayout());

    public PanelLineas(Estadisticas estadisticas) {
        this.estadisticas = estadisticas;
        this.filtros = new FiltrosGrafica(estadisticas, false);
        setLayout(new BorderLayout());
        setBackground(EstiloGraficas.FONDO);
        zonaGrafica.setBackground(EstiloGraficas.FONDO);
        add(filtros, BorderLayout.NORTH);
        add(zonaGrafica, BorderLayout.CENTER);

        filtros.alCambiar(this::actualizar);
        actualizar();
    }

    @Override
    public void actualizar() {
        filtros.limpiarError();
        Equipo equipo = filtros.getEquipo();
        Map<LocalDate, Double> datos = estadisticas.asistenciaSemanalEquipo(equipo, filtros.getJugador(),
                filtros.getDesde(), filtros.getHasta());

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<LocalDate, Double> d : datos.entrySet()) {
            dataset.addValue(d.getValue(), "% asistencia", "Sem. " + d.getKey().format(FORMATO_SEMANA));
        }

        String titulo = "Asistencia a entrenamientos - " + (equipo == null ? "-" : equipo.getNombre())
                + filtros.descripcion();
        JFreeChart grafica = ChartFactory.createLineChart(titulo, "Semana (lunes)", "% asistencia",
                dataset, PlotOrientation.VERTICAL, false, true, false);
        EstiloGraficas.estilizarLineasPorcentaje(grafica);
        grafica.getPlot().setNoDataMessage("No hay entrenamientos con estos filtros");

        zonaGrafica.removeAll();
        zonaGrafica.add(new ChartPanel(grafica), BorderLayout.CENTER);
        zonaGrafica.revalidate();
        zonaGrafica.repaint();
    }
}