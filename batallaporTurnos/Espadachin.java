package batallaporTurnos;

public class Espadachin extends PersonajeBatalla {
    
    public Espadachin(String nombre) {
        super(nombre, "Espadachín", "imagenes/espadachin.jpg");
    }
    
    @Override
    protected void inicializarHabilidades() {
        // Habilidad 1: Corte Rápido - 10 de daño
        habilidades.add(new Habilidad("Corte Rápido", 40, 0, false, false));
        
        // Habilidad 2: Estocada - 15 de daño
        habilidades.add(new Habilidad("Estocada", 35, 0, false, false));
        
        // Habilidad 3: Ataque Giratorio - 20 de daño
        habilidades.add(new Habilidad("Ataque Giratorio", 25, 0, false, false));
    }
}
