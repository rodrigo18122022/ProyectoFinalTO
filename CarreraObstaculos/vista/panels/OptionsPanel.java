package CarreraObstaculos.vista.panels;

import CarreraObstaculos.vista.*;
import CarreraObstaculos.controlador.GameController;
import CarreraObstaculos.modelo.GameOptions;
import javax.swing.*;
import java.awt.*;

/**
 * Panel de opciones del juego
 */
public class OptionsPanel extends JPanel {
    private GameController controller;
    private JToggleButton checkpointsToggle;
    private JToggleButton hitboxesToggle;
    
    public OptionsPanel() {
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
        JLabel titleLabel = new JLabel("OPCIONES");
        titleLabel.setFont(ColorScheme.SUBTITLE_FONT);
        titleLabel.setForeground(ColorScheme.CYAN);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Panel de opciones
        JPanel optionsContainer = new JPanel();
        optionsContainer.setBackground(ColorScheme.BG_PANEL);
        optionsContainer.setLayout(new BoxLayout(optionsContainer, BoxLayout.Y_AXIS));
        optionsContainer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ColorScheme.BORDER, 1),
            BorderFactory.createEmptyBorder(25, 40, 25, 40)
        ));
        optionsContainer.setMaximumSize(new Dimension(450, 200));
        optionsContainer.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Opción de checkpoints
        JPanel checkpointOption = createOptionRow("Checkpoints", true);
        checkpointsToggle = (JToggleButton) ((BorderLayout) checkpointOption.getLayout())
            .getLayoutComponent(BorderLayout.EAST);
        
        // Opción de hitboxes
        JPanel hitboxOption = createOptionRow("Mostrar Hitboxes (Debug)", false);
        hitboxesToggle = (JToggleButton) ((BorderLayout) hitboxOption.getLayout())
            .getLayoutComponent(BorderLayout.EAST);
        
        optionsContainer.add(checkpointOption);
        optionsContainer.add(Box.createRigidArea(new Dimension(0, 15)));
        optionsContainer.add(hitboxOption);
        
        // Botón volver
        StyledButton backButton = new StyledButton("Volver");
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        backButton.setMaximumSize(new Dimension(200, 45));
        backButton.addActionListener(e -> {
            if (controller != null) controller.showMenu();
        });
        
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        mainPanel.add(optionsContainer);
        mainPanel.add(Box.createVerticalGlue());
        mainPanel.add(backButton);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private JPanel createOptionRow(String label, boolean defaultValue) {
        JPanel row = new JPanel(new BorderLayout(20, 0));
        row.setBackground(ColorScheme.BG_PANEL);
        row.setMaximumSize(new Dimension(400, 40));
        
        JLabel nameLabel = new JLabel(label);
        nameLabel.setFont(ColorScheme.TEXT_FONT);
        nameLabel.setForeground(ColorScheme.TEXT_PRIMARY);
        
        JToggleButton toggle = new JToggleButton(defaultValue ? "ON" : "OFF");
        toggle.setSelected(defaultValue);
        toggle.setFont(ColorScheme.SMALL_FONT);
        toggle.setForeground(ColorScheme.TEXT_PRIMARY);
        toggle.setBackground(defaultValue ? ColorScheme.SUCCESS : ColorScheme.BG_MEDIUM);
        toggle.setPreferredSize(new Dimension(70, 30));
        toggle.setFocusPainted(false);
        toggle.setBorder(BorderFactory.createLineBorder(ColorScheme.BORDER));
        
        toggle.addActionListener(e -> {
            boolean selected = toggle.isSelected();
            toggle.setText(selected ? "ON" : "OFF");
            toggle.setBackground(selected ? ColorScheme.SUCCESS : ColorScheme.BG_MEDIUM);
            
            if (controller != null) {
                if (toggle == checkpointsToggle) {
                    controller.getModel().getOptions().setCheckpointsEnabled(selected);
                } else if (toggle == hitboxesToggle) {
                    controller.getModel().getOptions().setShowHitboxes(selected);
                }
            }
        });
        
        row.add(nameLabel, BorderLayout.CENTER);
        row.add(toggle, BorderLayout.EAST);
        
        return row;
    }
    
    public void updateFromOptions(GameOptions options) {
        if (checkpointsToggle != null) {
            checkpointsToggle.setSelected(options.isCheckpointsEnabled());
            checkpointsToggle.setText(options.isCheckpointsEnabled() ? "ON" : "OFF");
            checkpointsToggle.setBackground(options.isCheckpointsEnabled() ? 
                ColorScheme.SUCCESS : ColorScheme.BG_MEDIUM);
        }
        if (hitboxesToggle != null) {
            hitboxesToggle.setSelected(options.isShowHitboxes());
            hitboxesToggle.setText(options.isShowHitboxes() ? "ON" : "OFF");
            hitboxesToggle.setBackground(options.isShowHitboxes() ? 
                ColorScheme.SUCCESS : ColorScheme.BG_MEDIUM);
        }
    }
}
