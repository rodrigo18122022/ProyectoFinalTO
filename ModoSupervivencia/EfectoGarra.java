package ModoSupervivencia;
import java.awt.*;

public class EfectoGarra extends EfectoVisual {
    private int gridX, gridY;

    public EfectoGarra(int x, int y) {
        super(300); // Rápido: 300ms
        this.gridX = x;
        this.gridY = y;
    }

    @Override
    public void dibujar(Graphics2D g2, double celdaW, double celdaH) {
        float p = getProgreso();
        
        double xPix = gridX * celdaW;
        double yPix = gridY * celdaH;
        
        // El efecto se desvanece al final
        int alpha = (int)((1.0f - p) * 255);
        g2.setColor(new Color(255, 0, 0, alpha));
        g2.setStroke(new BasicStroke(3));

        // Dibujar 3 líneas diagonales simulando un zarpazo
        for (int i = 0; i < 3; i++) {
            int offset = (int)(i * (celdaW / 4));
            // Las garras bajan de izquierda a derecha
            g2.drawLine(
                (int)(xPix + offset), (int)yPix, 
                (int)(xPix + offset + (celdaW / 2)), (int)(yPix + celdaH)
            );
        }
    }
}
