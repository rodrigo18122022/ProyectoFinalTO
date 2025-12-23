package CarreraObstaculos.vista;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Botón estilizado consistente con el diseño del proyecto
 */
public class StyledButton extends JButton {
    private Color normalBg;
    private Color hoverBg;
    private Color borderColor;
    
    public StyledButton(String text) {
        this(text, ColorScheme.BG_PANEL, ColorScheme.PRIMARY, ColorScheme.CYAN);
    }
    
    public StyledButton(String text, Color normalBg, Color hoverBg, Color borderColor) {
        super(text);
        this.normalBg = normalBg;
        this.hoverBg = hoverBg;
        this.borderColor = borderColor;
        
        setupStyle();
        setupHoverEffect();
    }
    
    private void setupStyle() {
        setFont(ColorScheme.BUTTON_FONT);
        setForeground(ColorScheme.TEXT_PRIMARY);
        setBackground(normalBg);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 2),
            BorderFactory.createEmptyBorder(12, 30, 12, 30)
        ));
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setContentAreaFilled(false);
        setOpaque(true);
    }
    
    private void setupHoverEffect() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(hoverBg);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(normalBg);
            }
        });
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(getBackground());
        g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        g2d.dispose();
        super.paintComponent(g);
    }
}
