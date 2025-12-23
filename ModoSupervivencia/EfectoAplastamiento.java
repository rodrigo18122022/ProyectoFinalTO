package ModoSupervivencia;
import java.awt.*;

public class EfectoAplastamiento extends EfectoVisual {
    private int gridX, gridY;

    public EfectoAplastamiento(int x, int y) {
        super(600);
        this.gridX = x;
        this.gridY = y;
    }

    @Override
    public void dibujar(Graphics2D g2, double celdaW, double celdaH) {
        float p = getProgreso();
        
        double centroX = (gridX * celdaW) + (celdaW / 2);
        double centroY = (gridY * celdaH) + (celdaH / 2);
        
        // Fase 1: Círculo grande que se encoge rápido (0% a 50%)
        // Fase 2: Explosión que se desvanece (50% a 100%)
        
        if (p < 0.5f) {
            // Encogiendo (Targeting)
            float subP = p * 2; // 0 a 1
            double radio = (celdaW) * (1.0 - subP);
            g2.setColor(new Color(255, 50, 50, 200));
            g2.setStroke(new BasicStroke(3));
            g2.drawOval((int)(centroX - radio), (int)(centroY - radio), (int)(radio*2), (int)(radio*2));
        } else {
            // Impacto
            float subP = (p - 0.5f) * 2; // 0 a 1
            int alpha = (int)((1.0f - subP) * 255);
            g2.setColor(new Color(200, 0, 0, alpha));
            g2.fillRect((int)(gridX * celdaW), (int)(gridY * celdaH), (int)celdaW, (int)celdaH);
            
            // Texto "CRUSH!"
            g2.setColor(new Color(255, 255, 255, alpha));
            g2.setFont(new Font("Arial", Font.BOLD, 16));
            g2.drawString("¡GOLPE!", (int)(centroX - 20), (int)centroY);
        }
    }
}
