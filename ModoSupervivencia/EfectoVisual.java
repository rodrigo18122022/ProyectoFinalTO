package ModoSupervivencia;
import java.awt.*;

public abstract class EfectoVisual {
    protected long tiempoInicio;
    protected long duracionMs;
    protected boolean finalizado = false;

    public EfectoVisual(long duracionMs) {
        this.duracionMs = duracionMs;
        this.tiempoInicio = System.currentTimeMillis();
    }

    // Devuelve un valor entre 0.0 (inicio) y 1.0 (fin)
    public float getProgreso() {
        long tiempoActual = System.currentTimeMillis();
        float progreso = (float)(tiempoActual - tiempoInicio) / duracionMs;
        if (progreso >= 1.0f) {
            progreso = 1.0f;
            finalizado = true;
        }
        return progreso;
    }

    public boolean isFinalizado() {
        return finalizado;
    }

    // Método clave: cada efecto implementa cómo se dibuja
    // Recibe el tamaño de una celda para calcular píxeles
    public abstract void dibujar(Graphics2D g2, double anchoCelda, double altoCelda);
}
