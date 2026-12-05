package persistencias;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import Competencias.Competencia;
import Competencias.EquipoExterno;
import Competencias.InscripcionCompetencia;
import Competencias.ResultadoExterno;
import DeporteConjunto.Categoria;
import DeporteConjunto.DeporteConjunto;
import DeporteConjunto.Equipo;
import Excepciones.PersistenciaException;
import Usuarios.Socio;
import club.Club;

/**
 * Competencias externas. Se cargan después de los equipos y antes de los partidos,
 * porque los partidos de competencia necesitan la competencia, su rival y la inscripción.
 *
 * competencias.txt              nombre;entidad;temporada;deporte;categoria;formato;minimoNomina
 * rivales_competencia.txt       competencia;equipoRival;institucion
 * inscripciones_competencia.txt competencia;equipo;login1,login2,...
 * resultados_competencia.txt    competencia;rivalLocal;rivalVisitante;golesLocal;golesVisitante
 */
public class PersistenciaCompetencias {

    private static final String SEPARADOR = ";";

    public void cargarCompetencias(Club club, String carpeta) throws IOException, PersistenciaException {
        try {
            leerCompetencias(club, carpeta);
            leerRivales(club, carpeta);
            leerInscripciones(club, carpeta);
            leerResultados(club, carpeta);
        } catch (RuntimeException ex) {
            throw new PersistenciaException("No se pudieron cargar las competencias: " + ex.getMessage());
        }
    }

    private void leerCompetencias(Club club, String carpeta) throws IOException, PersistenciaException {
        for (String[] c : leer(carpeta + "/competencias.txt")) {
            DeporteConjunto deporte = club.buscarDeporte(c[3].trim());
            Categoria categoria = club.buscarCategoria(c[4].trim());
            if (deporte == null || categoria == null) {
                throw new PersistenciaException("La competencia " + c[0] + " usa un deporte o categoría que no existe.");
            }
            club.agregarCompetencia(new Competencia(c[0].trim(), c[1].trim(), Integer.parseInt(c[2].trim()),
                    deporte, categoria, c[5].trim(), Integer.parseInt(c[6].trim())));
        }
    }

    private void leerRivales(Club club, String carpeta) throws IOException, PersistenciaException {
        for (String[] r : leer(carpeta + "/rivales_competencia.txt")) {
            competencia(club, r[0]).agregarRival(new EquipoExterno(r[1].trim(), r[2].trim()));
        }
    }

    private void leerInscripciones(Club club, String carpeta) throws IOException, PersistenciaException {
        for (String[] i : leer(carpeta + "/inscripciones_competencia.txt")) {
            Competencia competencia = competencia(club, i[0]);
            Equipo equipo = club.buscarEquipo(i[1].trim());
            if (equipo == null) {
                throw new PersistenciaException("Equipo inscrito que no existe: " + i[1]);
            }
            List<Socio> nomina = new ArrayList<>();
            for (String login : i[2].split(",")) {
                Socio s = club.buscarSocio(login.trim());
                if (s == null) {
                    throw new PersistenciaException("Jugador de nómina que no existe: " + login);
                }
                nomina.add(s);
            }
            competencia.restaurarInscripcion(equipo, nomina);
        }
    }

    private void leerResultados(Club club, String carpeta) throws IOException, PersistenciaException {
        for (String[] r : leer(carpeta + "/resultados_competencia.txt")) {
            Competencia competencia = competencia(club, r[0]);
            competencia.registrarResultadoExterno(rival(competencia, r[1]), rival(competencia, r[2]),
                    Integer.parseInt(r[3].trim()), Integer.parseInt(r[4].trim()));
        }
    }

    // Lo usa también PersistenciaPartidos para reconectar los partidos de competencia.
    static Competencia competencia(Club club, String nombre) throws PersistenciaException {
        Competencia c = club.buscarCompetencia(nombre.trim());
        if (c == null) {
            throw new PersistenciaException("Dato de una competencia que no existe: " + nombre);
        }
        return c;
    }

    static EquipoExterno rival(Competencia competencia, String nombre) throws PersistenciaException {
        EquipoExterno e = competencia.buscarRival(nombre.trim());
        if (e == null) {
            throw new PersistenciaException(nombre + " no es rival de " + competencia.getNombre());
        }
        return e;
    }

    public void guardarCompetencias(Club club, String carpeta) throws PersistenciaException {
        try (PrintWriter competencias = new PrintWriter(new FileWriter(carpeta + "/competencias.txt"));
                PrintWriter rivales = new PrintWriter(new FileWriter(carpeta + "/rivales_competencia.txt"));
                PrintWriter inscripciones = new PrintWriter(new FileWriter(carpeta + "/inscripciones_competencia.txt"));
                PrintWriter resultados = new PrintWriter(new FileWriter(carpeta + "/resultados_competencia.txt"))) {
            competencias.println("# nombre;entidad;temporada;deporte;categoria;formato(LIGA o GRUPOS_Y_ELIMINACION);minimoNomina");
            rivales.println("# competencia;equipoRival;institucion");
            inscripciones.println("# competencia;equipo;login1,login2,...");
            resultados.println("# competencia;rivalLocal;rivalVisitante;golesLocal;golesVisitante");
            for (Competencia c : club.getCompetencias()) {
                competencias.println(c.getNombre() + SEPARADOR + c.getEntidad() + SEPARADOR + c.getTemporada()
                        + SEPARADOR + c.getDeporte().getNombre() + SEPARADOR + c.getCategoria().getNombre()
                        + SEPARADOR + c.getFormatoJuego() + SEPARADOR + c.getMinimoNomina());
                for (EquipoExterno e : c.getEquiposParticipantes()) {
                    rivales.println(c.getNombre() + SEPARADOR + e.getNombre() + SEPARADOR + e.getClub());
                }
                for (InscripcionCompetencia i : c.getInscripciones()) {
                    List<String> logins = new ArrayList<>();
                    for (Socio s : i.getNomina()) {
                        logins.add(s.getLogin());
                    }
                    inscripciones.println(c.getNombre() + SEPARADOR + i.getEquipo().getNombre() + SEPARADOR
                            + String.join(",", logins));
                }
                for (ResultadoExterno r : c.getResultadosExternos()) {
                    resultados.println(c.getNombre() + SEPARADOR + r.getLocal().getNombre() + SEPARADOR
                            + r.getVisitante().getNombre() + SEPARADOR + r.getGolesLocal() + SEPARADOR
                            + r.getGolesVisitante());
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudieron guardar las competencias: " + e.getMessage());
        }
    }

    // Si el archivo todavía no existe (primera vez), no hay nada que cargar.
    private List<String[]> leer(String ruta) throws IOException {
        List<String[]> filas = new ArrayList<>();
        if (!new File(ruta).exists()) {
            return filas;
        }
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