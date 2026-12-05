package Competencias;

// Una fila de la tabla de posiciones de una competencia en formato liga.
public class FilaPosicion {

	private final String equipo;
	private final boolean delClub;
	private int jugados;
	private int ganados;
	private int empatados;
	private int perdidos;
	private int aFavor;
	private int enContra;
	private int puntos;

	public FilaPosicion(String equipo, boolean delClub) {
		this.equipo = equipo;
		this.delClub = delClub;
	}

	public void sumar(int favor, int contra, int puntosGanados) {
		jugados++;
		aFavor += favor;
		enContra += contra;
		puntos += puntosGanados;
		if (favor > contra) {
			ganados++;
		} else if (favor == contra) {
			empatados++;
		} else {
			perdidos++;
		}
	}

	public int getDiferencia() {
		return aFavor - enContra;
	}

	public String getEquipo() {
		return equipo;
	}

	public boolean isDelClub() {
		return delClub;
	}

	public int getJugados() {
		return jugados;
	}

	public int getGanados() {
		return ganados;
	}

	public int getEmpatados() {
		return empatados;
	}

	public int getPerdidos() {
		return perdidos;
	}

	public int getAFavor() {
		return aFavor;
	}

	public int getEnContra() {
		return enContra;
	}

	public int getPuntos() {
		return puntos;
	}
}