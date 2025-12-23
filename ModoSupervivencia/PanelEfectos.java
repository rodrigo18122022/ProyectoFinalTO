package ModoSupervivencia;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class PanelEfectos extends JPanel {
    private List<EfectoVisual> efectosActivos;
    private Timer timerAnimacion;
    private int filas, columnas;

    public PanelEfectos(int filas, int columnas) {
        this.filas = filas;
        this.columnas = columnas;
        this.efectosActivos = new ArrayList<>();
        setOpaque(false); // ¡CRUCIAL! Debe ser transparente

        // Bucle de animación: 60 FPS (aprox 16ms)
        timerAnimacion = new Timer(16, e -> actualizarEfectos());
    }

    public void agregarEfecto(EfectoVisual efecto) {
        efectosActivos.add(efecto);
        if (!timerAnimacion.isRunning()) {
            timerAnimacion.start();
        }
    }

    private void actualizarEfectos() {
        if (efectosActivos.isEmpty()) {
            timerAnimacion.stop();
            return;
        }
        // Eliminar efectos terminados (usando lambda removeIf de Java 8)
        efectosActivos.removeIf(EfectoVisual::isFinalizado);
        repaint(); // Solicitar redibujado
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        if (efectosActivos.isEmpty()) return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Usamos double para mayor precisión
        double anchoTotal = (double)getWidth();
        double altoTotal = (double)getHeight();
        
        // Calculamos el tamaño de celda exacto
        double celdaW = anchoTotal / columnas;
        double celdaH = altoTotal / filas;

        // Dibujar cada efecto activo
        for (EfectoVisual efecto : efectosActivos) {
            // Pasamos las dimensiones como enteros redondeados para evitar huecos,
            // pero internamente el cálculo de posición del efecto usará la lógica correcta.
            efecto.dibujar(g2, (int)Math.ceil(celdaW), (int)Math.ceil(celdaH));
        }
    }
    @Override
    public boolean contains(int x, int y) {
        return false; 
    }
}
