package CarreraObstaculos.vista.panels;

import CarreraObstaculos.vista.*;
import CarreraObstaculos.controlador.GameController;
import CarreraObstaculos.modelo.BestTimeManager;
import javax.swing.*;
import java.awt.*;

/**
 * Panel de resultados tras completar un nivel
 */
public class ResultsPanel extends JPanel {
    private GameController controller;
    
    private JLabel titleLabel;
    private JLabel timeLabel;
    private JLabel bestTimeLabel;
    private JLabel deathsLabel;
    private JLabel recordLabel;
    private StyledButton retryButton;
    private StyledButton nextLevelButton;
    private StyledButton menuButton;
    
    public ResultsPanel() {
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
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        
        // Título
        titleLabel = new JLabel("NIVEL COMPLETADO!");
        titleLabel.setFont(ColorScheme.TITLE_FONT);
        titleLabel.setForeground(ColorScheme.SUCCESS);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Panel de estadísticas
        JPanel statsPanel = new JPanel();
        statsPanel.setBackground(ColorScheme.BG_PANEL);
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));
        statsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ColorScheme.BORDER, 1),
            BorderFactory.createEmptyBorder(25, 40, 25, 40)
        ));
        statsPanel.setMaximumSize(new Dimension(400, 250));
        statsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        timeLabel = new JLabel("Tiempo: --:--:---");
        timeLabel.setFont(ColorScheme.SUBTITLE_FONT);
        timeLabel.setForeground(ColorScheme.TEXT_PRIMARY);
        timeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        bestTimeLabel = new JLabel("Mejor tiempo: --:--:---");
        bestTimeLabel.setFont(ColorScheme.TEXT_FONT);
        bestTimeLabel.setForeground(ColorScheme.SUCCESS);
        bestTimeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        deathsLabel = new JLabel("Muertes: 0");
        deathsLabel.setFont(ColorScheme.TEXT_FONT);
        deathsLabel.setForeground(ColorScheme.DANGER);
        deathsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        recordLabel = new JLabel("");
        recordLabel.setFont(ColorScheme.BUTTON_FONT);
        recordLabel.setForeground(ColorScheme.WARNING);
        recordLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        statsPanel.add(timeLabel);
        statsPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        statsPanel.add(bestTimeLabel);
        statsPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        statsPanel.add(deathsLabel);
        statsPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        statsPanel.add(recordLabel);
        
        // Botones
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setBackground(ColorScheme.BG_DARK);
        buttonsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 0));
        
        retryButton = new StyledButton("Reintentar");
        nextLevelButton = new StyledButton("Siguiente Nivel");
        menuButton = new StyledButton("Menu Principal");
        
        retryButton.addActionListener(e -> {
            if (controller != null) controller.restartLevel();
        });
        
        nextLevelButton.addActionListener(e -> {
            if (controller != null) controller.nextLevel();
        });
        
        menuButton.addActionListener(e -> {
            if (controller != null) controller.showMenu();
        });
        
        buttonsPanel.add(retryButton);
        buttonsPanel.add(nextLevelButton);
        buttonsPanel.add(menuButton);
        
        mainPanel.add(Box.createVerticalGlue());
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        mainPanel.add(statsPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        mainPanel.add(buttonsPanel);
        mainPanel.add(Box.createVerticalGlue());
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    public void updateResults(long time, Long bestTime, int deaths, boolean newRecord, boolean hasNextLevel) {
        timeLabel.setText("Tiempo: " + BestTimeManager.formatTime(time));
        bestTimeLabel.setText("Mejor tiempo: " + (bestTime != null ? BestTimeManager.formatTime(bestTime) : "--:--:---"));
        deathsLabel.setText("Muertes: " + deaths);
        
        if (newRecord) {
            recordLabel.setText("NUEVO RECORD!");
            recordLabel.setVisible(true);
        } else {
            recordLabel.setVisible(false);
        }
        
        nextLevelButton.setEnabled(hasNextLevel);
        nextLevelButton.setVisible(hasNextLevel);
    }
}
