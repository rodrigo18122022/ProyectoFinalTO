// ============================================================================
// PATRON COMMAND - INTERFACES Y COMANDOS
// ============================================================================
package laberinto;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import java.util.List;
import javax.sound.sampled.*;

// ============================================================================
// PATRÓN OBSERVER - Sistema de Eventos
// ============================================================================

interface GameObserver {
    void onPlayerMoved(int x, int y, int moves);
    void onLevelCompleted(int level, int moves);
    void onGameReset();
    void onUndoUsed();
}

class GameSubject {
    private List<GameObserver> observers = new ArrayList<>();
    
    public void addObserver(GameObserver observer) {
        observers.add(observer);
    }
    
    public void removeObserver(GameObserver observer) {
        observers.remove(observer);
    }
    
    public void notifyPlayerMoved(int x, int y, int moves) {
        for (GameObserver observer : observers) {
            observer.onPlayerMoved(x, y, moves);
        }
    }
    
    public void notifyLevelCompleted(int level, int moves) {
        for (GameObserver observer : observers) {
            observer.onLevelCompleted(level, moves);
        }
    }
    
    public void notifyGameReset() {
        for (GameObserver observer : observers) {
            observer.onGameReset();
        }
    }
    
    public void notifyUndoUsed() {
        for (GameObserver observer : observers) {
            observer.onUndoUsed();
        }
    }
}

// Observer Concreto: Estadísticas en Tiempo Real
class StatsObserver implements GameObserver {
    private JLabel statsDisplay;
    private int totalMoves = 0;
    private int totalUndos = 0;
    
    public StatsObserver(JLabel statsDisplay) {
        this.statsDisplay = statsDisplay;
    }
    
    @Override
    public void onPlayerMoved(int x, int y, int moves) {
        totalMoves++;
        statsDisplay.setText("📊 Total: " + totalMoves + " movimientos | Deshaceres: " + totalUndos);
    }
    
    @Override
    public void onLevelCompleted(int level, int moves) {
        statsDisplay.setText("🎉 Nivel " + level + " completado! Total: " + totalMoves + " movimientos");
    }
    
    @Override
    public void onGameReset() {
        totalMoves = 0;
        totalUndos = 0;
        statsDisplay.setText("🔄 Juego reiniciado");
    }
    
    @Override
    public void onUndoUsed() {
        totalUndos++;
        statsDisplay.setText("↶ Total: " + totalMoves + " movimientos | Deshaceres: " + totalUndos);
    }
}

// Observer Concreto: Log de Eventos
class EventLogObserver implements GameObserver {
    private JTextArea logArea;
    
    public EventLogObserver(JTextArea logArea) {
        this.logArea = logArea;
    }
    
    @Override
    public void onPlayerMoved(int x, int y, int moves) {
        addLog("➡️ Movimiento #" + moves + " a posición (" + x + ", " + y + ")");
    }
    
    @Override
    public void onLevelCompleted(int level, int moves) {
        addLog("🎉 ¡NIVEL " + level + " COMPLETADO en " + moves + " movimientos!");
    }
    
    @Override
    public void onGameReset() {
        addLog("🔄 Juego reiniciado");
    }
    
    @Override
    public void onUndoUsed() {
        addLog("↶ Deshacer usado");
    }
    
    private void addLog(String message) {
        logArea.append(message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }
}

// ============================================================================
// PATRÓN STRATEGY - Diferentes Estrategias de Dificultad
// ============================================================================

interface DifficultyStrategy {
    String getName();
    int getTimeBonus(int moves);
    Color getPlayerColor();
    String getCompletionMessage(int moves);
}

class EasyStrategy implements DifficultyStrategy {
    @Override
    public String getName() {
        return "Fácil";
    }
    
    @Override
    public int getTimeBonus(int moves) {
        return moves < 100 ? 50 : 0;
    }
    
    @Override
    public Color getPlayerColor() {
        return new Color(100, 200, 100); // Verde
    }
    
    @Override
    public String getCompletionMessage(int moves) {
        return "¡Bien hecho! Completaste el nivel en modo Fácil con " + moves + " movimientos.";
    }
}

class NormalStrategy implements DifficultyStrategy {
    @Override
    public String getName() {
        return "Normal";
    }
    
    @Override
    public int getTimeBonus(int moves) {
        return moves < 75 ? 100 : moves < 100 ? 50 : 0;
    }
    
    @Override
    public Color getPlayerColor() {
        return new Color(255, 200, 0); // Amarillo (original)
    }
    
    @Override
    public String getCompletionMessage(int moves) {
        if (moves < 50) {
            return "¡Excelente! " + moves + " movimientos - ¡Eres muy rápido!";
        } else if (moves < 75) {
            return "¡Muy bien! Completado en " + moves + " movimientos.";
        } else {
            return "¡Completado! " + moves + " movimientos - ¡Sigue practicando!";
        }
    }
}

class HardStrategy implements DifficultyStrategy {
    @Override
    public String getName() {
        return "Difícil";
    }
    
    @Override
    public int getTimeBonus(int moves) {
        return moves < 50 ? 200 : moves < 75 ? 100 : 0;
    }
    
    @Override
    public Color getPlayerColor() {
        return new Color(255, 50, 50); // Rojo
    }
    
    @Override
    public String getCompletionMessage(int moves) {
        if (moves < 40) {
            return "🏆 ¡INCREÍBLE! ¡Maestro del laberinto! Solo " + moves + " movimientos en modo DIFÍCIL!";
        } else if (moves < 60) {
            return "⭐ ¡Impresionante! " + moves + " movimientos en modo difícil.";
        } else {
            return "✅ ¡Lo lograste! " + moves + " movimientos - El modo difícil no es para cualquiera.";
        }
    }
}

// Interfaz Command
interface Command {
    void execute();
    void undo();
}

// Comando de Movimiento
class MoveCommand implements Command {
    private Player player;
    private int dx, dy;
    private Maze maze;
    private boolean executed = false;
    
    public MoveCommand(Player player, int dx, int dy, Maze maze) {
        this.player = player;
        this.dx = dx;
        this.dy = dy;
        this.maze = maze;
    }
    
    @Override
    public void execute() {
        if (maze.canMove(player.getX() + dx, player.getY() + dy)) {
            player.move(dx, dy);
            executed = true;
        }
    }
    
    @Override
    public void undo() {
        if (executed) {
            player.move(-dx, -dy);
        }
    }
}

// Invoker - Controlador de Comandos
class CommandInvoker {
    private Stack<Command> commandHistory = new Stack<>();
    private Stack<Command> redoStack = new Stack<>();
    
    public void executeCommand(Command command) {
        command.execute();
        commandHistory.push(command);
        redoStack.clear();
    }
    
    public void undo() {
        if (!commandHistory.isEmpty()) {
            Command command = commandHistory.pop();
            command.undo();
            redoStack.push(command);
        }
    }
    
    public void redo() {
        if (!redoStack.isEmpty()) {
            Command command = redoStack.pop();
            command.execute();
            commandHistory.push(command);
        }
    }
    
    public void clear() {
        commandHistory.clear();
        redoStack.clear();
    }
}

// ============================================================================
// MODELO DE DATOS
// ============================================================================

class Player {
    private int x, y;
    private int startX, startY;
    private int moves = 0;
    
    public Player(int x, int y) {
        this.x = x;
        this.y = y;
        this.startX = x;
        this.startY = y;
    }
    
    public void move(int dx, int dy) {
        x += dx;
        y += dy;
        if (dx != 0 || dy != 0) moves++;
    }
    
    public void reset() {
        x = startX;
        y = startY;
        moves = 0;
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    public int getMoves() { return moves; }
}

class Maze {
    private char[][] grid;
    private int width, height;
    private int exitX, exitY;
    
    public Maze(char[][] grid) {
        this.grid = grid;
        this.height = grid.length;
        this.width = grid[0].length;
        findExit();
    }
    
    private void findExit() {
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (grid[i][j] == 'E') {
                    exitX = j;
                    exitY = i;
                    return;
                }
            }
        }
    }
    
    public boolean canMove(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) return false;
        return grid[y][x] != '#';
    }
    
    public boolean isExit(int x, int y) {
        return x == exitX && y == exitY;
    }
    
    public char getCell(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) return '#';
        return grid[y][x];
    }
    
    public int getWidth() { return width; }
    public int getHeight() { return height; }
}

// ============================================================================
// SISTEMA DE LOGROS
// ============================================================================

class Achievement {
    private String name;
    private String description;
    private boolean unlocked = false;
    
    public Achievement(String name, String description) {
        this.name = name;
        this.description = description;
    }
    
    public void unlock() { unlocked = true; }
    public boolean isUnlocked() { return unlocked; }
    public String getName() { return name; }
    public String getDescription() { return description; }
}

class AchievementManager {
    private List<Achievement> achievements = new ArrayList<>();
    private AchievementPanel panel;
    
    public AchievementManager() {
        achievements.add(new Achievement("Primer Paso", "Completa tu primer laberinto"));
        achievements.add(new Achievement("Velocista", "Completa un laberinto en menos de 50 movimientos"));
        achievements.add(new Achievement("Explorador", "Completa 3 laberintos diferentes"));
        achievements.add(new Achievement("Maestro", "Completa 5 laberintos diferentes"));
        achievements.add(new Achievement("Perfeccionista", "Completa un laberinto sin usar deshacer"));
        achievements.add(new Achievement("Arquitecto", "Carga tu propio mapa personalizado"));
        achievements.add(new Achievement("Ninja", "Completa un laberinto en menos de 30 movimientos"));
        achievements.add(new Achievement("Invencible", "Completa todos los laberintos predefinidos"));
    }

    public void checkAchievements(GameStats stats) {
        if (stats.uniqueCompletedMazes.size() >= 1 && !achievements.get(0).isUnlocked()) {
            unlockAchievement(0);
        }
        if (stats.lastMazeMoves < 50 && stats.lastMazeMoves > 0 && !achievements.get(1).isUnlocked()) {
            unlockAchievement(1);
        }
        if (stats.uniqueCompletedMazes.size() >= 3 && !achievements.get(2).isUnlocked()) {
            unlockAchievement(2);
        }
        if (stats.uniqueCompletedMazes.size() >= 5 && !achievements.get(3).isUnlocked()) {
            unlockAchievement(3);
        }
        if (stats.noUndoUsed && stats.lastMazeCompleted && !achievements.get(4).isUnlocked()) {
            unlockAchievement(4);
        }
        if (stats.customMapLoaded && !achievements.get(5).isUnlocked()) {
            unlockAchievement(5);
        }
        if (stats.lastMazeMoves < 30 && stats.lastMazeMoves > 0 && !achievements.get(6).isUnlocked()) {
            unlockAchievement(6);
        }
        if (stats.uniqueCompletedMazes.contains(1) && 
            stats.uniqueCompletedMazes.contains(2) && 
            stats.uniqueCompletedMazes.contains(3) && 
            !achievements.get(7).isUnlocked()) {
            unlockAchievement(7);
        }
    }
    
    private void unlockAchievement(int index) {
        achievements.get(index).unlock();
        if (panel != null) {
            panel.showUnlockNotification(achievements.get(index));
        }
    }
    
    public List<Achievement> getAchievements() {
        return achievements;
    }
    
    public void setPanel(AchievementPanel panel) {
        this.panel = panel;
    }
}

class GameStats {
    Set<Integer> uniqueCompletedMazes = new HashSet<>();
    int lastMazeMoves = 0;
    boolean lastMazeCompleted = false;
    boolean noUndoUsed = true;
    boolean customMapLoaded = false;
}

// ============================================================================
// CARGADOR DE MAPAS
// ============================================================================

class MapLoader {
    public static Maze loadFromFile(String filename) throws IOException {
        List<String> lines = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new FileReader(filename));
        String line;
        while ((line = reader.readLine()) != null) {
            lines.add(line);
        }
        reader.close();
        
        int height = lines.size();
        int width = lines.get(0).length();
        char[][] grid = new char[height][width];
        
        for (int i = 0; i < height; i++) {
            String row = lines.get(i);
            for (int j = 0; j < width && j < row.length(); j++) {
                grid[i][j] = row.charAt(j);
            }
        }
        
        return new Maze(grid);
    }
    
    // AGREGAR ESTE NUEVO MÉTODO
    public static Maze getDefaultMaze(int level, String difficulty) {
        char[][] grid;
        
        // ===== MAPAS FÁCIL (más abiertos y directos) =====
        if (difficulty.equals("Fácil")) {
            switch (level) {
                case 1:
                    grid = new char[][] {
                        "###############".toCharArray(),
                        "#S............#".toCharArray(),
                        "#.###.#######.#".toCharArray(),
                        "#...#.......#.#".toCharArray(),
                        "###.#######.#.#".toCharArray(),
                        "#...........#.E".toCharArray(),
                        "###############".toCharArray()
                    };
                    break;
                case 2:
                    grid = new char[][] {
                        "#################".toCharArray(),
                        "#S..............#".toCharArray(),
                        "#.#####.#######.#".toCharArray(),
                        "#.....#.......#.#".toCharArray(),
                        "#####.#######.#.#".toCharArray(),
                        "#.............#.#".toCharArray(),
                        "#.#############.#".toCharArray(),
                        "#...............E".toCharArray(),
                        "#################".toCharArray()
                    };
                    break;
                case 3:
                    grid = new char[][] {
                        "#####################".toCharArray(),
                        "#S..................#".toCharArray(),
                        "#.#######.#########.#".toCharArray(),
                        "#.......#.........#.#".toCharArray(),
                        "#######.#########.#.#".toCharArray(),
                        "#...................#".toCharArray(),
                        "#.#################.#".toCharArray(),
                        "#...................#".toCharArray(),
                        "###################.E".toCharArray(),
                        "#####################".toCharArray()
                    };
                    break;
                default:
                    grid = new char[][] {
                        "###########".toCharArray(),
                        "#S........#".toCharArray(),
                        "#.#######.#".toCharArray(),
                        "#.......#.#".toCharArray(),
                        "#######.#.#".toCharArray(),
                        "#.......#E#".toCharArray(),
                        "###########".toCharArray()
                    };
            }
        }
        // ===== MAPAS NORMAL (los originales) =====
        else if (difficulty.equals("Normal")) {
            switch (level) {
                case 1:
                    grid = new char[][] {
                        "####################".toCharArray(),
                        "#S.................#".toCharArray(),
                        "#.####.###########.#".toCharArray(),
                        "#.#..............#.#".toCharArray(),
                        "#.#.############.#.#".toCharArray(),
                        "#.#.#..........#.#.#".toCharArray(),
                        "#.#.#.########.#.#.#".toCharArray(),
                        "#.#.#.#......#.#.#.#".toCharArray(),
                        "#.#.#.#.####.#.#.#.#".toCharArray(),
                        "#.#...#....#...#.#.#".toCharArray(),
                        "#.#########.####.#.#".toCharArray(),
                        "#................#.E".toCharArray(),
                        "####################".toCharArray()
                    };
                    break;
                case 2:
                    grid = new char[][] {
                        "########################".toCharArray(),
                        "#S..#..................#".toCharArray(),
                        "##.##.################.#".toCharArray(),
                        "#....................#.#".toCharArray(),
                        "#.##################.#.#".toCharArray(),
                        "#.#................#.#.#".toCharArray(),
                        "#.#.##############.#.#.#".toCharArray(),
                        "#.#.#............#.#.#.#".toCharArray(),
                        "#.#.#.##########.#.#.#.#".toCharArray(),
                        "#.#.#.#........#.#.#.#.#".toCharArray(),
                        "#.#.#.#.######.#.#...#.#".toCharArray(),
                        "#.#...#......#.#.###.#.#".toCharArray(),
                        "#.###########.#.....##.#".toCharArray(),
                        "#.............########.E".toCharArray(),
                        "########################".toCharArray()
                    };
                    break;
                case 3:
                    grid = new char[][] {
                        "############################".toCharArray(),
                        "#S...#.....................#".toCharArray(),
                        "###.##.####################.#".toCharArray(),
                        "#......................#...#".toCharArray(),
                        "#.####################.#.###".toCharArray(),
                        "#.#..................#.#...#".toCharArray(),
                        "#.#.################.#.###.#".toCharArray(),
                        "#.#.#..............#.#...#.#".toCharArray(),
                        "#.#.#.############.#.###.#.#".toCharArray(),
                        "#.#.#.#..........#.#...#.#.#".toCharArray(),
                        "#.#.#.#.########.#.###.#.#.#".toCharArray(),
                        "#.#.#.#.#......#.#...#.#.#.#".toCharArray(),
                        "#.#.#.#.#.####.#.###.#.#.#.#".toCharArray(),
                        "#.#...#.#....#.#...#...#...#".toCharArray(),
                        "#.#####.######.###.#######.#".toCharArray(),
                        "#........................#.E".toCharArray(),
                        "############################".toCharArray()
                    };
                    break;
                default:
                    grid = new char[][] {
                        "###########".toCharArray(),
                        "#S........#".toCharArray(),
                        "#.#######.#".toCharArray(),
                        "#.......#.#".toCharArray(),
                        "#######.#.#".toCharArray(),
                        "#.......#E#".toCharArray(),
                        "###########".toCharArray()
                    };
            }
        }
        // ===== MAPAS DIFÍCIL (más complejos y largos) =====
        else { // "Difícil"
            switch (level) {
                case 1:
                    grid = new char[][] {
                        "##########################".toCharArray(),
                        "#S.......................#".toCharArray(),
                        "#.######################.#".toCharArray(),
                        "#.#....................#.#".toCharArray(),
                        "#.#.##################.#.#".toCharArray(),
                        "#.#.#................#.#.#".toCharArray(),
                        "#.#.#.##############.#.#.#".toCharArray(),
                        "#.#.#.#............#.#.#.#".toCharArray(),
                        "#.#.#.#.##########.#.#.#.#".toCharArray(),
                        "#.#.#.#.#........#.#.#.#.#".toCharArray(),
                        "#.#.#.#.#.######.#.#.#.#.#".toCharArray(),
                        "#.#.#.#.#.#....#.#.#.#.#.#".toCharArray(),
                        "#.#.#.#.#.#.##.#.#.#.#.#.#".toCharArray(),
                        "#.#.#...#.#..#...#...#.#.#".toCharArray(),
                        "#.#.#####.####.#####.#.#.#".toCharArray(),
                        "#.#.................#.#.#.#".toCharArray(),
                        "#.###################.#.#.#".toCharArray(),
                        "#.....................#...E".toCharArray(),
                        "##########################".toCharArray()
                    };
                    break;
                case 2:
                    grid = new char[][] {
                        "##############################".toCharArray(),
                        "#S...........................#".toCharArray(),
                        "#.##########################.#".toCharArray(),
                        "#.#........................#.#".toCharArray(),
                        "#.#.######################.#.#".toCharArray(),
                        "#.#.#....................#.#.#".toCharArray(),
                        "#.#.#.##################.#.#.#".toCharArray(),
                        "#.#.#.#................#.#.#.#".toCharArray(),
                        "#.#.#.#.##############.#.#.#.#".toCharArray(),
                        "#.#.#.#.#............#.#.#.#.#".toCharArray(),
                        "#.#.#.#.#.##########.#.#.#.#.#".toCharArray(),
                        "#.#.#.#.#.#........#.#.#.#.#.#".toCharArray(),
                        "#.#.#.#.#.#.######.#.#.#.#.#.#".toCharArray(),
                        "#.#.#.#.#.#.#....#.#.#.#.#.#.#".toCharArray(),
                        "#.#.#.#.#.#.#.##.#.#.#.#.#.#.#".toCharArray(),
                        "#.#.#.#...#.#..#...#.#...#.#.#".toCharArray(),
                        "#.#.#.#####.####.###.#####.#.#".toCharArray(),
                        "#.#.#.....................#.#.#".toCharArray(),
                        "#.#.#######################.#.#".toCharArray(),
                        "#.#.........................#.E".toCharArray(),
                        "##############################".toCharArray()
                    };
                    break;
                case 3:
                    grid = new char[][] {
                        "##################################".toCharArray(),
                        "#S...............................#".toCharArray(),
                        "#.##############################.#".toCharArray(),
                        "#.#............................#.#".toCharArray(),
                        "#.#.##########################.#.#".toCharArray(),
                        "#.#.#........................#.#.#".toCharArray(),
                        "#.#.#.######################.#.#.#".toCharArray(),
                        "#.#.#.#....................#.#.#.#".toCharArray(),
                        "#.#.#.#.##################.#.#.#.#".toCharArray(),
                        "#.#.#.#.#................#.#.#.#.#".toCharArray(),
                        "#.#.#.#.#.##############.#.#.#.#.#".toCharArray(),
                        "#.#.#.#.#.#............#.#.#.#.#.#".toCharArray(),
                        "#.#.#.#.#.#.##########.#.#.#.#.#.#".toCharArray(),
                        "#.#.#.#.#.#.#........#.#.#.#.#.#.#".toCharArray(),
                        "#.#.#.#.#.#.#.######.#.#.#.#.#.#.#".toCharArray(),
                        "#.#.#.#.#.#.#.#....#.#.#.#.#.#.#.#".toCharArray(),
                        "#.#.#.#.#.#.#.#.##.#.#.#.#.#.#.#.#".toCharArray(),
                        "#.#.#.#.#.#.#.#..#.#.#.#.#.#.#.#.#".toCharArray(),
                        "#.#.#.#...#.#.##.#...#.#...#.#.#.#".toCharArray(),
                        "#.#.#.#####.#.##.#####.#####.#.#.#".toCharArray(),
                        "#.#.#.......#....#.......#...#.#.#".toCharArray(),
                        "#.#.###################.###.#.#.#.#".toCharArray(),
                        "#.#.........................#.#.#.#".toCharArray(),
                        "#.#############################.#.E".toCharArray(),
                        "##################################".toCharArray()
                    };
                    break;
                default:
                    grid = new char[][] {
                        "###########".toCharArray(),
                        "#S........#".toCharArray(),
                        "#.#######.#".toCharArray(),
                        "#.......#.#".toCharArray(),
                        "#######.#.#".toCharArray(),
                        "#.......#E#".toCharArray(),
                        "###########".toCharArray()
                    };
            }
        }
        
        return new Maze(grid);
    }
    
    // MANTENER el método original para compatibilidad
    public static Maze getDefaultMaze(int level) {
        return getDefaultMaze(level, "Normal");
    }
}

// ============================================================================
// INTERFAZ GRAFICA
// ============================================================================

class MazePanel extends JPanel {
    private Maze maze;
    private Player player;
    private MazeGame game; // AGREGAR
    private int cellSize = 30;
    
    // MODIFICAR CONSTRUCTOR - agregar parámetro 'game'
    public MazePanel(Maze maze, Player player, MazeGame game) {
        this.maze = maze;
        this.player = player;
        this.game = game; // AGREGAR
        setPreferredSize(new Dimension(maze.getWidth() * cellSize, maze.getHeight() * cellSize));
        setBackground(Color.BLACK);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        for (int y = 0; y < maze.getHeight(); y++) {
            for (int x = 0; x < maze.getWidth(); x++) {
                char cell = maze.getCell(x, y);
                if (cell == '#') {
                    g2d.setColor(new Color(50, 50, 100));
                    g2d.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);
                    g2d.setColor(new Color(70, 70, 120));
                    g2d.drawRect(x * cellSize, y * cellSize, cellSize, cellSize);
                } else if (cell == 'E') {
                    g2d.setColor(new Color(50, 200, 50));
                    g2d.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);
                    g2d.setColor(Color.WHITE);
                    g2d.drawString("E", x * cellSize + 10, y * cellSize + 20);
                } else {
                    g2d.setColor(new Color(30, 30, 30));
                    g2d.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);
                }
            }
        }
        
        // MODIFICAR: Usar color según estrategia de dificultad
        Color playerColor = game.getDifficultyStrategy() != null ? 
                    game.getDifficultyStrategy().getPlayerColor() : 
                    new Color(255, 200, 0);
        g2d.setColor(playerColor);
        g2d.fillOval(player.getX() * cellSize + 5, player.getY() * cellSize + 5, cellSize - 10, cellSize - 10);
        
        // Borde del jugador más oscuro
        g2d.setColor(playerColor.darker());
        g2d.drawOval(player.getX() * cellSize + 5, player.getY() * cellSize + 5, cellSize - 10, cellSize - 10);
    }
    
    public void updateMaze(Maze maze, Player player) {
        this.maze = maze;
        this.player = player;
        setPreferredSize(new Dimension(maze.getWidth() * cellSize, maze.getHeight() * cellSize));
        revalidate();
        repaint();
    }
}
class AchievementPanel extends JPanel {
    private AchievementManager manager;
    private JPanel notificationPanel;
    
    public AchievementPanel(AchievementManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout());
        setBackground(new Color(40, 40, 40));
        
        JLabel title = new JLabel("🏆 LOGROS");
        title.setForeground(Color.YELLOW);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(title, BorderLayout.NORTH);
        
        JPanel achievementsList = new JPanel();
        achievementsList.setLayout(new BoxLayout(achievementsList, BoxLayout.Y_AXIS));
        achievementsList.setBackground(new Color(40, 40, 40));
        
        for (Achievement achievement : manager.getAchievements()) {
            JPanel achPanel = new JPanel(new BorderLayout());
            achPanel.setMaximumSize(new Dimension(300, 50));
            achPanel.setBackground(new Color(50, 50, 50));
            achPanel.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80), 1));
            
            JLabel nameLabel = new JLabel(achievement.getName());
            nameLabel.setForeground(achievement.isUnlocked() ? Color.GREEN : Color.GRAY);
            nameLabel.setFont(new Font("Arial", Font.BOLD, 12));
            
            JLabel descLabel = new JLabel(achievement.getDescription());
            descLabel.setForeground(Color.LIGHT_GRAY);
            descLabel.setFont(new Font("Arial", Font.PLAIN, 10));
            
            JPanel textPanel = new JPanel(new GridLayout(2, 1));
            textPanel.setBackground(new Color(50, 50, 50));
            textPanel.add(nameLabel);
            textPanel.add(descLabel);
            
            achPanel.add(textPanel, BorderLayout.CENTER);
            achievementsList.add(achPanel);
            achievementsList.add(Box.createRigidArea(new Dimension(0, 5)));
        }
        
        JScrollPane scrollPane = new JScrollPane(achievementsList);
        scrollPane.setBackground(new Color(40, 40, 40));
        add(scrollPane, BorderLayout.CENTER);
        
        notificationPanel = new JPanel();
        notificationPanel.setVisible(false);
        notificationPanel.setBackground(new Color(0, 150, 0));
        add(notificationPanel, BorderLayout.SOUTH);
    }
    
    public void showUnlockNotification(Achievement achievement) {
        notificationPanel.removeAll();
        JLabel notif = new JLabel("🎉 ¡Logro Desbloqueado: " + achievement.getName() + "!");
        notif.setForeground(Color.WHITE);
        notif.setFont(new Font("Arial", Font.BOLD, 14));
        notificationPanel.add(notif);
        notificationPanel.setVisible(true);
        
        javax.swing.Timer timer = new javax.swing.Timer(3000, e -> notificationPanel.setVisible(false));
        timer.setRepeats(false);
        timer.start();
        
        revalidate();
        repaint();
    }
    
    public void refresh() {
        // Re-renderizar la lista de logros sin recrear todo el panel
        Component[] components = getComponents();
        for (Component comp : components) {
            if (comp instanceof JScrollPane) {
                JScrollPane scrollPane = (JScrollPane) comp;
                JViewport viewport = scrollPane.getViewport();
                JPanel achievementsList = (JPanel) viewport.getView();
                achievementsList.removeAll();
                
                // Recrear la lista de logros
                for (Achievement achievement : manager.getAchievements()) {
                    JPanel achPanel = new JPanel(new BorderLayout());
                    achPanel.setMaximumSize(new Dimension(300, 50));
                    achPanel.setBackground(new Color(50, 50, 50));
                    achPanel.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80), 1));
                    
                    JLabel nameLabel = new JLabel(achievement.getName());
                    nameLabel.setForeground(achievement.isUnlocked() ? Color.GREEN : Color.GRAY);
                    nameLabel.setFont(new Font("Arial", Font.BOLD, 12));
                    
                    JLabel descLabel = new JLabel(achievement.getDescription());
                    descLabel.setForeground(Color.LIGHT_GRAY);
                    descLabel.setFont(new Font("Arial", Font.PLAIN, 10));
                    
                    JPanel textPanel = new JPanel(new GridLayout(2, 1));
                    textPanel.setBackground(new Color(50, 50, 50));
                    textPanel.add(nameLabel);
                    textPanel.add(descLabel);
                    
                    achPanel.add(textPanel, BorderLayout.CENTER);
                    achievementsList.add(achPanel);
                    achievementsList.add(Box.createRigidArea(new Dimension(0, 5)));
                }
                
                achievementsList.revalidate();
                achievementsList.repaint();
                break;
            }
        }
        revalidate();
        repaint();
    }
}
// ============================================================================
// MENU PRINCIPAL
// ============================================================================

class MainMenu extends JPanel {
    private MazeGame game;
    
    public MainMenu(MazeGame game) {
        this.game = game;
        setLayout(new GridBagLayout());
        setBackground(new Color(20, 20, 40));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(10, 20, 10, 20);
        
        // Título del juego con efecto degradado
        JLabel title = new JLabel("🎮 LABERINTO MASTER 🎮") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gradient = new GradientPaint(0, 0, new Color(255, 200, 0), 
                                                           getWidth(), 0, new Color(255, 100, 0));
                g2d.setPaint(gradient);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2d.drawString(getText(), x, y);
            }
        };
        title.setFont(new Font("Arial", Font.BOLD, 48));
        title.setPreferredSize(new Dimension(600, 80));
        gbc.gridy = 0;
        add(title, gbc);
        
        // Subtítulo
        JLabel subtitle = new JLabel("Patrón Command - Encuentra la salida");
        subtitle.setForeground(new Color(150, 150, 200));
        subtitle.setFont(new Font("Arial", Font.ITALIC, 18));
        gbc.gridy = 1;
        add(subtitle, gbc);
        
        // Espacio
        gbc.gridy = 2;
        add(Box.createRigidArea(new Dimension(0, 30)), gbc);
        
        // Botones del menú
        String[] buttonLabels = {"Comenzar", "Cargar Mapa Personalizado", "Ver Logros", "Ayuda", "Salir"};
        String[] buttonIcons = {"▶️", "📁", "🏆", "❓", "❌"};
        
        for (int i = 0; i < buttonLabels.length; i++) {
            JButton button = createStyledButton(buttonIcons[i] + " " + buttonLabels[i]);
            final int index = i;
            
            button.addActionListener(e -> handleMenuAction(index + 1));
            
            gbc.gridy = 3 + i;
            add(button, gbc);
        }
        
        // Estadísticas
        gbc.gridy = 3 + buttonLabels.length;
        add(Box.createRigidArea(new Dimension(0, 20)), gbc);
        
        JLabel statsLabel = new JLabel("Laberintos completados: " + game.stats.uniqueCompletedMazes.size() + " | Logros: " + getUnlockedCount());
        statsLabel.setForeground(new Color(200, 200, 255));
        statsLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridy = 4 + buttonLabels.length;
        add(statsLabel, gbc);
    }
    
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2d.setColor(new Color(40, 80, 120));
                } else if (getModel().isRollover()) {
                    GradientPaint gp = new GradientPaint(0, 0, new Color(80, 120, 180),
                                                         0, getHeight(), new Color(50, 80, 140));
                    g2d.setPaint(gp);
                } else {
                    GradientPaint gp = new GradientPaint(0, 0, new Color(60, 100, 160),
                                                         0, getHeight(), new Color(40, 70, 120));
                    g2d.setPaint(gp);
                }
                
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                g2d.setColor(new Color(100, 150, 255));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
                
                super.paintComponent(g);
            }
        };
        
        button.setPreferredSize(new Dimension(400, 50));
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return button;
    }
    
    private void handleMenuAction(int option) {
        switch (option) {
            case 1:
                showLevelSelector();
                break;
            case 2:
                game.loadCustomMap();
                break;
            case 3:
                game.showAchievementsDialog();
                break;
            case 4:
                game.showHelp();
                break;
            case 5:
                System.exit(0);
                break;
        }
    }
    
    private void showLevelSelector() {
        JDialog levelDialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Seleccionar Nivel", true);
        levelDialog.setLayout(new GridBagLayout());
        levelDialog.getContentPane().setBackground(new Color(20, 20, 40));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(10, 20, 10, 20);
        
        JLabel title = new JLabel("Selecciona un Nivel");
        title.setForeground(new Color(255, 200, 0));
        title.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridy = 0;
        levelDialog.add(title, gbc);
        
        gbc.gridy = 1;
        levelDialog.add(Box.createRigidArea(new Dimension(0, 20)), gbc);
        
        String[] levelLabels = {"Nivel 1 - Principiante", "Nivel 2 - Intermedio", "Nivel 3 - Avanzado"};
        String[] levelIcons = {"⭐", "⭐⭐", "⭐⭐⭐"};
        
        for (int i = 0; i < levelLabels.length; i++) {
            final int level = i + 1;
            JButton levelBtn = createStyledButton(levelIcons[i] + " " + levelLabels[i]);
            
            // Marcar niveles completados
            if (game.stats.uniqueCompletedMazes.contains(level)) {
                levelBtn.setText(levelBtn.getText() + " ✓");
            }
            
            levelBtn.addActionListener(e -> {
                levelDialog.dispose();
                game.startLevel(level);
            });
            
            gbc.gridy = 2 + i;
            levelDialog.add(levelBtn, gbc);
        }
        
        gbc.gridy = 5;
        levelDialog.add(Box.createRigidArea(new Dimension(0, 10)), gbc);
        
        JButton cancelBtn = new JButton("Cancelar");
        cancelBtn.setPreferredSize(new Dimension(150, 40));
        cancelBtn.addActionListener(e -> levelDialog.dispose());
        gbc.gridy = 6;
        levelDialog.add(cancelBtn, gbc);
        
        levelDialog.pack();
        levelDialog.setLocationRelativeTo(this);
        levelDialog.setVisible(true);
    }
    
    private int getUnlockedCount() {
        int count = 0;
        for (Achievement ach : game.achievementManager.getAchievements()) {
            if (ach.isUnlocked()) count++;
        }
        return count;
    }
}
// ============================================================================
// VENTANA PRINCIPAL
// ============================================================================

public class MazeGame extends JFrame {
    private Maze maze;
    private Player player;
    private MazePanel mazePanel;
    private CommandInvoker invoker;
    AchievementManager achievementManager;
    private AchievementPanel achievementPanel;
    GameStats stats;
    private JLabel statusLabel;
    private int currentLevel = 1;
    private JPanel gamePanel;
    private MainMenu mainMenu;
    
    // AGREGAR ESTOS ATRIBUTOS:
    private GameSubject gameSubject;
    private DifficultyStrategy difficultyStrategy;
    private JLabel globalStatsLabel;
    private JTextArea eventLogArea;
    
    public MazeGame() {
        setTitle("🎮 Laberinto Master - Patrones Command, Observer y Strategy");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new CardLayout());
        
        invoker = new CommandInvoker();
        achievementManager = new AchievementManager();
        stats = new GameStats();
        
        // AGREGAR INICIALIZACIÓN DE OBSERVER Y STRATEGY:
        gameSubject = new GameSubject();
        difficultyStrategy = new NormalStrategy(); // Dificultad por defecto
        
        // Crear menú principal
        mainMenu = new MainMenu(this);
        add(mainMenu, "MENU");
        
        // Crear panel de juego
        createGamePanel();
        add(gamePanel, "GAME");
        
        setSize(1400, 700); // Aumentar ancho para el log
        setLocationRelativeTo(null);
        showMenu();
        setVisible(true);
    }
    
    // REEMPLAZAR COMPLETAMENTE createGamePanel():
    private void createGamePanel() {
        gamePanel = new JPanel(new BorderLayout());
        
        // Panel derecho: Logros + Event Log
        JPanel rightPanel = new JPanel(new BorderLayout());
        
        achievementPanel = new AchievementPanel(achievementManager);
        achievementPanel.setPreferredSize(new Dimension(320, 400));
        achievementManager.setPanel(achievementPanel);
        rightPanel.add(achievementPanel, BorderLayout.NORTH);
        
        // Event Log (Observer)
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBackground(new Color(40, 40, 40));
        logPanel.setPreferredSize(new Dimension(320, 300));
        
        JLabel logTitle = new JLabel("📋 Registro de Eventos");
        logTitle.setForeground(Color.CYAN);
        logTitle.setFont(new Font("Arial", Font.BOLD, 14));
        logTitle.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        logPanel.add(logTitle, BorderLayout.NORTH);
        
        eventLogArea = new JTextArea();
        eventLogArea.setEditable(false);
        eventLogArea.setBackground(new Color(30, 30, 30));
        eventLogArea.setForeground(Color.LIGHT_GRAY);
        eventLogArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane logScroll = new JScrollPane(eventLogArea);
        logPanel.add(logScroll, BorderLayout.CENTER);
        
        rightPanel.add(logPanel, BorderLayout.CENTER);
        gamePanel.add(rightPanel, BorderLayout.EAST);
        
        // Panel de control
        JPanel controlPanel = new JPanel(new BorderLayout());
        controlPanel.setBackground(new Color(30, 30, 30));
        
        // Panel superior: Status + Stats Observer
        JPanel topStatusPanel = new JPanel(new GridLayout(2, 1));
        topStatusPanel.setBackground(new Color(30, 30, 30));
        
        statusLabel = new JLabel("Movimientos: 0 | Nivel: 1");
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        topStatusPanel.add(statusLabel);
        
        globalStatsLabel = new JLabel("📊 Total: 0 movimientos | Deshaceres: 0");
        globalStatsLabel.setForeground(new Color(100, 200, 255));
        globalStatsLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        topStatusPanel.add(globalStatsLabel);
        
        controlPanel.add(topStatusPanel, BorderLayout.NORTH);
        
        // Botones + Selector de dificultad
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(30, 30, 30));
        
        JButton undoBtn = new JButton("↶ Deshacer (Z)");
        undoBtn.addActionListener(e -> undo());
        buttonPanel.add(undoBtn);
        
        JButton redoBtn = new JButton("↷ Rehacer (Y)");
        redoBtn.addActionListener(e -> redo());
        buttonPanel.add(redoBtn);
        
        JButton resetBtn = new JButton("🔄 Reiniciar (R)");
        resetBtn.addActionListener(e -> reset());
        buttonPanel.add(resetBtn);
        
        // Selector de dificultad (Strategy)
		JLabel diffLabel = new JLabel("Dificultad:");
		diffLabel.setForeground(Color.WHITE);
		buttonPanel.add(diffLabel);

		JComboBox<String> difficultyCombo = new JComboBox<>(new String[]{"Fácil", "Normal", "Difícil"});
		difficultyCombo.setSelectedIndex(1);
		difficultyCombo.addActionListener(e -> {
			switch (difficultyCombo.getSelectedIndex()) {
				case 0: difficultyStrategy = new EasyStrategy(); break;
				case 1: difficultyStrategy = new NormalStrategy(); break;
				case 2: difficultyStrategy = new HardStrategy(); break;
			}
			
			// AGREGAR TODO ESTO:
			// Recargar el nivel actual con la nueva dificultad
			if (currentLevel > 0 && currentLevel < 999) {
				loadLevel(currentLevel);
				
				// Limpiar y recrear el panel
				Component[] components = gamePanel.getComponents();
				for (Component comp : components) {
					if (comp instanceof JScrollPane) {
						gamePanel.remove(comp);
					}
				}
				
				invoker.clear();
				stats.noUndoUsed = true;
				player.reset();
				gameSubject.notifyGameReset();
				eventLogArea.append("🔄 Dificultad cambiada a: " + difficultyStrategy.getName() + "\n");
				
				mazePanel = new MazePanel(maze, player, MazeGame.this);
				JScrollPane scrollPane = new JScrollPane(mazePanel);
				scrollPane.setPreferredSize(new Dimension(800, 600));
				gamePanel.add(scrollPane, BorderLayout.CENTER);
				
				mazePanel.setFocusable(true);
				mazePanel.addKeyListener(new KeyAdapter() {
					@Override
					public void keyPressed(KeyEvent ev) {
						handleKeyPress(ev);
					}
				});
				
				updateStatus();
				gamePanel.revalidate();
				gamePanel.repaint();
				SwingUtilities.invokeLater(() -> mazePanel.requestFocusInWindow());
			} else if (mazePanel != null) {
				mazePanel.repaint(); // Solo cambiar color si es mapa custom
			}
		});
		buttonPanel.add(difficultyCombo);
        
        
        JButton menuBtn = new JButton("🏠 Menú");
        menuBtn.addActionListener(e -> showMenu());
        buttonPanel.add(menuBtn);
        
        JButton helpBtn = new JButton("❓ Ayuda");
        helpBtn.addActionListener(e -> showHelp());
        buttonPanel.add(helpBtn);
        
        controlPanel.add(buttonPanel, BorderLayout.CENTER);
        gamePanel.add(controlPanel, BorderLayout.SOUTH);
        
        // Registrar observers
        gameSubject.addObserver(new StatsObserver(globalStatsLabel));
        gameSubject.addObserver(new EventLogObserver(eventLogArea));
    }
    
    void showMenu() {
        CardLayout cl = (CardLayout) getContentPane().getLayout();
        
        for (Component comp : getContentPane().getComponents()) {
            if (comp instanceof MainMenu) {
                getContentPane().remove(comp);
                break;
            }
        }
        
        mainMenu = new MainMenu(this);
        getContentPane().add(mainMenu, "MENU");
        cl.show(getContentPane(), "MENU");
        
        revalidate();
        repaint();
    }
    
    void startLevel(int level) {
        currentLevel = level;
        
        loadLevel(level);
        
        Component[] components = gamePanel.getComponents();
        for (Component comp : components) {
            if (comp instanceof JScrollPane) {
                gamePanel.remove(comp);
            }
        }
        
        // Limpiar estado y notificar observers
        invoker.clear();
        stats.noUndoUsed = true;
        stats.lastMazeCompleted = false;
        gameSubject.notifyGameReset();
        eventLogArea.setText("🎮 Nivel " + level + " - " + difficultyStrategy.getName() + "\n");
        
        // CAMBIAR CONSTRUCTOR: agregar 'this'
        mazePanel = new MazePanel(maze, player, this);
        JScrollPane scrollPane = new JScrollPane(mazePanel);
        scrollPane.setPreferredSize(new Dimension(800, 600));
        gamePanel.add(scrollPane, BorderLayout.CENTER);
        
        mazePanel.setFocusable(true);
        mazePanel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e);
            }
        });
        
        updateStatus();
        gamePanel.revalidate();
        gamePanel.repaint();
        
        CardLayout cl = (CardLayout) getContentPane().getLayout();
        cl.show(getContentPane(), "GAME");
        
        SwingUtilities.invokeLater(() -> mazePanel.requestFocusInWindow());
    }
        
    private void loadLevel(int level) {
        currentLevel = level;
		maze = MapLoader.getDefaultMaze(level, difficultyStrategy.getName());
		 
        for (int y = 0; y < maze.getHeight(); y++) {
            for (int x = 0; x < maze.getWidth(); x++) {
                if (maze.getCell(x, y) == 'S') {
                    player = new Player(x, y); 
                    return;
                }
            }
        }
        
        player = new Player(1, 1);
    }
    
    private void handleKeyPress(KeyEvent e) {
        Command cmd = null;
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                cmd = new MoveCommand(player, 0, -1, maze);
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                cmd = new MoveCommand(player, 0, 1, maze);
                break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                cmd = new MoveCommand(player, -1, 0, maze);
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                cmd = new MoveCommand(player, 1, 0, maze);
                break;
            case KeyEvent.VK_Z:
                undo();
                return;
            case KeyEvent.VK_Y:
                redo();
                return;
            case KeyEvent.VK_R:
                reset();
                return;
        }
        
        if (cmd != null) {
            invoker.executeCommand(cmd);
            // AGREGAR: Notificar observer
            gameSubject.notifyPlayerMoved(player.getX(), player.getY(), player.getMoves());
            updateStatus();
            mazePanel.repaint();
            checkWin();
        }
    }
    
    private void undo() {
        invoker.undo();
        stats.noUndoUsed = false;
        // AGREGAR: Notificar observer
        gameSubject.notifyUndoUsed();
        updateStatus();
        mazePanel.repaint();
    }
    
    private void redo() {
        invoker.redo();
        updateStatus();
        mazePanel.repaint();
    }
    
    private void reset() {
        player.reset();
        invoker.clear();
        stats.noUndoUsed = true;
        // AGREGAR: Notificar observer
        gameSubject.notifyGameReset();
        updateStatus();
        mazePanel.repaint();
        mazePanel.requestFocusInWindow();
    }
    
    private void updateStatus() {
        statusLabel.setText("Movimientos: " + player.getMoves() + " | Nivel: " + currentLevel + " | Dificultad: " + difficultyStrategy.getName());
    }
    
    private void checkWin() {
        if (maze.isExit(player.getX(), player.getY())) {
            stats.uniqueCompletedMazes.add(currentLevel);
            stats.lastMazeMoves = player.getMoves();
            stats.lastMazeCompleted = true;
            // AGREGAR: Notificar observer
            gameSubject.notifyLevelCompleted(currentLevel, player.getMoves());
            achievementManager.checkAchievements(stats);
            achievementPanel.refresh();
            
            // CAMBIAR: Usar Strategy para el mensaje
            String message = difficultyStrategy.getCompletionMessage(player.getMoves());
            
            if (stats.uniqueCompletedMazes.size() == 3) {
                message += "\n\n¡Has completado todos los niveles! 🎉";
                JOptionPane.showMessageDialog(this, message, "¡Victoria Total!", JOptionPane.INFORMATION_MESSAGE);
                showMenu();
            } else {
                JOptionPane.showMessageDialog(this, message, "¡Victoria!", JOptionPane.INFORMATION_MESSAGE);
                showMenu();
            }
            
            stats.lastMazeCompleted = false;
        }
    }
    
    void loadCustomMap() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Seleccionar archivo de mapa");
        int result = fileChooser.showOpenDialog(this);
        
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                maze = MapLoader.loadFromFile(fileChooser.getSelectedFile().getAbsolutePath());
                
                boolean foundStart = false;
                for (int y = 0; y < maze.getHeight(); y++) {
                    for (int x = 0; x < maze.getWidth(); x++) {
                        if (maze.getCell(x, y) == 'S') {
                            player = new Player(x, y);
                            foundStart = true;
                            break;
                        }
                    }
                    if (foundStart) break;
                }
                
                if (!foundStart) {
                    player = new Player(1, 1);
                }
                
                Component[] components = gamePanel.getComponents();
                for (Component comp : components) {
                    if (comp instanceof JScrollPane) {
                        gamePanel.remove(comp);
                    }
                }
                
                invoker.clear();
                stats.customMapLoaded = true;
                stats.noUndoUsed = true;
                stats.lastMazeCompleted = false;
                achievementManager.checkAchievements(stats);
                achievementPanel.refresh();
                currentLevel = 999;
                
                // AGREGAR: Notificar observer
                gameSubject.notifyGameReset();
                eventLogArea.setText("📁 Mapa personalizado cargado\n");
                
                // CAMBIAR CONSTRUCTOR: agregar 'this'
                mazePanel = new MazePanel(maze, player, this);
                JScrollPane scrollPane = new JScrollPane(mazePanel);
                scrollPane.setPreferredSize(new Dimension(800, 600));
                gamePanel.add(scrollPane, BorderLayout.CENTER);
                
                mazePanel.setFocusable(true);
                mazePanel.addKeyListener(new KeyAdapter() {
                    @Override
                    public void keyPressed(KeyEvent e) {
                        handleKeyPress(e);
                    }
                });
                
                updateStatus();
                gamePanel.revalidate();
                gamePanel.repaint();
                
                CardLayout cl = (CardLayout) getContentPane().getLayout();
                cl.show(getContentPane(), "GAME");
                
                JOptionPane.showMessageDialog(this, "Mapa cargado exitosamente!");
                SwingUtilities.invokeLater(() -> mazePanel.requestFocusInWindow());
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al cargar el mapa: " + ex.getMessage(), 
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    void showAchievementsDialog() {
        JDialog dialog = new JDialog(this, "🏆 Logros", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(this);
        
        AchievementPanel achPanel = new AchievementPanel(achievementManager);
        dialog.add(achPanel, BorderLayout.CENTER);
        
        JButton closeBtn = new JButton("Cerrar");
        closeBtn.addActionListener(e -> dialog.dispose());
        JPanel btnPanel = new JPanel();
        btnPanel.add(closeBtn);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        
        dialog.setVisible(true);
    }
    
    void showHelp() {
        String help = "🎮 CÓMO JUGAR:\n\n" +
            "CONTROLES:\n" +
            "• Flechas o WASD: Mover personaje\n" +
            "• Z: Deshacer movimiento\n" +
            "• Y: Rehacer movimiento\n" +
            "• R: Reiniciar nivel\n\n" +
            "OBJETIVO:\n" +
            "Llega a la salida (E) desde el inicio (S)\n\n" +
            "DIFICULTADES (Patrón Strategy):\n" +
            "• Fácil: Jugador verde, mensajes motivadores\n" +
            "• Normal: Jugador amarillo, equilibrado\n" +
            "• Difícil: Jugador rojo, mayor desafío\n\n" +
            "OBSERVADORES (Patrón Observer):\n" +
            "• Estadísticas globales en tiempo real\n" +
            "• Log de eventos detallado\n\n" +
            "NIVELES:\n" +
            "• 3 niveles predefinidos con dificultad creciente\n" +
            "• Completa todos para el logro 'Invencible'\n\n" +
            "FORMATO DE MAPA PERSONALIZADO:\n" +
            "Crea un archivo .txt con:\n" +
            "• # = Pared\n" +
            "• . = Camino libre\n" +
            "• S = Inicio (jugador)\n" +
            "• E = Salida\n\n" +
            "¡Desbloquea todos los logros!";
        
        JOptionPane.showMessageDialog(this, help, "Ayuda", JOptionPane.INFORMATION_MESSAGE);
    }
    
    // AGREGAR GETTER para Strategy
    public DifficultyStrategy getDifficultyStrategy() {
        return difficultyStrategy;
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MazeGame());
    }
}
