package CarreraObstaculos.modelo.entidades;

/**
 * Checkpoint para guardar progreso
 */
public class Checkpoint extends Entity {
    private boolean activated = false;
    
    public Checkpoint(double x, double y, int width, int height) {
        super(x, y, width, height);
    }
    
    public boolean isActivated() {
        return activated;
    }
    
    public void activate() {
        this.activated = true;
    }
    
    public void reset() {
        this.activated = false;
    }
}
