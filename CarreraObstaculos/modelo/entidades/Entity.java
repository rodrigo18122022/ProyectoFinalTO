package CarreraObstaculos.modelo.entidades;

import java.awt.Rectangle;

/**
 * Clase base para todas las entidades del juego
 */
public abstract class Entity {
    protected double x, y;
    protected int width, height;
    
    public Entity(double x, double y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }
    
    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, width, height);
    }
    
    public boolean collidesWith(Entity other) {
        return this.getBounds().intersects(other.getBounds());
    }
    
    // Getters
    public double getX() { return x; }
    public double getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    
    // Setters
    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }
}
