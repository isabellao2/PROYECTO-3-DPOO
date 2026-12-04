package Graficas;

import java.awt.BorderLayout;
import java.util.Map;
import javax.swing.*;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.annotations.XYTextAnnotation;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import DeporteConjunto.Equipo;
import Estadisticas.Estadisticas;

public class GraficaRendimiento extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Estadisticas est;
    private final JComboBox<String> equipos = new JComboBox<>();
    private final JComboBox<String> medidas = new JComboBox<>();
    private final JComboBox<String> jugadores = new JComboBox<>();
    private final JComboBox<Estadisticas.TipoPartido> tipos =
            new JComboBox<>(Estadisticas.TipoPartido.values());
    private final ChartPanel lienzo = new ChartPanel(null);

    public GraficaRendimiento(Estadisticas est) {
        super(new BorderLayout());
        this.est = est;
        for (Equipo e : est.getEquipos()) equipos.addItem(e.getNombre());

        JPanel filtros = new JPanel();
        filtros.add(equipos);
        filtros.add(medidas);
        filtros.add(jugadores);
        filtros.add(tipos);
        add(filtros, BorderLayout.NORTH);
        add(lienzo, BorderLayout.CENTER);

        cargarEquipo();
        equipos.addActionListener(e -> cargarEquipo());
        medidas.addActionListener(e -> dibujar());
        jugadores.addActionListener(e -> dibujar());
        tipos.addActionListener(e -> dibujar());
    }

    private Equipo equipo() {
        int i = equipos.getSelectedIndex();
        return i < 0 ? null : est.getEquipos().get(i);
    }

    private void cargarEquipo() {
        Equipo equipo = equipo();
        medidas.removeAllItems();
        jugadores.removeAllItems();
        jugadores.addItem("Todos los jugadores");
        if (equipo != null) {
            for (String m : est.estadisticasDisponibles(equipo)) medidas.addItem(m);
            equipo.getJugadores().forEach(s -> jugadores.addItem(s.getLogin()));
        }
        dibujar();
    }

    private void dibujar() {
        String medida = (String) medidas.getSelectedItem();
        Map<String, double[]> datos = est.asistenciaVsRendimiento(
                equipo(), medida, (Estadisticas.TipoPartido) tipos.getSelectedItem());
        if (jugadores.getSelectedIndex() > 0) {
            datos.keySet().retainAll(java.util.Collections.singleton((String) jugadores.getSelectedItem()));
        }

        XYSeries serie = new XYSeries("Jugadores");
        datos.values().forEach(v -> serie.add(v[0], v[1]));

        JFreeChart grafica = ChartFactory.createScatterPlot("Asistencia vs. rendimiento",
                "Asistencia (%)", medida + " por partido", new XYSeriesCollection(serie),
                PlotOrientation.VERTICAL, false, true, false);
        EstiloGraficas.aplicarBase(grafica);
        grafica.getXYPlot().getDomainAxis().setRange(0, 110);
        grafica.getXYPlot().setNoDataMessage("No hay datos para estos filtros");
        datos.forEach((login, v) -> grafica.getXYPlot()
                .addAnnotation(new XYTextAnnotation(login, v[0], v[1])));
        lienzo.setChart(grafica);
    }
}