package Graficas;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import DeporteIndividual.DisciplinaIndividual;
import Estadisticas.Estadisticas;
import Interfaz.Actualizar;
import Interfaz.Opciones;
import Usuarios.Socio;

/**
 * Líneas: evolución del puntaje de ranking (ELO) de un jugador de disciplina individual (P3).
 * Filtros: disciplina, jugador y rango de fechas.
 */
public class PanelRanking extends JPanel implements Actualizar {

    private static final long serialVersionUID = 1L;

    private final Estadisticas estadisticas;
    private final JComboBox<Opciones> disciplinas = new JComboBox<>();
    private final JComboBox<Opciones> jugadores = new JComboBox<>();
    private final JTextField desde = new JTextField(8);
    private final JTextField hasta = new JTextField(8);
    private final JLabel error = new JLabel();
    private final JPanel zonaGrafica = new JPanel(new BorderLayout());
    private boolean cargando;

    public PanelRanking(Estadisticas estadisticas) {
        this.estadisticas = estadisticas;
        setLayout(new BorderLayout());
        setBackground(EstiloGraficas.FONDO);
        zonaGrafica.setBackground(EstiloGraficas.FONDO);

        for (Opciones o : Opciones.de(estadisticas.getDisciplinas(), DisciplinaIndividual::getNombre)) {
            disciplinas.addItem(o);
        }
        desde.setToolTipText("AAAA-MM-DD. Vacío = desde el inicio");
        hasta.setToolTipText("AAAA-MM-DD. Vacío = hasta hoy");
        error.setForeground(new java.awt.Color(170, 40, 40));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filtros.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        filtros.setBackground(EstiloGraficas.FONDO);
        filtros.add(new JLabel("Disciplina:"));
        filtros.add(disciplinas);
        filtros.add(new JLabel("  Jugador:"));
        filtros.add(jugadores);
        filtros.add(new JLabel("  Desde:"));
        filtros.add(desde);
        filtros.add(new JLabel("Hasta:"));
        filtros.add(hasta);
        filtros.add(error);
        add(filtros, BorderLayout.NORTH);
        add(zonaGrafica, BorderLayout.CENTER);

        cargarJugadores();
        disciplinas.addActionListener(e -> {
            cargarJugadores();
            actualizar();
        });
        jugadores.addActionListener(e -> {
            if (!cargando) {
                actualizar();
            }
        });
        desde.addActionListener(e -> actualizar());
        hasta.addActionListener(e -> actualizar());
        actualizar();
    }

    private DisciplinaIndividual disciplina() {
        Opciones o = (Opciones) disciplinas.getSelectedItem();
        return o == null ? null : (DisciplinaIndividual) o.getValor();
    }

    private Socio jugador() {
        Opciones o = (Opciones) jugadores.getSelectedItem();
        return o == null ? null : (Socio) o.getValor();
    }

    /** Al cambiar de disciplina, solo aparecen los jugadores inscritos en ella. */
    private void cargarJugadores() {
        cargando = true;
        jugadores.removeAllItems();
        for (Opciones o : Opciones.de(estadisticas.inscritosEn(disciplina()), Socio::getLogin)) {
            jugadores.addItem(o);
        }
        cargando = false;
    }

    private LocalDate leerFecha(JTextField campo) {
        String texto = campo.getText().trim();
        if (texto.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(texto);
        } catch (java.time.format.DateTimeParseException e) {
            error.setText("Fecha inválida: usa AAAA-MM-DD");
            return null;
        }
    }

    @Override
    public void actualizar() {
        error.setText("");
        Socio jugador = jugador();
        DisciplinaIndividual d = disciplina();
        Map<String, Integer> datos = estadisticas.evolucionRanking(jugador, d, leerFecha(desde), leerFecha(hasta));

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<String, Integer> p : datos.entrySet()) {
            dataset.addValue(p.getValue(), "ELO", p.getKey());
        }
        String titulo = "Evolución del ranking" + (jugador == null ? "" : " - " + jugador.getLogin())
                + (d == null ? "" : " en " + d.getNombre());
        JFreeChart grafica = ChartFactory.createLineChart(titulo, "Partido de práctica (fecha)", "Puntaje ELO",
                dataset, PlotOrientation.VERTICAL, false, true, false);
        EstiloGraficas.estilizarLineasRanking(grafica);

        zonaGrafica.removeAll();
        zonaGrafica.add(new ChartPanel(grafica), BorderLayout.CENTER);
        zonaGrafica.revalidate();
        zonaGrafica.repaint();
    }
}