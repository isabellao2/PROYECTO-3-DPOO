package Graficas;

import java.awt.BorderLayout;
import java.awt.Component;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import Estadisticas.Estadisticas;
import Interfaz.Actualizar;
import club.Club;

/**
 * Opción "Gráficas" del menú del administrador.
 * Reúne todas las visualizaciones en pestañas.
 */
public class PanelGraficas extends JPanel implements Actualizar {

    private static final long serialVersionUID = 1L;

    private final JTabbedPane pestanas = new JTabbedPane();

    public PanelGraficas(Club club) {
        setLayout(new BorderLayout());

        // Una sola fuente de datos para todas las gráficas
        Estadisticas estadisticas = new Estadisticas(club);

        pestanas.addTab("Resultados", new PanelPastel(estadisticas));
        pestanas.addTab("Estadísticas por jugador", new PanelBarras(estadisticas));
        pestanas.addTab("Asistencia", new PanelLineas(estadisticas));
        pestanas.addTab("Ranking", new PanelRanking(estadisticas));  

        // Al cambiar de pestaña, se redibuja la que se va a ver
        pestanas.addChangeListener(e -> actualizarPestanaVisible());

        add(pestanas, BorderLayout.CENTER);
    }

    //Se llama cuando el admin abre "Gráficas" en el menú. 
    public void actualizar() {
        actualizarPestanaVisible();
    }

    private void actualizarPestanaVisible() {
        Component visible = pestanas.getSelectedComponent();
        if (visible instanceof Actualizar) {
            ((Actualizar) visible).actualizar();
        }
    }
}