package batallaporTurnos;

public class Arquero extends PersonajeBatalla {
    
    public Arquero(String nombre) {
        super(nombre, "Arquero", "imagenes/arquero.jpg");
    }
    
    @Override
    protected void inicializarHabilidades() {
        // Habilidad 1: Flecha Rápida - 10 de daño
        habilidades.add(new Habilidad("Flecha Rápida", 35, 0, false, false));
        
        // Habilidad 2: Flecha de Fuego - 15 de daño
        habilidades.add(new Habilidad("Flecha de Fuego", 40, 0, false, false));
        
        // Habilidad 3: Flecha Perforante - 20 de daño
        habilidades.add(new Habilidad("Flecha Perforante", 25, 0, false, false));
    }
}
