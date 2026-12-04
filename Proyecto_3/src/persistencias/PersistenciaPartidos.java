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
            if (!tipo.equals("INTERNO")) {
                throw new PersistenciaException("Por ahora solo se cargan partidos INTERNO. Partido " + id);
            }
            Equipo local = club.buscarEquipo(p[3].trim());
            Equipo visitante = club.buscarEquipo(p[4].trim());
            if (local == null || visitante == null) {
                throw new PersistenciaException("El partido " + id + " usa un equipo que no existe.");
            }

            List<Equipo> equipos = new ArrayList<>();
            equipos.add(local);      
            equipos.add(visitante);  

            Partido partido = new PartidoInterno(aDate(p[2]), local.getDeporte(), equipos);
            partido.registrarMarcador(Integer.parseInt(p[5].trim()), Integer.parseInt(p[6].trim()));

            local.registrarPartidoJugado(partido);
            visitante.registrarPartidoJugado(partido);
            club.agregarPartido(partido);
            partidosPorId.put(id, partido);
        }
        return partidosPorId;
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
}