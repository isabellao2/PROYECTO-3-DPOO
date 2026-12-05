package Competencias;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import DeporteConjunto.Categoria;
import DeporteConjunto.ComposicionEquipo;
import DeporteConjunto.DeporteConjunto;
import DeporteConjunto.Equipo;
import Excepciones.ClubException;
import Partidos.EstadisticaBaloncesto;
import Partidos.EstadisticaFutbol;
import Partidos.EstadisticaPartido;
import Partidos.EstadisticaVoleibol;
import Partidos.PartidoCompetencia;
import Usuarios.Socio;
public class Competencia {

	public static final String LIGA = "LIGA";
	public static final String GRUPOS_Y_ELIMINACION = "GRUPOS_Y_ELIMINACION";

	private String nombre;
	private String entidad;
	private int temporada;
	private DeporteConjunto deporte;
	private Categoria categoria;
	private String formatoJuego;
	private int minimoNomina;
	private List<EquipoExterno> equiposParticipantes;
	private List<InscripcionCompetencia> inscripciones;
	private List<PartidoCompetencia> partidos;
	private List<ResultadoExterno> resultadosExternos;

	public Competencia(String nombre, String entidad, int temporada, DeporteConjunto deporte,
			Categoria categoria, String formatoJuego, int minimoNomina) {
		if (nombre == null || nombre.isBlank()) {
			throw new ClubException("La competencia necesita un nombre.");
		}
		if (entidad == null || entidad.isBlank()) {
			throw new ClubException("Falta la entidad que organiza la competencia.");
		}
		if (deporte == null || categoria == null) {
			throw new ClubException("La competencia necesita deporte y categoría.");
		}
		if (!LIGA.equals(formatoJuego) && !GRUPOS_Y_ELIMINACION.equals(formatoJuego)) {
			throw new ClubException("El formato debe ser LIGA o GRUPOS_Y_ELIMINACION.");
		}
		if (minimoNomina < deporte.getNumeroMinimoJugadores()) {
			throw new ClubException("La nómina mínima no puede ser menor a " + deporte.getNumeroMinimoJugadores()
					+ ", que es lo mínimo para jugar " + deporte.getNombre() + ".");
		}
		this.nombre = nombre.trim();
		this.entidad = entidad.trim();
		this.temporada = temporada;
		this.deporte = deporte;
		this.categoria = categoria;
		this.formatoJuego = formatoJuego;
		this.minimoNomina = minimoNomina;
		this.equiposParticipantes = new ArrayList<>();
		this.inscripciones = new ArrayList<>();
		this.partidos = new ArrayList<>();
		this.resultadosExternos = new ArrayList<>();
	}

	// Rivales de otras instituciones
	public void agregarRival(EquipoExterno rival) {
		if (rival == null) {
			throw new ClubException("El rival no puede ser vacío.");
		}
		for (EquipoExterno e : equiposParticipantes) {
			if (e.getNombre().equalsIgnoreCase(rival.getNombre())) {
				throw new ClubException(rival.getNombre() + " ya está en la competencia.");
			}
		}
		equiposParticipantes.add(rival);
	}

	public EquipoExterno buscarRival(String nombreRival) {
		for (EquipoExterno e : equiposParticipantes) {
			if (e.getNombre().equalsIgnoreCase(nombreRival)) {
				return e;
			}
		}
		return null;
	}

	// Inscripción de equipos del club

	public boolean esLiga() {
		return LIGA.equals(formatoJuego);
	}

	public boolean cumpleRequisitos(Equipo equipo, List<Socio> nomina) {
		try {
			validarRequisitos(equipo, nomina);
			return true;
		} catch (ClubException e) {
			return false;
		}
	}

	public void validarRequisitos(Equipo equipo, List<Socio> nomina) {
		if (equipo == null) {
			throw new ClubException("Selecciona un equipo.");
		}
		if (!equipo.getDeporte().equals(deporte)) {
			throw new ClubException(equipo.getNombre() + " es de " + equipo.getDeporte().getNombre()
					+ " y la competencia es de " + deporte.getNombre() + ".");
		}
		if (!equipo.getCategoria().getNombre().equals(categoria.getNombre())) {
			throw new ClubException("La competencia solo admite equipos " + categoria.getNombre()
					+ " y " + equipo.getNombre() + " es " + equipo.getCategoria().getNombre() + ".");
		}
		if (nomina == null || nomina.isEmpty()) {
			throw new ClubException("La nómina está vacía.");
		}
		int habilitados = 0;
		for (Socio s : nomina) {
			ComposicionEquipo c = equipo.getComposicion(s);
			if (c == null) {
				throw new ClubException(s.getLogin() + " no pertenece a " + equipo.getNombre() + ".");
			}
			if (c.estaHabilitado()) {
				habilitados++;
			}
		}
		if (habilitados < minimoNomina) {
			throw new ClubException("La nómina tiene " + habilitados + " jugadores habilitados y la competencia pide mínimo "
					+ minimoNomina + ".");
		}
	}

	public InscripcionCompetencia inscribirEquipo(Equipo equipo, List<Socio> nomina) {
		if (buscarInscripcion(equipo) != null) {
			throw new ClubException(equipo.getNombre() + " ya está inscrito en " + nombre + ".");
		}
		validarRequisitos(equipo, nomina);
		InscripcionCompetencia inscripcion = new InscripcionCompetencia(this, equipo, nomina);
		inscripciones.add(inscripcion);
		return inscripcion;
	}

	public InscripcionCompetencia buscarInscripcion(Equipo equipo) {
		for (InscripcionCompetencia i : inscripciones) {
			if (i.getEquipo() == equipo) {
				return i;
			}
		}
		return null;
	}

	// Partidos oficiales (EC-1)
	public void registrarPartido(PartidoCompetencia partido, List<Socio> alineacion) {
		if (partido == null || partido.getCompetencia() != this) {
			throw new ClubException("El partido no pertenece a " + nombre + ".");
		}
		InscripcionCompetencia inscripcion = buscarInscripcion(partido.getEquipoClub());
		if (inscripcion == null) {
			throw new ClubException(partido.getEquipoClub().getNombre() + " no está inscrito en " + nombre + ".");
		}
		if (!equiposParticipantes.contains(partido.getEquipoExterno())) {
			throw new ClubException(partido.getEquipoExterno().getNombre() + " no juega en " + nombre + ".");
		}
		if (alineacion == null || alineacion.isEmpty()) {
			throw new ClubException("Marca los jugadores que jugaron el partido.");
		}
		Set<Socio> sinRepetir = new LinkedHashSet<>(alineacion);
		for (Socio s : sinRepetir) {
			String motivo = inscripcion.motivoNoJuega(s);
			if (!motivo.isEmpty()) {
				throw new ClubException(s.getLogin() + " no puede jugar: " + motivo + ".");
			}
		}
		if (!deporte.cumpleMinimo(sinRepetir.size())) {
			throw new ClubException("El partido no puede jugarse con " + sinRepetir.size() + " jugadores. En "
					+ deporte.getNombre() + " el mínimo es " + deporte.getNumeroMinimoJugadores() + ".");
		}
		for (Socio s : sinRepetir) {
			partido.agregarParticipante(s);
			s.registrarPartido(partido);
		}
		partidos.add(partido);
		partido.getEquipoClub().registrarPartidoJugado(partido);
	}

		// Resultados entre dos rivales externos: no son partidos del club, pero cuentan para la tabla de la liga.
	public ResultadoExterno registrarResultadoExterno(EquipoExterno local, EquipoExterno visitante, int golesLocal,
			int golesVisitante) {
		if (local == null || visitante == null || local == visitante) {
			throw new ClubException("Elige dos rivales distintos.");
		}
		if (!equiposParticipantes.contains(local) || !equiposParticipantes.contains(visitante)) {
			throw new ClubException("Los dos equipos deben jugar en " + nombre + ".");
		}
		if (golesLocal < 0 || golesVisitante < 0) {
			throw new ClubException("El marcador no puede ser negativo.");
		}
		if (golesLocal == golesVisitante && !deporte.permiteEmpate()) {
			throw new ClubException("En " + deporte.getNombre() + " no hay empates.");
		}
		ResultadoExterno resultado = new ResultadoExterno(local, visitante, golesLocal, golesVisitante);
		resultadosExternos.add(resultado);
		return resultado;
	}

	// Tabla de posiciones (formato liga)

	public List<FilaPosicion> tablaPosiciones() {
		if (!esLiga()) {
			throw new ClubException(nombre + " se juega por grupos y eliminación; la tabla de liga no aplica.");
		}
		Map<Object, FilaPosicion> filas = new LinkedHashMap<>();
		for (InscripcionCompetencia i : inscripciones) {
			filas.put(i.getEquipo(), new FilaPosicion(i.getEquipo().getNombre() + " (Séneca)", true));
		}
		for (EquipoExterno e : equiposParticipantes) {
			filas.put(e, new FilaPosicion(e.getNombre(), false));
		}
		for (PartidoCompetencia p : partidos) {
			int club = p.golesClub();
			int rival = p.golesRival();
			filas.get(p.getEquipoClub()).sumar(club, rival, deporte.puntosPorResultado(club, rival));
			filas.get(p.getEquipoExterno()).sumar(rival, club, deporte.puntosPorResultado(rival, club));
		}
		for (ResultadoExterno r : resultadosExternos) {
			int gl = r.getGolesLocal();
			int gv = r.getGolesVisitante();
			filas.get(r.getLocal()).sumar(gl, gv, deporte.puntosPorResultado(gl, gv));
			filas.get(r.getVisitante()).sumar(gv, gl, deporte.puntosPorResultado(gv, gl));
		}
		List<FilaPosicion> tabla = new ArrayList<>(filas.values());
		tabla.sort(Comparator.comparingInt(FilaPosicion::getPuntos).reversed()
				.thenComparing(Comparator.comparingInt(FilaPosicion::getDiferencia).reversed())
				.thenComparing(Comparator.comparingInt(FilaPosicion::getAFavor).reversed())
				.thenComparing(FilaPosicion::getEquipo));
		return tabla;
	}

	// Goleadores: goles en fútbol, puntos en baloncesto y aces en voleibol, acumulados en toda la competencia.

	public String nombreEstadisticaPrincipal() {
		String n = DeporteConjunto.normalizar(deporte.getNombre());
		if (n.equals("baloncesto")) {
			return "Puntos";
		}
		if (n.equals("voleibol")) {
			return "Aces";
		}
		return "Goles";
	}

	public Map<Socio, Integer> goleadores() {
		Map<Socio, Integer> totales = new HashMap<>();
		for (PartidoCompetencia p : partidos) {
			for (EstadisticaPartido e : p.getEstadisticas()) {
				int valor = valorPrincipal(e);
				if (valor > 0) {
					totales.merge(e.getSocio(), valor, Integer::sum);
				}
			}
		}
		List<Map.Entry<Socio, Integer>> orden = new ArrayList<>(totales.entrySet());
		orden.sort((a, b) -> b.getValue() - a.getValue());
		Map<Socio, Integer> resultado = new LinkedHashMap<>();
		for (Map.Entry<Socio, Integer> entrada : orden) {
			resultado.put(entrada.getKey(), entrada.getValue());
		}
		return resultado;
	}

	private int valorPrincipal(EstadisticaPartido e) {
		if (e instanceof EstadisticaFutbol) {
			return ((EstadisticaFutbol) e).getGoles();
		}
		if (e instanceof EstadisticaBaloncesto) {
			return ((EstadisticaBaloncesto) e).getPuntos();
		}
		if (e instanceof EstadisticaVoleibol) {
			return ((EstadisticaVoleibol) e).getAces();
		}
		return 0;
	}

	public int partidosJugadosPor(Socio jugador) {
		int total = 0;
		for (PartidoCompetencia p : partidos) {
			if (p.getParticipantes().contains(jugador)) {
				total++;
			}
		}
		return total;
	}

	public InscripcionCompetencia restaurarInscripcion(Equipo equipo, List<Socio> nomina) {
		InscripcionCompetencia inscripcion = new InscripcionCompetencia(this, equipo, nomina);
		inscripciones.add(inscripcion);
		return inscripcion;
	}

	public void restaurarPartido(PartidoCompetencia partido) {
		partidos.add(partido);
		partido.getEquipoClub().registrarPartidoJugado(partido);
	}

	// Getters
	public String getNombre() {
		return nombre;
	}

	public String getEntidad() {
		return entidad;
	}

	public int getTemporada() {
		return temporada;
	}

	public DeporteConjunto getDeporte() {
		return deporte;
	}

	public Categoria getCategoria() {
		return categoria;
	}

	public String getFormatoJuego() {
		return formatoJuego;
	}

	public int getMinimoNomina() {
		return minimoNomina;
	}

	public List<EquipoExterno> getEquiposParticipantes() {
		return Collections.unmodifiableList(equiposParticipantes);
	}

	public List<InscripcionCompetencia> getInscripciones() {
		return Collections.unmodifiableList(inscripciones);
	}

	public List<PartidoCompetencia> getPartidos() {
		return Collections.unmodifiableList(partidos);
	}

		public List<ResultadoExterno> getResultadosExternos() {
		return Collections.unmodifiableList(resultadosExternos);
	}

	@Override
	public String toString() {
		return nombre + " (" + entidad + ", " + temporada + ")";
	}
}
