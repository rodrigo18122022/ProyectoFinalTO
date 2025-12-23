package ModoSupervivencia;
import java.util.ArrayList;
import java.util.List;

public class ModoSupervivencia {
    // --- LÓGICA DEL TABLERO ---
    private Personaje[][] tablero;
    private static final int TAMANO_TABLERO = 8;
    
    // Atributos existentes
    private int oleadaActual;
    private int puntuacion;
    private int vidaJugador; // Mantenemos referencia para observadores antiguos, aunque usamos jugador.getVida()
    private int oro;
    private EstadoJuego estadoActual;
    private List<ObservadorOleada> observadores;
    private FabricaEnemigos fabricaEnemigos;
    private OleadaMejorada oleadaActualObj;
    private Personaje jugador;
    private int enemigosDerrotadosTotales;
    private int maxVida;
    private GestorEventos gestorEventos;
    private TiendaEspecial tiendaEspecial;
    private Tienda tienda;
    
    public ModoSupervivencia(Personaje jugadorPrincipal) {
        this.jugador = jugadorPrincipal;
        this.observadores = new ArrayList<>();
        this.fabricaEnemigos = new FabricaEnemigosBalanceada(); // Asumiendo que tienes esta clase
        this.gestorEventos = new GestorEventos(); // Asumiendo que tienes esta clase
        try {
            this.tiendaEspecial = new TiendaEspecial();
            this.tienda = new Tienda(); // <--- ESTO ES CRUCIAL
        } catch (Exception e) {
            System.err.println("Error cargando tiendas (probablemente imágenes faltantes): " + e.getMessage());
            // Si falla, creamos tiendas vacías para que el juego no se cierre
            // (Necesitarías un constructor vacío en Tienda o manejar el error dentro de ella)
        }// Asumiendo que tienes esta clase
        // Sincronizamos con los stats del personaje
        this.maxVida = jugador.getMaxVida();
        this.vidaJugador = jugador.getVida();
        
        this.oleadaActual = 0;
        this.puntuacion = 0;
        this.oro = 100;
        this.estadoActual = EstadoJuego.EN_MENU;
        this.enemigosDerrotadosTotales = 0;
        
        // Inicializar Tablero
        this.tablero = new Personaje[TAMANO_TABLERO][TAMANO_TABLERO];
    }
    
    // --- GESTIÓN DEL TABLERO ---
    
    private void limpiarTablero() {
        for(int i=0; i<TAMANO_TABLERO; i++) {
            for(int j=0; j<TAMANO_TABLERO; j++) {
                tablero[i][j] = null;
            }
        }
    }
    
    private void posicionarJugadorInicio() {
        // Colocar al jugador en la parte inferior central (ej: 4,7)
        int x = 4;
        int y = TAMANO_TABLERO - 1; // Fila inferior
        
        // Limpiar posición anterior si existe
        if (jugador.getX() >= 0 && jugador.getY() >= 0 && 
            tablero[jugador.getX()][jugador.getY()] == jugador) {
            tablero[jugador.getX()][jugador.getY()] = null;
        }
        
        jugador.setX(x);
        jugador.setY(y);
        tablero[x][y] = jugador;
    }
    
    private void posicionarEnemigosOleada() {
        if (oleadaActualObj == null) return;
        
        List<Personaje> enemigos = oleadaActualObj.getEnemigos();
        
        for (Personaje enemigo : enemigos) {
            // La oleada ya calculó X e Y, solo validamos que estén dentro del tablero
            int x = enemigo.getX();
            int y = enemigo.getY();
            
            if (x >= 0 && x < TAMANO_TABLERO && y >= 0 && y < TAMANO_TABLERO) {
                // Colocar en la matriz lógica del tablero
                tablero[x][y] = enemigo;
            } else {
                System.out.println("Advertencia: Enemigo generado fuera de rango en [" + x + "," + y + "]");
            }
        }
    }
    
    public boolean moverPersonaje(Personaje p, int nuevoX, int nuevoY) {
        // Validar límites
        if (nuevoX < 0 || nuevoX >= TAMANO_TABLERO || nuevoY < 0 || nuevoY >= TAMANO_TABLERO) {
            return false;
        }
        
        // Validar que la casilla esté vacía
        if (tablero[nuevoX][nuevoY] != null) {
            return false;
        }
        
        // Actualizar tablero
        tablero[p.getX()][p.getY()] = null; // Liberar casilla actual
        p.setX(nuevoX);
        p.setY(nuevoY);
        tablero[nuevoX][nuevoY] = p; // Ocupar nueva casilla
        
        return true;
    }
    
    public Personaje getPersonajeEn(int x, int y) {
        if (x < 0 || x >= TAMANO_TABLERO || y < 0 || y >= TAMANO_TABLERO) return null;
        return tablero[x][y];
    }
    
    public int getTamanoTablero() {
        return TAMANO_TABLERO;
    }

    // --- MÉTODOS DE JUEGO ACTUALIZADOS ---

    public void iniciarNuevaPartida() {
        this.oleadaActual = 0;
        this.puntuacion = 0;
        
        // Restaurar jugador
        jugador.regenerarVidaCompleta();
        this.vidaJugador = jugador.getVida();
        
        this.oro = 100;
        this.enemigosDerrotadosTotales = 0;
        this.estadoActual = EstadoJuego.EN_COMBATE;
        
        jugador.getInventario().clear();
        jugador.setStamina(jugador.getStaminaMaxima());
        
        limpiarTablero();
        posicionarJugadorInicio();
        
        iniciarSiguienteOleada();
        
        notificarVidaCambiada();
        notificarOroCambiado();
        notificarPuntuacionCambiada();
    }
    
    public void iniciarSiguienteOleada() {
        oleadaActual++;
        
        // Generar evento (si existe tu clase GestorEventos)
        EventoEspecial evento = null;
        if (gestorEventos != null) {
            evento = gestorEventos.generarEventoParaOleada(oleadaActual);
            if (evento != null) {
                gestorEventos.agregarEventoActivo(evento);
                evento.aplicarEvento(jugador, oleadaActualObj);
            }
        }
        
        // Crear oleada
        oleadaActualObj = new OleadaMejorada(oleadaActual, fabricaEnemigos, evento);
        
        // Posicionar nuevos enemigos en el tablero
        posicionarEnemigosOleada();
        
        estadoActual = EstadoJuego.EN_COMBATE;
        
        notificarOleadaCambiada();
        if (evento != null) notificarEventoEspecial(evento);
    }
    
    public void enemigoDerrotado(Personaje enemigo, int indiceEnemigo) {
        if (oleadaActualObj != null) {
            // Eliminar del tablero lógico
            if (enemigo.getX() >= 0 && enemigo.getY() >= 0) {
                tablero[enemigo.getX()][enemigo.getY()] = null;
            }

            oleadaActualObj.enemigoDerrotado(indiceEnemigo);
            enemigosDerrotadosTotales++;
            
            // Cálculos de recompensa
            double multiplicadorOro = (gestorEventos != null) ? gestorEventos.getMultiplicadorOro() : 1.0;
            double multiplicadorExp = (gestorEventos != null) ? gestorEventos.getMultiplicadorExperiencia() : 1.0;
            
            // Asumimos que SistemaRecompensas existe, si no, usa valores por defecto
            int oroBase = 20 + (oleadaActual * 5);
            int puntosBase = 100 * oleadaActual;
            
            agregarOro((int)(oroBase * multiplicadorOro));
            agregarPuntuacion((int)(puntosBase * multiplicadorExp));
            
            notificarEnemigoDerrotado();
            
            if (oleadaActualObj.estaCompleta()) {
                estadoActual = EstadoJuego.EN_TIENDA;
                // Bonus por completar oleada
                agregarOro(50); 
                if(gestorEventos != null) gestorEventos.actualizarEventos();
            }
        }
    }

    // --- DELEGACIÓN DE DAÑO Y VIDA ---
    
    public void recibirDano(int dano) {
        // Ahora delegamos a la clase Personaje abstracta
        jugador.recibirDano(dano);
        this.vidaJugador = jugador.getVida(); // Actualizar variable local para observadores
        
        notificarVidaCambiada();
        
        if (!jugador.estaVivo()) {
            estadoActual = EstadoJuego.GAME_OVER;
            notificarGameOver();
        }
    }
    
    public void curar(int cantidad) {
        jugador.curar(cantidad);
        this.vidaJugador = jugador.getVida();
        notificarVidaCambiada();
    }
    
    // --- RESTO DE MÉTODOS (Getters, Notificadores, etc.) ---
    
    public void agregarOro(int cantidad) {
        oro += cantidad;
        notificarOroCambiado();
    }
    
    public void restarOro(int cantidad) {
        oro = Math.max(0, oro - cantidad);
        notificarOroCambiado();
    }
    
    public void agregarPuntuacion(int puntos) {
        puntuacion += puntos;
        notificarPuntuacionCambiada();
    }

    // Getters básicos
    public int getOleadaActual() { return oleadaActual; }
    public int getPuntuacion() { return puntuacion; }
    public int getVidaJugador() { return jugador.getVida(); } // Usar directo del objeto
    public int getOro() { return oro; }
    public EstadoJuego getEstadoActual() { return estadoActual; }
    public OleadaMejorada getOleadaActualObj() { return oleadaActualObj; }
    public Personaje getJugador() { return jugador; }
    public int getEnemigosDerrotadosTotales() { return enemigosDerrotadosTotales; }
    public int getMaxVida() { return jugador.getMaxVida(); }
    public TiendaEspecial getTiendaEspecial() { return tiendaEspecial; } // Necesario para la vista
    public Tienda getTienda() { return tienda; }
    // Setters
    public void setEstadoActual(EstadoJuego estado) { this.estadoActual = estado; }
    
    // Gestión de Observadores
    public void agregarObservador(ObservadorOleada observador) { observadores.add(observador); }
    public void removerObservador(ObservadorOleada observador) { observadores.remove(observador); }
    
    private void notificarOleadaCambiada() { for (ObservadorOleada obs : observadores) obs.onOleadaCambiada(oleadaActual); }
    private void notificarEnemigoDerrotado() { for (ObservadorOleada obs : observadores) obs.onEnemigoDerrotado(oleadaActualObj != null ? oleadaActualObj.getEnemigosRestantes() : 0); }
    private void notificarVidaCambiada() { for (ObservadorOleada obs : observadores) obs.onVidaCambiada(jugador.getVida()); }
    private void notificarOroCambiado() { for (ObservadorOleada obs : observadores) obs.onOroCambiado(oro); }
    private void notificarPuntuacionCambiada() { for (ObservadorOleada obs : observadores) obs.onPuntuacionCambiada(puntuacion); }
    private void notificarGameOver() { for (ObservadorOleada obs : observadores) obs.onGameOver(puntuacion, oleadaActual); }
    
    // Métodos placeholder para evitar errores de compilación si faltan clases opcionales
    private void notificarEventoEspecial(EventoEspecial evento) {
         for (ObservadorOleada obs : observadores) {
            if (obs instanceof ObservadorEventos) ((ObservadorEventos) obs).onEventoEspecial(evento);
        }
    }
    
    public Recompensa usarRuedaFortuna() { return null; } // Simplificado
}
