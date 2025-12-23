package ModoSupervivencia;
import java.util.ArrayList;

// 1. Agregamos 'abstract' a la definición de la clase
public abstract class Personaje {
    // Atributos básicos
    private String nombre;
    private char genero;
    private int edad;
    private double altura;
    private double peso;
    private String imagen;
    
    // Atributos de RPG
    private ArrayList<Objeto> inventario;
    private double poder; // Poder base o calculado
    
    // Sistema de Vida (HP) - NUEVO (Requerido por la Vista)
    protected int vida;
    protected int vidaMaxima;
    
    // Sistema de Stamina/Energía (SP) - Para costes de acciones
    protected int stamina;
    protected int staminaMaxima;
    protected int regeneracionPorOleada;
    
    // Estado
    private boolean vivo = true;
    
    // Sistema de Posicionamiento (Tablero)
    private int x;
    private int y;
    
    // Stats de combate Táctico
    private int rangoAtaque;      // Distancia de ataque (ej: 1 = cuerpo a cuerpo, 3 = arco)
    private int rangoMovimiento;  // Cuántas casillas se mueve por turno (ej: 3)

    public Personaje(String nombre, char genero, int edad, double altura, double peso, String rutaImagen) {
        this.nombre = nombre;
        this.genero = genero;
        this.edad = edad;
        this.altura = altura;
        this.peso = peso;
        this.imagen = rutaImagen;
        
        this.inventario = new ArrayList<>();
        this.poder = 10; // Un valor base inicial para evitar 0
        
        // Inicialización de stats por defecto (los hijos pueden sobreescribir esto)
        this.vidaMaxima = 100;
        this.vida = vidaMaxima;
        
        this.staminaMaxima = 100;
        this.stamina = staminaMaxima;
        this.regeneracionPorOleada = 20;
        
        // Valores por defecto para el tablero
        this.x = 0;
        this.y = 0;
        this.rangoAtaque = 1;      // Melee por defecto
        this.rangoMovimiento = 3;  // Movimiento estándar
    }

    // --- MÉTODOS ABSTRACTOS ---
    // Obligamos a las clases hijas (Jugador, Enemigo) a definir cómo calculan su daño
    public abstract double calcularDanoTotal();
    // Añade esto en la sección de métodos abstractos o al final de la clase
    public abstract void atacar(Personaje objetivo);
    // --- LÓGICA DE COMBATE Y VIDA ---
    
    public void recibirDano(double cantidad) {
        if (!vivo) return;
        
        this.vida -= cantidad;
        if (this.vida <= 0) {
            this.vida = 0;
            morir();
        }
    }

    public void curar(int cantidad) {
        if (!vivo) return;
        this.vida += cantidad;
        if (this.vida > vidaMaxima) {
            this.vida = vidaMaxima;
        }
    }

    public void morir() {
        this.vivo = false;
        this.vida = 0;
        System.out.println(this.nombre + " ha caído en combate.");
    }
    
    // Método para consumir stamina al mover o atacar
    public boolean consumirStamina(int costo) {
        if (this.stamina >= costo) {
            this.stamina -= costo;
            return true;
        }
        return false;
    }

    public void regenerarStamina(int cantidad) {
        if (!vivo) return;
        this.stamina = Math.min(staminaMaxima, this.stamina + cantidad);
    }
    
    public void regenerarVidaCompleta() {
        this.vida = this.vidaMaxima;
        this.vivo = true;
    }

    public void agregarObjeto(Objeto n) {
        this.inventario.add(n);
        
        // --- LÓGICA NUEVA: APLICAR ESTADÍSTICAS ---
        
        // 1. Aumentar Poder (Fuerza del objeto)
        this.poder += n.getFuerza(); // O nivelPoder() si usas esa lógica
        
        // 2. Aumentar Vida Máxima y Curar (Vitalidad/Fuerza)
        // Asumimos que la "Defensa" o "Vitalidad" viene en algun stat del objeto
        // Si tu clase Objeto tiene 'fuerza', 'agilidad', 'inteligencia':
        int bonoVida = n.getFuerza() * 2; // Ejemplo: Fuerza da vida
        if (bonoVida > 0) {
            this.vidaMaxima += bonoVida;
            this.vida += bonoVida; // Te cura la cantidad aumentada
        }
        
        // 3. Objetos Consumibles (Pociones)
        // Detectamos si es poción por el nombre o clase y aplicamos efecto instantáneo
        if (n instanceof PocionEnergia || n.getNombre().contains("Pocion de Energia")) {
            // Recuperar Stamina
            int recuperacion = 30;
            if (n.getNombre().contains("Media")) recuperacion = 60;
            if (n.getNombre().contains("Grande")) recuperacion = 100;
            regenerarStamina(recuperacion);
            
            // Las pociones se consumen (no se quedan en inventario permanente, opcional)
            this.inventario.remove(n); 
        }
        else if (n.getNombre().contains("Pocion de Vida")) {
            curar(50);
            this.inventario.remove(n);
        }
    }

    // --- GETTERS Y SETTERS ---

    // Vida (Necesarios para la Vista)
    public int getVida() { return vida; }
    public void setVida(int vida) { this.vida = vida; } // Cuidado con este, mejor usar recibirDano
    public int getMaxVida() { return vidaMaxima; } // Alias para compatibilidad
    public int getVidaMaxima() { return vidaMaxima; }
    public void setVidaMaxima(int max) { this.vidaMaxima = max; }

    // Stamina
    public int getStamina() { return stamina; }
    public void setStamina(int s) { stamina = s; }
    public int getStaminaMaxima() { return staminaMaxima; }
    public void setStaminaMaxima(int max) { this.staminaMaxima = max; }
    public int getRegeneracionPorOleada() { return regeneracionPorOleada; }
    
    // Tablero
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }
    
    public int getRangoAtaque() { return rangoAtaque; }
    public void setRangoAtaque(int rango) { this.rangoAtaque = rango; }
    
    public int getRangoMovimiento() { return rangoMovimiento; }
    public void setRangoMovimiento(int rango) { this.rangoMovimiento = rango; }

    // Básicos
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public boolean getEstado() { return vivo; } // Alias
    public boolean estaVivo() { return vivo; }
    public double getPoder() { return poder; }
    public void setPoder(double poder) { this.poder = poder; }
    public ArrayList<Objeto> getInventario() { return inventario; }
    public String getImagen() { return imagen; }

    // --- VISUALIZACIÓN ---
    public void mostrarPersonaje() {
        System.out.println("Ficha de: " + nombre);
        System.out.println("HP: " + vida + "/" + vidaMaxima + " | SP: " + stamina + "/" + staminaMaxima);
        System.out.println("Posición: [" + x + "," + y + "]");
        System.out.println("Inventario: " + inventario.size() + " objetos.");
    }
    // Añade esto al final de la clase Personaje
    public void realizarTecnicaEspecial() {
        System.out.println(getNombre() + " intenta usar una técnica especial, pero no tiene ninguna aprendida.");
    }
     public void setRegeneracionPorOleada(int regeneracion) {
        this.regeneracionPorOleada = regeneracion;
    }
    public String getDescripcionTactiva() {
        if (this instanceof Arquero) {
            return "<html><b>CLASE: ARQUERO</b><br>" +
                   "• Rango: Largo (4 casillas)<br>" +
                   "• Rol: Francotirador<br>" +
                   "• Fuerte contra: Escuderos<br>" +
                   "• Débil contra: Espadachines</html>";
        } else if (this instanceof Escudero) {
            return "<html><b>CLASE: ESCUDERO</b><br>" +
                   "• Rango: Corto (1 casilla)<br>" +
                   "• Rol: Tanque defensivo<br>" +
                   "• Fuerte contra: Espadachines<br>" +
                   "• Débil contra: Arqueros</html>";
        } else if (this instanceof Espadachin) {
            return "<html><b>CLASE: ESPADACHÍN</b><br>" +
                   "• Rango: Corto (1 casilla)<br>" +
                   "• Rol: Daño balanceado<br>" +
                   "• Fuerte contra: Arqueros<br>" +
                   "• Débil contra: Escuderos</html>";
        }
        return "Desconocido";
    }

}
