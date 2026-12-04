package Interfaz;

import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;

import DeporteIndividual.Instalacion;
import Entrenamiento.Asistencia;
import Entrenamiento.SesionesEntrenamiento;
import Partidos.Partido;
import Usuarios.Empleado;
import Usuarios.Entrenador;
import Usuarios.Fisioterapeuta;
import Usuarios.Socio;
import Usuarios.SugerenciaProducto;
import Usuarios.Turno;
import club.Club;
import Paneles.PanelCompraTienda;
import Paneles.PanelFormulario;
import Paneles.PanelesComunes;

// las opciones de turnos, sugerencias, tienda y torneos,el entrenador y el fisioterapeuta suman las suyas, igual que en el menú de consola.
public class VentanaEmpleado extends VentanaPrincipal {

    private static final long serialVersionUID = 1L;

    private final Club club;
    private final Empleado empleado;

    public VentanaEmpleado(SesionClub sesion, Empleado empleado) {
        super(sesion, empleado, rol(empleado));
        this.club = sesion.getClub();
        this.empleado = empleado;

        agregarOpcion("Mi trabajo", "Ver mis turnos", verTurnos());
        agregarOpcion("Mi trabajo", "Solicitar un cambio de turno", cambioDeTurno());
        agregarOpcion("Mi trabajo", "Sugerir un producto nuevo", sugerir());
        agregarOpcion("Mi trabajo", "Ver mis sugerencias", verSugerencias());
        agregarOpcion("Compras", "Comprar en la tienda", new PanelCompraTienda(club, empleado));
        agregarOpcion("Compras", "Mi historial de compras y puntos", PanelesComunes.historialDeCompras(empleado));
        agregarOpcion("Torneos", "Ver torneos", PanelesComunes.verTorneos(club));
        agregarOpcion("Torneos", "Inscribirme a un torneo", PanelesComunes.inscribirseEnTorneo(club, empleado));
        agregarOpcion("Torneos", "Retirarme de un torneo", PanelesComunes.retirarseDeTorneo(club, empleado));
        if (empleado instanceof Entrenador) {
            Entrenador e = (Entrenador) empleado;
            agregarOpcion("Entrenamiento", "Programar una sesión", programarSesion(e));
            agregarOpcion("Entrenamiento", "Convocar jugadores", convocar(e));
            agregarOpcion("Entrenamiento", "Ver mis sesiones", verSesiones(e));
            agregarOpcion("Entrenamiento", "Registrar asistencia", asistencia(e));
            agregarOpcion("Entrenamiento", "Registrar evaluación de desempeño", evaluacion(e));
            agregarOpcion("Entrenamiento", "Registrar tarjeta en un partido", tarjeta(e));
        } else if (empleado instanceof Fisioterapeuta) {
            Fisioterapeuta f = (Fisioterapeuta) empleado;
            agregarOpcion("Fisioterapia", "Registrar evaluación física", evaluacionFisica(f));
            agregarOpcion("Fisioterapia", "Consultar historial médico", historialMedico(f));
        }
        abrir();
    }

    private static String rol(Empleado e) {
        if (e instanceof Entrenador) {
            return "Entrenador";
        }
        if (e instanceof Fisioterapeuta) {
            return "Fisioterapeuta";
        }
        return "Empleado";
    }


    private PanelFormulario verTurnos() {
        return new PanelFormulario("Mis turnos", null, "Actualizar",
                f -> Descripcion.lista(empleado.getTurnos(), "No tienes turnos asignados.", Descripcion::turno))
                .ejecutarAlMostrar();
    }

    private PanelFormulario cambioDeTurno() {
        return new PanelFormulario("Solicitar un cambio de turno",
                "La solicitud queda pendiente hasta que el administrador la apruebe o la rechace.", "Solicitar", f -> {
                    Turno actual = f.leerOpcion("turno", Turno.class);
                    DayOfWeek dia = f.leerOpcion("dia", DayOfWeek.class);
                    LocalTime hora = f.leerHora("hora");
                    empleado.solicitarCambioTurno(actual, new Turno(empleado, dia, hora));
                    return "Solicitud enviada. Queda pendiente hasta que el administrador la gestione.";
                })
                .agregarCombo("turno", "Turno a cambiar", () -> Opciones.de(empleado.getTurnos(), Descripcion::turno))
                .agregarCombo("dia", "Nuevo día", () -> Opciones.de(Arrays.asList(DayOfWeek.values()), VentanaEmpleado::nombreDia))
                .agregarTexto("hora", "Nueva hora (HH:MM)");
    }

    private static String nombreDia(DayOfWeek dia) {
        return dia.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es"));
    }

    private PanelFormulario sugerir() {
        return new PanelFormulario("Sugerir un producto nuevo",
                "El administrador revisa la sugerencia antes de agregarla.", "Sugerir", f -> {
                    String nombre = f.leerTexto("nombre");
                    double precio = f.leerDecimal("precio");
                    boolean esBebida = f.leerCasilla("bebida");
                    boolean caliente = esBebida && f.leerCasilla("caliente");
                    List<String> alergenos = new ArrayList<>();
                    String texto = f.leerTextoOpcional("alergenos");
                    if (!esBebida && texto != null && !texto.equalsIgnoreCase("NINGUNO")) {
                        for (String a : texto.split(",")) {
                            if (!a.isBlank()) {
                                alergenos.add(a.trim());
                            }
                        }
                    }
                    empleado.sugerirProducto(nombre, precio, esBebida, caliente, alergenos);
                    return "Sugerencia registrada: " + nombre + ". Queda pendiente de aprobación.";
                })
                .agregarTexto("nombre", "Nombre del producto")
                .agregarTexto("precio", "Precio")
                .agregarCasilla("bebida", "¿Es una bebida? (sin marcar = snack)")
                .agregarCasilla("caliente", "¿Es caliente? (solo bebidas)")
                .agregarTexto("alergenos", "Alérgenos separados por coma (solo snacks)");
    }

    private PanelFormulario verSugerencias() {
        return new PanelFormulario("Mis sugerencias", null, "Actualizar",
                f -> Descripcion.lista(empleado.getSugerencias(), "Aún no has hecho sugerencias.",
                        s -> s.getNombre() + " | $" + (long) s.getPrecio() + " | "
                                + (s.esBebida() ? "bebida" : "snack") + " | " + s.getEstado()))
                .ejecutarAlMostrar();
    }

    // =================================================================
    // Entrenador
    // =================================================================

    private PanelFormulario programarSesion(Entrenador entrenador) {
        return new PanelFormulario("Programar una sesión",
                "La instalación debe estar libre y no puedes tener otra sesión a la misma hora.", "Programar", f -> {
                    Instalacion instalacion = f.leerOpcion("instalacion", Instalacion.class);
                    SesionesEntrenamiento s = entrenador.programarSesion(f.leerFecha("fecha"), f.leerHora("hora"),
                            f.leerEntero("duracion"), instalacion);
                    club.agregarSesion(s);
                    return "Sesión programada en " + instalacion.getNombre() + ": " + s.getInicio()
                            + "\nAhora convoca a los jugadores en \"Convocar jugadores\".";
                })
                .agregarCombo("instalacion", "Instalación", () -> Opciones.de(club.getInstalaciones(),
                        i -> i.getNombre() + " (" + i.getTipo() + ")"))
                .agregarTexto("fecha", "Fecha (AAAA-MM-DD)")
                .agregarTexto("hora", "Hora de inicio (HH:MM)")
                .agregarTexto("duracion", "Duración en minutos");
    }

    private PanelFormulario convocar(Entrenador entrenador) {
        PanelFormulario formulario = new PanelFormulario("Convocar jugadores",
                "Solo se pueden convocar jugadores que pertenecen a un equipo.", "Convocar", f -> {
                    SesionesEntrenamiento sesion = f.leerOpcion("sesion", SesionesEntrenamiento.class);
                    Socio jugador = f.leerOpcion("jugador", Socio.class);
                    sesion.convocar(jugador);
                    return "Convocado: " + jugador.getLogin() + " (" + sesion.getJugConvocados().size() + " en total)";
                });
        formulario.agregarCombo("sesion", "Sesión", () -> sesiones(entrenador))
                .agregarCombo("jugador", "Jugador", () -> {
                    SesionesEntrenamiento sesion = formulario.valorElegido("sesion", SesionesEntrenamiento.class);
                    List<Socio> candidatos = new ArrayList<>();
                    for (Socio s : club.getSocios()) {
                        if (!s.getComposicion().isEmpty() && (sesion == null || !sesion.fueConvocado(s))) {
                            candidatos.add(s);
                        }
                    }
                    return Opciones.de(candidatos, s -> s.getLogin() + " (" + s.getComposicion().get(0).getEquipo().getNombre() + ")");
                })
                .alCambiar("sesion", "jugador");
        return formulario;
    }

    private PanelFormulario verSesiones(Entrenador entrenador) {
        return new PanelFormulario("Mis sesiones", null, "Actualizar",
                f -> Descripcion.lista(entrenador.getSesiones(), "No tienes sesiones programadas.",
                        Descripcion::sesionConAsistencias))
                .ejecutarAlMostrar();
    }

    private PanelFormulario asistencia(Entrenador entrenador) {
        PanelFormulario formulario = new PanelFormulario("Registrar asistencia", null, "Registrar", f -> {
            SesionesEntrenamiento sesion = f.leerOpcion("sesion", SesionesEntrenamiento.class);
            Socio jugador = f.leerOpcion("jugador", Socio.class);
            String estado = f.leerOpcion("estado", String.class);
            entrenador.registrarAsistencia(sesion, jugador, estado);
            return "Asistencia registrada: " + jugador.getLogin() + " -> " + estado;
        });
        formulario.agregarCombo("sesion", "Sesión", () -> sesiones(entrenador))
                .agregarCombo("jugador", "Jugador convocado",
                        () -> convocados(formulario.valorElegido("sesion", SesionesEntrenamiento.class)))
                .agregarCombo("estado", "Estado", () -> Opciones.textos(Asistencia.asistio, Asistencia.fallo))
                .alCambiar("sesion", "jugador");
        return formulario;
    }

    private PanelFormulario evaluacion(Entrenador entrenador) {
        PanelFormulario formulario = new PanelFormulario("Registrar evaluación de desempeño",
                "Solo se evalúa a quien asistió. La nota va de 0 a 10.", "Registrar", f -> {
                    SesionesEntrenamiento sesion = f.leerOpcion("sesion", SesionesEntrenamiento.class);
                    Socio jugador = f.leerOpcion("jugador", Socio.class);
                    entrenador.registrarEvaluacion(sesion, jugador, f.leerEntero("nota"), f.leerTexto("comentario"));
                    return "Evaluación registrada para " + jugador.getLogin() + ".";
                });
        formulario.agregarCombo("sesion", "Sesión", () -> sesiones(entrenador))
                .agregarCombo("jugador", "Jugador convocado",
                        () -> convocados(formulario.valorElegido("sesion", SesionesEntrenamiento.class)))
                .agregarTexto("nota", "Nota (0 a 10)")
                .agregarTexto("comentario", "Comentario")
                .alCambiar("sesion", "jugador");
        return formulario;
    }

    private PanelFormulario tarjeta(Entrenador entrenador) {
        PanelFormulario formulario = new PanelFormulario("Registrar tarjeta en un partido",
                "Dos amarillas o una roja suspenden al jugador para el siguiente partido.", "Registrar", f -> {
                    Partido partido = f.leerOpcion("partido", Partido.class);
                    Socio jugador = f.leerOpcion("jugador", Socio.class);
                    String tipo = f.leerOpcion("tipo", String.class);
                    entrenador.registrarTarjeta(partido, jugador, tipo);
                    return "Tarjeta " + tipo + " registrada a " + jugador.getLogin() + ".";
                });
        formulario.agregarCombo("partido", "Partido", () -> Opciones.de(club.getPartidos(), Descripcion::partido))
                .agregarCombo("jugador", "Jugador", () -> {
                    Partido p = formulario.valorElegido("partido", Partido.class);
                    return p == null ? new ArrayList<>() : Opciones.de(p.getParticipantes(), Socio::getLogin);
                })
                .agregarCombo("tipo", "Tarjeta", () -> Opciones.textos("AMARILLA", "ROJA"))
                .alCambiar("partido", "jugador");
        return formulario;
    }

    /** Sesiones del entrenador, para los combos. */
    private List<Opciones> sesiones(Entrenador entrenador) {
        return Opciones.de(entrenador.getSesiones(), Descripcion::sesion);
    }

    /** Convocados de una sesión, para los combos que dependen de la sesión elegida. */
    private List<Opciones> convocados(SesionesEntrenamiento sesion) {
        if (sesion == null) {
            return new ArrayList<>();
        }
        return Opciones.de(sesion.getJugConvocados(), Socio::getLogin);
    }

    // =================================================================
    // Fisioterapeuta
    // =================================================================

    private PanelFormulario evaluacionFisica(Fisioterapeuta fisio) {
        return new PanelFormulario("Registrar evaluación física",
                "Si el jugador queda NO APTO, no estará habilitado para jugar.", "Registrar", f -> {
                    Socio jugador = f.leerOpcion("jugador", Socio.class);
                    boolean apto = f.leerCasilla("apto");
                    fisio.registrarEvaluacionFisica(jugador, f.leerTexto("observaciones"), apto);
                    return "Evaluación registrada. " + jugador.getLogin() + " queda " + (apto ? "APTO" : "NO APTO") + ".";
                })
                .agregarCombo("jugador", "Jugador", () -> Opciones.de(club.getSocios(), Socio::getLogin))
                .agregarTexto("observaciones", "Observaciones")
                .agregarCasilla("apto", "¿Queda apto para jugar?");
    }

    private PanelFormulario historialMedico(Fisioterapeuta fisio) {
        return new PanelFormulario("Consultar historial médico", null, "Consultar", f -> {
            Socio jugador = f.leerOpcion("jugador", Socio.class);
            return Descripcion.lista(fisio.consultarHistorialMedico(jugador),
                    "Sin registros médicos para " + jugador.getLogin() + ".", r -> "  " + r);
        }).agregarCombo("jugador", "Jugador", () -> Opciones.de(club.getSocios(), Socio::getLogin));
    }
}

