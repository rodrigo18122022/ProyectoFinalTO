package ModoSupervivencia;
// Archivo: ObservadorOleada.java
public interface ObservadorOleada {
    void onOleadaCambiada(int oleadaActual);
    void onEnemigoDerrotado(int enemigosRestantes);
    void onVidaCambiada(int vidaActual);
    void onOroCambiado(int oroActual);
    void onGameOver(int puntuacionFinal, int oleadaAlcanzada);
    void onPuntuacionCambiada(int nuevaPuntuacion);
}
