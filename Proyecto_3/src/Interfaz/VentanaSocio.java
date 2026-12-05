package Interfaz;

import java.util.List;
import java.util.ArrayList;

import DeporteConjunto.ComposicionEquipo;
import DeporteConjunto.DeporteConjunto;
import DeporteConjunto.Equipo;
import DeporteIndividual.DisciplinaIndividual;
import DeporteIndividual.Instalacion;
import Partidos.EstadisticaPartido;
import Usuarios.Socio;
import club.Club;

import DeporteIndividual.PuntajeRanking;
import DeporteIndividual.RegistroElo;
import DeporteIndividual.EstadisticaDisciplina;
import DeporteIndividual.EstadisticaTenisMesa;
import DeporteIndividual.EstadisticaTenisPadel;
import DeporteIndividual.InscripcionIndividual;
import DeporteIndividual.PartidoPractica;
import Paneles.PanelTabla;


import Paneles.PanelCompraCafeteria;
import Paneles.PanelCompraTienda;
import Paneles.PanelFormulario;
import Paneles.PanelesComunes;
import Partidos.EstadisticaBaloncesto;
import Partidos.EstadisticaFutbol;
import Partidos.EstadisticaVoleibol;
import Competencias.Competencia;
import Competencias.InscripcionCompetencia;

// diesnado con un panel por opcion que puede realizar el socio
public class VentanaSocio extends VentanaPrincipal {

    private static final long serialVersionUID = 1L;

    private final Club club;
    private final Socio socio;

    public VentanaSocio(SesionClub sesion, Socio socio) {
        super(sesion, socio, "Socio");
        this.club = sesion.getClub();
        this.socio = socio;

        agregarOpcion("Tienda y cafetería", "Comprar en la tienda", new PanelCompraTienda(club, socio));
        agregarOpcion("Tienda y cafetería", "Comprar en la cafetería", new PanelCompraCafeteria(club, socio));
        agregarOpcion("Tienda y cafetería", "Mi historial de compras", PanelesComunes.historialDeCompras(socio));
        agregarOpcion("Tienda y cafetería", "Mis puntos", puntos());

        agregarOpcion("Deportes individuales", "Inscribirme a una disciplina", inscribirDisciplina());
        agregarOpcion("Deportes individuales", "Reservar una instalación", reservar());
        agregarOpcion("Deportes individuales", "Programar partido de práctica", programarPractica());
        agregarOpcion("Deportes individuales", "Registrar resultado de práctica", registrarResultadoPractica());
        agregarOpcion("Deportes individuales", "Mi ranking", miRanking());

        agregarOpcion("Equipos", "Inscribirme a un equipo", inscribirEquipo());
        agregarOpcion("Equipos", "¿Estoy habilitado?", habilitacion());
        agregarOpcion("Equipos", "Mis estadísticas", estadisticas());
        agregarOpcion("Equipos", "Mis competencias", misCompetencias());

        agregarOpcion("Torneos", "Ver torneos", PanelesComunes.verTorneos(club));
        agregarOpcion("Torneos", "Inscribirme a un torneo", PanelesComunes.inscribirseEnTorneo(club, socio));
        agregarOpcion("Torneos", "Retirarme de un torneo", PanelesComunes.retirarseDeTorneo(club, socio));
        abrir();
    }

    private PanelFormulario reservar() {
        return new PanelFormulario("Reservar una instalación",
                "Las reglas de horarios, modalidades y bebidas calientes las valida el sistema.", "Reservar", f -> {
                    Instalacion ins = f.leerOpcion("instalacion", Instalacion.class);
                    socio.reservarInstalacion(ins, f.leerFechaHora("inicio"), f.leerFechaHora("fin"),
                            f.leerEntero("jugadores"), f.leerOpcion("modalidad", String.class));
                    return "Reserva realizada en " + ins.getNombre() + ".";
                })
                .agregarCombo("instalacion", "Instalación", () -> Opciones.de(club.getInstalaciones(),
                        i -> i.getNombre() + " (" + i.getTipo() + ", capacidad " + i.getCapacidad() + ")"))
                .agregarTexto("inicio", "Inicio (AAAA-MM-DDTHH:MM)")
                .agregarTexto("fin", "Fin (AAAA-MM-DDTHH:MM)")
                .agregarCombo("modalidad", "Modalidad", () -> Opciones.textos("SENCILLOS", "DOBLES"))
                .agregarTexto("jugadores", "Número de jugadores");
    }

    private PanelFormulario inscribirDisciplina() {
        return new PanelFormulario("Inscribirme a una disciplina individual", null, "Inscribirme", f -> {
            DisciplinaIndividual d = f.leerOpcion("disciplina", DisciplinaIndividual.class);
            socio.inscribirseEnDisciplina(d, f.leerOpcion("nivel", String.class));
            return "Inscripción realizada en " + d.getNombre() + ".";
        })
                .agregarCombo("disciplina", "Disciplina", () -> Opciones.de(club.getDisciplinas(), DisciplinaIndividual::getNombre))
                .agregarCombo("nivel", "Nivel", () -> Opciones.textos("PRINCIPIANTE", "INTERMEDIO", "AVANZADO"));

    }

    private PanelFormulario inscribirEquipo() {
        return new PanelFormulario("Inscribirme a un equipo",
                "Solo puedes estar en un equipo por deporte y debes cumplir la edad de la categoría.", "Inscribirme", f -> {
                    Equipo equipo = f.leerOpcion("equipo", Equipo.class);
                    socio.inscribirseEnEquipo(equipo, f.leerTexto("posicion"), f.leerEntero("camiseta"));
                    return "Quedaste inscrito en " + equipo.getNombre() + ".";
                })
                .agregarCombo("equipo", "Equipo", () -> Opciones.de(club.getEquipos(),
                        e -> e.getNombre() + " (" + e.getDeporte().getNombre() + ", " + e.getCategoria().getNombre() + ")"))
                .agregarTexto("posicion", "Posición (ej: portero, delantero)")
                .agregarTexto("camiseta", "Número de camiseta (1 a 99)");
    }


    private List<DisciplinaIndividual> misDisciplinas() {
        List<DisciplinaIndividual> mias = new ArrayList<>();
        for (DisciplinaIndividual d : club.getDisciplinas()) {
            if (d.estaInscrito(socio)) {
                mias.add(d);
            }
        }
        return mias;
    }

    private PanelFormulario programarPractica() {
        PanelFormulario formulario = new PanelFormulario("Programar partido de práctica",
                "Solo puedes jugar contra alguien de tu mismo nivel o de un nivel contiguo. "
                        + "El sistema reserva la cancha o mesa por ti.", "Programar", f -> {
                    DisciplinaIndividual d = f.leerOpcion("disciplina", DisciplinaIndividual.class);
                    Socio rival = f.leerOpcion("rival", Socio.class);
                    Instalacion ins = f.leerOpcion("instalacion", Instalacion.class);
                    java.time.LocalDateTime inicio = f.leerFechaHora("inicio");
                    int minutos = f.leerEntero("duracion");
                    if (minutos <= 0) {
                        throw new IllegalArgumentException("La duración debe ser mayor a 0 minutos.");
                    }
                    socio.programarPartidoPractica(rival, d, ins, inicio, inicio.plusMinutes(minutos));
                    return "Práctica de " + d.getNombre() + " contra " + rival.getLogin() + " programada para el "
                            + inicio.toLocalDate() + " a las " + inicio.toLocalTime() + " en " + ins.getNombre() + ".";
                })
                .agregarCombo("disciplina", "Disciplina", () -> Opciones.de(misDisciplinas(), DisciplinaIndividual::getNombre));
       
        formulario
                .agregarCombo("rival", "Rival", () -> rivalesPosibles(
                        formulario.valorElegido("disciplina", DisciplinaIndividual.class)))
                .agregarCombo("instalacion", "Cancha o mesa", () -> {
                    DisciplinaIndividual d = formulario.valorElegido("disciplina", DisciplinaIndividual.class);
                    return d == null ? new ArrayList<Opciones>() : Opciones.de(d.getInstalaciones(), Instalacion::getNombre);
                })
                .agregarTexto("inicio", "Inicio (AAAA-MM-DD HH:MM)")
                .agregarTexto("duracion", "Duración (minutos)")
                .alCambiar("disciplina", "rival", "instalacion");
        return formulario.conRegistro(misPracticas());
    }

    private List<Opciones> rivalesPosibles(DisciplinaIndividual d) {
        List<Opciones> opciones = new ArrayList<>();
        if (d == null) {
            return opciones;
        }
        for (InscripcionIndividual ins : d.getInscripciones()) {
            if (ins.getSocio() != socio) {
                opciones.add(new Opciones(ins.getSocio(), ins.getSocio().getLogin() + " (" + ins.getNivel() + ")"));
            }
        }
        return opciones;
    }

    private PanelFormulario registrarResultadoPractica() {
        return new PanelFormulario("Registrar resultado de práctica",
                "Gana quien tenga más sets. Al guardar se actualiza el ranking ELO de los dos jugadores. "
                        + "En tenis de mesa, 'Games o puntos' son los puntos totales y aces/errores se dejan vacíos.",
                "Guardar resultado", f -> {
                    PartidoPractica partido = f.leerOpcion("partido", PartidoPractica.class);
                    Socio rival = partido.rivalDe(socio);
                    EstadisticaDisciplina mia = estadisticaPractica(f, partido, socio, "mis");
                    EstadisticaDisciplina suya = estadisticaPractica(f, partido, rival, "rival");
                    Socio ganador = socio.registrarResultadoPractica(partido, mia, suya);
                    int elo = socio.obtenerRanking(partido.getDisciplina()).getElo();
                    return (ganador == socio ? "¡Ganaste!" : "Ganó " + ganador.getLogin() + ".")
                            + " Tu ranking ELO en " + partido.getDisciplina().getNombre() + " ahora es " + elo + ".";
                })
                .agregarCombo("partido", "Partido pendiente", () -> {
                    List<PartidoPractica> pendientes = new ArrayList<>();
                    for (PartidoPractica p : socio.getPartidosPractica()) {
                        if (!p.isJugado()) {
                            pendientes.add(p);
                        }
                    }
                    return Opciones.de(pendientes, p -> p.getFecha() + " · " + p.getDisciplina().getNombre()
                            + " vs " + p.rivalDe(socio).getLogin());
                })
                .agregarTexto("mis_sets", "Mis sets ganados")
                .agregarTexto("rival_sets", "Sets ganados por el rival")
                .agregarTexto("mis_games", "Mis games o puntos")
                .agregarTexto("rival_games", "Games o puntos del rival")
                .agregarTexto("mis_aces", "Mis aces (solo tenis)")
                .agregarTexto("rival_aces", "Aces del rival (solo tenis)")
                .agregarTexto("mis_errores", "Mis errores no forzados (solo tenis)")
                .agregarTexto("rival_errores", "Errores no forzados del rival (solo tenis)")
                .conRegistro(misPracticas());
    }

    private EstadisticaDisciplina estadisticaPractica(PanelFormulario f, PartidoPractica partido, Socio jugador,
            String quien) {
        int sets = f.leerEntero(quien + "_sets");
        int games = enteroOpcional(f, quien + "_games");
        if (partido.esTenisDeMesa()) {
            return new EstadisticaTenisMesa(jugador, sets, games);
        }
        return new EstadisticaTenisPadel(jugador, sets, games, enteroOpcional(f, quien + "_aces"),
                enteroOpcional(f, quien + "_errores"));
    }

   
    private int enteroOpcional(PanelFormulario f, String clave) {
        return f.leerTextoOpcional(clave) == null ? 0 : f.leerEntero(clave);
    }

    private PanelTabla<PuntajeRanking> miRanking() {
        return new PanelTabla<PuntajeRanking>("Mi ranking", socio::getRankings)
                .columna("Disciplina", r -> r.getDisciplina().getNombre())
                .columna("Nivel", r -> nivelEn(r.getDisciplina()))
                .columna("ELO actual", PuntajeRanking::getElo)
                .columna("Partidos", r -> r.getHistorial().size())
                .columna("Ganados", r -> contarGanados(r, true))
                .columna("Perdidos", r -> contarGanados(r, false))
                .columna("Último cambio", this::ultimoCambio)
                .comoPagina("Tu puntaje ELO sube cuando ganas una práctica y baja cuando pierdes. "
                        + "Los mejores rankings reciben cupo preferencial en los torneos.");
    }

    private String nivelEn(DisciplinaIndividual d) {
        for (InscripcionIndividual ins : socio.getInscripciones()) {
            if (ins.getDisciplina() == d) {
                String nivel = ins.getNivel().toLowerCase();          // INTERMEDIO -> Intermedio
                return Character.toUpperCase(nivel.charAt(0)) + nivel.substring(1);
            }
        }
        return "-";
    }

    private int contarGanados(PuntajeRanking r, boolean ganados) {
        int cuenta = 0;
        for (RegistroElo reg : r.getHistorial()) {
            if (reg.isGano() == ganados) {
                cuenta++;
            }
        }
        return cuenta;
    }

    private String ultimoCambio(PuntajeRanking r) {
        List<RegistroElo> h = r.getHistorial();
        if (h.isEmpty()) {
            return "Sin prácticas";
        }
        RegistroElo ultimo = h.get(h.size() - 1);
        int diferencia;
        if (h.size() > 1) {
            diferencia = ultimo.getEloDespues() - h.get(h.size() - 2).getEloDespues();
        } else {
            // primera práctica: el cambio es el fijo del ELO simplificado
            diferencia = ultimo.isGano() ? PuntajeRanking.cambio_por_partid : -PuntajeRanking.cambio_por_partid;
        }
        return (diferencia >= 0 ? "+" : "") + diferencia + " ("
                + ultimo.getFecha().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM")) + ")";
    }

    private PanelTabla<PartidoPractica> misPracticas() {
        return new PanelTabla<PartidoPractica>("Mis partidos de práctica", socio::getPartidosPractica)
                .columna("Fecha", PartidoPractica::getFecha)
                .columna("Disciplina", p -> p.getDisciplina().getNombre())
                .columna("Rival", p -> p.rivalDe(socio).getLogin())
                .columna("Estado", p -> p.isJugado() ? "Jugado" : "Pendiente")
                .columna("Sets", p -> p.isJugado() ? p.setsDe(socio) + " - " + p.setsDe(p.rivalDe(socio)) : "-")
                .columna("Resultado", p -> !p.isJugado() ? "-"
                        : p.setsDe(socio) > p.setsDe(p.rivalDe(socio)) ? "Ganaste" : "Perdiste");
    }



    private PanelFormulario habilitacion() {
        return new PanelFormulario("¿Estoy habilitado para jugar?", null, "Actualizar",
                f -> Descripcion.lista(socio.getComposicion(), "No estás inscrito en ningún equipo.", c -> {
                    DeporteConjunto deporte = c.getEquipo().getDeporte();
                    String estado = socio.estaHabilitadoParaJugar(deporte) ? "HABILITADO" : "NO HABILITADO";
                    return deporte.getNombre() + " (" + c.getEquipo().getNombre() + "): " + estado
                            + "\n   " + c.consultarEstado();
                }))
                .ejecutarAlMostrar();
    }

    private PanelFormulario estadisticas() {
        return new PanelFormulario("Mis estadísticas", null, "Actualizar", f -> {
            StringBuilder sb = new StringBuilder();
            for (DeporteConjunto d : club.getDeportes()) {
                List<EstadisticaPartido> lista = socio.consultarEstadisticasPorDeporte(d);
                sb.append(d.getNombre()).append(": ").append(lista.size()).append(" partido(s)\n");
                for (EstadisticaPartido e : lista) {
                    sb.append("   - ").append(describir(e)).append('\n');
                }
            }
            return sb.toString();
        }).ejecutarAlMostrar();
    }

    private static String describir(EstadisticaPartido e) {
        if (e instanceof EstadisticaFutbol) {
            EstadisticaFutbol f = (EstadisticaFutbol) e;
            return "goles " + f.getGoles() + ", asistencias " + f.getAsistencias()
                    + ", amarillas " + f.getTarjetasAmarillas() + (f.isTarjetasRojas() ? ", ROJA" : "");
        }
        if (e instanceof EstadisticaBaloncesto) {
            EstadisticaBaloncesto b = (EstadisticaBaloncesto) e;
            return "puntos " + b.getPuntos() + ", rebotes " + b.getRebotes();
        }
        if (e instanceof EstadisticaVoleibol) {
            EstadisticaVoleibol v = (EstadisticaVoleibol) e;
            return "aces " + v.getAces() + ", bloqueos " + v.getBloques();
        }
        return e.toString();
    }

    private PanelFormulario puntos() {
        return new PanelFormulario("Mis puntos de fidelidad", null, "Actualizar",
                f -> "Tienes " + socio.getPuntosFidelidad() + " puntos.")
                .ejecutarAlMostrar();
    }
    
    // Competencias externas en cuya nómina está el socio
    private PanelTabla<InscripcionCompetencia> misCompetencias() {
        return new PanelTabla<InscripcionCompetencia>("Mis competencias", this::nominasDondeEstoy)
                .columna("Competencia", i -> i.getCompetencia().getNombre())
                .columna("Entidad", i -> i.getCompetencia().getEntidad())
                .columna("Equipo", i -> i.getEquipo().getNombre())
                .columna("Estado", i -> i.motivoNoJuega(socio).isEmpty() ? "Puede jugar" : i.motivoNoJuega(socio))
                .columna("Partidos jugados", i -> i.getCompetencia().partidosJugadosPor(socio))
                .columna("Goles / puntos / aces", i -> i.getCompetencia().goleadores().getOrDefault(socio, 0))
                .comoPagina("Competencias externas en las que estás en la nómina de tu equipo.");
    }

    private List<InscripcionCompetencia> nominasDondeEstoy() {
        List<InscripcionCompetencia> mias = new ArrayList<>();
        for (Competencia c : club.getCompetencias()) {
            for (InscripcionCompetencia i : c.getInscripciones()) {
                if (i.estaEnNomina(socio)) {
                    mias.add(i);
                }
            }
        }
        return mias;
    }
}