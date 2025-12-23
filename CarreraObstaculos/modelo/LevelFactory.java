package CarreraObstaculos.modelo;

import CarreraObstaculos.modelo.entidades.*;

/**
 * Fábrica de niveles predefinidos
 */
public class LevelFactory {
    
    public static Level createLevel(int levelNumber) {
        switch (levelNumber) {
            case 1: return createLevel1();
            case 2: return createLevel2();
            case 3: return createLevel3();
            case 4: return createLevel4();
            case 5: return createLevel5();
            default: return createLevel1();
        }
    }
    
    public static int getTotalLevels() {
        return 5;
    }
    
    /**
     * Nivel 1: Tutorial - Plataformas simples y trampas evitables
     */
    private static Level createLevel1() {
        Level level = new Level("Tutorial", 1, 50, 450);
        level.setDimensions(1200, 600, 700);
        
        // Suelo inicial
        level.addPlatform(new Platform(0, 520, 300, 40));
        
        // Plataformas intermedias
        level.addPlatform(new Platform(350, 480, 150, 30));
        level.addPlatform(new Platform(550, 420, 150, 30));
        
        level.addPlatform(new Platform(750, 360, 180, 30));
        level.addTrap(new Trap(750, 335, 40, 25));
        
        // Plataforma final
        level.addPlatform(new Platform(980, 320, 180, 40));
        
        // Meta
        level.setGoal(new Goal(1080, 240, 50, 80));
        
        return level;
    }
    
    /**
     * Nivel 2: Intermedio - Plataforma móvil y checkpoint
     */
    private static Level createLevel2() {
        Level level = new Level("Intermedio", 2, 50, 450);
        level.setDimensions(1400, 600, 700);
        
        // Suelo inicial
        level.addPlatform(new Platform(0, 520, 200, 40));
        
        level.addPlatform(new Platform(280, 460, 150, 30));
        
        level.addPlatform(new Platform(480, 400, 150, 30));
        level.addTrap(new Trap(580, 375, 40, 25));
        
        // Plataforma móvil horizontal
        level.addMovingPlatform(new MovingPlatform(680, 350, 100, 25, 850, 350, 2));
        
        // Checkpoint a mitad
        level.addPlatform(new Platform(950, 380, 150, 30));
        level.addCheckpoint(new Checkpoint(1000, 320, 40, 60));
        
        level.addPlatform(new Platform(1100, 320, 120, 30));
        
        level.addPlatform(new Platform(1250, 280, 150, 30));
        
        // Meta
        level.setGoal(new Goal(1300, 200, 50, 80));
        
        return level;
    }
    
    /**
     * Nivel 3: Difícil - Múltiples plataformas móviles y secciones exigentes
     */
    private static Level createLevel3() {
        Level level = new Level("Difícil", 3, 50, 450);
        level.setDimensions(1600, 600, 700);
        
        // Suelo inicial pequeño
        level.addPlatform(new Platform(0, 520, 150, 40));
        
        // Sección de saltos precisos
        level.addPlatform(new Platform(200, 470, 100, 25));
        level.addPlatform(new Platform(350, 420, 100, 25));
        level.addPlatform(new Platform(500, 370, 100, 25));
        
        // Primera plataforma móvil vertical
        level.addMovingPlatform(new MovingPlatform(650, 320, 90, 25, 650, 450, 2.5));
        
        level.addPlatform(new Platform(780, 400, 200, 30));
        level.addTrap(new Trap(855, 375, 50, 25));
        
        // Checkpoint
        level.addPlatform(new Platform(1020, 350, 120, 30));
        level.addCheckpoint(new Checkpoint(1055, 290, 40, 60));
        
        // Segunda plataforma móvil horizontal
        level.addMovingPlatform(new MovingPlatform(1180, 300, 100, 25, 1350, 300, 2.5));
        
        level.addPlatform(new Platform(1420, 250, 100, 25));
        
        level.addPlatform(new Platform(1500, 200, 120, 30));
        
        // Meta
        level.setGoal(new Goal(1530, 120, 50, 80));
        
        return level;
    }
    
    /**
     * Nivel 4: Experto - Combinación de plataformas móviles, trampas y precisión
     */
    private static Level createLevel4() {
        Level level = new Level("Experto", 4, 50, 500);
        level.setDimensions(2200, 700, 800);
        
        // Suelo inicial
        level.addPlatform(new Platform(0, 570, 180, 40));
        
        // Sección 1: Escalera con trampas alternas
        level.addPlatform(new Platform(230, 520, 120, 25));
        level.addTrap(new Trap(310, 495, 35, 25));
        
        level.addPlatform(new Platform(400, 470, 120, 25));
        
        level.addPlatform(new Platform(570, 420, 120, 25));
        level.addTrap(new Trap(570, 395, 35, 25));
        
        // Plataforma móvil vertical
        level.addMovingPlatform(new MovingPlatform(740, 350, 100, 25, 740, 480, 2.5));
        
        // Primer checkpoint
        level.addPlatform(new Platform(890, 380, 150, 30));
        level.addCheckpoint(new Checkpoint(940, 320, 40, 60));
        
        // Sección 2: Saltos horizontales con plataformas móviles
        level.addMovingPlatform(new MovingPlatform(1080, 350, 90, 25, 1200, 350, 2));
        
        level.addPlatform(new Platform(1320, 320, 100, 25));
        level.addTrap(new Trap(1380, 295, 35, 25));
        
        level.addMovingPlatform(new MovingPlatform(1470, 280, 90, 25, 1470, 380, 2));
        
        // Segundo checkpoint
        level.addPlatform(new Platform(1600, 300, 150, 30));
        level.addCheckpoint(new Checkpoint(1650, 240, 40, 60));
        
        // Sección 3: Final con precisión
        level.addPlatform(new Platform(1800, 260, 100, 25));
        level.addTrap(new Trap(1800, 235, 30, 25));
        
        level.addPlatform(new Platform(1950, 220, 100, 25));
        
        level.addPlatform(new Platform(2080, 180, 120, 30));
        
        // Meta
        level.setGoal(new Goal(2110, 100, 50, 80));
        
        return level;
    }
    
    /**
     * Nivel 5: Maestro - El desafío final con todas las mecánicas combinadas
     */
    private static Level createLevel5() {
        Level level = new Level("Maestro", 5, 50, 550);
        level.setDimensions(2800, 750, 850);
        
        // Suelo inicial pequeño
        level.addPlatform(new Platform(0, 620, 150, 40));
        
        // Sección 1: Inicio intenso
        level.addPlatform(new Platform(200, 570, 100, 25));
        level.addTrap(new Trap(260, 545, 35, 25));
        
        level.addPlatform(new Platform(350, 520, 100, 25));
        
        level.addMovingPlatform(new MovingPlatform(500, 470, 80, 25, 500, 620, 3));
        
        level.addPlatform(new Platform(630, 450, 120, 25));
        level.addTrap(new Trap(630, 425, 35, 25));
        level.addTrap(new Trap(710, 425, 35, 25));
        
        // Primer checkpoint
        level.addPlatform(new Platform(800, 400, 150, 30));
        level.addCheckpoint(new Checkpoint(850, 340, 40, 60));
        
        // Sección 2: Plataformas móviles encadenadas
        level.addMovingPlatform(new MovingPlatform(1000, 380, 90, 25, 1150, 380, 2.5));
        
        level.addMovingPlatform(new MovingPlatform(1280, 340, 90, 25, 1280, 440, 2));
        
        level.addPlatform(new Platform(1420, 350, 100, 25));
        level.addTrap(new Trap(1480, 325, 35, 25));
        
        level.addMovingPlatform(new MovingPlatform(1570, 300, 90, 25, 1700, 300, 2.5));
        
        // Segundo checkpoint
        level.addPlatform(new Platform(1820, 280, 150, 30));
        level.addCheckpoint(new Checkpoint(1870, 220, 40, 60));
        
        // Sección 3: Zona de precisión
        level.addPlatform(new Platform(2020, 250, 80, 25));
        
        level.addPlatform(new Platform(2150, 220, 80, 25));
        level.addTrap(new Trap(2150, 195, 30, 25));
        
        level.addMovingPlatform(new MovingPlatform(2280, 180, 80, 25, 2280, 250, 2.5));
        
        level.addPlatform(new Platform(2410, 200, 100, 25));
        level.addTrap(new Trap(2470, 175, 35, 25));
        
        // Tercer checkpoint
        level.addPlatform(new Platform(2550, 170, 130, 30));
        level.addCheckpoint(new Checkpoint(2590, 110, 40, 60));
        
        // Sección final
        level.addPlatform(new Platform(2700, 130, 100, 30));
        
        // Meta
        level.setGoal(new Goal(2720, 50, 50, 80));
        
        return level;
    }
}
