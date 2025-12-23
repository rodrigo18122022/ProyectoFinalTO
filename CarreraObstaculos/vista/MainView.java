package CarreraObstaculos.vista;

import CarreraObstaculos.vista.panels.*;
import CarreraObstaculos.controlador.GameController;
import CarreraObstaculos.modelo.GameModel;
import CarreraObstaculos.modelo.GameOptions;
import CarreraObstaculos.modelo.BestTimeManager;
import javax.swing.*;
import java.awt.*;

/**
 * Vista principal que contiene todas las pantallas usando CardLayout
 */
public class MainView extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainContainer;
    
    // Paneles
    private MenuPanel menuPanel;
    private LevelSelectPanel levelSelectPanel;
    private ControlsPanel controlsPanel;
    private OptionsPanel optionsPanel;
    private GamePanel gamePanel;
    private ResultsPanel resultsPanel;
    
    private GameController controller;
    
    // Constantes de pantallas
    public static final String MENU = "MENU";
    public static final String LEVEL_SELECT = "LEVEL_SELECT";
    public static final String CONTROLS = "CONTROLS";
    public static final String OPTIONS = "OPTIONS";
    public static final String GAME = "GAME";
    public static final String RESULTS = "RESULTS";
    
    public MainView() {
        setTitle("Carrera de Obstaculos 2D");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);
        setResizable(false);
        
        initComponents();
    }
    
    private void initComponents() {
        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);
        
        // Crear paneles
        menuPanel = new MenuPanel();
        levelSelectPanel = new LevelSelectPanel();
        controlsPanel = new ControlsPanel();
        optionsPanel = new OptionsPanel();
        gamePanel = new GamePanel();
        resultsPanel = new ResultsPanel();
        
        // Agregar paneles al contenedor
        mainContainer.add(menuPanel, MENU);
        mainContainer.add(levelSelectPanel, LEVEL_SELECT);
        mainContainer.add(controlsPanel, CONTROLS);
        mainContainer.add(optionsPanel, OPTIONS);
        mainContainer.add(gamePanel, GAME);
        mainContainer.add(resultsPanel, RESULTS);
        
        add(mainContainer);
        
        // Mostrar menú inicial
        showScreen(MENU);
    }
    
    public void setController(GameController controller) {
        this.controller = controller;
        
        // Pasar controller a los paneles
        menuPanel.setController(controller);
        levelSelectPanel.setController(controller);
        controlsPanel.setController(controller);
        optionsPanel.setController(controller);
        resultsPanel.setController(controller);
    }
    
    public void showScreen(String screenName) {
        cardLayout.show(mainContainer, screenName);
        
        // Si es el panel del juego, darle foco para el teclado
        if (screenName.equals(GAME)) {
            gamePanel.requestFocusInWindow();
        }
    }
    
    public void updateLevelSelect(BestTimeManager bestTimeManager) {
        levelSelectPanel.updateLevelList(bestTimeManager);
    }
    
    public void updateOptions(GameOptions options) {
        optionsPanel.updateFromOptions(options);
    }
    
    public void updateResults(long time, Long bestTime, int deaths, boolean newRecord, boolean hasNextLevel) {
        resultsPanel.updateResults(time, bestTime, deaths, newRecord, hasNextLevel);
    }
    
    public void setGameModel(GameModel model) {
        gamePanel.setModel(model);
    }
    
    public GamePanel getGamePanel() {
        return gamePanel;
    }
    
    public void repaintGame() {
        gamePanel.repaint();
    }
}
