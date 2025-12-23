package CarreraObstaculos.modelo;

import CarreraObstaculos.modelo.entidades.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Contenedor de un nivel con todas sus entidades
 */
public class Level {
    private String name;
    private int levelNumber;
    private double playerStartX, playerStartY;
    
    private List<Platform> platforms = new ArrayList<>();
    private List<MovingPlatform> movingPlatforms = new ArrayList<>();
    private List<Trap> traps = new ArrayList<>();
    private List<Checkpoint> checkpoints = new ArrayList<>();
    private Goal goal;
    
    // Dimensiones del nivel
    private int width = 1200;
    private int height = 600;
    private int deathY = 700; // Límite de caída
    
    public Level(String name, int levelNumber, double playerStartX, double playerStartY) {
        this.name = name;
        this.levelNumber = levelNumber;
        this.playerStartX = playerStartX;
        this.playerStartY = playerStartY;
    }
    
    // Métodos para agregar entidades
    public void addPlatform(Platform p) { platforms.add(p); }
    public void addMovingPlatform(MovingPlatform p) { movingPlatforms.add(p); }
    public void addTrap(Trap t) { traps.add(t); }
    public void addCheckpoint(Checkpoint c) { checkpoints.add(c); }
    public void setGoal(Goal g) { this.goal = g; }
    
    // Getters
    public String getName() { return name; }
    public int getLevelNumber() { return levelNumber; }
    public double getPlayerStartX() { return playerStartX; }
    public double getPlayerStartY() { return playerStartY; }
    public List<Platform> getPlatforms() { return platforms; }
    public List<MovingPlatform> getMovingPlatforms() { return movingPlatforms; }
    public List<Trap> getTraps() { return traps; }
    public List<Checkpoint> getCheckpoints() { return checkpoints; }
    public Goal getGoal() { return goal; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public int getDeathY() { return deathY; }
    
    public void setDimensions(int width, int height, int deathY) {
        this.width = width;
        this.height = height;
        this.deathY = deathY;
    }
    
    public void resetCheckpoints() {
        for (Checkpoint c : checkpoints) {
            c.reset();
        }
    }
    
    public void update() {
        for (MovingPlatform mp : movingPlatforms) {
            mp.update();
        }
    }
}
