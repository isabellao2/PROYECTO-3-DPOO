package persistencias;

import club.Club;
import Excepciones.PersistenciaException;

import java.io.IOException;

/**
 * Punto único de entrada a la persistencia. Respeta el orden de carga por dependencias:
 * usuarios -> turnos -> deporte de conjunto -> instalaciones -> tienda y cafetería.
 */
public class PersistenciaCentral {

    private final PersistenciaUsuarios usuarios = new PersistenciaUsuarios();
    private final PersistenciaTurnos turnos = new PersistenciaTurnos();
    private final PersistenciaDeporteConjunto deporteConjunto = new PersistenciaDeporteConjunto();
    private final PersistenciaDeporteIndividual deporteIndividual = new PersistenciaDeporteIndividual();
    private final PersistenciaTiendaCafeteria tiendaCafeteria = new PersistenciaTiendaCafeteria();
    private final PersistenciaTorneos torneos = new PersistenciaTorneos();
    private final PersistenciaPartidos partidos = new PersistenciaPartidos();
    private final PersistenciaCompetencias competencias = new PersistenciaCompetencias();
    private final PersistenciaEntrenamientos entrenamientos = new PersistenciaEntrenamientos();

    public void cargarTodo(Club club, String carpeta) throws IOException, PersistenciaException {
        usuarios.cargarUsuarios(club, carpeta);
        turnos.cargarTurnos(club, carpeta);
        deporteConjunto.cargarDeporteConjunto(club, carpeta);
        deporteIndividual.cargarInstalaciones(club, carpeta);
        deporteIndividual.cargarInscripciones(club, carpeta);
        deporteIndividual.cargarReservas(club, carpeta);
        deporteIndividual.cargarPracticas(club, carpeta);
        tiendaCafeteria.cargarTiendaCafeteria(club, carpeta);
        torneos.cargarTorneos(club, carpeta);
        competencias.cargarCompetencias(club, carpeta);
        partidos.cargarPartidos(club, carpeta);
        entrenamientos.cargarEntrenamientos(club, carpeta);
    }

    /** Guarda lo que las consolas pueden modificar: usuarios (puntos), turnos y tienda/cafetería. */
    public void guardarTodo(Club club, String carpeta) throws IOException, PersistenciaException {
        usuarios.guardarUsuarios(club, carpeta);
        turnos.guardarTurnos(club, carpeta);
        deporteConjunto.guardarDeporteConjunto(club,carpeta);
        tiendaCafeteria.guardarTiendaCafeteria(club, carpeta);
        torneos.guardarTorneos(club, carpeta);
        competencias.guardarCompetencias(club, carpeta);
        deporteIndividual.guardarInscripciones(club, carpeta);
        deporteIndividual.guardarReservas(club, carpeta);
        deporteIndividual.guardarPracticas(club, carpeta);     
        partidos.guardarPartidos(club, carpeta);              
        entrenamientos.guardarEntrenamientos(club, carpeta); 
    }
}
