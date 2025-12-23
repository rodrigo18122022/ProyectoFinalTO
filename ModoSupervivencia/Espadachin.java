package ModoSupervivencia;
public class Espadachin extends Personaje {
    private int tecnicaEspada;

    public Espadachin(String nombre, char genero, int edad, double altura, double peso, int tecnicaEspada, String imagen) {
        super(nombre, genero, edad, altura, peso, imagen);
        this.tecnicaEspada = tecnicaEspada;
        
        // --- CONFIGURACIÓN TÁCTICA ---
        this.setPoder(40);
        this.setVidaMaxima(120); // Más vida que el promedio
        this.setVida(120);
        this.setRangoAtaque(1);      // Cuerpo a cuerpo
        this.setRangoMovimiento(3);  // Movimiento estándar
    }

    public int getTecnicaEspada() { return tecnicaEspada; }
    public void setTecnicaEspada(int tecnicaEspada) { this.tecnicaEspada = tecnicaEspada; }

    @Override
    public double calcularDanoTotal() {
        // Daño base = Poder + Bono por Técnica
        return this.getPoder() + (this.tecnicaEspada * 1.5);
    }

    /**
     * Realiza UN ataque contra un objetivo en el tablero.
     * Aplica lógica de ventajas de tipo.
     */
    public void atacar(Personaje oponente) {
        if (!this.estaVivo()) return;
        
        int costoStamina = 10;
        if (!this.consumirStamina(costoStamina)) {
            System.out.println(getNombre() + " está agotado y no puede atacar.");
            return;
        }

        double danoBase = calcularDanoTotal();
        double multiplicador = 1.0;
        String mensaje = "";

        // LÓGICA DE TIPOS: Espadachín > Arquero
        if (oponente instanceof Arquero) {
            multiplicador = 1.5;
            mensaje = " ¡GOLPE CRÍTICO! (Ventaja de clase)";
        } else if (oponente instanceof Escudero) {
            multiplicador = 0.7; // El escudo absorbe daño
            mensaje = " (Poco efectivo contra escudo)";
        }

        double danoFinal = danoBase * multiplicador;
        
        System.out.println(this.getNombre() + " ataca con espada a " + oponente.getNombre() + mensaje);
        System.out.println("Daño infligido: " + String.format("%.1f", danoFinal));

        oponente.recibirDano(danoFinal);
    }

    // Mantenemos el método antiguo renombrado o adaptado por si lo usas en animaciones
    public void realizarTecnicaEspecial() {
        if (consumirStamina(20)) {
            System.out.println(getNombre() + " realiza una técnica de espada Maestra: " + tecnicaEspada);
            // Aquí podrías implementar un ataque de área o más fuerte
        }
    }
    
    // Método legacy para compatibilidad (ahora redirige a atacar)
    public void peleaPersonaje(Personaje oponente) {
        atacar(oponente);
    }
}
