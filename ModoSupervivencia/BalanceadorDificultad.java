package ModoSupervivencia;
// Archivo: BalanceadorDificultad.java
public class BalanceadorDificultad {
    
    public static double getMultiplicadorPoder(int oleada) {
        return 1.0 + (oleada * 0.15); // 15% más de poder por oleada
    }
    
    public static int getCantidadEnemigos(int oleada) {
        return Math.min(15, 3 + (oleada / 2)); // Máximo 15 enemigos
    }
    
    public static int getVidaJugador(int oleada) {
        return Math.max(50, 100 - (oleada * 3)); // Disminuye vida máxima progresivamente
    }
    
    public static int getDanoBaseEnemigo(int oleada) {
        return 5 + (oleada * 2); // Daño base aumenta con oleadas
    }
}
