package persistencias;
 
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
 
import deporteconjunto.Equipo;
import excepciones.PersistenciaException;
import torneos.BonoDescuento;
import torneos.EncuentroTorneo;
import torneos.EstadoTorneo;
import torneos.PremiosTorneo;
import torneos.TipoPremio;
import usuarios.Socio;
import java.util.List;
import torneos.InscripcionTorneo;
import torneos.Modalidad;
import torneos.TipoCupo;
import torneos.TipoTorneo;
import torneos.Torneo;
import usuarios.Usuario;
import club.Club;

public class PersistenciaTorneos {
 
    private static final String ARCHIVO_TORNEOS = "torneos.txt";
    private static final String ARCHIVO_INSCRIPCIONES = "inscripciones_torneo.txt";
    private static final String ARCHIVO_ENCUENTROS = "encuentros_torneo.txt";
    private static final String ARCHIVO_PREMIOS = "premios_torneo.txt";
    private static final String ARCHIVO_RESULTADOS = "resultados_torneo.txt";
    private static final String ARCHIVO_HISTORIAL = "historial_torneo.txt";
    private static final String ARCHIVO_BONOS = "bonos.txt";
    private static final String SEPARADOR = ";";
    private static final String VACIO = "-";
 
    public void cargarTorneos(Club club, String carpeta) throws IOException, PersistenciaException {
        File torneos = new File(carpeta + "/" + ARCHIVO_TORNEOS);
        if (!torneos.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(torneos))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                String[] p = linea.split(SEPARADOR);
                try {
                       double valorBono = 0;
                    if (p.length > 9) {
                        valorBono = Double.parseDouble(p[9].trim());
                    }
                    Torneo t = new Torneo(p[0], TipoTorneo.valueOf(p[1].trim().toLowerCase()), Modalidad.valueOf(p[2].trim()),
                            p[3], p[4], Integer.parseInt(p[5].trim()), Double.parseDouble(p[6].trim()),
                            LocalDate.parse(p[7].trim()), valorBono);
                    t.restaurarEstado(EstadoTorneo.valueOf(p[8].trim()));
                    if (p.length > 10) {
                        t.restaurarLiberados(Boolean.parseBoolean(p[10].trim()));
                    }
                    club.agregarTorneo(t);
                } catch (RuntimeException e) {
                    throw new PersistenciaException("Torneo inválido en la línea \"" + linea + "\": " + e.getMessage());
                }
            }
        }
        cargarInscripciones(club, carpeta);
        cargarEncuentros(club, carpeta);
        cargarPremios(club, carpeta);
        cargarResultados(club, carpeta);
        cargarHistorial(club, carpeta);
        cargarBonos(club, carpeta);
    }

    /** Lee las líneas útiles de un archivo (sin comentarios ni vacías); si no existe, devuelve lista vacía. */
    private List<String[]> leer(String carpeta, String nombre, int limite) throws IOException {
        List<String[]> filas = new java.util.ArrayList<>();
        File archivo = new File(carpeta + "/" + nombre);
        if (!archivo.exists()) {
            return filas;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                filas.add(linea.split(SEPARADOR, limite));
            }
        }
        return filas;
    }

    private Torneo torneoDe(Club club, String nombre) throws PersistenciaException {
        Torneo t = club.buscarTorneo(nombre.trim());
        if (t == null) {
            throw new PersistenciaException("Dato de un torneo que no existe: " + nombre);
        }
        return t;
    }

    private InscripcionTorneo inscripcionPorNombre(Torneo t, String clave) throws PersistenciaException {
        for (InscripcionTorneo i : t.getInscripciones()) {
            if (i.getNombre().equals(clave.trim())) {
                return i;
            }
        }
        throw new PersistenciaException("Participante no inscrito en " + t.getNombre() + ": " + clave);
    }

    private void cargarEncuentros(Club club, String carpeta) throws IOException, PersistenciaException {
        for (String[] p : leer(carpeta, ARCHIVO_ENCUENTROS, -1)) {
            try {
                Torneo t = torneoDe(club, p[0]);
                EncuentroTorneo e = new EncuentroTorneo(Integer.parseInt(p[1].trim()),
                        inscripcionPorNombre(t, p[2]), inscripcionPorNombre(t, p[3]));
                if (Boolean.parseBoolean(p[4].trim())) {
                    e.registrar(Integer.parseInt(p[5].trim()), Integer.parseInt(p[6].trim()));
                }
                t.restaurarEncuentro(e);
            } catch (RuntimeException ex) {
                throw new PersistenciaException("Encuentro inválido en " + ARCHIVO_ENCUENTROS + ": " + ex.getMessage());
            }
        }
    }

    private void cargarPremios(Club club, String carpeta) throws IOException, PersistenciaException {
        for (String[] p : leer(carpeta, ARCHIVO_PREMIOS, -1)) {
            try {
                Torneo t = torneoDe(club, p[0]);
                Usuario u = club.buscarUsuario(p[1].trim());
                if (u == null) {
                    throw new PersistenciaException("Premio para un usuario que no existe: " + p[1]);
                }
                t.restaurarPremio(new PremiosTorneo(u, TipoPremio.valueOf(p[2].trim()), Double.parseDouble(p[3].trim())));
            } catch (IllegalArgumentException ex) {
                throw new PersistenciaException("Premio inválido en " + ARCHIVO_PREMIOS + ": " + ex.getMessage());
            }
        }
    }

    private void cargarResultados(Club club, String carpeta) throws IOException, PersistenciaException {
        for (String[] p : leer(carpeta, ARCHIVO_RESULTADOS, -1)) {
            Torneo t = torneoDe(club, p[0]);
            Usuario u = VACIO.equals(p[1].trim()) ? null : club.buscarUsuario(p[1].trim());
            Equipo e = VACIO.equals(p[2].trim()) ? null : club.buscarEquipo(p[2].trim());
            t.restaurarGanador(u, e);
        }
    }

    private void cargarHistorial(Club club, String carpeta) throws IOException, PersistenciaException {
        for (String[] p : leer(carpeta, ARCHIVO_HISTORIAL, 2)) {
            torneoDe(club, p[0]).registrarEncuentro(p[1]);
        }
    }

    private void cargarBonos(Club club, String carpeta) throws IOException, PersistenciaException {
        for (String[] p : leer(carpeta, ARCHIVO_BONOS, -1)) {
            Usuario u = club.buscarUsuario(p[0].trim());
            if (!(u instanceof Socio)) {
                throw new PersistenciaException("Bono de un socio que no existe: " + p[0]);
            }
            BonoDescuento bono = new BonoDescuento(Double.parseDouble(p[1].trim()), p[2].trim());
            if (Boolean.parseBoolean(p[3].trim())) {
                bono.usarBono();
            }
            ((Socio) u).agregarBonoDescuento(bono);
        }
    }
 
    private void cargarInscripciones(Club club, String carpeta) throws IOException, PersistenciaException {
        File archivo = new File(carpeta + "/" + ARCHIVO_INSCRIPCIONES);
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
                Torneo torneo = club.buscarTorneo(p[0].trim());
                if (torneo == null) {
                    throw new PersistenciaException("Inscripción de un torneo que no existe: " + p[0]);
                }
                try {
                    Usuario participante = VACIO.equals(p[1].trim()) ? null : club.buscarUsuario(p[1].trim());
                    Usuario pareja = VACIO.equals(p[2].trim()) ? null : club.buscarUsuario(p[2].trim());
                    Equipo equipo = VACIO.equals(p[3].trim()) ? null : club.buscarEquipo(p[3].trim());
                    if (participante == null && equipo == null) {
                        throw new PersistenciaException("Inscripción sin jugador ni equipo existente: " + linea);
                    }
                    torneo.restaurarInscripcion(new InscripcionTorneo(participante, pareja, equipo,
                            TipoCupo.valueOf(p[4].trim().toLowerCase()), Double.parseDouble(p[5].trim())));
                } catch (IllegalArgumentException e) {
                    throw new PersistenciaException("Inscripción inválida en la línea \"" + linea + "\": " + e.getMessage());
                }
            }
        }
    }
 
    public void guardarTorneos(Club club, String carpeta) throws IOException, PersistenciaException {
        try (PrintWriter torneos = new PrintWriter(new FileWriter(carpeta + "/" + ARCHIVO_TORNEOS));
                PrintWriter inscripciones = new PrintWriter(new FileWriter(carpeta + "/" + ARCHIVO_INSCRIPCIONES))) {
            torneos.println("# nombre;tipo;modalidad;deporte;categoria;cupos;tarifa;fecha;estado;valorBono;cuposPreferencialesLiberados");
            inscripciones.println("# torneo;participante;pareja;equipo;tipoCupo;tarifaPagada ( - si no aplica)");
            for (Torneo t : club.getTorneos()) {
                torneos.println(t.getNombre() + SEPARADOR + t.getTipo() + SEPARADOR + t.getModalidad() + SEPARADOR
                        + t.getDeporte() + SEPARADOR + t.getCategoria() + SEPARADOR + t.getCupos() + SEPARADOR
                        + t.getTarifa() + SEPARADOR + t.getFecha() + SEPARADOR + t.getEstado() + SEPARADOR + t.getValorBono() + SEPARADOR + t.isPreferencialLiberados());
                for (InscripcionTorneo i : t.getInscripciones()) {
                    inscripciones.println(t.getNombre() + SEPARADOR
                            + (i.getParticipante() == null ? VACIO : i.getParticipante().getLogin()) + SEPARADOR
                            + (i.getCompañero() == null ? VACIO : i.getCompañero().getLogin()) + SEPARADOR
                            + (i.getEquipo() == null ? VACIO : i.getEquipo().getNombre()) + SEPARADOR
                            + i.getTipoCupo() + SEPARADOR + i.getTarifaPagada());
                }
            }
        }
        guardarExtras(club, carpeta);
    }

    private void guardarExtras(Club club, String carpeta) throws IOException {
        try (PrintWriter enc = new PrintWriter(new FileWriter(carpeta + "/" + ARCHIVO_ENCUENTROS));
                PrintWriter pre = new PrintWriter(new FileWriter(carpeta + "/" + ARCHIVO_PREMIOS));
                PrintWriter res = new PrintWriter(new FileWriter(carpeta + "/" + ARCHIVO_RESULTADOS));
                PrintWriter his = new PrintWriter(new FileWriter(carpeta + "/" + ARCHIVO_HISTORIAL));
                PrintWriter bon = new PrintWriter(new FileWriter(carpeta + "/" + ARCHIVO_BONOS))) {
            enc.println("# torneo;numero;participante1;participante2;jugado;puntos1;puntos2");
            pre.println("# torneo;usuario;tipo;valor");
            res.println("# torneo;ganador ( - si no aplica);equipoGanador ( - si no aplica)");
            his.println("# torneo;texto del historial");
            bon.println("# socio;valor;torneoOrigen;usado");
            for (Torneo t : club.getTorneos()) {
                for (EncuentroTorneo e : t.getEncuentros()) {
                    enc.println(t.getNombre() + SEPARADOR + e.getNumero() + SEPARADOR + e.getuno().getNombre() + SEPARADOR
                            + e.getdos().getNombre() + SEPARADOR + e.isJugado() + SEPARADOR + e.getPuntos1() + SEPARADOR
                            + e.getPuntos2());
                }
                for (PremiosTorneo p : t.getPremios()) {
                    pre.println(t.getNombre() + SEPARADOR + p.getGanador().getLogin() + SEPARADOR + p.getTipo() + SEPARADOR
                            + p.getValor());
                }
                if (t.getGanador() != null || t.getEquipoGanador() != null) {
                    res.println(t.getNombre() + SEPARADOR + (t.getGanador() == null ? VACIO : t.getGanador().getLogin())
                            + SEPARADOR + (t.getEquipoGanador() == null ? VACIO : t.getEquipoGanador().getNombre()));
                }
                for (String linea : t.getHistorialEncuentros()) {
                    his.println(t.getNombre() + SEPARADOR + linea);
                }
            }
            for (Socio s : club.getSocios()) {
                for (BonoDescuento b : s.getBonosDisponibles()) {
                    bon.println(s.getLogin() + SEPARADOR + b.getValor() + SEPARADOR + b.getOrigenTorneo() + SEPARADOR
                            + b.isUsado());
                }
            }
        }
    }
}
