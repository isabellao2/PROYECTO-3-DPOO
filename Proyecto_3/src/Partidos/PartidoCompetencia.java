package Partidos;

import java.util.ArrayList;
import java.util.Date;

import Competencias.Competencia;
import Competencias.EquipoExterno;
import DeporteConjunto.Equipo;
import Excepciones.ClubException;

public class PartidoCompetencia extends Partido {

    // atributos
    private Competencia competencia;
    private Equipo equipoClub;
    private EquipoExterno equipoExterno;
    private String escenario;
    private boolean clubEsLocal;

    // constructor
    public PartidoCompetencia(Date fecha, Competencia competencia, Equipo equipoClub, EquipoExterno equipoExterno,
            String escenario, boolean clubEsLocal) {
        super(fecha, competencia == null ? null : competencia.getDeporte());
        if (competencia == null || equipoClub == null || equipoExterno == null) {
            throw new ClubException("El partido necesita competencia, equipo del club y rival.");
        }
        if (escenario == null || escenario.isBlank()) {
            throw new ClubException("Indica el escenario donde se jugó.");
        }
        this.competencia = competencia;
        this.equipoClub = equipoClub;
        this.equipoExterno = equipoExterno;
        this.escenario = escenario.trim();
        this.clubEsLocal = clubEsLocal;
        this.equiposParticipantes = new ArrayList<>();
        this.equiposParticipantes.add(equipoClub);
    }

    // El marcador se pide desde el punto de vista del club y se guarda como local / visitante.
    public void registrarMarcadorClub(int golesClub, int golesRival) {
        if (clubEsLocal) {
            registrarMarcador(golesClub, golesRival);
        } else {
            registrarMarcador(golesRival, golesClub);
        }
    }

    public int golesClub() {
        return clubEsLocal ? getMarcadorLocal() : getMarcadorVisitante();
    }

    public int golesRival() {
        return clubEsLocal ? getMarcadorVisitante() : getMarcadorLocal();
    }

    // Partido usa esLocal para saber qué lado del marcador es de cada equipo.
    @Override
    protected boolean esLocal(Equipo equipo) {
        return equipo == equipoClub ? clubEsLocal : !clubEsLocal;
    }

    // metodos
    public Competencia getCompetencia() {
        return competencia;
    }

    public Equipo getEquipoClub() {
        return equipoClub;
    }

    public EquipoExterno getEquipoExterno() {
        return equipoExterno;
    }

    public String getInstitucionRival() {
        return equipoExterno.getClub();
    }

    public String getEscenario() {
        return escenario;
    }

    public boolean isClubEsLocal() {
        return clubEsLocal;
    }
}