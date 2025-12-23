package ModoSupervivencia;
// Archivo: FabricaEnemigos.java
public interface FabricaEnemigos {
    Personaje crearEnemigoBasico(int nivel);
    Personaje crearEnemigoElite(int nivel);
    Personaje crearJefe(int nivel);
}
