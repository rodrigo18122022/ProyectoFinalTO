package CarreraObstaculos.vista;

import java.awt.Color;
import java.awt.Font;

/**
 * Esquema de colores y fuentes consistente para el modo Carrera de Obstaculos
 */
public class ColorScheme {
    // Colores de fondo
    public static final Color BG_DARK = new Color(15, 23, 42);
    public static final Color BG_MEDIUM = new Color(30, 41, 59);
    public static final Color BG_PANEL = new Color(51, 65, 85);
    
    // Colores de acento
    public static final Color PRIMARY = new Color(59, 130, 246);
    public static final Color PRIMARY_HOVER = new Color(96, 165, 250);
    public static final Color SUCCESS = new Color(34, 197, 94);
    public static final Color WARNING = new Color(251, 191, 36);
    public static final Color DANGER = new Color(239, 68, 68);
    public static final Color CYAN = new Color(100, 200, 255);
    
    // Colores de texto
    public static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    public static final Color TEXT_SECONDARY = new Color(148, 163, 184);
    
    // Colores de borde
    public static final Color BORDER = new Color(71, 85, 105);
    
    // Colores de entidades del juego
    public static final Color PLAYER = new Color(59, 130, 246);
    public static final Color PLATFORM = new Color(100, 116, 139);
    public static final Color MOVING_PLATFORM = new Color(139, 92, 246);
    public static final Color TRAP = new Color(239, 68, 68);
    public static final Color GOAL = new Color(34, 197, 94);
    public static final Color CHECKPOINT_INACTIVE = new Color(251, 191, 36);
    public static final Color CHECKPOINT_ACTIVE = new Color(34, 197, 94);
    public static final Color HITBOX = new Color(255, 255, 0, 128);
    
    // Fuentes
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 36);
    public static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font TEXT_FONT = new Font("Segoe UI", Font.PLAIN, 16);
    public static final Font HUD_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
}
