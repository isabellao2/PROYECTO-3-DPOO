package Graficas;

import java.awt.BorderLayout;
import java.util.Map;

import javax.swing.JPanel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;

import DeporteConjunto.Equipo;
import Estadisticas.Estadisticas;
import Interfaz.Actualizar;

/**
 * Gráfica de pastel: Victorias / Derrotas / Empates de un equipo.
 * Filtros: equipo, jugador (solo los partidos que jugó), tipo de partido y rango de fechas.
 */
public class PanelPastel extends JPanel implements Actualizar {

    private static final long serialVersionUID = 1L;

    private final Estadisticas estadisticas;
    private final FiltrosGrafica filtros;
    private final JPanel zonaGrafica = new JPanel(new BorderLayout());

    public PanelPastel(Estadisticas estadisticas) {
        this.estadisticas = estadisticas;
        this.filtros = new FiltrosGrafica(estadisticas, true);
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
        Map<String, Integer> datos = estadisticas.resultadosEquipo(equipo, filtros.getJugador(),
                filtros.getTipo(), filtros.getDesde(), filtros.getHasta());

        DefaultPieDataset dataset = new DefaultPieDataset();
        for (Map.Entry<String, Integer> d : datos.entrySet()) {
            if (d.getValue() > 0) {
                dataset.setValue(d.getKey(), d.getValue());
            }
        }

        String titulo = "Resultados de " + (equipo == null ? "-" : equipo.getNombre()) + filtros.descripcion();
        JFreeChart grafica = ChartFactory.createPieChart(titulo, dataset, true, true, false);
        EstiloGraficas.estilizarPastel(grafica);
        grafica.getPlot().setNoDataMessage("No hay partidos con estos filtros");

        zonaGrafica.removeAll();
        zonaGrafica.add(new ChartPanel(grafica), BorderLayout.CENTER);
        zonaGrafica.revalidate();
        zonaGrafica.repaint();
    }
}