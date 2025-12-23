package ModoSupervivencia;
public class Escudero extends Personaje {
    private int resistencia;

    public Escudero(String nombre, char genero, int edad, double altura, double peso, int resistencia, String imagen) {
        super(nombre, genero, edad, altura, peso, imagen);
        this.resistencia = resistencia;
        
        // --- CONFIGURACIÓN TÁCTICA ---
        
        this.setRangoAtaque(1);      // Melee
        this.setRangoMovimiento(2);  // Lento por el peso del escudo
    }

    public int getResistencia() { return resistencia; }
    public void setResistencia(int resistencia) { this.resistencia = resistencia; }

    @Override
    public double calcularDanoTotal() {
        // El escudero hace menos daño base, usa su resistencia para golpear (Shield Bash)
        return (this.getPoder() * 0.8) + (this.resistencia * 2.0);
    }

    public void atacar(Personaje oponente) {
        if (!this.estaVivo()) return;

        int costoStamina = 12; // Mover el escudo cansa
        if (!this.consumirStamina(costoStamina)) {
            System.out.println(getNombre() + " está exhausto.");
            return;
        }

        double danoBase = calcularDanoTotal();
        double multiplicador = 1.0;
        String mensaje = "";

        // LÓGICA DE TIPOS: Escudero > Espadachin
        if (oponente instanceof Espadachin) {
            multiplicador = 1.4; 
            mensaje = " ¡EMBESTIDA! (Desestabiliza al espadachín)";
        } else if (oponente instanceof Arquero) {
            multiplicador = 0.9; 
            mensaje = " (Difícil alcanzar al arquero)";
        }

        double danoFinal = danoBase * multiplicador;

        System.out.println(this.getNombre() + " golpea con escudo a " + oponente.getNombre() + mensaje);
        System.out.println("Daño infligido: " + String.format("%.1f", danoFinal));
        
        oponente.recibirDano(danoFinal);
    }
    
    public void bloquear() {
        if (consumirStamina(5)) {
            System.out.println(getNombre() + " levanta su escudo (Resistencia: " + resistencia + ")");
            // Aquí podrías implementar lógica para reducir el próximo daño recibido
            // Ejemplo: this.buffDefensa = true;
        }
    }

    // Legacy
    public void peleaPersonaje(Personaje oponente) {
        atacar(oponente);
    }
}
