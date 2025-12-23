package CarreraObstaculos.modelo;

import CarreraObstaculos.modelo.entidades.*;
import java.awt.Rectangle;
import java.util.List;

/**
 * Modelo principal del juego - Contiene toda la lógica sin dependencias de UI
 */
public class GameModel {
    private GameState state = GameState.MENU;
    private GameOptions options = new GameOptions();
    private BestTimeManager bestTimeManager = new BestTimeManager();
    
    private Level currentLevel;
    private Player player;
    private int currentLevelNumber = 1;
    
    // Estadísticas del intento actual
    private long startTime;
    private long currentTime;
    private long finalTime;
    private int deaths;
    private boolean newRecord;
    
    public GameModel() {
        // Inicialización básica
    }
    
    public void startLevel(int levelNumber) {
        this.currentLevelNumber = levelNumber;
        this.currentLevel = LevelFactory.createLevel(levelNumber);
        this.player = new Player(currentLevel.getPlayerStartX(), currentLevel.getPlayerStartY());
        this.deaths = 0;
        this.currentTime = 0;
        this.finalTime = 0;
        this.newRecord = false;
        currentLevel.resetCheckpoints();
        state = GameState.PLAYING;
        startTime = System.currentTimeMillis();
    }
    
    public void update() {
        if (state != GameState.PLAYING) return;
        
        // Actualizar tiempo
        currentTime = System.currentTimeMillis() - startTime;
        
        // Actualizar nivel (plataformas móviles)
        currentLevel.update();
        
        // Guardar posición anterior del jugador
        double prevX = player.getX();
        double prevY = player.getY();
        
        // Actualizar jugador
        player.update();
        
        // Manejar colisiones
        handleCollisions(prevX, prevY);
        
        // Verificar condiciones de victoria/derrota
        checkGameConditions();
    }
    
    private void handleCollisions(double prevX, double prevY) {
        player.setOnGround(false);
        
        // Colisiones con plataformas estáticas
        for (Platform platform : currentLevel.getPlatforms()) {
            resolveCollision(platform, prevX, prevY);
        }
        
        // Colisiones con plataformas móviles
        for (MovingPlatform mp : currentLevel.getMovingPlatforms()) {
            if (resolveCollision(mp, prevX, prevY)) {
                // Si está sobre la plataforma móvil, mover al jugador con ella
                if (player.isOnGround()) {
                    player.setX(player.getX() + mp.getMovementX());
                }
            }
        }
    }
    
    private boolean resolveCollision(Platform platform, double prevX, double prevY) {
        Rectangle playerBounds = player.getBounds();
        Rectangle platformBounds = platform.getBounds();
        
        if (!playerBounds.intersects(platformBounds)) {
            return false;
        }
        
        // Calcular solapamiento
        double overlapLeft = (player.getX() + player.getWidth()) - platform.getX();
        double overlapRight = (platform.getX() + platform.getWidth()) - player.getX();
        double overlapTop = (player.getY() + player.getHeight()) - platform.getY();
        double overlapBottom = (platform.getY() + platform.getHeight()) - player.getY();
        
        // Encontrar el menor solapamiento
        double minOverlapX = Math.min(overlapLeft, overlapRight);
        double minOverlapY = Math.min(overlapTop, overlapBottom);
        
        if (minOverlapY < minOverlapX) {
            // Colisión vertical
            if (overlapTop < overlapBottom && player.getVelocityY() >= 0) {
                // Colisión desde arriba (aterrizaje)
                player.setY(platform.getY() - player.getHeight());
                player.setVelocityY(0);
                player.setOnGround(true);
            } else if (overlapBottom < overlapTop && player.getVelocityY() < 0) {
                // Colisión desde abajo (golpe en la cabeza)
                player.setY(platform.getY() + platform.getHeight());
                player.setVelocityY(0);
            }
        } else {
            // Colisión horizontal
            if (overlapLeft < overlapRight) {
                player.setX(platform.getX() - player.getWidth());
            } else {
                player.setX(platform.getX() + platform.getWidth());
            }
            player.setVelocityX(0);
        }
        
        return true;
    }
    
    private void checkGameConditions() {
        // Verificar caída fuera del mapa
        if (player.getY() > currentLevel.getDeathY()) {
            handleDeath();
            return;
        }
        
        // Verificar colisión con trampas
        for (Trap trap : currentLevel.getTraps()) {
            if (player.collidesWith(trap)) {
                handleDeath();
                return;
            }
        }
        
        // Verificar checkpoints (si están habilitados)
        if (options.isCheckpointsEnabled()) {
            for (Checkpoint checkpoint : currentLevel.getCheckpoints()) {
                if (!checkpoint.isActivated() && player.collidesWith(checkpoint)) {
                    checkpoint.activate();
                    player.setSpawnPoint(checkpoint.getX(), checkpoint.getY() - player.getHeight() + 10);
                }
            }
        }
        
        // Verificar victoria (meta)
        if (currentLevel.getGoal() != null && player.collidesWith(currentLevel.getGoal())) {
            handleVictory();
        }
    }
    
    private void handleDeath() {
        deaths++;
        player.respawn();
        // No cambiar startTime para mantener el tiempo corriendo
    }
    
    private void handleVictory() {
        finalTime = currentTime;
        newRecord = bestTimeManager.updateBestTime(currentLevelNumber, finalTime);
        state = GameState.VICTORY;
    }
    
    public void restartLevel() {
        startLevel(currentLevelNumber);
    }
    
    public void nextLevel() {
        if (currentLevelNumber < LevelFactory.getTotalLevels()) {
            startLevel(currentLevelNumber + 1);
        } else {
            state = GameState.MENU;
        }
    }
    
    public void pause() {
        if (state == GameState.PLAYING) {
            state = GameState.PAUSED;
        }
    }
    
    public void resume() {
        if (state == GameState.PAUSED) {
            state = GameState.PLAYING;
        }
    }
    
    // Getters
    public GameState getState() { return state; }
    public void setState(GameState state) { this.state = state; }
    public GameOptions getOptions() { return options; }
    public BestTimeManager getBestTimeManager() { return bestTimeManager; }
    public Level getCurrentLevel() { return currentLevel; }
    public Player getPlayer() { return player; }
    public int getCurrentLevelNumber() { return currentLevelNumber; }
    public long getCurrentTime() { return currentTime; }
    public long getFinalTime() { return finalTime; }
    public int getDeaths() { return deaths; }
    public boolean isNewRecord() { return newRecord; }
    
    public boolean hasNextLevel() {
        return currentLevelNumber < LevelFactory.getTotalLevels();
    }
}
