package Graficas;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Map;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;

import DeporteConjunto.Equipo;
import Estadisticas.Estadisticas;
import Interfaz.Actualizar;
import Interfaz.Opciones;

/**
 * Gráfica de pastel: Victorias / Derrotas / Empates de un equipo.
 * Es un JPanel para poder meterlo después en la ventana del administrador.
 */
public class PanelPastel extends JPanel implements Actualizar {

    private static final long serialVersionUID = 1L;

    private final Estadisticas estadisticas;
    private final JComboBox<Opciones> comboEquipos = new JComboBox<>();
    private final JPanel zonaGrafica = new JPanel(new BorderLayout());

    public PanelPastel(Estadisticas estadisticas) {
        this.estadisticas = estadisticas;
        setLayout(new BorderLayout());

        
        for (Opciones opcion : Opciones.de(estadisticas.getEquipos(), Equipo::getNombre)) {
            comboEquipos.addItem(opcion);
        }
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtros.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12));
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

    @Override
    public void actualizar() {
  
        Opciones elegida = (Opciones) comboEquipos.getSelectedItem();
        Equipo equipo = (elegida == null) ? null : (Equipo) elegida.getValor();

    
        Map<String, Integer> datos = estadisticas.resultadosEquipo(equipo);

        DefaultPieDataset dataset = new DefaultPieDataset();
        for (Map.Entry<String, Integer> d : datos.entrySet()) {
            if (d.getValue() > 0) {
                dataset.setValue(d.getKey(), d.getValue());
            }
        }

     
        String titulo = "Resultados de " + (equipo == null ? "-" : equipo.getNombre());
        JFreeChart grafica = ChartFactory.createPieChart(titulo, dataset, true, true, false);
        EstiloGraficas.estilizarPastel(grafica);
       
        zonaGrafica.removeAll();
        zonaGrafica.add(new ChartPanel(grafica), BorderLayout.CENTER);
        zonaGrafica.revalidate();
        zonaGrafica.repaint();
    }
}   