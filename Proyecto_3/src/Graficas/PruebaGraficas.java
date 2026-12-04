package Graficas;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import Estadisticas.Estadisticas;
import club.Club;
import persistencias.PersistenciaCentral;

/** Prueba temporal: muestra el panel en una ventana. Se borra cuando exista la ventana del admin. */
public class PruebaGraficas {

    public static void main(String[] args) throws Exception {
        Club club = new Club();
        new PersistenciaCentral().cargarTodo(club, "datos");
        Estadisticas estadisticas = new Estadisticas(club);

        SwingUtilities.invokeLater(() -> {
            JFrame ventana = new JFrame("Prueba de gráficas");
            ventana.add(new PanelPastel(estadisticas));
            ventana.setSize(900, 600);
            ventana.setLocationRelativeTo(null);
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.setVisible(true);
        });
    }
}