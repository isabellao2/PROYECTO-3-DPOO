package Interfaz;


import club.Club;
import persistencias.PersistenciaCentral;

// carga toda la informacion del club y la almacena 
public class SesionClub {

    private final Club club;
    private final PersistenciaCentral persistencia;
    private final String carpetaDatos;
    private final Runnable mostrarLogin;

    public SesionClub(Club club, PersistenciaCentral persistencia, String carpetaDatos, Runnable mostrarLogin) {
        this.club = club;
        this.persistencia = persistencia;
        this.carpetaDatos = carpetaDatos;
        this.mostrarLogin = mostrarLogin;
    }

    public Club getClub() {
        return club;
    }


    public void guardar() throws Exception {
        persistencia.guardarTodo(club, carpetaDatos);
    }

    // util cuando se cierra la sesion
    public void volverAlLogin() {
        mostrarLogin.run();
    }
}
