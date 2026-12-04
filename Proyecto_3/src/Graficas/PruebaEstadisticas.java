package Graficas;

import Estadisticas.Estadisticas;
import club.Club;
import persistencias.PersistenciaCentral;
 
public class PruebaEstadisticas {

    public static void main(String[] args) throws Exception {
        Club club = new Club();
        new PersistenciaCentral().cargarTodo(club, "datos");

        Estadisticas estadisticas = new Estadisticas(club);

        System.out.println("Partidos cargados: " + club.getPartidos().size());
        System.out.println("Águilas: " + estadisticas.resultadosEquipo(club.buscarEquipo("Águilas")));
        System.out.println("Búhos:   " + estadisticas.resultadosEquipo(club.buscarEquipo("Búhos")));

        System.out.println("Sesiones cargadas: " + club.getSesiones().size());
        System.out.println("Asistencia Águilas: "
                + estadisticas.asistenciaSemanalEquipo(club.buscarEquipo("Águilas")));
    }

}