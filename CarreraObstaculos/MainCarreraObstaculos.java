package CarreraObstaculos;

import CarreraObstaculos.vista.MainView;
import CarreraObstaculos.controlador.GameController;
import javax.swing.*;

/**
 * Punto de entrada del modo Carrera de Obstaculos
 * Sistema MVC en Java Swing
 */
public class MainCarreraObstaculos {
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainView view = new MainView();
            GameController controller = new GameController(view);
            view.setController(controller);
            view.setVisible(true);
        });
    }
}
