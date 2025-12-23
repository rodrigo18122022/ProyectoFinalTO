package ModoSupervivencia;
// Archivo: PosionEnergia.java
public class PocionEnergia extends Objeto {
    private int energiaRecuperada;
    
    public PocionEnergia(String nombre, int energiaRecuperada) {
        super(nombre, 0, 0, 0, "objetos/pocion_energia.png");
        this.energiaRecuperada = energiaRecuperada;
    }
    
    public int getEnergiaRecuperada() {
        return energiaRecuperada;
    }
    
    public void usar(Personaje personaje) {
        personaje.regenerarStamina(energiaRecuperada);
        System.out.println(personaje.getNombre() + " uso " + getNombre() + 
                          " y recupero " + energiaRecuperada + " de stamina.");
    }
    
    @Override
    public double nivelPoder() {
        return energiaRecuperada / 10.0; // Poder basado en energía recuperada
    }
}

