package Usuarios;

import java.time.ZoneId;
import java.util.Date;

import DeporteConjunto.ComposicionEquipo;
import DeporteConjunto.DeporteConjunto;
import DeporteConjunto.Equipo;
import Partidos.EstadisticaBaloncesto;
import Partidos.EstadisticaVoleibol;
import Partidos.PartidoInterno;
import DeporteIndividual.Instalacion;
import Entrenamiento.Asistencia;
import Entrenamiento.SesionesEntrenamiento;
import Partidos.Partido;
import Partidos.EstadisticaPartido;
import Partidos.EstadisticaFutbol;
import Partidos.PartidoCompetencia;
import Competencias.Competencia;
import Competencias.EquipoExterno;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


import Excepciones.ClubException;

public class Entrenador extends Empleado {
	
	private final List<SesionesEntrenamiento> sesiones;

	public Entrenador(String login, String contraseña, String codigoDescuento) throws ClubException {
		super(login, contraseña, codigoDescuento);
		this.sesiones = new ArrayList<>();
		
	}
	public SesionesEntrenamiento programarSesion(LocalDate fecha, LocalTime hora, int duracion, Instalacion insta)
            throws ClubException {
        SesionesEntrenamiento sesion = new SesionesEntrenamiento(fecha, hora, duracion, this, insta);
        if (!sesion.disponibleIns(sesion.getInicio(), sesion.getFin())) {
            throw new ClubException("La instalación " + insta.getNombre()
                    + " ya está ocupada en ese horario. ¿Probamos con otra hora u otra instalación?");
        }
        for (SesionesEntrenamiento otra : sesiones) {
            if (otra.getInicio().isBefore(sesion.getFin()) && sesion.getInicio().isBefore(otra.getFin())) {
                throw new ClubException("Ya tienes otra sesión programada que se cruza con ese horario.");
            }
        }
        insta.bloquear(sesion.getInicio(), sesion.getFin());
        sesiones.add(sesion);
        return sesion;
    }

    public Asistencia registrarAsistencia(SesionesEntrenamiento sesion, Socio jugador, String estado)
            throws ClubException {
        verificarSesionPropia(sesion);
        return sesion.registrarAsistencia(jugador, estado);
    }

    public Asistencia registrarEvaluacion(SesionesEntrenamiento sesion, Socio jugador, int nota, String comentario)
            throws ClubException {
        verificarSesionPropia(sesion);
        Asistencia asistencia = sesion.getAsistencia(jugador);
        if (asistencia == null) {
            throw new ClubException("Primero registra la asistencia de " + nombreDe(jugador)
                    + " para poder evaluar su desempeño.");
        }
        asistencia.asignarEvaluacion(nota, comentario);
        return asistencia;
    }

    public void registrarTarjeta(Partido p, Socio jugador, String tipo) throws ClubException {
        if (p == null || jugador == null) {
            throw new ClubException("Necesitamos el partido y el jugador para registrar la tarjeta.");
        }
        if (!p.getDeporte().esFutbol()) {
        throw new ClubException("Las tarjetas solo se registran en partidos de fútbol.");
        }
        if (tipo == null) {
            throw new ClubException("Indica si la tarjeta es AMARILLA o ROJA.");
        }
        EstadisticaPartido e = p.obtenerEstadistica(jugador);
        EstadisticaFutbol futbol;
        if (e == null) {
            futbol = new EstadisticaFutbol(jugador, 0, 0, 0, false, p);
            p.agregarEstadistica(futbol);
        } 
        else {
            futbol = (EstadisticaFutbol) e;
        }
        String t = tipo.trim().toUpperCase();
        if (t.equals("AMARILLA")) {
            futbol.registrarAmarilla();
        } 
        else if (t.equals("ROJA")) {
            futbol.registrarRoja();
        } 
        else {
            throw new ClubException("El tipo de tarjeta debe ser AMARILLA o ROJA.");
        }
    }

    private void verificarSesionPropia(SesionesEntrenamiento sesion) throws ClubException {
        if (sesion == null || !sesiones.contains(sesion)) {
            throw new ClubException("Esa sesión no está entre tus sesiones programadas.");
        }
    }

    private String nombreDe(Socio s) {
        return s == null ? "el jugador" : s.getLogin();
    }



    public PartidoInterno registrarPartidoInterno(Equipo local, Equipo visitante, LocalDate fecha,
            int marcadorLocal, int marcadorVisitante) throws ClubException {
        if (local == null || visitante == null) {
            throw new ClubException("Elige el equipo local y el visitante.");
        }
        if (local == visitante) {
            throw new ClubException("Un equipo no puede jugar contra sí mismo.");
        }
        if (!local.getDeporte().equals(visitante.getDeporte())
                || !local.getCategoria().getNombre().equals(visitante.getCategoria().getNombre())) {
            throw new ClubException("Los dos equipos deben ser del mismo deporte y de la misma categoría.");
        }
        if (fecha == null) {
            throw new ClubException("Indica la fecha del partido.");
        }
        int minimo = local.getDeporte().getNumeroMinimoJugadores();
        for (Equipo e : new Equipo[] { local, visitante }) {
            if (!e.cumpleMinimoJugadores()) {
                throw new ClubException("El partido no puede jugarse: " + e.getNombre() + " tiene "
                        + e.contarHabilitados() + " jugadores habilitados y el mínimo en "
                        + e.getDeporte().getNombre() + " es " + minimo + ".");
            }
        }
        List<Equipo> equipos = new ArrayList<>();
        equipos.add(local);
        equipos.add(visitante);
        PartidoInterno partido = new PartidoInterno(
                Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant()),
                local.getDeporte(), equipos);
        partido.registrarMarcador(marcadorLocal, marcadorVisitante);

        for (Equipo e : equipos) {
            for (ComposicionEquipo c : e.getComposicion()) {
                if (c.estaHabilitado()) {
                    partido.agregarParticipante(c.getJugador());
                }
            }
        }
        for (Socio s : partido.getParticipantes()) {
            s.registrarPartido(partido);
        }
        local.registrarPartidoJugado(partido);
        visitante.registrarPartidoJugado(partido);
        return partido;
    }

    // EC-1 partido oficial contra otra institución. Solo juegan los de la nómina que estén habilitados.
    public PartidoCompetencia registrarPartidoCompetencia(Competencia competencia, Equipo equipo, EquipoExterno rival,
            LocalDate fecha, String escenario, boolean clubEsLocal, int golesClub, int golesRival,
            List<Socio> alineacion) throws ClubException {
        if (competencia == null) {
            throw new ClubException("Selecciona la competencia.");
        }
        if (fecha == null) {
            throw new ClubException("Indica la fecha del partido.");
        }
        PartidoCompetencia partido = new PartidoCompetencia(
                Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant()),
                competencia, equipo, rival, escenario, clubEsLocal);
        partido.registrarMarcadorClub(golesClub, golesRival);
        competencia.registrarPartido(partido, alineacion);
        return partido;
    }

    public void registrarEstadistica(Partido p, Socio jugador, int valor1, int valor2) throws ClubException {
        if (p == null || jugador == null) {
            throw new ClubException("Elige el partido y el jugador.");
        }
        if (!p.getParticipantes().contains(jugador)) {
            throw new ClubException(jugador.getLogin() + " no jugó ese partido.");
        }
        if (valor1 < 0 || valor2 < 0) {
            throw new ClubException("Las estadísticas no pueden ser negativas.");
        }
        EstadisticaPartido actual = p.obtenerEstadistica(jugador);
        String deporte = DeporteConjunto.normalizar(p.getDeporte().getNombre());
        if (deporte.contains("futbol")) {
            if (actual instanceof EstadisticaFutbol) {
                ((EstadisticaFutbol) actual).setGoles(valor1);
                ((EstadisticaFutbol) actual).setAsistencias(valor2);
            } else {
                p.agregarEstadistica(new EstadisticaFutbol(jugador, valor1, valor2, 0, false, p));
            }
        } else if (deporte.contains("baloncesto")) {
            if (actual instanceof EstadisticaBaloncesto) {
                ((EstadisticaBaloncesto) actual).setPuntos(valor1);
                ((EstadisticaBaloncesto) actual).setRebotes(valor2);
            } else {
                p.agregarEstadistica(new EstadisticaBaloncesto(jugador, p, valor1, valor2));
            }
        } else if (deporte.contains("voleibol")) {
            if (actual instanceof EstadisticaVoleibol) {
                ((EstadisticaVoleibol) actual).setAces(valor1);
                ((EstadisticaVoleibol) actual).setBloques(valor2);
            } else {
                p.agregarEstadistica(new EstadisticaVoleibol(jugador, valor1, valor2, p));
            }
        } else {
            throw new ClubException("No reconocemos el deporte del partido.");
        }
    }

    public List<SesionesEntrenamiento> getSesiones() {
        return Collections.unmodifiableList(sesiones);
    }
}
	


