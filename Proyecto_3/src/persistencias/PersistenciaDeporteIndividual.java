package persistencias;

import club.Club;
import DeporteIndividual.DisciplinaIndividual;
import DeporteIndividual.Instalacion;
import Excepciones.PersistenciaException;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import DeporteIndividual.Reserva;
import DeporteIndividual.InscripcionIndividual;
import Usuarios.Socio;
import DeporteIndividual.PuntajeRanking;
import DeporteIndividual.RegistroElo;
import DeporteIndividual.EstadisticaDisciplina;
import DeporteIndividual.EstadisticaTenisMesa;
import DeporteIndividual.EstadisticaTenisPadel;
import DeporteIndividual.PartidoPractica;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Lee disciplinas.txt (nombre;maxInstalacionesSimultaneas) e
 * instalaciones.txt (nombre;tipo;capacidad;techada;disciplina o -).
 */
public class PersistenciaDeporteIndividual {

    private static final String SEPARADOR = ";";

    public void cargarInstalaciones(Club club, String carpeta) throws IOException, PersistenciaException {
        cargarDisciplinas(club, carpeta + "/disciplinas.txt");
        cargarInstalacionesArchivo(club, carpeta + "/instalaciones.txt");
    }

    private void cargarDisciplinas(Club club, String ruta) throws IOException, PersistenciaException {
        try (BufferedReader reader = new BufferedReader(new FileReader(ruta))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] p = linea.split(SEPARADOR);
                try {
                    club.agregarDisciplina(new DisciplinaIndividual(p[0].trim(),
                            Integer.parseInt(p[1].trim())));
                } catch (RuntimeException ex) {
                    throw new PersistenciaException("Disciplina inválida en \"" + linea + "\": " + ex.getMessage());
                }
            }
        }
    }

    private void cargarInstalacionesArchivo(Club club, String ruta) throws IOException, PersistenciaException {
        try (BufferedReader reader = new BufferedReader(new FileReader(ruta))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] p = linea.split(SEPARADOR);
                try {
                    Instalacion instalacion = new Instalacion(p[0].trim(), p[1].trim(),
                            Integer.parseInt(p[2].trim()), Boolean.parseBoolean(p[3].trim()));
                    club.agregarInstalacion(instalacion);

                    if (p.length > 4 && !p[4].trim().equals("-")) {
                        DisciplinaIndividual d = club.buscarDisciplina(p[4].trim());
                        if (d == null) {
                            throw new PersistenciaException("La instalación " + p[0].trim()
                                    + " usa una disciplina que no existe: " + p[4].trim());
                        }
                        d.agregarInstalacion(instalacion);
                    }
                } catch (PersistenciaException ex) {
                    throw ex;
                } catch (RuntimeException ex) {
                    throw new PersistenciaException("Instalación inválida en \"" + linea + "\": " + ex.getMessage());
                }
            }
        }
    }

    public void cargarInscripciones(Club club, String carpeta) throws IOException, PersistenciaException {
        File archivo = new File(carpeta + "/inscripciones.txt");
        if (!archivo.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] p = linea.split(SEPARADOR);
                try {
                    Socio socio = club.buscarSocio(p[0].trim());
                    DisciplinaIndividual d = club.buscarDisciplina(p[1].trim());
                    if (socio == null || d == null) {
                        throw new PersistenciaException("Inscripción con socio o disciplina inexistente: " + linea);
                    }
                    socio.inscribirseEnDisciplina(d, p[2].trim());
                    socio.obtenerRanking(d).restaurarElo(Integer.parseInt(p[3].trim()));
                } catch (PersistenciaException ex) {
                    throw ex;
                } catch (RuntimeException ex) {
                    throw new PersistenciaException("Inscripción inválida en \"" + linea + "\": " + ex.getMessage());
                }
            } 
        } 
        cargarHistorialElo(club, carpeta);
    }

    public void guardarInscripciones(Club club, String carpeta) throws IOException, PersistenciaException {
        try (PrintWriter escritor = new PrintWriter(new FileWriter(carpeta + "/inscripciones.txt"))) {
            escritor.println("# loginSocio;disciplina;nivel(PRINCIPIANTE/INTERMEDIO/AVANZADO);elo");
            for (Socio s : club.getSocios()) {
                for (InscripcionIndividual ins : s.getInscripciones()) {
                    int elo = s.obtenerRanking(ins.getDisciplina()).getElo();
                    escritor.println(s.getLogin() + SEPARADOR + ins.getDisciplina().getNombre() + SEPARADOR
                            + ins.getNivel() + SEPARADOR + elo);
                }
            }
        }   try (PrintWriter escritor = new PrintWriter(new FileWriter(carpeta + "/historial_elo.txt"))) {
            escritor.println("# loginSocio;disciplina;fecha;gano(true/false);eloDespues");
            for (Socio s : club.getSocios()) {
                for (PuntajeRanking r : s.getRankings()) {
                    for (RegistroElo reg : r.getHistorial()) {
                        escritor.println(s.getLogin() + SEPARADOR + r.getDisciplina().getNombre() + SEPARADOR
                                + reg.getFecha() + SEPARADOR + reg.isGano() + SEPARADOR + reg.getEloDespues());
                    }
                }
            }
        }
    }
    

    // historial_elo.txt: loginSocio;disciplina;fecha;gano(true/false);eloDespues. Alimenta la gráfica de ranking. */
    private void cargarHistorialElo(Club club, String carpeta) throws IOException, PersistenciaException {
        File archivo = new File(carpeta + "/historial_elo.txt");
        if (!archivo.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] p = linea.split(SEPARADOR);
                try {
                    Socio socio = club.buscarSocio(p[0].trim());
                    DisciplinaIndividual d = club.buscarDisciplina(p[1].trim());
                    if (socio == null || d == null) {
                        throw new PersistenciaException("Historial ELO con socio o disciplina inexistente: " + linea);
                    }
                    socio.obtenerRanking(d).restaurarRegistro(new RegistroElo(java.time.LocalDate.parse(p[2].trim()),
                            Boolean.parseBoolean(p[3].trim()), Integer.parseInt(p[4].trim())));
                } catch (PersistenciaException ex) {
                    throw ex;
                } catch (RuntimeException ex) {
                    throw new PersistenciaException("Historial ELO inválido en \"" + linea + "\": " + ex.getMessage());
                }
            }
        }
    }

    public void cargarReservas(Club club, String carpeta) throws IOException, PersistenciaException {
        File archivo = new File(carpeta + "/reservas.txt");
        if (!archivo.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] p = linea.split(SEPARADOR);
                try {
                    Socio socio = club.buscarSocio(p[0].trim());
                    Instalacion inst = club.buscarInstalacion(p[1].trim());
                    if (socio == null || inst == null) {
                        throw new PersistenciaException("Reserva con socio o instalación inexistente: " + linea);
                    }
                    Reserva r = new Reserva(LocalDateTime.parse(p[2].trim()), LocalDateTime.parse(p[3].trim()),
                            Integer.parseInt(p[4].trim()), p[5].trim(), socio, inst);
                    socio.cargarReservaGuardada(r);
                } catch (PersistenciaException ex) {
                    throw ex;
                } catch (RuntimeException ex) {
                    throw new PersistenciaException("Reserva inválida en \"" + linea + "\": " + ex.getMessage());
                }
            }
        }
    }

    public void guardarReservas(Club club, String carpeta) throws IOException, PersistenciaException {
        try (PrintWriter escritor = new PrintWriter(new FileWriter(carpeta + "/reservas.txt"))) {
            escritor.println("# loginSocio;instalacion;inicio(AAAA-MM-DDTHH:mm);fin;numeroJugadores;modalidad");
            for (Socio s : club.getSocios()) {
                for (Reserva r : s.getReservas()) {
                    escritor.println(s.getLogin() + SEPARADOR + r.getInstalacion().getNombre() + SEPARADOR
                            + r.getInicio() + SEPARADOR + r.getFin() + SEPARADOR
                            + r.getNumeroJugadores() + SEPARADOR + r.getModalidad());
                }
            }
        }
    }

        // ---------------------------------------------------------------
    // Partidos de práctica (practicas.txt)
    // id;disciplina;jugador1;jugador2;fecha;jugado;sets1;games1;aces1;errores1;sets2;games2;aces2;errores2
    // En tenis de mesa "games" son los puntos totales y aces/errores van en 0.
    // ---------------------------------------------------------------

    public void cargarPracticas(Club club, String carpeta) throws IOException, PersistenciaException {
        File archivo = new File(carpeta + "/practicas.txt");
        if (!archivo.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] p = linea.split(SEPARADOR);
                try {
                    DisciplinaIndividual d = club.buscarDisciplina(p[1].trim());
                    Socio a = club.buscarSocio(p[2].trim());
                    Socio b = club.buscarSocio(p[3].trim());
                    if (d == null || a == null || b == null) {
                        throw new PersistenciaException("Práctica con disciplina o jugador inexistente: " + linea);
                    }
                    PartidoPractica partido = new PartidoPractica(d, a, b, java.time.LocalDate.parse(p[4].trim()));
                    if (Boolean.parseBoolean(p[5].trim())) {
                        partido.agregarEstadistica(estadisticaPractica(partido, a, p, 6));
                        partido.agregarEstadistica(estadisticaPractica(partido, b, p, 10));
                        partido.restaurarComoJugado();
                    }
                    a.cargarPartidoPractica(partido);
                    b.cargarPartidoPractica(partido);
                } catch (PersistenciaException ex) {
                    throw ex;
                } catch (RuntimeException ex) {
                    throw new PersistenciaException("Práctica inválida en \"" + linea + "\": " + ex.getMessage());
                }
            }
        }
    }

    private EstadisticaDisciplina estadisticaPractica(PartidoPractica partido, Socio jugador, String[] p, int i) {
        int sets = Integer.parseInt(p[i].trim());
        int games = Integer.parseInt(p[i + 1].trim());
        if (partido.esTenisDeMesa()) {
            return new EstadisticaTenisMesa(jugador, sets, games);
        }
        return new EstadisticaTenisPadel(jugador, sets, games, Integer.parseInt(p[i + 2].trim()),
                Integer.parseInt(p[i + 3].trim()));
    }

    public void guardarPracticas(Club club, String carpeta) throws IOException, PersistenciaException {
        java.util.Set<PartidoPractica> guardadas = new java.util.HashSet<>(); // cada práctica está en 2 socios
        try (PrintWriter escritor = new PrintWriter(new FileWriter(carpeta + "/practicas.txt"))) {
            escritor.println("# id;disciplina;jugador1;jugador2;fecha;jugado;sets1;games1;aces1;errores1;"
                    + "sets2;games2;aces2;errores2");
            int id = 0;
            for (Socio s : club.getSocios()) {
                for (PartidoPractica partido : s.getPartidosPractica()) {
                    if (!guardadas.add(partido)) {
                        continue;
                    }
                    id++;
                    Socio a = partido.getJugadores().get(0);
                    Socio b = partido.getJugadores().get(1);
                    escritor.println(id + SEPARADOR + partido.getDisciplina().getNombre() + SEPARADOR + a.getLogin()
                            + SEPARADOR + b.getLogin() + SEPARADOR + partido.getFecha() + SEPARADOR + partido.isJugado()
                            + SEPARADOR + datosPractica(partido, a) + SEPARADOR + datosPractica(partido, b));
                }
            }
        }
    }

    // sets;games;aces;errores" del jugador (0;0;0;0 si el partido aún no tiene resultado)
    private String datosPractica(PartidoPractica partido, Socio jugador) {
        for (EstadisticaDisciplina e : partido.getEstadisticas()) {
            if (e.getJugador() == jugador) {
                if (e instanceof EstadisticaTenisPadel) {
                    EstadisticaTenisPadel t = (EstadisticaTenisPadel) e;
                    return t.getSets() + SEPARADOR + t.getGames() + SEPARADOR + t.getAces() + SEPARADOR
                            + t.getErroresNoForzados();
                }
                EstadisticaTenisMesa m = (EstadisticaTenisMesa) e;
                return m.getSets() + SEPARADOR + m.getPuntosTotales() + SEPARADOR + 0 + SEPARADOR + 0;
            }
        }
        return "0;0;0;0";
    }
}