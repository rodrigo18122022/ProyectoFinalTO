package CarreraObstaculos.vista.panels;

import CarreraObstaculos.vista.*;
import CarreraObstaculos.controlador.GameController;
import javax.swing.*;
import java.awt.*;

/**
 * Panel del menú principal
 */
public class MenuPanel extends JPanel {
    private GameController controller;
    
    public MenuPanel() {
        setBackground(ColorScheme.BG_DARK);
        setLayout(new BorderLayout());
        initComponents();
    }
    
    public void setController(GameController controller) {
        this.controller = controller;
    }
    
    private void initComponents() {
        // Panel central con contenido
        JPanel centerPanel = new JPanel();
        centerPanel.setBackground(ColorScheme.BG_DARK);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        
        JLabel titleLabel = new JLabel("CARRERA DE OBSTACULOS");
        titleLabel.setFont(ColorScheme.TITLE_FONT);
        titleLabel.setForeground(ColorScheme.CYAN);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Modo Time Attack 2D");
        subtitleLabel.setFont(ColorScheme.SUBTITLE_FONT);
        subtitleLabel.setForeground(ColorScheme.TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Botones
        StyledButton playButton = new StyledButton("Jugar");
        StyledButton levelSelectButton = new StyledButton("Seleccionar Nivel");
        StyledButton controlsButton = new StyledButton("Controles");
        StyledButton optionsButton = new StyledButton("Opciones");
        StyledButton exitButton = new StyledButton("Salir");
        
        // Alinear botones
        playButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        levelSelectButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        controlsButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        optionsButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        exitButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Tamaño máximo de botones
        Dimension buttonSize = new Dimension(280, 50);
        playButton.setMaximumSize(buttonSize);
        levelSelectButton.setMaximumSize(buttonSize);
        controlsButton.setMaximumSize(buttonSize);
        optionsButton.setMaximumSize(buttonSize);
        exitButton.setMaximumSize(buttonSize);
        
        // Actions
        playButton.addActionListener(e -> {
            if (controller != null) controller.startGame(1);
        });
        levelSelectButton.addActionListener(e -> {
            if (controller != null) controller.showLevelSelect();
        });
        controlsButton.addActionListener(e -> {
            if (controller != null) controller.showControls();
        });
        optionsButton.addActionListener(e -> {
            if (controller != null) controller.showOptions();
        });
        exitButton.addActionListener(e -> System.exit(0));
        
        // Agregar componentes
        centerPanel.add(Box.createVerticalGlue());
        centerPanel.add(titleLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        centerPanel.add(subtitleLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 40)));
        centerPanel.add(playButton);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        centerPanel.add(levelSelectButton);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        centerPanel.add(controlsButton);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        centerPanel.add(optionsButton);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        centerPanel.add(exitButton);
        centerPanel.add(Box.createVerticalGlue());
        
        add(centerPanel, BorderLayout.CENTER);
    }
}
