package ModoSupervivencia;
import java.awt.*;
import java.util.List;

public class EfectoImpacto extends EfectoVisual {
    private List<Point> objetivos; // Lista de coordenadas (x,y) afectadas
    private Color color;

    public EfectoImpacto(List<Point> objetivos, Color color) {
        super(400); // Rápido, 400ms
        this.objetivos = objetivos;
        this.color = color;
    }

    @Override
    public void dibujar(Graphics2D g2, double celdaW, double celdaH) {
        float p = getProgreso();
        
        // Un efecto de "flash": aparece rápido y se desvanece
        int alpha = (int)((1.0f - p) * 255);
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));

        for (Point pt : objetivos) {
            double xPix = pt.x * celdaW;
            double yPix = pt.y * celdaH;
            
            // Dibujar un cuadrado que se encoge ligeramente
            int margen = (int)(p * 10);
            g2.fillRect((int)(xPix + margen), (int)(yPix + margen), (int)(celdaW - (margen*2)), (int)(celdaH - (margen*2)));
            
            // Opcional: Podrías dibujar una imagen de explosión aquí en lugar del fillRect
            // g2.drawImage(imgExplosion, xPix, yPix, celdaW, celdaH, null);
        }
    }
}
