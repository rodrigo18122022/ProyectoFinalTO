package CarreraObstaculos.modelo;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Gestiona la persistencia de los mejores tiempos por nivel
 */
public class BestTimeManager {
    private static final String FILE_NAME = "carrera_obstaculos_records.txt";
    private Map<Integer, Long> bestTimes = new HashMap<>();
    
    public BestTimeManager() {
        load();
    }
    
    public void load() {
        bestTimes.clear();
        File file = new File(FILE_NAME);
        if (!file.exists()) return;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("=");
                if (parts.length == 2) {
                    int level = Integer.parseInt(parts[0].trim());
                    long time = Long.parseLong(parts[1].trim());
                    bestTimes.put(level, time);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error cargando mejores tiempos: " + e.getMessage());
        }
    }
    
    public void save() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Map.Entry<Integer, Long> entry : bestTimes.entrySet()) {
                writer.println(entry.getKey() + "=" + entry.getValue());
            }
        } catch (IOException e) {
            System.err.println("Error guardando mejores tiempos: " + e.getMessage());
        }
    }
    
    public Long getBestTime(int level) {
        return bestTimes.get(level);
    }
    
    /**
     * Actualiza el mejor tiempo si es menor al existente
     * @return true si se actualizó el récord
     */
    public boolean updateBestTime(int level, long time) {
        Long current = bestTimes.get(level);
        if (current == null || time < current) {
            bestTimes.put(level, time);
            save();
            return true;
        }
        return false;
    }
    
    public static String formatTime(long millis) {
        long seconds = millis / 1000;
        long ms = millis % 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format("%02d:%02d.%03d", minutes, seconds, ms);
    }
}
