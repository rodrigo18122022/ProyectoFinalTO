package ModoSupervivencia;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;

public class Casilla extends JButton {
    private int x, y;
    private Color colorBase = new Color(30, 41, 59); 
    private Color colorBorde = new Color(51, 65, 85);
    private boolean esPosibleMovimiento = false;
    private boolean esPosibleAtaque = false;
    private BufferedImage imagenPersonaje;
    private boolean enZonaPeligro = false;      // Donde los enemigos pueden atacar
    private boolean enPrevisualizacion = false;
    private boolean seleccionado = false; 
    
    // NUEVOS ATRIBUTOS PARA LA VIDA
    private int vidaActual = -1;
    private int vidaMaxima = -1;

    public Casilla(int x, int y) {
        this.x = x;
        this.y = y;
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public void setEstadoNormal() {
        this.esPosibleMovimiento = false;
        this.esPosibleAtaque = false;
        this.enZonaPeligro = false;
        this.enPrevisualizacion = false;
        this.seleccionado = false; // Resetear selección
        this.imagenPersonaje = null;
        // Resetear vida
        this.vidaActual = -1;
        this.vidaMaxima = -1;
        repaint();
    }
    
    // Método para pasar los datos de vida
    public void setDatosVida(int vida, int max) {
        this.vidaActual = vida;
        this.vidaMaxima = max;
        repaint();
    }

    // ... (Mantén los métodos setPosibleMovimiento, setPosibleAtaque, setPersonaje igual que antes) ...
    public void setPosibleMovimiento(boolean posible) {
        this.esPosibleMovimiento = posible;
        repaint();
    }

    public void setPosibleAtaque(boolean posible) {
        this.esPosibleAtaque = posible;
        repaint();
    }
    public void setZonaPeligro(boolean peligro) {
        this.enZonaPeligro = peligro;
        repaint();
    }

    public void setPrevisualizacion(boolean prev) {
        this.enPrevisualizacion = prev;
        repaint();
    }

    public void setPersonaje(Personaje p) {
        if (p != null && p.getImagen() != null) {
            try {
                File imgFile = new File(p.getImagen());
                if (imgFile.exists()) {
                    this.imagenPersonaje = ImageIO.read(imgFile);
                }
            } catch (Exception e) {
                this.imagenPersonaje = null;
            }
        } else {
            this.imagenPersonaje = null;
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int w = getWidth();
        int h = getHeight();

        // 1. DIBUJAR EL COLOR DE FONDO (PRIORIDADES)
        
        if (enPrevisualizacion) {
            // Prioridad ALTA: Previsualización de habilidad (Cyan brillante)
            g2.setColor(new Color(0, 255, 255, 60));
            g2.fillRect(0, 0, w, h);
            g2.setColor(new Color(0, 255, 255, 200));
            g2.setStroke(new BasicStroke(2));
            g2.drawRect(1, 1, w - 3, h - 3);
            
        } else if (esPosibleMovimiento) {
            // Movimiento (Verde)
            g2.setColor(new Color(22, 163, 74, 100));
            g2.fillRect(0, 0, w, h);
            
        } else if (esPosibleAtaque) {
            // Ataque directo (Rojo fuerte)
            g2.setColor(new Color(220, 38, 38, 100));
            g2.fillRect(0, 0, w, h);
            
        } else if (enZonaPeligro) {
            // Zona de Peligro (Rojo muy suave / Trama)
            g2.setColor(colorBase); 
            g2.fillRect(0, 0, w, h); // Fondo base
            
            // Dibujamos una trama rayada para indicar peligro sin tapar todo
            g2.setColor(new Color(255, 50, 50, 40));
            for (int i = -h; i < w; i += 10) {
                g2.drawLine(i, 0, i + h, h);
            }
        } else {
            // Normal
            g2.setColor(colorBase);
            g2.fillRect(0, 0, w, h);
        }

        // 2. Borde Estándar
        if (seleccionado) {
            // EFECTO DE SELECCIÓN: Borde Dorado Grueso
            g2.setColor(new Color(255, 215, 0)); // Oro
            g2.setStroke(new BasicStroke(3));
            g2.drawRect(1, 1, w - 3, h - 3);
            
            // Brillo interior suave
            g2.setColor(new Color(255, 215, 0, 50));
            g2.fillRect(0, 0, w, h);
        } else {
            // Borde Normal
            g2.setColor(colorBorde);
            g2.setStroke(new BasicStroke(1));
            g2.drawRect(0, 0, w - 1, h - 1);
        }

        // 3. Personaje (Igual)
        if (imagenPersonaje != null) {
            int lado = Math.min(w, h) - 14; // Un poco más pequeño para dejar espacio a la barra
            int xImg = (w - lado) / 2;
            int yImg = (h - lado) / 2 - 3; // Subimos un poco la imagen
            g2.drawImage(imagenPersonaje, xImg, yImg, lado, lado, null);
        } else {
            String texto = getText();
            if (texto != null && !texto.isEmpty()) {
                if (texto.contains("HEROE")) g2.setColor(new Color(59, 130, 246));
                else if (texto.contains("ENEM")) g2.setColor(new Color(239, 68, 68));
                else if (texto.contains("JEFE")) g2.setColor(new Color(168, 85, 247));
                
                int lado = Math.min(w, h) - 20;
                g2.fillOval((w - lado)/2, (h - lado)/2 - 3, lado, lado);
            }
        }

        // 4. NUEVO: BARRA DE VIDA
        if (vidaMaxima > 0) {
            int barHeight = 5;
            int barWidth = w - 10;
            int barX = 5;
            int barY = h - barHeight - 4; // Pegado abajo

            // Fondo de la barra (Negro/Gris)
            g2.setColor(new Color(20, 20, 20));
            g2.fillRoundRect(barX, barY, barWidth, barHeight, 2, 2);

            // Cálculo de porcentaje
            float porcentaje = (float) vidaActual / vidaMaxima;
            int fillWidth = (int) (barWidth * porcentaje);

            // Color según daño (Verde > Amarillo > Rojo)
            if (porcentaje > 0.6) g2.setColor(new Color(34, 197, 94));      // Verde
            else if (porcentaje > 0.25) g2.setColor(new Color(234, 179, 8)); // Amarillo
            else g2.setColor(new Color(239, 68, 68));                        // Rojo

            g2.fillRoundRect(barX, barY, fillWidth, barHeight, 2, 2);
            
            // Borde fino para la barra
            g2.setColor(new Color(255,255,255,50));
            g2.drawRoundRect(barX, barY, barWidth, barHeight, 2, 2);
        }

        // Hover
        if (getModel().isRollover()) {
            g2.setColor(new Color(255, 255, 255, 30));
            g2.fillRect(0, 0, w, h);
        }
    }
    public void setSeleccionado(boolean sel) {
        this.seleccionado = sel;
        repaint();
    }
    
    
}
