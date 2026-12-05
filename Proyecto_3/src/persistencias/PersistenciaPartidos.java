package persistencias;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;

import DeporteConjunto.Equipo;
import Excepciones.PersistenciaException;
import Partidos.EstadisticaBaloncesto;
import Partidos.EstadisticaFutbol;
import Partidos.EstadisticaPartido;
import Partidos.EstadisticaVoleibol;
import Partidos.Partido;
import Partidos.PartidoInterno;
import Usuarios.Socio;
import club.Club;
import Partidos.PartidoCompetencia;
import Competencias.Competencia;
import Competencias.EquipoExterno;

/**
 * Lee partidos.txt, partido_jugadores.txt y estadisticas.txt (en ese orden)
 * y los carga en el Club. Son los datos que usan las gráficas del Proyecto 3.
 */
public class PersistenciaPartidos {

    private static final String SEPARADOR = ";";

    public void cargarPartidos(Club club, String carpeta) throws IOException, PersistenciaException {
        try {
            Map<String, Partido> partidosPorId = leerPartidos(club, carpeta);
            leerJugadores(club, carpeta, partidosPorId);
            leerEstadisticas(club, carpeta, partidosPorId);
        } catch (RuntimeException ex) {
            throw new PersistenciaException("No se pudieron cargar los partidos: " + ex.getMessage());
        }
    }

      private Map<String, Partido> leerPartidos(Club club, String carpeta) throws IOException, PersistenciaException {
        Map<String, Partido> partidosPorId = new HashMap<>();
        for (String[] p : leer(carpeta + "/partidos.txt")) {
            String id = p[0].trim();
            String tipo = p[1].trim().toUpperCase();
            Partido partido;
            if (tipo.equals("INTERNO")) {
                partido = partidoInterno(club, p);
            } else if (tipo.equals("COMPETENCIA")) {
                partido = partidoCompetencia(club, p);
            } else {
                throw new PersistenciaException("Tipo de partido desconocido: " + tipo + " (partido " + id + ")");
            }
            club.agregarPartido(partido);
            partidosPorId.put(id, partido);
        }
        return partidosPorId;
    }

    private Partido partidoInterno(Club club, String[] p) throws PersistenciaException {
        Equipo local = club.buscarEquipo(p[3].trim());
        Equipo visitante = club.buscarEquipo(p[4].trim());
        if (local == null || visitante == null) {
            throw new PersistenciaException("El partido " + p[0] + " usa un equipo que no existe.");
        }
        List<Equipo> equipos = new ArrayList<>();
        equipos.add(local);
        equipos.add(visitante);
        Partido partido = new PartidoInterno(aDate(p[2]), local.getDeporte(), equipos);
        partido.registrarMarcador(Integer.parseInt(p[5].trim()), Integer.parseInt(p[6].trim()));
        local.registrarPartidoJugado(partido);
        visitante.registrarPartidoJugado(partido);
        return partido;
    }

    private Partido partidoCompetencia(Club club, String[] p) throws PersistenciaException {
        Competencia competencia = PersistenciaCompetencias.competencia(club, p[7]);
        Equipo equipo = club.buscarEquipo(p[3].trim());
        if (equipo == null) {
            throw new PersistenciaException("El partido " + p[0] + " usa un equipo que no existe.");
        }
        EquipoExterno rival = PersistenciaCompetencias.rival(competencia, p[4]);
        boolean clubEsLocal = p[9].trim().equalsIgnoreCase("LOCAL");
        PartidoCompetencia partido = new PartidoCompetencia(aDate(p[2]), competencia, equipo, rival,
                p[8].trim(), clubEsLocal);
        partido.registrarMarcador(Integer.parseInt(p[5].trim()), Integer.parseInt(p[6].trim()));
        competencia.restaurarPartido(partido);
        return partido;
    }

    private void leerJugadores(Club club, String carpeta, Map<String, Partido> partidosPorId)
            throws IOException, PersistenciaException {
        for (String[] p : leer(carpeta + "/partido_jugadores.txt")) {
            Partido partido = partidosPorId.get(p[0].trim());
            Socio socio = club.buscarSocio(p[1].trim());
            if (partido == null || socio == null) {
                throw new PersistenciaException("Jugador de partido inválido: " + String.join(";", p));
            }
            partido.agregarParticipante(socio);
            socio.registrarPartido(partido);
        }
    }

    private void leerEstadisticas(Club club, String carpeta, Map<String, Partido> partidosPorId)
            throws IOException, PersistenciaException {
        for (String[] p : leer(carpeta + "/estadisticas.txt")) {
            Partido partido = partidosPorId.get(p[0].trim());
            Socio socio = club.buscarSocio(p[1].trim());
            if (partido == null || socio == null) {
                throw new PersistenciaException("Estadística inválida: " + String.join(";", p));
            }
            String deporte = p[2].trim().toUpperCase();
            EstadisticaPartido e;
            if (deporte.equals("FUTBOL")) {
                e = new EstadisticaFutbol(socio, entero(p[3]), entero(p[4]), entero(p[5]),
                        Boolean.parseBoolean(p[6].trim()), partido);
            } else if (deporte.equals("BALONCESTO")) {
                e = new EstadisticaBaloncesto(socio, partido, entero(p[3]), entero(p[4]));
            } else if (deporte.equals("VOLEIBOL")) {
                e = new EstadisticaVoleibol(socio, entero(p[3]), entero(p[4]), partido);
            } else {
                throw new PersistenciaException("Deporte desconocido en estadisticas.txt: " + deporte);
            }
            partido.agregarEstadistica(e);
        }
    }

    private int entero(String texto) {
        return Integer.parseInt(texto.trim());
    }

   
    private Date aDate(String texto) {
        LocalDate fecha = LocalDate.parse(texto.trim());
        return Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

   
    private List<String[]> leer(String ruta) throws IOException {
        List<String[]> filas = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(ruta))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (!linea.isEmpty() && !linea.startsWith("#")) {
                    filas.add(linea.split(SEPARADOR));
                }
            }
        }
        return filas;
    }

        
     
    // Guarda los partidos internos y de competencia con sus jugadores y estadísticas, en el orden en que se jugaron.
    public void guardarPartidos(Club club, String carpeta) throws IOException, PersistenciaException {
        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
        try (PrintWriter partidos = new PrintWriter(new FileWriter(carpeta + "/partidos.txt"));
                PrintWriter jugadores = new PrintWriter(new FileWriter(carpeta + "/partido_jugadores.txt"));
                PrintWriter estadisticas = new PrintWriter(new FileWriter(carpeta + "/estadisticas.txt"))) {
            partidos.println("# id;INTERNO;fecha(AAAA-MM-DD);equipoLocal;equipoVisitante;marcadorLocal;marcadorVisitante");
            partidos.println("# id;COMPETENCIA;fecha;equipoClub;rival;marcadorLocal;marcadorVisitante;competencia;escenario;LOCAL o VISITANTE");
            jugadores.println("# idPartido;loginSocio");
            estadisticas.println("# idPartido;loginSocio;FUTBOL;goles;asistencias;amarillas;roja | "
                    + "BALONCESTO;puntos;rebotes | VOLEIBOL;aces;bloqueos");
            int id = 0;
            for (Partido p : club.getPartidos()) {
                id++;
                String fecha = formato.format(p.getFecha());
                if (p instanceof PartidoInterno) {
                    List<Equipo> equipos = ((PartidoInterno) p).getEquiposParticipantes();
                    partidos.println(id + SEPARADOR + "INTERNO" + SEPARADOR + fecha + SEPARADOR + equipos.get(0).getNombre()
                            + SEPARADOR + equipos.get(1).getNombre() + SEPARADOR + p.getMarcadorLocal()
                            + SEPARADOR + p.getMarcadorVisitante());
                } else {
                    PartidoCompetencia pc = (PartidoCompetencia) p;
                    partidos.println(id + SEPARADOR + "COMPETENCIA" + SEPARADOR + fecha + SEPARADOR + pc.getEquipoClub().getNombre()
                            + SEPARADOR + pc.getEquipoExterno().getNombre() + SEPARADOR + p.getMarcadorLocal()
                            + SEPARADOR + p.getMarcadorVisitante() + SEPARADOR + pc.getCompetencia().getNombre()
                            + SEPARADOR + pc.getEscenario() + SEPARADOR + (pc.isClubEsLocal() ? "LOCAL" : "VISITANTE"));
                }
                for (Socio s : p.getParticipantes()) {
                    jugadores.println(id + SEPARADOR + s.getLogin());
                }
                for (EstadisticaPartido e : p.getEstadisticas()) {
                    estadisticas.println(id + SEPARADOR + e.getSocio().getLogin() + SEPARADOR + datosDe(e));
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudieron guardar los partidos: " + e.getMessage());
        }
    }

    private String datosDe(EstadisticaPartido e) throws PersistenciaException {
        if (e instanceof EstadisticaFutbol) {
            EstadisticaFutbol f = (EstadisticaFutbol) e;
            return "FUTBOL" + SEPARADOR + f.getGoles() + SEPARADOR + f.getAsistencias() + SEPARADOR
                    + f.getTarjetasAmarillas() + SEPARADOR + f.isTarjetasRojas();
        }
        if (e instanceof EstadisticaBaloncesto) {
            EstadisticaBaloncesto b = (EstadisticaBaloncesto) e;
            return "BALONCESTO" + SEPARADOR + b.getPuntos() + SEPARADOR + b.getRebotes();
        }
        if (e instanceof EstadisticaVoleibol) {
            EstadisticaVoleibol v = (EstadisticaVoleibol) e;
            return "VOLEIBOL" + SEPARADOR + v.getAces() + SEPARADOR + v.getBloques();
        }
        throw new PersistenciaException("Tipo de estadística desconocido: " + e.getClass().getSimpleName());
    }
}