package Competencias;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import DeporteConjunto.ComposicionEquipo;
import DeporteConjunto.Equipo;
import Usuarios.Socio;

public class InscripcionCompetencia {
	private Competencia competencia;
	private Equipo equipo;
	private List<Socio> nomina;

	public InscripcionCompetencia(Competencia competencia, Equipo equipo, List<Socio> nomina) {
		this.competencia = competencia;
		this.equipo = equipo;
		this.nomina = new ArrayList<>(nomina);
	}

	public boolean estaEnNomina(Socio jugador) {
		return nomina.contains(jugador);
	}

	// Puede jugar un partido oficial: está en la nómina y no está suspendido ni lesionado.
	public boolean habilitadoParaJugar(Socio jugador) {
		return motivoNoJuega(jugador).isEmpty();
	}

	public String motivoNoJuega(Socio jugador) {
		if (!estaEnNomina(jugador)) {
			return "No está en la nómina de la competencia";
		}
		ComposicionEquipo c = equipo.getComposicion(jugador);
		if (c == null) {
			return "Ya no pertenece al equipo";
		}
		return c.motivoInhabilitacion();
	}

	public Competencia getCompetencia() {
		return competencia;
	}

	public Equipo getEquipo() {
		return equipo;
	}

	public List<Socio> getNomina() {
		return Collections.unmodifiableList(nomina);
	}
}