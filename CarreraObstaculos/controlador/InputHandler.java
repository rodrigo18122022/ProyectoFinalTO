package CarreraObstaculos.controlador;

import CarreraObstaculos.modelo.GameState;
import java.awt.event.*;

/**
 * Manejador de entrada de teclado
 */
public class InputHandler extends KeyAdapter {
    private GameController controller;
    
    public InputHandler(GameController controller) {
        this.controller = controller;
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        GameState state = controller.getGameState();
        int key = e.getKeyCode();
        
        if (state == GameState.PLAYING) {
            handlePlayingInput(key, true);
        } else if (state == GameState.PAUSED) {
            handlePausedInput(key);
        }
    }
    
    @Override
    public void keyReleased(KeyEvent e) {
        GameState state = controller.getGameState();
        int key = e.getKeyCode();
        
        if (state == GameState.PLAYING || state == GameState.PAUSED) {
            handlePlayingInput(key, false);
        }
    }
    
    private void handlePlayingInput(int key, boolean pressed) {
        switch (key) {
            // Movimiento izquierda
            case KeyEvent.VK_A:
            case KeyEvent.VK_LEFT:
                controller.moveLeft(pressed);
                break;
                
            // Movimiento derecha
            case KeyEvent.VK_D:
            case KeyEvent.VK_RIGHT:
                controller.moveRight(pressed);
                break;
                
            // Salto
            case KeyEvent.VK_W:
            case KeyEvent.VK_UP:
            case KeyEvent.VK_SPACE:
                controller.jump(pressed);
                break;
                
            // Pausa (solo en pressed)
            case KeyEvent.VK_ESCAPE:
            case KeyEvent.VK_P:
                if (pressed) controller.pauseGame();
                break;
                
            // Reiniciar (solo en pressed)
            case KeyEvent.VK_R:
                if (pressed) controller.restartLevel();
                break;
        }
    }
    
    private void handlePausedInput(int key) {
        switch (key) {
            // Reanudar
            case KeyEvent.VK_ESCAPE:
            case KeyEvent.VK_P:
                controller.pauseGame();
                break;
                
            // Reiniciar
            case KeyEvent.VK_R:
                controller.restartLevel();
                break;
                
            // Volver al menú
            case KeyEvent.VK_Q:
                controller.showMenu();
                break;
        }
    }
}
