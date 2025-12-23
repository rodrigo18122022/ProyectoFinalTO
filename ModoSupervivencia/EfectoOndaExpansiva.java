package ModoSupervivencia;
import java.awt.*;
import java.awt.geom.Ellipse2D;

public class EfectoOndaExpansiva extends EfectoVisual {
    private int gridX, gridY;
    private Color color;
    private int rangoCasillas;

    public EfectoOndaExpansiva(int x, int y, int rango, Color color) {
        super(600); // Dura 600ms
        this.gridX = x;
        this.gridY = y;
        this.rangoCasillas = rango;
        this.color = color;
    }

    @Override
    public void dibujar(Graphics2D g2, double celdaW, double celdaH) {
        float p = getProgreso();
        
        // Calcular centro en píxeles
        double centroXPix = gridX * celdaW + celdaW / 2;
        double centroYPix = gridY * celdaH + celdaH / 2;

        // Radio máximo en píxeles (rango * tamaño celda + un poco extra)
        double radioMax = (rangoCasillas * Math.max(celdaW, celdaH)) + (celdaW * 0.5);
        double radioActual = radioMax * p; // Crece con el tiempo

        // La opacidad disminuye a medida que crece (se desvanece)
        int alpha = (int)((1.0f - p) * 200); 
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
        g2.setStroke(new BasicStroke(5f * (1.0f - p))); // El borde se hace más fino

        // Dibujar el círculo expansivo
        Shape circulo = new Ellipse2D.Double(
            centroXPix - radioActual, 
            centroYPix - radioActual, 
            radioActual * 2, 
            radioActual * 2
        );
        g2.draw(circulo);
    }
}
