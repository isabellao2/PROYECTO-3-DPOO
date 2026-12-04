package Graficas;

import java.awt.Color;
import java.awt.Font;

import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import java.awt.BasicStroke;
import java.text.DecimalFormat;

import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;

import Estadisticas.Estadisticas;

/**
 * Colores y fuentes comunes para todas las gráficas.
 * Si se quiere cambiar el aspecto, se cambia solo aquí.
 */
public final class EstiloGraficas {

    // Paleta del club
    public static final Color FONDO = Color.WHITE;
    public static final Color TEXTO = new Color(40, 40, 40);
    public static final Color AZUL = new Color(47, 109, 181);    
    public static final Color NARANJA = new Color(224, 123, 57); 
    public static final Color GRIS = new Color(154, 160, 166);   

    public static final Font TITULO = new Font("SansSerif", Font.BOLD, 18);
    public static final Font ETIQUETA = new Font("SansSerif", Font.PLAIN, 13);

    private EstiloGraficas() {
      
    }
   
    public static void aplicarBase(JFreeChart grafica) {
        grafica.setBackgroundPaint(FONDO);
        grafica.getTitle().setFont(TITULO);
        grafica.getTitle().setPaint(TEXTO);
        if (grafica.getLegend() != null) {
            grafica.getLegend().setItemFont(ETIQUETA);
            grafica.getLegend().setFrame(new org.jfree.chart.block.BlockBorder(FONDO));
        }
        grafica.getPlot().setBackgroundPaint(FONDO);
        grafica.getPlot().setOutlineVisible(false);
    }


    public static void estilizarPastel(JFreeChart grafica) {
        aplicarBase(grafica);
        PiePlot plot = (PiePlot) grafica.getPlot();

       
        plot.setSectionPaint(Estadisticas.VICTORIAS, AZUL);
        plot.setSectionPaint(Estadisticas.DERROTAS, NARANJA);
        plot.setSectionPaint(Estadisticas.EMPATES, GRIS);

      
        plot.setLabelGenerator(new StandardPieSectionLabelGenerator("{0}: {1} ({2})"));
        plot.setLabelFont(ETIQUETA);
        plot.setLabelBackgroundPaint(FONDO);
        plot.setLabelOutlinePaint(null);
        plot.setLabelShadowPaint(null);

       
        plot.setShadowPaint(null);
        plot.setSectionOutlinesVisible(false);

        plot.setNoDataMessage("Este equipo todavía no tiene partidos registrados");
        plot.setNoDataMessageFont(ETIQUETA);
    }

    //BARRAS 

     public static void estilizarBarras(JFreeChart grafica) {
        aplicarBase(grafica);
        CategoryPlot plot = grafica.getCategoryPlot();

      
        plot.setRangeGridlinePaint(new Color(220, 220, 220));
        plot.setDomainGridlinesVisible(false);

        
        BarRenderer barras = (BarRenderer) plot.getRenderer();
        barras.setBarPainter(new StandardBarPainter());
        barras.setShadowVisible(false);
        barras.setSeriesPaint(0, AZUL);
        barras.setSeriesPaint(1, NARANJA);
        barras.setMaximumBarWidth(0.08);

        NumberAxis ejeY = (NumberAxis) plot.getRangeAxis();
        ejeY.setStandardTickUnits(NumberAxis.createIntegerTickUnits());

        plot.getDomainAxis().setTickLabelFont(ETIQUETA);
        ejeY.setTickLabelFont(ETIQUETA);
    }

    //LINEAS

      public static void estilizarLineasPorcentaje(JFreeChart grafica) {
        aplicarBase(grafica);
        CategoryPlot plot = grafica.getCategoryPlot();
        plot.setRangeGridlinePaint(new Color(220, 220, 220));
        plot.setDomainGridlinesVisible(false);
        plot.setNoDataMessage("Este equipo todavía no tiene asistencias registradas");
        plot.setNoDataMessageFont(ETIQUETA);

      
        NumberAxis ejeY = (NumberAxis) plot.getRangeAxis();
        ejeY.setRange(0, 105);
        ejeY.setTickLabelFont(ETIQUETA);
        plot.getDomainAxis().setTickLabelFont(ETIQUETA);

        LineAndShapeRenderer linea = (LineAndShapeRenderer) plot.getRenderer();
        linea.setSeriesPaint(0, AZUL);
        linea.setSeriesStroke(0, new BasicStroke(2.5f));
        linea.setBaseShapesVisible(true);
        linea.setBaseItemLabelGenerator(
                new StandardCategoryItemLabelGenerator("{2}%", new DecimalFormat("0")));
        linea.setBaseItemLabelsVisible(true);
        linea.setBaseItemLabelFont(ETIQUETA);
    }

    // Líneas del ranking ELO: el eje Y se ajusta a los puntajes (no empieza en 0) y cada punto muestra su valor. */
    public static void estilizarLineasRanking(JFreeChart grafica) {
        aplicarBase(grafica);
        CategoryPlot plot = grafica.getCategoryPlot();
        plot.setRangeGridlinePaint(new Color(220, 220, 220));
        plot.setDomainGridlinesVisible(false);
        plot.setNoDataMessage("Este jugador todavía no tiene partidos de práctica registrados");
        plot.setNoDataMessageFont(ETIQUETA);

        NumberAxis ejeY = (NumberAxis) plot.getRangeAxis();
        ejeY.setAutoRangeIncludesZero(false);
        ejeY.setTickLabelFont(ETIQUETA);
        plot.getDomainAxis().setTickLabelFont(ETIQUETA);

        LineAndShapeRenderer linea = (LineAndShapeRenderer) plot.getRenderer();
        linea.setSeriesPaint(0, NARANJA);
        linea.setSeriesStroke(0, new BasicStroke(2.5f));
        linea.setBaseShapesVisible(true);
        linea.setBaseItemLabelGenerator(new StandardCategoryItemLabelGenerator("{2}", new DecimalFormat("0")));
        linea.setBaseItemLabelsVisible(true);
        linea.setBaseItemLabelFont(ETIQUETA);
    }
}