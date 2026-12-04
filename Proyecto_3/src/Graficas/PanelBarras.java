package Graficas;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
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


public class PanelBarras extends JPanel implements Actualizar {

    private static final long serialVersionUID = 1L;

    private final Estadisticas estadisticas;
    private final JComboBox<Opciones> comboEquipos = new JComboBox<>();
    private final JComboBox<String> comboEstadistica = new JComboBox<>();
    private final JPanel zonaGrafica = new JPanel(new BorderLayout());
    private boolean cargandoCombo = false;

    public PanelBarras(Estadisticas estadisticas) {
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
        filtros.add(new JLabel("   Estadística:"));
        filtros.add(comboEstadistica);

        add(filtros, BorderLayout.NORTH);
        add(zonaGrafica, BorderLayout.CENTER);
        setBackground(EstiloGraficas.FONDO);
        zonaGrafica.setBackground(EstiloGraficas.FONDO);

    
        comboEquipos.addActionListener(e -> {
            cargarEstadisticas();
            actualizar();
        });
        comboEstadistica.addActionListener(e -> {
            if (!cargandoCombo) {
                actualizar();
            }
        });

        cargarEstadisticas();
        actualizar();
    }

    private Equipo equipoElegido() {
        Opciones elegida = (Opciones) comboEquipos.getSelectedItem();
        return (elegida == null) ? null : (Equipo) elegida.getValor();
    }

   
    private void cargarEstadisticas() {
        cargandoCombo = true;
        comboEstadistica.removeAllItems();
        for (String nombre : estadisticas.estadisticasDisponibles(equipoElegido())) {
            comboEstadistica.addItem(nombre);
        }
        cargandoCombo = false;
    }

    public void actualizar() {
      
        Equipo equipo = equipoElegido();
        String estadistica = (String) comboEstadistica.getSelectedItem();

        Map<String, Integer> datos = estadisticas.estadisticaPorJugador(equipo, estadistica);

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        String serie = (estadistica == null) ? "-" : estadistica;
        for (Map.Entry<String, Integer> d : datos.entrySet()) {
            dataset.addValue(d.getValue(), serie, d.getKey());
        }

        String titulo = serie + " por jugador - " + (equipo == null ? "-" : equipo.getNombre());
        JFreeChart grafica = ChartFactory.createBarChart(titulo, "Jugador", serie, dataset,
                PlotOrientation.VERTICAL, false, true, false);
        EstiloGraficas.estilizarBarras(grafica);

       
        zonaGrafica.removeAll();
        zonaGrafica.add(new ChartPanel(grafica), BorderLayout.CENTER);
        zonaGrafica.revalidate();
        zonaGrafica.repaint();
    }
}