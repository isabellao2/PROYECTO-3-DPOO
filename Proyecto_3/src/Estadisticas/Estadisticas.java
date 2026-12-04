package Estadisticas;


import java.text.Normalizer;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import Competencias.EquipoExterno;
import DeporteConjunto.DeporteConjunto;
import DeporteConjunto.Equipo;
import DeporteIndividual.DisciplinaIndividual;
import DeporteIndividual.Instalacion;
import DeporteIndividual.PartidoPractica;
import DeporteIndividual.Reserva;
import Entrenamiento.Asistencia;
import Entrenamiento.SesionesEntrenamiento;
import Excepciones.ClubException;
import Partidos.EstadisticaBaloncesto;
import Partidos.EstadisticaFutbol;
import Partidos.EstadisticaPartido;
import Partidos.EstadisticaVoleibol;
import Partidos.Partido;
import Partidos.PartidoCompetencia;
import Partidos.PartidoInterno;
import TiendaCafeteria.Venta;
import Usuarios.Administrador;
import Usuarios.Entrenador;
import Usuarios.Socio;
import Usuarios.Usuario;
import club.Club;

// Creamos esta clase para obtener los datos que van a llenar las graficas 
// este trabaja con mapas que permiten solo organizarla, no contiene ni interfaz ni la libreria aun 
public class Estadisticas {
	
	public static final String VICTORIAS = "Victorias";
    public static final String DERROTAS = "Derrotas";
    public static final String EMPATES = "Empates";
    
    public static final int DIAS_INGRESOS = 5;
    
    public static final String PUNTOS = "Puntos";
    public static final String GOLES = "Goles";
    public static final String ASISTENCIAS = "Asistencias";
    public static final String AMARILLAS = "Tarjetas amarillas";
    public static final String REBOTES = "Rebotes";
    public static final String ACES = "Aces";
    public static final String BLOQUEOS = "Bloqueos";
	
    public enum TipoPartido { TODOS, INTERNO, COMPETENCIA }
    private final Club club;
    
    public Estadisticas(Club club) {
        if (club == null) {
            throw new ClubException("Las estadísticas necesitan datos del club para poder trabajar.");
        }
        this.club = club;
    }
  public Map<String, Integer> resultadosEquipo(Equipo equipo) {
        Map<String, Integer> resultados = new LinkedHashMap<>();
        resultados.put(VICTORIAS, 0);
        resultados.put(DERROTAS, 0);
        resultados.put(EMPATES, 0);

        if (equipo == null) {
            return resultados;
        }

        for (Partido partido : club.getPartidos()) {
            if (!partido.participa(equipo)) {
                continue; // este partido no es del equipo, lo saltamos
            }
            int aFavor = partido.golesDe(equipo);
            int enContra = partido.golesContra(equipo);

            if (aFavor > enContra) {
                resultados.merge(VICTORIAS, 1, Integer::sum);
            } else if (aFavor < enContra) {
                resultados.merge(DERROTAS, 1, Integer::sum);
            } else {
                resultados.merge(EMPATES, 1, Integer::sum);
            }
        }
        return resultados;
    }

    public List<Equipo> getEquipos() {
        return new ArrayList<>(club.getEquipos());
    }
}
