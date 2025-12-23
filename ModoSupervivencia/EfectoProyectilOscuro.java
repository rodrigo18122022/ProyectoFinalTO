package ModoSupervivencia;
import java.awt.*;
import java.awt.geom.Ellipse2D;

public class EfectoProyectilOscuro extends EfectoVisual {
    private int inicioX, inicioY;
    private int finX, finY;

    public EfectoProyectilOscuro(int x1, int y1, int x2, int y2) {
        super(500); // 500ms de vuelo
        this.inicioX = x1;
        this.inicioY = y1;
        this.finX = x2;
        this.finY = y2;
    }

    @Override
    public void dibujar(Graphics2D g2, double celdaW, double celdaH) {
        float p = getProgreso();
        
        // Calcular posiciones en píxeles (centros de celda)
        double startX = (inicioX * celdaW) + (celdaW / 2.0);
        double startY = (inicioY * celdaH) + (celdaH / 2.0);
        double endX = (finX * celdaW) + (celdaW / 2.0);
        double endY = (finY * celdaH) + (celdaH / 2.0);

        // Interpolación lineal (Lerp) para mover la bola
        double actualX = startX + (endX - startX) * p;
        double actualY = startY + (endY - startY) * p;
        
        // Dibujar núcleo negro
        double radio = celdaW / 4.0;
        g2.setColor(Color.BLACK);
        g2.fill(new Ellipse2D.Double(actualX - radio, actualY - radio, radio * 2, radio * 2));
        
        // Dibujar aura morada
        g2.setColor(new Color(128, 0, 128, 150));
        g2.setStroke(new BasicStroke(2));
        g2.draw(new Ellipse2D.Double(actualX - radio, actualY - radio, radio * 2, radio * 2));
    }
}
