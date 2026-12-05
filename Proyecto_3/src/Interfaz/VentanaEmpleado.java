package Interfaz;

import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;

import DeporteConjunto.ComposicionEquipo;
import DeporteConjunto.Equipo;
import Partidos.EstadisticaBaloncesto;
import Partidos.EstadisticaFutbol;
import Partidos.EstadisticaPartido;
import Partidos.EstadisticaVoleibol;
import Partidos.PartidoInterno;
import Paneles.PanelTabla;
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
import Partidos.PartidoCompetencia;
import Competencias.Competencia;
import Competencias.EquipoExterno;
import Competencias.InscripcionCompetencia;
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
            agregarOpcion("Partidos", "Verificar equipo para un partido", verificarEquipo());
            agregarOpcion("Partidos", "Registrar partido interno", registrarPartido(e));
            agregarOpcion("Partidos", "Registrar partido de competencia", registrarPartidoCompetencia(e));
            agregarOpcion("Partidos", "Registrar estadísticas de un jugador", estadisticaJugador(e));
            agregarOpcion("Partidos", "Registrar tarjeta en un partido", tarjeta(e));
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
            return "Asistencia registrada para " + jugador.getLogin() + ".";  
        });
        formulario.agregarCombo("sesion", "Sesión", () -> sesiones(entrenador))
                .agregarCombo("jugador", "Jugador convocado",
                        () -> convocados(formulario.valorElegido("sesion", SesionesEntrenamiento.class)))
                .agregarCombo("estado", "Estado", () -> Arrays.asList(          
                        new Opciones(Asistencia.asistio, "Asistió"),
                        new Opciones(Asistencia.tarde, "Llegó tarde"),
                        new Opciones(Asistencia.fallo, "Faltó")))
                .alCambiar("sesion", "jugador");
        return formulario;
    }

    private PanelFormulario evaluacion(Entrenador entrenador) {
        PanelFormulario formulario = new PanelFormulario("Registrar evaluación de desempeño",
                "Solo se evalúa a quien asistió o llegó tarde. La nota va de 1 a 5.", "Registrar", f -> {  
                    SesionesEntrenamiento sesion = f.leerOpcion("sesion", SesionesEntrenamiento.class);
                    Socio jugador = f.leerOpcion("jugador", Socio.class);
                    entrenador.registrarEvaluacion(sesion, jugador, f.leerEntero("nota"), f.leerTexto("comentario"));
                    return "Evaluación registrada para " + jugador.getLogin() + ".";
                });
        formulario.agregarCombo("sesion", "Sesión", () -> sesiones(entrenador))
                .agregarCombo("jugador", "Jugador convocado",
                        () -> convocados(formulario.valorElegido("sesion", SesionesEntrenamiento.class)))
                .agregarTexto("nota", "Nota (1 a 5)")                                                   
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
    // =================================================================
    // Partidos (P1: partidos internos, mínimo de habilitados y estadísticas por deporte)
    // =================================================================

    /** Equipo como texto para los combos: "Águilas (Fútbol, Mayores)". */
    private static String nombreEquipo(Equipo e) {
        return e.getNombre() + " (" + e.getDeporte().getNombre() + ", " + e.getCategoria().getNombre() + ")";
    }

    /** HU-ENT-02: ¿el equipo alcanza el mínimo de habilitados? Lista a los no disponibles con su motivo. */
    private PanelFormulario verificarEquipo() {
        PanelFormulario formulario = new PanelFormulario("Verificar equipo para un partido",
                "Cuenta los jugadores habilitados (aptos y sin suspensión) y los compara con el mínimo del deporte.",
                "Verificar", f -> {
                    Equipo equipo = f.leerOpcion("equipo", Equipo.class);
                    int habilitados = equipo.contarHabilitados();
                    int minimo = equipo.getDeporte().getNumeroMinimoJugadores();
                    String resumen = equipo.getNombre() + " tiene " + habilitados + " jugadores habilitados (mínimo en "
                            + equipo.getDeporte().getNombre() + ": " + minimo + ").";
                    if (!equipo.cumpleMinimoJugadores()) {
                        throw new IllegalArgumentException("El partido NO puede jugarse. " + resumen);
                    }
                    return "El partido puede jugarse. " + resumen;
                })
                .agregarCombo("equipo", "Equipo", () -> Opciones.de(club.getEquipos(), VentanaEmpleado::nombreEquipo));
        PanelTabla<ComposicionEquipo> nomina = new PanelTabla<ComposicionEquipo>("Nómina del equipo", () -> {
            Equipo e = formulario.valorElegido("equipo", Equipo.class);
            return e == null ? new ArrayList<ComposicionEquipo>() : e.getComposicion();
        })
                .columna("Jugador", c -> c.getJugador().getLogin())
                .columna("Posición", ComposicionEquipo::getPosicion)
                .columna("Camiseta", ComposicionEquipo::getNumeroCamiseta)
                .columna("Estado", c -> c.estaHabilitado() ? "Habilitado" : "No habilitado")
                .columna("Motivo", c -> c.estaHabilitado() ? "-" : c.motivoInhabilitacion());
        return formulario.conRegistro(nomina);
    }

    private PanelFormulario registrarPartido(Entrenador entrenador) {
        PanelFormulario formulario = new PanelFormulario("Registrar partido interno",
                "Los dos equipos deben ser del mismo deporte y categoría y tener el mínimo de habilitados. "
                        + "Juegan automáticamente los habilitados de cada equipo.", "Registrar", f -> {
                    Equipo local = f.leerOpcion("local", Equipo.class);
                    Equipo visitante = f.leerOpcion("visitante", Equipo.class);
                    PartidoInterno partido = entrenador.registrarPartidoInterno(local, visitante, f.leerFecha("fecha"),
                            f.leerEntero("goles_local"), f.leerEntero("goles_visitante"));
                    club.agregarPartido(partido);
                    return "Partido registrado: " + local.getNombre() + " " + partido.getMarcadorLocal() + " - "
                            + partido.getMarcadorVisitante() + " " + visitante.getNombre() + ". Jugaron "
                            + partido.getParticipantes().size() + " jugadores. Ya puedes registrar sus estadísticas.";
                })
                .agregarCombo("local", "Equipo local", () -> Opciones.de(club.getEquipos(), VentanaEmpleado::nombreEquipo));
        formulario.agregarCombo("visitante", "Equipo visitante", () -> {
            // solo equipos del mismo deporte y categoría que el local
            Equipo local = formulario.valorElegido("local", Equipo.class);
            List<Equipo> rivales = new ArrayList<>();
            for (Equipo e : club.getEquipos()) {
                if (local != null && e != local && e.getDeporte().equals(local.getDeporte())
                        && e.getCategoria().getNombre().equals(local.getCategoria().getNombre())) {
                    rivales.add(e);
                }
            }
            return Opciones.de(rivales, VentanaEmpleado::nombreEquipo);
        })
                .agregarTexto("fecha", "Fecha (AAAA-MM-DD)")
                .agregarTexto("goles_local", "Marcador local (en voleibol, sets)")
                .agregarTexto("goles_visitante", "Marcador visitante (en voleibol, sets)")
                .alCambiar("local", "visitante");
            PanelTabla<Partido> partidos = new PanelTabla<Partido>("Partidos internos", this::partidosInternos)
                .columna("Fecha", p -> new java.text.SimpleDateFormat("yyyy-MM-dd").format(p.getFecha()))
                .columna("Deporte", p -> p.getDeporte().getNombre())
                .columna("Local", p -> equipoDe(p, 0))
                .columna("Resultado", p -> p.getMarcadorLocal() + " - " + p.getMarcadorVisitante())
                .columna("Visitante", p -> equipoDe(p, 1))
                .columna("Jugadores", p -> p.getParticipantes().size());
        return formulario.conRegistro(partidos);
    }

    private static String equipoDe(Partido p, int i) {
        if (p instanceof PartidoInterno && ((PartidoInterno) p).getEquiposParticipantes().size() > i) {
            return ((PartidoInterno) p).getEquiposParticipantes().get(i).getNombre();
        }
        return "-";
    }

    private PanelFormulario estadisticaJugador(Entrenador entrenador) {
        PanelFormulario formulario = new PanelFormulario("Registrar estadísticas de un jugador",
                "Fútbol: goles y asistencias · Baloncesto: puntos y rebotes · Voleibol: aces y bloqueos.",
                "Guardar", f -> {
                    Partido partido = f.leerOpcion("partido", Partido.class);
                    Socio jugador = f.leerOpcion("jugador", Socio.class);
                    entrenador.registrarEstadistica(partido, jugador, f.leerEntero("valor1"), f.leerEntero("valor2"));
                    return "Estadísticas guardadas para " + jugador.getLogin() + ".";
                })
                .agregarCombo("partido", "Partido", () -> Opciones.de(club.getPartidos(), Descripcion::partido));
        formulario.agregarCombo("jugador", "Jugador", () -> {
            Partido p = formulario.valorElegido("partido", Partido.class);
            return p == null ? new ArrayList<Opciones>() : Opciones.de(p.getParticipantes(), Socio::getLogin);
        })
                .agregarTexto("valor1", "Goles / puntos / aces")
                .agregarTexto("valor2", "Asistencias / rebotes / bloqueos")
                .alCambiar("partido", "jugador");
        PanelTabla<EstadisticaPartido> registradas = new PanelTabla<EstadisticaPartido>("Estadísticas del partido", () -> {
            Partido p = formulario.valorElegido("partido", Partido.class);
            return p == null ? new ArrayList<EstadisticaPartido>() : p.getEstadisticas();
        })
                .columna("Jugador", e -> e.getSocio().getLogin())
                .columna("Detalle", VentanaEmpleado::detalleEstadistica);
        return formulario.conRegistro(registradas);
    }

    private static String detalleEstadistica(EstadisticaPartido e) {
        if (e instanceof EstadisticaFutbol) {
            EstadisticaFutbol f = (EstadisticaFutbol) e;
            return f.getGoles() + " goles, " + f.getAsistencias() + " asistencias, " + f.getTarjetasAmarillas()
                    + " amarillas" + (f.isTarjetasRojas() ? ", roja" : "");
        }
        if (e instanceof EstadisticaBaloncesto) {
            EstadisticaBaloncesto b = (EstadisticaBaloncesto) e;
            return b.getPuntos() + " puntos, " + b.getRebotes() + " rebotes";
        }
        if (e instanceof EstadisticaVoleibol) {
            EstadisticaVoleibol v = (EstadisticaVoleibol) e;
            return v.getAces() + " aces, " + v.getBloques() + " bloqueos";
        }
        return "-";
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

        private List<Partido> partidosInternos() {
        List<Partido> internos = new ArrayList<>();
        for (Partido p : club.getPartidos()) {
            if (p instanceof PartidoInterno) {
                internos.add(p);
            }
        }
        return internos;
    }

    // EC-1: partido oficial contra otra institución
    private PanelFormulario registrarPartidoCompetencia(Entrenador entrenador) {
        PanelFormulario formulario = new PanelFormulario("Registrar partido de competencia",
                "Marca quiénes jugaron: solo pueden jugar los de la nómina que no estén suspendidos ni lesionados.",
                "Registrar", f -> {
                    Competencia competencia = f.leerOpcion("competencia", Competencia.class);
                    Equipo equipo = f.leerOpcion("equipo", Equipo.class);
                    EquipoExterno rival = f.leerOpcion("rival", EquipoExterno.class);
                    boolean local = f.leerOpcion("condicion", String.class).equals("LOCAL");
                    PartidoCompetencia partido = entrenador.registrarPartidoCompetencia(competencia, equipo, rival,
                            f.leerFecha("fecha"), f.leerTexto("escenario"), local, f.leerEntero("goles_club"),
                            f.leerEntero("goles_rival"), f.leerMarcados("alineacion", Socio.class));
                    club.agregarPartido(partido);
                    return "Partido registrado: " + equipo.getNombre() + " " + partido.golesClub() + " - "
                            + partido.golesRival() + " " + rival.getNombre() + "\nJugaron "
                            + partido.getParticipantes().size() + " jugadores de la nómina. "
                            + "Ya puedes registrar sus estadísticas y tarjetas.";
                });
        formulario.agregarCombo("competencia", "Competencia", () -> Opciones.de(club.getCompetencias(), Competencia::toString))
                .agregarCombo("equipo", "Equipo del club", () -> {
                    Competencia c = formulario.valorElegido("competencia", Competencia.class);
                    List<Equipo> inscritos = new ArrayList<>();
                    if (c != null) {
                        for (InscripcionCompetencia i : c.getInscripciones()) {
                            inscritos.add(i.getEquipo());
                        }
                    }
                    return Opciones.de(inscritos, Equipo::getNombre);
                })
                .agregarCombo("rival", "Rival", () -> {
                    Competencia c = formulario.valorElegido("competencia", Competencia.class);
                    return c == null ? new ArrayList<>()
                            : Opciones.de(c.getEquiposParticipantes(), r -> r.getNombre() + " (" + r.getClub() + ")");
                })
                .agregarTexto("escenario", "Escenario")
                .agregarTexto("fecha", "Fecha (AAAA-MM-DD)")
                .agregarCombo("condicion", "El club jugó de", () -> Arrays.asList(
                        new Opciones("LOCAL", "Local"), new Opciones("VISITANTE", "Visitante")))
                .agregarTexto("goles_club", "Marcador del club (en voleibol, sets)")
                .agregarTexto("goles_rival", "Marcador del rival")
                .agregarListaMarcable("alineacion", "Jugaron", () -> {
                    Competencia c = formulario.valorElegido("competencia", Competencia.class);
                    Equipo e = formulario.valorElegido("equipo", Equipo.class);
                    InscripcionCompetencia i = (c == null || e == null) ? null : c.buscarInscripcion(e);
                    List<Opciones> jugadores = new ArrayList<>();
                    if (i != null) {
                        for (Socio s : i.getNomina()) {
                            String motivo = i.motivoNoJuega(s);
                            jugadores.add(new Opciones(s, s.getLogin() + (motivo.isEmpty() ? "" : " · " + motivo)));
                        }
                    }
                    return jugadores;
                })
                .alCambiar("competencia", "equipo", "rival", "alineacion")
                .alCambiar("equipo", "alineacion");
        PanelTabla<PartidoCompetencia> partidos = new PanelTabla<PartidoCompetencia>("Partidos de competencia",
                this::partidosDeCompetencia)
                .columna("Fecha", p -> new java.text.SimpleDateFormat("yyyy-MM-dd").format(p.getFecha()))
                .columna("Competencia", p -> p.getCompetencia().getNombre())
                .columna("Equipo", p -> p.getEquipoClub().getNombre())
                .columna("Resultado", p -> p.golesClub() + " - " + p.golesRival())
                .columna("Rival", p -> p.getEquipoExterno().getNombre())
                .columna("Escenario", PartidoCompetencia::getEscenario)
                .columna("Condición", p -> p.isClubEsLocal() ? "Local" : "Visitante")
                .columna("Jugadores", p -> p.getParticipantes().size());
        return formulario.conRegistro(partidos);
    }

    private List<PartidoCompetencia> partidosDeCompetencia() {
        List<PartidoCompetencia> lista = new ArrayList<>();
        for (Partido p : club.getPartidos()) {
            if (p instanceof PartidoCompetencia) {
                lista.add((PartidoCompetencia) p);
            }
        }
        return lista;
    }


}

