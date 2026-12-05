package Competencias;

// Resultado de un partido entre dos rivales de otras instituciones. Solo se usa para la tabla de la liga.
public class ResultadoExterno {

	private final EquipoExterno local;
	private final EquipoExterno visitante;
	private final int golesLocal;
	private final int golesVisitante;

	public ResultadoExterno(EquipoExterno local, EquipoExterno visitante, int golesLocal, int golesVisitante) {
		this.local = local;
		this.visitante = visitante;
		this.golesLocal = golesLocal;
		this.golesVisitante = golesVisitante;
	}

	public EquipoExterno getLocal() {
		return local;
	}

	public EquipoExterno getVisitante() {
		return visitante;
	}

	public int getGolesLocal() {
		return golesLocal;
	}

	public int getGolesVisitante() {
		return golesVisitante;
	}
}