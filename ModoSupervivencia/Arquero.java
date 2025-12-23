package ModoSupervivencia;
public class Arquero extends Personaje {
    private int precision;

    public Arquero(String nombre, char genero, int edad, double altura, double peso, int precision, String imagen) {
        super(nombre, genero, edad, altura, peso, imagen);
        this.precision = precision;
        
        // --- CONFIGURACIÓN TÁCTICA ---
        
        this.setRangoAtaque(3);      // Gran alcance
        this.setRangoMovimiento(3);  // Rápido y ágil
    }

    public int getPrecision() { return precision; }
    public void setPrecision(int precision) { this.precision = precision; }

    @Override
    public double calcularDanoTotal() {
        // Daño base = Poder + Bono por Precisión
        return this.getPoder() + (this.precision * 1.3);
    }

    public void atacar(Personaje oponente) {
        if (!this.estaVivo()) return;

        int costoStamina = 8; // Atacar con arco cansa menos
        if (!this.consumirStamina(costoStamina)) {
            System.out.println(getNombre() + " no tiene flechas/energía.");
            return;
        }

        double danoBase = calcularDanoTotal();
        double multiplicador = 1.0;
        String mensaje = "";

        // LÓGICA DE TIPOS: Arquero > Escudero (Según tu lógica anterior)
        if (oponente instanceof Escudero) {
            multiplicador = 1.5; 
            mensaje = " ¡TIRO CERTERO! (Ignora defensa)";
        } else if (oponente instanceof Espadachin) {
            multiplicador = 0.8; // El espadachín puede desviar flechas
            mensaje = " (Desventaja de tipo)";
        }

        double danoFinal = danoBase * multiplicador;

        System.out.println(this.getNombre() + " dispara a " + oponente.getNombre() + mensaje);
        System.out.println("Daño infligido: " + String.format("%.1f", danoFinal));
        
        oponente.recibirDano(danoFinal);
    }
    
    public void dispararFlecha() {
       // Método visual
       System.out.println(getNombre() + " tensa el arco...");
    }
    
    // Legacy
    public void peleaPersonaje(Personaje oponente) {
        atacar(oponente);
    }
}
