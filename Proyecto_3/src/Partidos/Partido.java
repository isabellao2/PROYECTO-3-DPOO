package Partidos;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Collections;

import Usuarios.Socio;
import DeporteConjunto.DeporteConjunto;
import DeporteConjunto.Equipo;


public abstract class Partido {

	// atributos
    private Date fecha;
    private int marcadorLocal;
    private int marcadorVisitante;
    private DeporteConjunto deporte;
    private List<EstadisticaPartido> estadisticas;
    private List<Socio> participantes;
    protected List<Equipo> equiposParticipantes;

    // construtctor
    public Partido(Date fecha, DeporteConjunto deporte) {
        this.fecha = fecha;
        this.deporte = deporte;
        this.marcadorLocal = 0;
        this.marcadorVisitante = 0;
        this.estadisticas = new ArrayList<EstadisticaPartido>();
        this.participantes = new ArrayList<Socio>();
    }
    
    // metodos  
    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public int getMarcadorLocal() {
        return marcadorLocal;
    }

    public int getMarcadorVisitante() {
        return marcadorVisitante;
    }
    
    public DeporteConjunto getDeporte() { 
        return deporte; 
    }
    
    public void setDeporte(DeporteConjunto deporte) { 
        this.deporte = deporte; 
    }
    
    public List<Socio> getParticipantes() { 
        return participantes; 
    }
    
    public void agregarParticipante(Socio socio) { 
        this.participantes.add(socio); 
    }

    	
    public boolean puedeJugarse(Equipo equipo) {
    // Restricción de mínimo (7 fútbol, 5 baloncesto, 6 voleibol) 
    
            if (equiposParticipantes == null || equiposParticipantes.isEmpty()) {
                return false;
            }
            for (Equipo e : equiposParticipantes) {
                if (e != null && !e.cumpleMinimoJugadores()) {
                    return false; 
                }
            }

            return true; 
        }

    public void registrarMarcador(int local, int visitante) {
    	// marcador final de cada partido y sin empate en baloncesto ni voleibol. En voleibol el marcador son sets 
        if(local <0 || visitante <0){
            throw new IllegalArgumentException ("No puedes tener un marcador negativo");
        }
        if (local == visitante && deporte != null){
            String dep = deporte.getNombre().toLowerCase();
            if (dep.contains("baloncesto")|| dep.contains ("voleibol")){
                throw new IllegalArgumentException ("en"+ deporte.getNombre() + "no se puede tener empate");
            }
        }
    	this.marcadorLocal = local;
        this.marcadorVisitante = visitante;
    }

    public boolean hayEmpate() {
    	//puntos de liga: en fútbol el empate da 1 punto 
    	
        return this.marcadorLocal == this.marcadorVisitante;
    }

    public EstadisticaPartido obtenerEstadistica(Socio socio) {
    	 
    	for (EstadisticaPartido estadistica : estadisticas) {
            if (estadistica.getSocio().equals(socio)) 
   
            	return estadistica;
        }
        return null;
    }
    // agregar metodo
    public boolean corresponde(EstadisticaPartido estadistica) { 
        if (estadistica == null || this.deporte == null) {
            return false;
        }
        
        String nombreDeporte = DeporteConjunto.normalizar(this.deporte.getNombre());
        
        // Validar según el deporte del partido
        if (nombreDeporte.contains("futbol") && estadistica instanceof EstadisticaFutbol) {
            return true;
        }
        if (nombreDeporte.contains("baloncesto") && estadistica instanceof EstadisticaBaloncesto) {
            return true;
        }
        if (nombreDeporte.contains("voleibol") && estadistica instanceof EstadisticaVoleibol) {
            return true;
        }
        
        return false; 
    }

     private static String sinTildes(String texto) {
        return java.text.Normalizer.normalize(texto, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "").toLowerCase();
    }

    public void agregarEstadistica(EstadisticaPartido estadistica) {
    	// pendiente descripcion
    	   if (estadistica == null)
               throw new IllegalArgumentException("La estadística es obligatoria");
           if (!participantes.contains(estadistica.getSocio()))
               throw new IllegalArgumentException("El jugador no participó en el partido");
           if (obtenerEstadistica(estadistica.getSocio()) != null)
               throw new IllegalArgumentException("El jugador ya tiene estadística en este partido");
           if (!corresponde(estadistica)) // REVISAR
               throw new IllegalArgumentException("La estadística no corresponde al deporte");
        this.estadisticas.add(estadistica);
    }

     /** Estadísticas de los jugadores en este partido (solo lectura). */
    public List<EstadisticaPartido> getEstadisticas() {
        return Collections.unmodifiableList(estadisticas);
    }

    public boolean participa(Equipo equipo) {
        return equiposParticipantes != null && equiposParticipantes.contains(equipo);
    }

    public int golesDe(Equipo equipo) {
        if (esLocal(equipo)) {
            return marcadorLocal;
        }
        return marcadorVisitante;
    }

    public int golesContra(Equipo equipo) {
        if (esLocal(equipo)) {
            return marcadorVisitante;
        }
        return marcadorLocal;
    }

    protected boolean esLocal(Equipo equipo) {
        return equiposParticipantes != null && !equiposParticipantes.isEmpty()
                && equiposParticipantes.get(0) == equipo;
    }
    
}