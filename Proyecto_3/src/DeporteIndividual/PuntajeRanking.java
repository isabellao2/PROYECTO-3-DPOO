package DeporteIndividual;

import Excepciones.ClubException;
import Usuarios.Socio;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PuntajeRanking {

    public static final int cambio_por_partid = 15;

    private int elo;
    private final Socio socio;
    private final DisciplinaIndividual disciplina;
    private final List<RegistroElo> historial = new ArrayList<>();

    public PuntajeRanking(Socio socio, DisciplinaIndividual disciplina, int elo) throws ClubException {
        if (socio == null || disciplina == null) {
            throw new ClubException("Para llevar un ranking necesitamos al socio y la disciplina.");
        }
        if (elo < 0) {
            throw new ClubException("El puntaje ELO no puede ser negativo.");
        }
        this.socio = socio;
        this.disciplina = disciplina;
        this.elo = elo;
    }

    public void actualizar(boolean gano) {
     actualizar(gano, LocalDate.now());
    }

    public void actualizar(boolean gano, LocalDate fecha) {
        elo = Math.max(0, elo + (gano ? cambio_por_partid : -cambio_por_partid));
        InscripcionIndividual ins = disciplina.getInscripcion(socio);
        if (ins != null) {
            ins.actualizarNivelPorElo(elo);
        }
        historial.add(new RegistroElo(fecha, gano, elo));
    }

    public List<RegistroElo> getHistorial() {
        return new ArrayList<>(historial);
    }

    public void restaurarRegistro(RegistroElo registro) {
        if (registro != null) {
            historial.add(registro);
        }
    }

    public int getElo() {
        return elo;
    }

    public Socio getSocio() {
        return socio;
    }

    public DisciplinaIndividual getDisciplina() {
        return disciplina;
    }
     public void restaurarElo(int eloGuardado) {
        this.elo = Math.max(0, eloGuardado);
    }

}
