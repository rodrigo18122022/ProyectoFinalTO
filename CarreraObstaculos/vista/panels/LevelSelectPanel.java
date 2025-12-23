package CarreraObstaculos.vista.panels;

import CarreraObstaculos.vista.*;
import CarreraObstaculos.controlador.GameController;
import CarreraObstaculos.modelo.BestTimeManager;
import CarreraObstaculos.modelo.LevelFactory;
import javax.swing.*;
import java.awt.*;

/**
 * Panel de selección de nivel
 */
public class LevelSelectPanel extends JPanel {
    private GameController controller;
    private JPanel levelsContainer;
    
    public LevelSelectPanel() {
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
        JLabel titleLabel = new JLabel("SELECCIONAR NIVEL");
        titleLabel.setFont(ColorScheme.SUBTITLE_FONT);
        titleLabel.setForeground(ColorScheme.CYAN);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Contenedor de niveles
        levelsContainer = new JPanel();
        levelsContainer.setBackground(ColorScheme.BG_DARK);
        levelsContainer.setLayout(new BoxLayout(levelsContainer, BoxLayout.Y_AXIS));
        
        // Botón volver
        StyledButton backButton = new StyledButton("Volver");
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        backButton.setMaximumSize(new Dimension(200, 45));
        backButton.addActionListener(e -> {
            if (controller != null) controller.showMenu();
        });
        
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        mainPanel.add(levelsContainer);
        mainPanel.add(Box.createVerticalGlue());
        mainPanel.add(backButton);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    public void updateLevelList(BestTimeManager bestTimeManager) {
        levelsContainer.removeAll();
        
        int totalLevels = LevelFactory.getTotalLevels();
        String[] levelNames = {"Tutorial", "Intermedio", "Dificil", "Experto", "Maestro"};
        
        for (int i = 1; i <= totalLevels; i++) {
            final int levelNum = i;
            JPanel levelCard = createLevelCard(levelNum, levelNames[i-1], bestTimeManager.getBestTime(i));
            levelsContainer.add(levelCard);
            levelsContainer.add(Box.createRigidArea(new Dimension(0, 15)));
        }
        
        levelsContainer.revalidate();
        levelsContainer.repaint();
    }
    
    private JPanel createLevelCard(int levelNum, String name, Long bestTime) {
        JPanel card = new JPanel();
        card.setBackground(ColorScheme.BG_PANEL);
        card.setLayout(new BorderLayout(15, 0));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ColorScheme.BORDER, 1),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        card.setMaximumSize(new Dimension(500, 80));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Info del nivel
        JPanel infoPanel = new JPanel();
        infoPanel.setBackground(ColorScheme.BG_PANEL);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        
        JLabel nameLabel = new JLabel("Nivel " + levelNum + ": " + name);
        nameLabel.setFont(ColorScheme.BUTTON_FONT);
        nameLabel.setForeground(ColorScheme.TEXT_PRIMARY);
        
        String timeText = bestTime != null ? 
            "Mejor tiempo: " + BestTimeManager.formatTime(bestTime) : 
            "Sin completar";
        JLabel timeLabel = new JLabel(timeText);
        timeLabel.setFont(ColorScheme.SMALL_FONT);
        timeLabel.setForeground(bestTime != null ? ColorScheme.SUCCESS : ColorScheme.TEXT_SECONDARY);
        
        infoPanel.add(nameLabel);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        infoPanel.add(timeLabel);
        
        // Botón jugar
        StyledButton playBtn = new StyledButton("Jugar");
        playBtn.setPreferredSize(new Dimension(100, 40));
        playBtn.addActionListener(e -> {
            if (controller != null) controller.startGame(levelNum);
        });
        
        card.add(infoPanel, BorderLayout.CENTER);
        card.add(playBtn, BorderLayout.EAST);
        
        return card;
    }
}
