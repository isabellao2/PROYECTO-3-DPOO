package Interfaz;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import club.Club;
import persistencias.PersistenciaCentral;

//inicia la app con datos guardados par apoder tener infor del login y autenticar o no con datos 
public class AplicacionCarga {

    private static final String CARPETA_DATOS = "datos";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // si no hay look and feel del sistema se usa el de Java
            }
            Club club = new Club();
            PersistenciaCentral persistencia = new PersistenciaCentral();
            try {
                persistencia.cargarTodo(club, CARPETA_DATOS);
            } catch (Exception e) {
                ventanaAvisos.error(null, "No se pudieron cargar los datos del club: " + e.getMessage());
                return;
            }
            SesionClub[] sesion = new SesionClub[1];
            sesion[0] = new SesionClub(club, persistencia, CARPETA_DATOS, () -> new VentanaLogin(sesion[0]).setVisible(true));
            sesion[0].volverAlLogin();
        }); 
    }
}