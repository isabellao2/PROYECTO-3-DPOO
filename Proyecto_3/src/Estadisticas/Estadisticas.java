package Estadisticas;


import java.text.Normalizer;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import Competencias.EquipoExterno;
import DeporteConjunto.DeporteConjunto;
import DeporteConjunto.Equipo;
import DeporteIndividual.DisciplinaIndividual;
import DeporteIndividual.Instalacion;
import DeporteIndividual.PartidoPractica;
import DeporteIndividual.Reserva;
import Entrenamiento.Asistencia;
import Entrenamiento.SesionesEntrenamiento;
import Excepciones.ClubException;
import Partidos.EstadisticaBaloncesto;
import Partidos.EstadisticaFutbol;
import Partidos.EstadisticaPartido;
import Partidos.EstadisticaVoleibol;
import Partidos.Partido;
import Partidos.PartidoCompetencia;
import Partidos.PartidoInterno;
import TiendaCafeteria.Venta;
import Usuarios.Administrador;
import Usuarios.Entrenador;
import Usuarios.Socio;
import Usuarios.Usuario;
import club.Club;
import DeporteIndividual.InscripcionIndividual;
import DeporteIndividual.PuntajeRanking;
import DeporteIndividual.RegistroElo;


// Creamos esta clase para obtener los datos que van a llenar las graficas 
// este trabaja con mapas que permiten solo organizarla, no contiene ni interfaz ni la libreria aun 
public class Estadisticas {
	
	public static final String VICTORIAS = "Victorias";
    public static final String DERROTAS = "Derrotas";
    public static final String EMPATES = "Empates";
    
    public static final int DIAS_INGRESOS = 5;
    
    public static final String PUNTOS = "Puntos";
    public static final String GOLES = "Goles";
    public static final String ASISTENCIAS = "Asistencias";
    public static final String AMARILLAS = "Tarjetas amarillas";
    public static final String REBOTES = "Rebotes";
    public static final String ACES = "Aces";
    public static final String BLOQUEOS = "Bloqueos";
	
    public enum TipoPartido { TODOS, INTERNO, COMPETENCIA }
    private final Club club;
    
    public Estadisticas(Club club) {
        if (club == null) {
            throw new ClubException("Las estadísticas necesitan datos del club para poder trabajar.");
        }
        this.club = club;
    }

    public Map<String, Integer> resultadosEquipo(Equipo equipo) {
        return resultadosEquipo(equipo, null, TipoPartido.TODOS, null, null);
    }

    public Map<String, Integer> resultadosEquipo(Equipo equipo, Socio jugador, TipoPartido tipo,
            LocalDate desde, LocalDate hasta) {
        Map<String, Integer> resultados = new LinkedHashMap<>();
        resultados.put(VICTORIAS, 0);
        resultados.put(DERROTAS, 0);
        resultados.put(EMPATES, 0);
        if (equipo == null) {
            return resultados;
        }
        for (Partido partido : club.getPartidos()) {
            if (!partido.participa(equipo) || !pasaFiltros(partido, tipo, desde, hasta)) {
                continue;
            }
            if (jugador != null && !jugo(partido, jugador)) {
                continue;
            }
            int aFavor = partido.golesDe(equipo);
            int enContra = partido.golesContra(equipo);
            if (aFavor > enContra) {
                resultados.merge(VICTORIAS, 1, Integer::sum);
            } else if (aFavor < enContra) {
                resultados.merge(DERROTAS, 1, Integer::sum);
            } else {
                resultados.merge(EMPATES, 1, Integer::sum);
            }
        }
        return resultados;
    }

    private boolean pasaFiltros(Partido partido, TipoPartido tipo, LocalDate desde, LocalDate hasta) {
        if (tipo == TipoPartido.INTERNO && !(partido instanceof PartidoInterno)) {
            return false;
        }
        if (tipo == TipoPartido.COMPETENCIA && !(partido instanceof PartidoCompetencia)) {
            return false;
        }
        LocalDate fecha = LocalDate.parse(new java.text.SimpleDateFormat("yyyy-MM-dd").format(partido.getFecha()));
        return enRango(fecha, desde, hasta);
    }

    private boolean enRango(LocalDate fecha, LocalDate desde, LocalDate hasta) {
        return (desde == null || !fecha.isBefore(desde)) && (hasta == null || !fecha.isAfter(hasta));
    }

    private boolean jugo(Partido partido, Socio jugador) {
        for (EstadisticaPartido e : partido.getEstadisticas()) {
            if (e.getSocio().getLogin().equals(jugador.getLogin())) {
                return true;
            }
        }
        return false;
    }

    public List<Equipo> getEquipos() {
        return new ArrayList<>(club.getEquipos());
    }

    // BARRAS 
    public List<String> estadisticasDisponibles(Equipo equipo) {
        if (equipo == null) {
            return new ArrayList<>();
        }
        String deporte = DeporteConjunto.normalizar(equipo.getDeporte().getNombre());
        if (deporte.contains("futbol")) {
            return Arrays.asList(GOLES, ASISTENCIAS, AMARILLAS);
        }
        if (deporte.contains("baloncesto")) {
            return Arrays.asList(PUNTOS, REBOTES);
        }
        if (deporte.contains("voleibol")) {
            return Arrays.asList(ACES, BLOQUEOS);
        }
        return new ArrayList<>();
    }

     public Map<String, Integer> estadisticaPorJugador(Equipo equipo, String estadistica) {
        return estadisticaPorJugador(equipo, estadistica, null, TipoPartido.TODOS, null, null);
    }

    /** Total de la estadística por jugador, solo en los partidos que pasan los filtros. jugador != null: solo él. */
    public Map<String, Integer> estadisticaPorJugador(Equipo equipo, String estadistica, Socio jugador,
            TipoPartido tipo, LocalDate desde, LocalDate hasta) {
        Map<String, Integer> totales = new LinkedHashMap<>();
        if (equipo == null || estadistica == null) {
            return totales;
        }
        for (Socio s : equipo.getJugadores()) {
            if (jugador == null || s.getLogin().equals(jugador.getLogin())) {
                totales.put(s.getLogin(), 0);
            }
        }
        for (Partido partido : club.getPartidos()) {
            if (!partido.participa(equipo) || !pasaFiltros(partido, tipo, desde, hasta)) {
                continue;
            }
            for (EstadisticaPartido e : partido.getEstadisticas()) {
                String login = e.getSocio().getLogin();
                if (totales.containsKey(login)) {
                    totales.merge(login, valorDe(e, estadistica), Integer::sum);
                }
            }
        }
        return totales;
    }

    
    private int valorDe(EstadisticaPartido e, String estadistica) {
        if (e instanceof EstadisticaFutbol) {
            EstadisticaFutbol f = (EstadisticaFutbol) e;
            if (estadistica.equals(GOLES)) return f.getGoles();
            if (estadistica.equals(ASISTENCIAS)) return f.getAsistencias();
            if (estadistica.equals(AMARILLAS)) return f.getTarjetasAmarillas();
        } else if (e instanceof EstadisticaBaloncesto) {
            EstadisticaBaloncesto b = (EstadisticaBaloncesto) e;
            if (estadistica.equals(PUNTOS)) return b.getPuntos();
            if (estadistica.equals(REBOTES)) return b.getRebotes();
        } else if (e instanceof EstadisticaVoleibol) {
            EstadisticaVoleibol v = (EstadisticaVoleibol) e;
            if (estadistica.equals(ACES)) return v.getAces();
            if (estadistica.equals(BLOQUEOS)) return v.getBloques();
        }
        return 0;
    }

    //LINEAS 

    public Map<LocalDate, Double> asistenciaSemanalEquipo(Equipo equipo) {
        return asistenciaSemanalEquipo(equipo, null, null, null);
    }

    public Map<LocalDate, Double> asistenciaSemanalEquipo(Equipo equipo, Socio jugador, LocalDate desde, LocalDate hasta) {
        Map<LocalDate, int[]> conteo = new TreeMap<>();
        if (equipo == null) {
            return new TreeMap<>();
        }
        for (SesionesEntrenamiento sesion : club.getSesiones()) {
            LocalDate dia = sesion.getInicio().toLocalDate();
            if (!enRango(dia, desde, hasta)) {
                continue;
            }
            LocalDate semana = dia.with(DayOfWeek.MONDAY);
            for (Asistencia a : sesion.getAsistencias()) {
                if (!equipo.tieneJugador(a.getSocio())) {
                    continue;
                }
                if (jugador != null && !a.getSocio().getLogin().equals(jugador.getLogin())) {
                    continue;
                }
                int[] c = conteo.computeIfAbsent(semana, k -> new int[2]);
                c[1]++;
                   if (a.estuvoPresente()){
                    c[0]++;
                }
            }
        }
        Map<LocalDate, Double> porcentajes = new TreeMap<>();
        for (Map.Entry<LocalDate, int[]> e : conteo.entrySet()) {
            porcentajes.put(e.getKey(), 100.0 * e.getValue()[0] / e.getValue()[1]);
        }
        return porcentajes;
    }


// codigo para hacer el analisis de asistencia con rendimiento 

public Map<String, double[]> asistenciaVsRendimiento(Equipo equipo, String estadistica, TipoPartido tipo) {
    Map<String, double[]> datos = new LinkedHashMap<>();
    if (equipo == null || estadistica == null) return datos;

    for (Socio jugador : equipo.getJugadores()) {
        int registradas = 0, asistidas = 0, partidos = 0, total = 0;

        for (SesionesEntrenamiento sesion : club.getSesiones()) {
            for (Asistencia a : sesion.getAsistencias()) {
                if (a.getSocio().getLogin().equals(jugador.getLogin())) {
                    registradas++;
                   if (a.estuvoPresente()){
                    asistidas++;
                   }
                }
            }
        }
        for (Partido p : club.getPartidos()) {
            if (!p.participa(equipo)) continue;
            if (tipo == TipoPartido.INTERNO && !(p instanceof PartidoInterno)) continue;
            if (tipo == TipoPartido.COMPETENCIA && !(p instanceof PartidoCompetencia)) continue;
            for (EstadisticaPartido e : p.getEstadisticas()) {
                if (e.getSocio().getLogin().equals(jugador.getLogin())) {
                    partidos++;
                    total += valorDe(e, estadistica);
                }
            }
        }
        if (registradas > 0 && partidos > 0) {
            datos.put(jugador.getLogin(), new double[] {
                    100.0 * asistidas / registradas, (double) total / partidos });
        }
    }
    return datos;
}

    // RANKING 

    public List<DisciplinaIndividual> getDisciplinas() {
        return new ArrayList<>(club.getDisciplinas());
    }

    /** Socios inscritos en la disciplina (para el filtro de jugador). */
    public List<Socio> inscritosEn(DisciplinaIndividual disciplina) {
        List<Socio> socios = new ArrayList<>();
        if (disciplina != null) {
            for (InscripcionIndividual ins : disciplina.getInscripciones()) {
                socios.add(ins.getSocio());
            }
        }
        return socios;
    }

    
     // Puntaje ELO del jugador después de cada partido de práctica, en orden. La clave es una etiqueta
     
    public Map<String, Integer> evolucionRanking(Socio jugador, DisciplinaIndividual disciplina,
            LocalDate desde, LocalDate hasta) {
        Map<String, Integer> puntos = new LinkedHashMap<>();
        if (jugador == null || disciplina == null) {
            return puntos;
        }
        PuntajeRanking ranking;
        try {
            ranking = jugador.obtenerRanking(disciplina);
        } catch (ClubException e) {
            return puntos; // no está inscrito en esa disciplina
        }
        int n = 0;
        for (RegistroElo r : ranking.getHistorial()) {
            n++;
            if (enRango(r.getFecha(), desde, hasta)) {
                puntos.put(r.getFecha().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM")) + " (#" + n + ")",
                        r.getEloDespues());
            }
        }
        return puntos;
    }
}