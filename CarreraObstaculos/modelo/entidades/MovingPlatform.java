package CarreraObstaculos.modelo.entidades;

/**
 * Plataforma que se mueve entre dos puntos
 */
public class MovingPlatform extends Platform {
    private double startX, startY;
    private double endX, endY;
    private double speed;
    private boolean movingToEnd = true;
    
    public MovingPlatform(double x, double y, int width, int height, 
                          double endX, double endY, double speed) {
        super(x, y, width, height);
        this.startX = x;
        this.startY = y;
        this.endX = endX;
        this.endY = endY;
        this.speed = speed;
    }
    
    public void update() {
        double targetX = movingToEnd ? endX : startX;
        double targetY = movingToEnd ? endY : startY;
        
        double dx = targetX - x;
        double dy = targetY - y;
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        if (distance < speed) {
            x = targetX;
            y = targetY;
            movingToEnd = !movingToEnd;
        } else {
            x += (dx / distance) * speed;
            y += (dy / distance) * speed;
        }
    }
    
    public double getMovementX() {
        double targetX = movingToEnd ? endX : startX;
        double dx = targetX - x;
        double distance = Math.sqrt(dx * dx + (movingToEnd ? endY - y : startY - y) * (movingToEnd ? endY - y : startY - y));
        if (distance < speed) return 0;
        return (dx / distance) * speed;
    }
}
