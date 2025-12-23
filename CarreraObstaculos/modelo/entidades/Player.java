package CarreraObstaculos.modelo.entidades;

/**
 * Jugador con física de movimiento y salto
 */
public class Player extends Entity {
    // Constantes de física
    public static final double GRAVITY = 0.8;
    public static final double JUMP_FORCE = -15;
    public static final double MOVE_SPEED = 6;
    public static final double MAX_FALL_SPEED = 20;
    
    // Velocidades
    private double velocityX = 0;
    private double velocityY = 0;
    
    // Estados
    private boolean onGround = false;
    private boolean movingLeft = false;
    private boolean movingRight = false;
    private boolean jumping = false;
    
    // Spawn point
    private double spawnX, spawnY;
    
    public Player(double x, double y) {
        super(x, y, 30, 40);
        this.spawnX = x;
        this.spawnY = y;
    }
    
    public void update() {
        // Aplicar movimiento horizontal
        if (movingLeft && !movingRight) {
            velocityX = -MOVE_SPEED;
        } else if (movingRight && !movingLeft) {
            velocityX = MOVE_SPEED;
        } else {
            velocityX = 0;
        }
        
        // Aplicar gravedad
        if (!onGround) {
            velocityY += GRAVITY;
            if (velocityY > MAX_FALL_SPEED) {
                velocityY = MAX_FALL_SPEED;
            }
        }
        
        // Aplicar salto
        if (jumping && onGround) {
            velocityY = JUMP_FORCE;
            onGround = false;
            jumping = false;
        }
        
        // Actualizar posición
        x += velocityX;
        y += velocityY;
    }
    
    public void respawn() {
        x = spawnX;
        y = spawnY;
        velocityX = 0;
        velocityY = 0;
        onGround = false;
    }
    
    public void setSpawnPoint(double x, double y) {
        this.spawnX = x;
        this.spawnY = y;
    }
    
    // Getters y Setters
    public double getVelocityX() { return velocityX; }
    public double getVelocityY() { return velocityY; }
    public void setVelocityX(double vx) { this.velocityX = vx; }
    public void setVelocityY(double vy) { this.velocityY = vy; }
    
    public boolean isOnGround() { return onGround; }
    public void setOnGround(boolean onGround) { this.onGround = onGround; }
    
    public void setMovingLeft(boolean moving) { this.movingLeft = moving; }
    public void setMovingRight(boolean moving) { this.movingRight = moving; }
    public void setJumping(boolean jumping) { this.jumping = jumping; }
    
    public boolean isMovingLeft() { return movingLeft; }
    public boolean isMovingRight() { return movingRight; }
    
    public double getSpawnX() { return spawnX; }
    public double getSpawnY() { return spawnY; }
}
