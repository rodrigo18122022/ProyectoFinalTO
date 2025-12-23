package ModoSupervivencia;
// Archivo: Recompensa.java
public class Recompensa {
    private int oro;
    private int puntos;
    private Objeto objeto;
    
    public Recompensa(int oro, int puntos, Objeto objeto) {
        this.oro = oro;
        this.puntos = puntos;
        this.objeto = objeto;
    }
    
    // Getters
    public int getOro() { return oro; }
    public int getPuntos() { return puntos; }
    public Objeto getObjeto() { return objeto; }
}
