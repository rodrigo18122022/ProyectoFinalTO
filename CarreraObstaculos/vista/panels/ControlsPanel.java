package CarreraObstaculos.vista.panels;

import CarreraObstaculos.vista.*;
import CarreraObstaculos.controlador.GameController;
import javax.swing.*;
import java.awt.*;

/**
 * Panel que muestra los controles del juego
 */
public class ControlsPanel extends JPanel {
    private GameController controller;
    
    public ControlsPanel() {
        setBackground(ColorScheme.BG_DARK);
        setLayout(new BorderLayout());
        initComponents();
    }
    
    public void setController(GameController controller) {
        this.controller = controller;
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(ColorScheme.BG_DARK);
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));
        
        // Título
        JLabel titleLabel = new JLabel("CONTROLES");
        titleLabel.setFont(ColorScheme.SUBTITLE_FONT);
        titleLabel.setForeground(ColorScheme.CYAN);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Panel de controles
        JPanel controlsContainer = new JPanel();
        controlsContainer.setBackground(ColorScheme.BG_PANEL);
        controlsContainer.setLayout(new GridLayout(6, 2, 20, 15));
        controlsContainer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ColorScheme.BORDER, 1),
            BorderFactory.createEmptyBorder(25, 40, 25, 40)
        ));
        controlsContainer.setMaximumSize(new Dimension(450, 300));
        controlsContainer.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Agregar controles
        addControlRow(controlsContainer, "Mover Izquierda", "A / Flecha Izq");
        addControlRow(controlsContainer, "Mover Derecha", "D / Flecha Der");
        addControlRow(controlsContainer, "Saltar", "W / Espacio / Flecha Arriba");
        addControlRow(controlsContainer, "Pausar", "ESC / P");
        addControlRow(controlsContainer, "Reiniciar", "R");
        addControlRow(controlsContainer, "Volver al Menu", "Q (en pausa)");
        
        // Botón volver
        StyledButton backButton = new StyledButton("Volver");
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        backButton.setMaximumSize(new Dimension(200, 45));
        backButton.addActionListener(e -> {
            if (controller != null) controller.showMenu();
        });
        
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        mainPanel.add(controlsContainer);
        mainPanel.add(Box.createVerticalGlue());
        mainPanel.add(backButton);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private void addControlRow(JPanel panel, String action, String key) {
        JLabel actionLabel = new JLabel(action);
        actionLabel.setFont(ColorScheme.TEXT_FONT);
        actionLabel.setForeground(ColorScheme.TEXT_PRIMARY);
        
        JLabel keyLabel = new JLabel(key);
        keyLabel.setFont(ColorScheme.TEXT_FONT);
        keyLabel.setForeground(ColorScheme.WARNING);
        keyLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        
        panel.add(actionLabel);
        panel.add(keyLabel);
    }
}
