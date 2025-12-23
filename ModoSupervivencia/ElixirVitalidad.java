package ModoSupervivencia;
// Archivo: ElixirVitalidad.java
public class ElixirVitalidad extends Objeto {
    private int aumentoStaminaMaxima;
    
    public ElixirVitalidad(String nombre, int aumentoStaminaMaxima) {
        super(nombre, 0, 0, 0, "objetos/elixir_vitalidad.png");
        this.aumentoStaminaMaxima = aumentoStaminaMaxima;
    }
    
    public int getAumentoStaminaMaxima() {
        return aumentoStaminaMaxima;
    }
    
    public void usar(Personaje personaje) {
        personaje.setStaminaMaxima(personaje.getStaminaMaxima() + aumentoStaminaMaxima);
        personaje.regenerarStamina(aumentoStaminaMaxima); // También recupera esa cantidad
        System.out.println(personaje.getNombre() + " uso " + getNombre() + 
                          " - Stamina maxima aumentada a " + personaje.getStaminaMaxima());
    }
    
    @Override
    public double nivelPoder() {
        return aumentoStaminaMaxima * 1.5;
    }
}
