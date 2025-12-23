package ModoSupervivencia;
import java.awt.*;

public class EfectoBuffEscudo extends EfectoVisual {
    private int gridX, gridY;

    public EfectoBuffEscudo(int x, int y) {
        super(1000); // Dura 1 segundo
        this.gridX = x;
        this.gridY = y;
    }

    @Override
    public void dibujar(Graphics2D g2, double celdaW, double celdaH) {
        float p = getProgreso();
        
        double xPix = gridX * celdaW;
        // El icono sube flotando (offset Y negativo)
        int yPix = (int)((gridY * celdaH) - (p * celdaH * 0.7)); 

        int alpha = (int)((1.0f - p) * 255);
        if(alpha < 0) alpha = 0;

        // Dibujar un escudo azul brillante (simple, usando primitivas)
        g2.setColor(new Color(100, 200, 255, alpha)); // Azul cian
        int margen = (int)(celdaW / 4);
        // Forma de escudo simple
        int[] xPoints = {(int)(xPix+margen), (int)(xPix+celdaW-margen), (int)(xPix+celdaW-margen), (int)(xPix+celdaW/2), (int)(xPix+margen)};
        int[] yPoints = {yPix+margen, yPix+margen, (int)(yPix+celdaH-margen*2), (int)(yPix+celdaH-margen), (int)(yPix+celdaH-margen*2)};
        g2.fillPolygon(xPoints, yPoints, 5);
        
        // Borde brillante
        g2.setColor(new Color(200, 255, 255, alpha));
        g2.setStroke(new BasicStroke(2f));
        g2.drawPolygon(xPoints, yPoints, 5);

        // Texto "+ESCUDO"
        g2.setFont(new Font("Arial", Font.BOLD, 14));
        g2.drawString("+ESCUDO", (int)(xPix + 5), yPix);
    }
}
