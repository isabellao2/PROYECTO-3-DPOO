import java.awt.Color;
import java.awt.Graphics;
import java.util.Map;
import javax.swing.JPanel;

import Estadisticas.Estadisticas;
// esta grafica nos muestra las anotaciones positivas y negativas de los partidos 
public class PanelAnotaciones extends JPanel {

    private static final long serialVersionUID = 1L;
    private final Estadisticas estadisticas;

    public PanelAnotaciones(Estadisticas estadisticas) {
        this.estadisticas = estadisticas;
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Map<String, int[]> datos = estadisticas.anotacionesPorEquipo();

        int maximo = 1;
        for (int[] t : datos.values()) {
            maximo = Math.max(maximo, Math.max(t[0], t[1]));
        }

        g.setColor(Color.BLACK);
        g.drawString("Anotaciones: a favor (naranja) y en contra (gris)", 20, 25);

        int y = 50;
        for (Map.Entry<String, int[]> e : datos.entrySet()) {
            g.setColor(Color.BLACK);
            g.drawString(e.getKey(), 20, y + 22);

            for (int i = 0; i < 2; i++) {
                int ancho = e.getValue()[i] * Math.max(0, getWidth() - 220) / maximo;
                g.setColor(i == 0 ? new Color(230, 100, 0) : Color.GRAY);
                g.fillRect(160, y + i * 18, ancho, 16);
                g.setColor(Color.BLACK);
                g.drawString(String.valueOf(e.getValue()[i]), 168 + ancho, y + i * 18 + 13);
            }
            y += 50;
        }
    }
}