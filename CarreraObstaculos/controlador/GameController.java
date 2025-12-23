package CarreraObstaculos.controlador;

import CarreraObstaculos.modelo.*;
import CarreraObstaculos.vista.MainView;
import javax.swing.*;
import java.awt.event.*;

/**
 * Controlador principal - Maneja input, game loop y coordinación
 */
public class GameController {
    private GameModel model;
    private MainView view;
    private Timer gameLoop;
    private InputHandler inputHandler;
    
    // Configuración del game loop
    private static final int FPS = 60;
    private static final int FRAME_TIME = 1000 / FPS;
    
    public GameController(MainView view) {
        this.view = view;
        this.model = new GameModel();
        
        // Configurar input handler
        inputHandler = new InputHandler(this);
        view.getGamePanel().addKeyListener(inputHandler);
        view.getGamePanel().setFocusable(true);
        
        // Configurar game loop
        gameLoop = new Timer(FRAME_TIME, e -> gameUpdate());
        gameLoop.setRepeats(true);
    }
    
    private void gameUpdate() {
        if (model.getState() == GameState.PLAYING) {
            model.update();
            view.repaintGame();
            
            // Verificar si el estado cambió a victoria
            if (model.getState() == GameState.VICTORY) {
                gameLoop.stop();
                showResults();
            }
        } else if (model.getState() == GameState.PAUSED) {
            view.repaintGame();
        }
    }
    
    // Métodos de navegación
    public void showMenu() {
        gameLoop.stop();
        model.setState(GameState.MENU);
        view.showScreen(MainView.MENU);
    }
    
    public void showLevelSelect() {
        view.updateLevelSelect(model.getBestTimeManager());
        model.setState(GameState.LEVEL_SELECT);
        view.showScreen(MainView.LEVEL_SELECT);
    }
    
    public void showControls() {
        model.setState(GameState.CONTROLS);
        view.showScreen(MainView.CONTROLS);
    }
    
    public void showOptions() {
        view.updateOptions(model.getOptions());
        model.setState(GameState.OPTIONS);
        view.showScreen(MainView.OPTIONS);
    }
    
    public void showResults() {
        Long bestTime = model.getBestTimeManager().getBestTime(model.getCurrentLevelNumber());
        view.updateResults(
            model.getFinalTime(),
            bestTime,
            model.getDeaths(),
            model.isNewRecord(),
            model.hasNextLevel()
        );
        view.showScreen(MainView.RESULTS);
    }
    
    // Métodos de control del juego
    public void startGame(int level) {
        model.startLevel(level);
        view.setGameModel(model);
        view.showScreen(MainView.GAME);
        view.getGamePanel().requestFocusInWindow();
        gameLoop.start();
    }
    
    public void pauseGame() {
        if (model.getState() == GameState.PLAYING) {
            model.pause();
        } else if (model.getState() == GameState.PAUSED) {
            model.resume();
        }
    }
    
    public void restartLevel() {
        model.restartLevel();
        view.setGameModel(model);
        view.showScreen(MainView.GAME);
        view.getGamePanel().requestFocusInWindow();
        if (!gameLoop.isRunning()) {
            gameLoop.start();
        }
    }
    
    public void nextLevel() {
        model.nextLevel();
        if (model.getState() == GameState.PLAYING) {
            view.setGameModel(model);
            view.showScreen(MainView.GAME);
            view.getGamePanel().requestFocusInWindow();
            if (!gameLoop.isRunning()) {
                gameLoop.start();
            }
        } else {
            showMenu();
        }
    }
    
    // Métodos de input del jugador
    public void moveLeft(boolean pressed) {
        if (model.getPlayer() != null) {
            model.getPlayer().setMovingLeft(pressed);
        }
    }
    
    public void moveRight(boolean pressed) {
        if (model.getPlayer() != null) {
            model.getPlayer().setMovingRight(pressed);
        }
    }
    
    public void jump(boolean pressed) {
        if (model.getPlayer() != null) {
            model.getPlayer().setJumping(pressed);
        }
    }
    
    // Getters
    public GameModel getModel() {
        return model;
    }
    
    public GameState getGameState() {
        return model.getState();
    }
}
