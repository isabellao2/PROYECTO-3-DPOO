package Graficas;

import java.awt.BorderLayout;
import java.util.Map;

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

/**
 * Barras: una estadística (goles, puntos, aces...) comparada entre los jugadores de un equipo.
 * Filtros: equipo, estadística, jugador, tipo de partido y rango de fechas.
 */
public class PanelBarras extends JPanel implements Actualizar {

    private static final long serialVersionUID = 1L;

    private final Estadisticas estadisticas;
    private final FiltrosGrafica filtros;
    private final JComboBox<String> comboEstadistica = new JComboBox<>();
    private final JPanel zonaGrafica = new JPanel(new BorderLayout());
    private Equipo equipoCargado;
    private boolean cargandoCombo;

    public PanelBarras(Estadisticas estadisticas) {
        this.estadisticas = estadisticas;
        this.filtros = new FiltrosGrafica(estadisticas, true);
        setLayout(new BorderLayout());
        setBackground(EstiloGraficas.FONDO);
        zonaGrafica.setBackground(EstiloGraficas.FONDO);

      
        filtros.add(new JLabel("  Estadística:"), 2);
        filtros.add(comboEstadistica, 3);
        add(filtros, BorderLayout.NORTH);
        add(zonaGrafica, BorderLayout.CENTER);

        filtros.alCambiar(this::actualizar);
        comboEstadistica.addActionListener(e -> {
            if (!cargandoCombo) {
                actualizar();
            }
        });
        actualizar();
    }

   
    private void cargarEstadisticas() {
        Equipo equipo = filtros.getEquipo();
        if (equipo == equipoCargado) {
            return;
        }
        equipoCargado = equipo;
        cargandoCombo = true;
        comboEstadistica.removeAllItems();
        for (String nombre : estadisticas.estadisticasDisponibles(equipo)) {
            comboEstadistica.addItem(nombre);
        }
        cargandoCombo = false;
    }


    public void actualizar() {
        cargarEstadisticas();
        filtros.limpiarError();
        Equipo equipo = filtros.getEquipo();
        String estadistica = (String) comboEstadistica.getSelectedItem();

        Map<String, Integer> datos = estadisticas.estadisticaPorJugador(equipo, estadistica,
                filtros.getJugador(), filtros.getTipo(), filtros.getDesde(), filtros.getHasta());

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        String serie = (estadistica == null) ? "-" : estadistica;
        for (Map.Entry<String, Integer> d : datos.entrySet()) {
            dataset.addValue(d.getValue(), serie, d.getKey());
        }

        String titulo = serie + " por jugador - " + (equipo == null ? "-" : equipo.getNombre()) + filtros.descripcion();
        JFreeChart grafica = ChartFactory.createBarChart(titulo, "Jugador", serie, dataset,
                PlotOrientation.VERTICAL, false, true, false);
        EstiloGraficas.estilizarBarras(grafica);
        grafica.getPlot().setNoDataMessage("No hay datos con estos filtros");

        zonaGrafica.removeAll();
        zonaGrafica.add(new ChartPanel(grafica), BorderLayout.CENTER);
        zonaGrafica.revalidate();
        zonaGrafica.repaint();
    }
}