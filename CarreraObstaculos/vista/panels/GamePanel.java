package CarreraObstaculos.vista.panels;

import CarreraObstaculos.vista.ColorScheme;
import CarreraObstaculos.modelo.*;
import CarreraObstaculos.modelo.entidades.*;
import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Panel principal del juego - Renderiza el nivel y el HUD
 */
public class GamePanel extends JPanel {
    private GameModel model;
    
    // Offset de cámara para seguir al jugador
    private double cameraX = 0;
    private double cameraY = 0;
    
    public GamePanel() {
        setBackground(ColorScheme.BG_DARK);
        setDoubleBuffered(true);
    }
    
    public void setModel(GameModel model) {
        this.model = model;
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        if (model == null || model.getCurrentLevel() == null || model.getPlayer() == null) {
            return;
        }
        
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Actualizar cámara para seguir al jugador
        updateCamera();
        
        // Guardar transformación original
        g2d.translate(-cameraX, -cameraY);
        
        // Renderizar entidades del nivel
        renderLevel(g2d);
        
        // Restaurar transformación
        g2d.translate(cameraX, cameraY);
        
        // Renderizar HUD (sin afectar por la cámara)
        renderHUD(g2d);
        
        // Renderizar overlay de pausa si está pausado
        if (model.getState() == GameState.PAUSED) {
            renderPauseOverlay(g2d);
        }
    }
    
    private void updateCamera() {
        Player player = model.getPlayer();
        Level level = model.getCurrentLevel();
        
        // Centrar cámara en el jugador
        double targetX = player.getX() - getWidth() / 2.0 + player.getWidth() / 2.0;
        double targetY = player.getY() - getHeight() / 2.0 + player.getHeight() / 2.0;
        
        // Limitar cámara a los bordes del nivel
        cameraX = Math.max(0, Math.min(targetX, level.getWidth() - getWidth()));
        cameraY = Math.max(0, Math.min(targetY, level.getHeight() - getHeight()));
        
        // Si el nivel es más pequeño que la pantalla, centrar
        if (level.getWidth() < getWidth()) cameraX = (level.getWidth() - getWidth()) / 2.0;
        if (level.getHeight() < getHeight()) cameraY = (level.getHeight() - getHeight()) / 2.0;
    }
    
    private void renderLevel(Graphics2D g2d) {
        Level level = model.getCurrentLevel();
        boolean showHitboxes = model.getOptions().isShowHitboxes();
        
        // Fondo del nivel
        g2d.setColor(ColorScheme.BG_MEDIUM);
        g2d.fillRect(0, 0, level.getWidth(), level.getHeight());
        
        // Plataformas estáticas
        g2d.setColor(ColorScheme.PLATFORM);
        for (Platform p : level.getPlatforms()) {
            g2d.fillRoundRect((int) p.getX(), (int) p.getY(), p.getWidth(), p.getHeight(), 5, 5);
        }
        
        // Plataformas móviles
        g2d.setColor(ColorScheme.MOVING_PLATFORM);
        for (MovingPlatform mp : level.getMovingPlatforms()) {
            g2d.fillRoundRect((int) mp.getX(), (int) mp.getY(), mp.getWidth(), mp.getHeight(), 5, 5);
        }
        
        // Trampas
        for (Trap t : level.getTraps()) {
            renderTrap(g2d, t);
        }
        
        // Checkpoints
        if (model.getOptions().isCheckpointsEnabled()) {
            for (Checkpoint c : level.getCheckpoints()) {
                renderCheckpoint(g2d, c);
            }
        }
        
        // Meta
        if (level.getGoal() != null) {
            renderGoal(g2d, level.getGoal());
        }
        
        // Jugador
        renderPlayer(g2d);
        
        // Hitboxes (modo debug)
        if (showHitboxes) {
            renderHitboxes(g2d);
        }
    }
    
    private void renderTrap(Graphics2D g2d, Trap trap) {
        int x = (int) trap.getX();
        int y = (int) trap.getY();
        int w = trap.getWidth();
        int h = trap.getHeight();
        
        g2d.setColor(ColorScheme.TRAP);
        
        // Dibujar spikes como triángulos
        int spikeWidth = 15;
        int numSpikes = w / spikeWidth;
        
        for (int i = 0; i < numSpikes; i++) {
            int[] xPoints = {x + i * spikeWidth, x + i * spikeWidth + spikeWidth / 2, x + (i + 1) * spikeWidth};
            int[] yPoints = {y + h, y, y + h};
            g2d.fillPolygon(xPoints, yPoints, 3);
        }
    }
    
    private void renderCheckpoint(Graphics2D g2d, Checkpoint checkpoint) {
        int x = (int) checkpoint.getX();
        int y = (int) checkpoint.getY();
        int w = checkpoint.getWidth();
        int h = checkpoint.getHeight();
        
        // Color según estado
        g2d.setColor(checkpoint.isActivated() ? ColorScheme.CHECKPOINT_ACTIVE : ColorScheme.CHECKPOINT_INACTIVE);
        
        // Dibujar bandera
        g2d.fillRect(x + w / 2 - 3, y, 6, h); // Asta
        
        int[] xPoints = {x + w / 2 + 3, x + w, x + w / 2 + 3};
        int[] yPoints = {y, y + 15, y + 30};
        g2d.fillPolygon(xPoints, yPoints, 3); // Bandera
    }
    
    private void renderGoal(Graphics2D g2d, Goal goal) {
        int x = (int) goal.getX();
        int y = (int) goal.getY();
        int w = goal.getWidth();
        int h = goal.getHeight();
        
        // Efecto de brillo
        g2d.setColor(new Color(34, 197, 94, 50));
        g2d.fillRect(x - 5, y - 5, w + 10, h + 10);
        
        // Marco de meta
        g2d.setColor(ColorScheme.GOAL);
        g2d.setStroke(new BasicStroke(4));
        g2d.drawRect(x, y, w, h);
        
        // Patrón de cuadros (bandera de meta)
        int squareSize = 10;
        for (int i = 0; i < w / squareSize; i++) {
            for (int j = 0; j < h / squareSize; j++) {
                if ((i + j) % 2 == 0) {
                    g2d.setColor(ColorScheme.GOAL);
                } else {
                    g2d.setColor(Color.WHITE);
                }
                g2d.fillRect(x + i * squareSize, y + j * squareSize, squareSize, squareSize);
            }
        }
    }
    
    private void renderPlayer(Graphics2D g2d) {
        Player player = model.getPlayer();
        int x = (int) player.getX();
        int y = (int) player.getY();
        int w = player.getWidth();
        int h = player.getHeight();
        
        // Cuerpo del jugador
        g2d.setColor(ColorScheme.PLAYER);
        g2d.fillRoundRect(x, y, w, h, 8, 8);
        
        // Ojos (dirección)
        g2d.setColor(Color.WHITE);
        int eyeY = y + 10;
        if (player.isMovingLeft()) {
            g2d.fillOval(x + 5, eyeY, 8, 8);
            g2d.fillOval(x + 15, eyeY, 8, 8);
        } else {
            g2d.fillOval(x + 7, eyeY, 8, 8);
            g2d.fillOval(x + 17, eyeY, 8, 8);
        }
        
        // Pupilas
        g2d.setColor(Color.BLACK);
        if (player.isMovingLeft()) {
            g2d.fillOval(x + 5, eyeY + 2, 4, 4);
            g2d.fillOval(x + 15, eyeY + 2, 4, 4);
        } else {
            g2d.fillOval(x + 11, eyeY + 2, 4, 4);
            g2d.fillOval(x + 21, eyeY + 2, 4, 4);
        }
    }
    
    private void renderHitboxes(Graphics2D g2d) {
        g2d.setColor(ColorScheme.HITBOX);
        g2d.setStroke(new BasicStroke(2));
        Level level = model.getCurrentLevel();
        
        // Hitbox del jugador
        Rectangle playerBounds = model.getPlayer().getBounds();
        g2d.drawRect(playerBounds.x, playerBounds.y, playerBounds.width, playerBounds.height);
        
        // Hitboxes de plataformas
        for (Platform p : level.getPlatforms()) {
            g2d.drawRect((int) p.getX(), (int) p.getY(), p.getWidth(), p.getHeight());
        }
        
        // Hitboxes de plataformas móviles
        for (MovingPlatform mp : level.getMovingPlatforms()) {
            g2d.drawRect((int) mp.getX(), (int) mp.getY(), mp.getWidth(), mp.getHeight());
        }
        
        // Hitboxes de trampas
        for (Trap t : level.getTraps()) {
            g2d.drawRect((int) t.getX(), (int) t.getY(), t.getWidth(), t.getHeight());
        }
        
        // Hitbox de meta
        if (level.getGoal() != null) {
            Goal goal = level.getGoal();
            g2d.drawRect((int) goal.getX(), (int) goal.getY(), goal.getWidth(), goal.getHeight());
        }
    }
    
    private void renderHUD(Graphics2D g2d) {
        int padding = 15;
        int hudHeight = 35;
        
        // Fondo del HUD
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRect(0, 0, getWidth(), hudHeight + padding * 2);
        
        g2d.setFont(ColorScheme.HUD_FONT);
        
        // Tiempo actual
        g2d.setColor(ColorScheme.TEXT_PRIMARY);
        String timeText = "Tiempo: " + BestTimeManager.formatTime(model.getCurrentTime());
        g2d.drawString(timeText, padding, padding + 20);
        
        // Muertes
        g2d.setColor(ColorScheme.DANGER);
        String deathsText = "Muertes: " + model.getDeaths();
        g2d.drawString(deathsText, padding + 180, padding + 20);
        
        // Mejor tiempo
        Long bestTime = model.getBestTimeManager().getBestTime(model.getCurrentLevelNumber());
        g2d.setColor(ColorScheme.SUCCESS);
        String bestText = "Mejor: " + (bestTime != null ? BestTimeManager.formatTime(bestTime) : "--:--:---");
        g2d.drawString(bestText, padding + 330, padding + 20);
        
        // Nivel actual
        g2d.setColor(ColorScheme.CYAN);
        String levelText = "Nivel " + model.getCurrentLevelNumber();
        g2d.drawString(levelText, padding + 500, padding + 20);
        
        // Estado de checkpoints
        g2d.setColor(model.getOptions().isCheckpointsEnabled() ? ColorScheme.SUCCESS : ColorScheme.TEXT_SECONDARY);
        String checkpointText = "Checkpoints: " + (model.getOptions().isCheckpointsEnabled() ? "ON" : "OFF");
        g2d.drawString(checkpointText, getWidth() - 150, padding + 20);
    }
    
    private void renderPauseOverlay(Graphics2D g2d) {
        // Fondo semi-transparente
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        // Texto de pausa
        g2d.setColor(ColorScheme.WARNING);
        g2d.setFont(ColorScheme.TITLE_FONT);
        String pauseText = "PAUSA";
        FontMetrics fm = g2d.getFontMetrics();
        int textX = (getWidth() - fm.stringWidth(pauseText)) / 2;
        g2d.drawString(pauseText, textX, getHeight() / 2 - 50);
        
        // Instrucciones
        g2d.setFont(ColorScheme.TEXT_FONT);
        g2d.setColor(ColorScheme.TEXT_SECONDARY);
        String[] instructions = {
            "ESC / P - Reanudar",
            "R - Reiniciar nivel",
            "Q - Volver al menu"
        };
        
        int y = getHeight() / 2;
        for (String instruction : instructions) {
            fm = g2d.getFontMetrics();
            textX = (getWidth() - fm.stringWidth(instruction)) / 2;
            g2d.drawString(instruction, textX, y);
            y += 30;
        }
    }
}
