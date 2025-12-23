package CarreraObstaculos.modelo;

/**
 * Opciones de configuración del juego
 */
public class GameOptions {
    private boolean checkpointsEnabled = true;
    private boolean showHitboxes = false;
    
    public boolean isCheckpointsEnabled() {
        return checkpointsEnabled;
    }
    
    public void setCheckpointsEnabled(boolean enabled) {
        this.checkpointsEnabled = enabled;
    }
    
    public boolean isShowHitboxes() {
        return showHitboxes;
    }
    
    public void setShowHitboxes(boolean show) {
        this.showHitboxes = show;
    }
    
    public void toggleCheckpoints() {
        this.checkpointsEnabled = !this.checkpointsEnabled;
    }
    
    public void toggleHitboxes() {
        this.showHitboxes = !this.showHitboxes;
    }
}
