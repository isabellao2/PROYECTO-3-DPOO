package persistencias;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import DeporteIndividual.Instalacion;
import Entrenamiento.SesionesEntrenamiento;
import Excepciones.PersistenciaException;
import Usuarios.Entrenador;
import Usuarios.Socio;
import Usuarios.Usuario;
import club.Club;

/**
 * Lee sesiones.txt, convocados.txt y asistencias.txt (en ese orden)
 * y los carga en el Club. Alimenta las gráficas de asistencia del Proyecto 3.
 */
public class PersistenciaEntrenamientos {

    private static final String SEPARADOR = ";";

    public void cargarEntrenamientos(Club club, String carpeta) throws IOException, PersistenciaException {
        try {
            Map<String, SesionesEntrenamiento> sesionesPorId = leerSesiones(club, carpeta);
            leerConvocados(club, carpeta, sesionesPorId);
            leerAsistencias(club, carpeta, sesionesPorId);
        } catch (RuntimeException ex) {
            throw new PersistenciaException("No se pudieron cargar los entrenamientos: " + ex.getMessage());
        }
    }

    private Map<String, SesionesEntrenamiento> leerSesiones(Club club, String carpeta)
            throws IOException, PersistenciaException {
        Map<String, SesionesEntrenamiento> sesionesPorId = new HashMap<>();
        for (String[] p : leer(carpeta + "/sesiones.txt")) {
            String id = p[0].trim();
            Usuario usuario = club.buscarUsuario(p[4].trim());
            Instalacion instalacion = club.buscarInstalacion(p[5].trim());
            if (!(usuario instanceof Entrenador)) {
                throw new PersistenciaException("La sesión " + id + " no tiene un entrenador válido.");
            }
            if (instalacion == null) {
                throw new PersistenciaException("La sesión " + id + " usa una instalación que no existe.");
            }
            Entrenador entrenador = (Entrenador) usuario;
            SesionesEntrenamiento sesion = entrenador.programarSesion(
                    LocalDate.parse(p[1].trim()),
                    LocalTime.parse(p[2].trim()),
                    Integer.parseInt(p[3].trim()),
                    instalacion);
            club.agregarSesion(sesion);
            sesionesPorId.put(id, sesion);
        }
        return sesionesPorId;
    }

    private void leerConvocados(Club club, String carpeta, Map<String, SesionesEntrenamiento> sesionesPorId)
            throws IOException, PersistenciaException {
        for (String[] p : leer(carpeta + "/convocados.txt")) {
            SesionesEntrenamiento sesion = sesionesPorId.get(p[0].trim());
            Socio socio = club.buscarSocio(p[1].trim());
            if (sesion == null || socio == null) {
                throw new PersistenciaException("Convocado inválido: " + String.join(";", p));
            }
            sesion.convocar(socio);
        }
    }

    private void leerAsistencias(Club club, String carpeta, Map<String, SesionesEntrenamiento> sesionesPorId)
            throws IOException, PersistenciaException {
        for (String[] p : leer(carpeta + "/asistencias.txt")) {
            SesionesEntrenamiento sesion = sesionesPorId.get(p[0].trim());
            Socio socio = club.buscarSocio(p[1].trim());
            if (sesion == null || socio == null) {
                throw new PersistenciaException("Asistencia inválida: " + String.join(";", p));
            }
            String estado = p[2].trim();
            int nota = (p.length > 3) ? Integer.parseInt(p[3].trim()) : -1;
            String comentario = (p.length > 4) ? p[4].trim() : "";

            if (nota >= 0 && !comentario.isEmpty()) {
                sesion.registrarAsistencia(socio, estado, nota, comentario);
            } else {
                sesion.registrarAsistencia(socio, estado);
            }
        }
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