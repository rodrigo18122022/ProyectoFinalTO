package batallaporTurnos;

public class Escudero extends PersonajeBatalla {
    
    public Escudero(String nombre) {
        super(nombre, "Escudero", "imagenes/escudero.jpg");
    }
    
    @Override
    protected void inicializarHabilidades() {
        // Habilidad 1: Golpe de Escudo - 10 de daño
        habilidades.add(new Habilidad("Golpe de Escudo", 30, 0, false, false));
        
        // Habilidad 2: Curación - Recupera 15 HP
        habilidades.add(new Habilidad("Curación", 0, 15, true, false));
        
        // Habilidad 3: Inmunidad - Inmune al próximo ataque
        habilidades.add(new Habilidad("Inmunidad", 0, 0, true, true));
    }
}
