package Graficas;

import java.awt.FlowLayout;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import DeporteConjunto.Equipo;
import Estadisticas.Estadisticas;
import Estadisticas.Estadisticas.TipoPartido;
import Interfaz.Opciones;
import Usuarios.Socio;

/**
 * Barra de filtros que comparten todas las gráficas: equipo, jugador, tipo de partido y rango de fechas.
 * Cada gráfica decide si muestra el filtro de tipo (las de entrenamiento no lo usan).
 * Cuando el usuario cambia cualquier filtro se ejecuta alCambiar (la gráfica se vuelve a dibujar).
 */
public class FiltrosGrafica extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JComboBox<Opciones> equipos = new JComboBox<>();
    private final JComboBox<Opciones> jugadores = new JComboBox<>();
    private final JComboBox<Opciones> tipos = new JComboBox<>();
    private final JTextField desde = new JTextField(8);
    private final JTextField hasta = new JTextField(8);
    private final JLabel error = new JLabel();
    private Runnable alCambiar = () -> { };
    private boolean cargando;

    public FiltrosGrafica(Estadisticas estadisticas, boolean conTipoDePartido) {
        super(new FlowLayout(FlowLayout.LEFT, 8, 4));
        setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        setBackground(EstiloGraficas.FONDO);

        for (Opciones o : Opciones.de(estadisticas.getEquipos(), Equipo::getNombre)) {
            equipos.addItem(o);
        }
        tipos.addItem(new Opciones(TipoPartido.TODOS, "Todos los partidos"));
        tipos.addItem(new Opciones(TipoPartido.INTERNO, "Partidos internos"));
        tipos.addItem(new Opciones(TipoPartido.COMPETENCIA, "Partidos de competencia"));
        desde.setToolTipText("AAAA-MM-DD. Vacío = desde el inicio");
        hasta.setToolTipText("AAAA-MM-DD. Vacío = hasta hoy");
        error.setForeground(new java.awt.Color(170, 40, 40));

        add(new JLabel("Equipo:"));
        add(equipos);
        add(new JLabel("  Jugador:"));
        add(jugadores);
        if (conTipoDePartido) {
            add(new JLabel("  Tipo:"));
            add(tipos);
        }
        add(new JLabel("  Desde:"));
        add(desde);
        add(new JLabel("Hasta:"));
        add(hasta);
        add(error);

        cargarJugadores();
        equipos.addActionListener(e -> {
            cargarJugadores();
            avisar();
        });
        jugadores.addActionListener(e -> avisar());
        tipos.addActionListener(e -> avisar());
        desde.addActionListener(e -> avisar()); 
        hasta.addActionListener(e -> avisar());
    }

    /** Qué hacer cuando cambia un filtro. */
    public void alCambiar(Runnable accion) {
        this.alCambiar = accion;
    }

    private void avisar() {
        if (!cargando) {
            alCambiar.run();
        }
    }

  
    private void cargarJugadores() {
        cargando = true;
        jugadores.removeAllItems();
        jugadores.addItem(new Opciones(null, "Todos los jugadores"));
        Equipo equipo = getEquipo();
        if (equipo != null) {
            for (Opciones o : Opciones.de(equipo.getJugadores(), Socio::getLogin)) {
                jugadores.addItem(o);
            }
        }
        cargando = false;
    }

    public Equipo getEquipo() {
        Opciones o = (Opciones) equipos.getSelectedItem();
        return o == null ? null : (Equipo) o.getValor();
    }

 
    public Socio getJugador() {
        Opciones o = (Opciones) jugadores.getSelectedItem();
        return o == null ? null : (Socio) o.getValor();
    }

    public TipoPartido getTipo() {
        Opciones o = (Opciones) tipos.getSelectedItem();
        return o == null ? TipoPartido.TODOS : (TipoPartido) o.getValor();
    }

    public LocalDate getDesde() {
        return leerFecha(desde);
    }

    public LocalDate getHasta() {
        return leerFecha(hasta);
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


    public void limpiarError() {
        error.setText("");
    }

    public String descripcion() {
        StringBuilder s = new StringBuilder();
        if (getJugador() != null) {
            s.append(" · ").append(getJugador().getLogin());
        }
        if (getTipo() == TipoPartido.INTERNO) {
            s.append(" · internos");
        } else if (getTipo() == TipoPartido.COMPETENCIA) {
            s.append(" · competencia");
        }
        if (getDesde() != null) {
            s.append(" · desde ").append(getDesde());
        }
        if (getHasta() != null) {
            s.append(" · hasta ").append(getHasta());
        }
        return s.toString();
    }
}