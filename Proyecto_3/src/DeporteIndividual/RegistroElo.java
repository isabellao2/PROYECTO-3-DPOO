package DeporteIndividual;

import java.time.LocalDate;

public class RegistroElo {

    private final LocalDate fecha;
    private final boolean gano;
    private final int eloDespues;

    public RegistroElo(LocalDate fecha, boolean gano, int eloDespues) {
        this.fecha = fecha;
        this.gano = gano;
        this.eloDespues = eloDespues;
    }

    public LocalDate getFecha() { return fecha; }
    public boolean isGano() { return gano; }
    public int getEloDespues() { return eloDespues; }
}