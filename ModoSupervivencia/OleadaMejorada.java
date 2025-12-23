package ModoSupervivencia;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class OleadaMejorada {
    private int numeroOleada;
    private List<Personaje> enemigos;
    private int enemigosRestantes;
    private boolean tieneJefe;
    private boolean completada;
    private Personaje jefe;
    private EventoEspecial evento;
    private Random random;
    
    // Configuración del tablero
    private static final int ANCHO_TABLERO = 8;
    
    public OleadaMejorada(int numero, FabricaEnemigos fabrica, EventoEspecial evento) {
        this.numeroOleada = numero;
        this.enemigos = new ArrayList<>();
        this.evento = evento;
        this.random = new Random();
        this.tieneJefe = (numero % 5 == 0) || (evento != null && evento.getTipo() == TipoEvento.ENEMIGOS_ELITE);
        this.completada = false;
        
        generarEnemigosTacticos(numero, fabrica);
        
        this.enemigosRestantes = contarEnemigosVivos();
        this.jefe = tieneJefe ? obtenerJefe() : null;
        
        if (evento != null) aplicarEfectoEventoEnGeneracion(fabrica);
    }
    
    private void generarEnemigosTacticos(int nivel, FabricaEnemigos fabrica) {
        int cantidad = Math.min(12, 3 + (nivel / 2)); // Máximo 12 enemigos para no saturar el tablero
        
        if (evento != null && evento.getTipo() == TipoEvento.ENEMIGOS_ELITE) {
            formacionElite(nivel, fabrica, Math.min(6, cantidad));
        } else if (tieneJefe) {
            formacionJefe(nivel, fabrica, cantidad);
        } else if (numeroOleada % 4 == 0) {
            formacionMuro(nivel, fabrica, cantidad); // Lineal defensiva
        } else if (numeroOleada % 3 == 0) {
            formacionCuña(nivel, fabrica, cantidad); // Forma de V ofensiva
        } else {
            formacionDispersa(nivel, fabrica, cantidad); // Aleatoria
        }
    }
    
    // --- FORMACIONES TÁCTICAS (Asignan X e Y) ---

    private void formacionMuro(int nivel, FabricaEnemigos fabrica, int cantidad) {
        // Llena la fila 1 (frontal) y luego la fila 0 (trasera)
        for (int i = 0; i < cantidad; i++) {
            Personaje enemigo = (i >= 8) ? fabrica.crearEnemigoElite(nivel) : fabrica.crearEnemigoBasico(nivel);
            
            int fila = (i < ANCHO_TABLERO) ? 1 : 0; // Primera fila visual es la 1, luego la 0
            int col = i % ANCHO_TABLERO;
            
            enemigo.setX(col);
            enemigo.setY(fila);
            enemigos.add(enemigo);
        }
    }
    
    private void formacionCuña(int nivel, FabricaEnemigos fabrica, int cantidad) {
        // Formación en V invertida (Líder en frente, resto atrás)
        // Centro del tablero es X=3 y X=4
        int centroX = ANCHO_TABLERO / 2; // 4
        int filaInicio = 2; // Empiezan un poco más adelante
        
        for (int i = 0; i < cantidad; i++) {
            Personaje enemigo = (i == 0) ? fabrica.crearEnemigoElite(nivel) : fabrica.crearEnemigoBasico(nivel);
            
            // Algoritmo para colocar en V: (4,2), (3,1), (5,1), (2,0), (6,0)...
            int desplazamiento = (i + 1) / 2;
            int signo = (i % 2 == 0) ? 1 : -1;
            if (i == 0) signo = 0; // El líder
            
            int x = centroX + (desplazamiento * signo);
            int y = filaInicio - desplazamiento;
            
            // Validar límites
            if (x >= 0 && x < ANCHO_TABLERO && y >= 0) {
                enemigo.setX(x);
                enemigo.setY(y);
                enemigos.add(enemigo);
            }
        }
    }
    
    private void formacionJefe(int nivel, FabricaEnemigos fabrica, int cantidad) {
        // Jefe en el centro atrás (4,0), Guardias rodeándolo
        jefe = fabrica.crearJefe(nivel);
        jefe.setX(4);
        jefe.setY(0);
        enemigos.add(jefe);
        
        // Posiciones relativas para los guardias alrededor del jefe
        int[][] posicionesGuardias = {
            {3,0}, {5,0},       // Flancos traseros
            {3,1}, {4,1}, {5,1} // Muro frontal
        };
        
        int guardiasAGenerar = Math.min(cantidad - 1, posicionesGuardias.length);
        
        for (int i = 0; i < guardiasAGenerar; i++) {
            Personaje guardia = fabrica.crearEnemigoElite(nivel);
            guardia.setX(posicionesGuardias[i][0]);
            guardia.setY(posicionesGuardias[i][1]);
            enemigos.add(guardia);
        }
    }
    
    private void formacionElite(int nivel, FabricaEnemigos fabrica, int cantidad) {
        // Pocos enemigos, separados, pero fuertes
        int[] columnas = {2, 5, 0, 7, 3, 4}; // Orden de llenado
        
        for (int i = 0; i < cantidad && i < columnas.length; i++) {
            Personaje enemigo = fabrica.crearEnemigoElite(nivel);
            enemigo.setStamina((int)(enemigo.getStamina() * 1.5)); // Buff de evento
            
            enemigo.setX(columnas[i]);
            enemigo.setY(random.nextInt(2)); // Fila 0 o 1 aleatoria
            enemigos.add(enemigo);
        }
    }
    
    private void formacionDispersa(int nivel, FabricaEnemigos fabrica, int cantidad) {
        // Aleatorio pero sin superponerse
        boolean[][] ocupado = new boolean[ANCHO_TABLERO][3]; // Solo usamos las 3 primeras filas
        
        for (int i = 0; i < cantidad; i++) {
            Personaje enemigo = fabrica.crearEnemigoBasico(nivel);
            
            int x, y;
            int intentos = 0;
            do {
                x = random.nextInt(ANCHO_TABLERO);
                y = random.nextInt(3); // Filas 0, 1, 2
                intentos++;
            } while (ocupado[x][y] && intentos < 20);
            
            if (!ocupado[x][y]) {
                ocupado[x][y] = true;
                enemigo.setX(x);
                enemigo.setY(y);
                enemigos.add(enemigo);
            }
        }
    }

    // --- MÉTODOS DE UTILIDAD Y COMPATIBILIDAD ---

    private void aplicarEfectoEventoEnGeneracion(FabricaEnemigos fabrica) {
        if (evento.getTipo() == TipoEvento.INVASION_MASIVA) {
            for (Personaje p : enemigos) p.setVida(p.getVida() / 2); // Más enemigos pero más débiles
        }
    }

    // Métodos getters estándar
    public List<Personaje> getEnemigos() { return enemigos; }
    public int getTotalEnemigos() { return enemigos.size(); }
    public int getEnemigosRestantes() { return enemigosRestantes; }
    public boolean isTieneJefe() { return tieneJefe; }
    public boolean estaCompleta() { return completada; }
    public EventoEspecial getEvento() { return evento; }
    
    public void enemigoDerrotado(int indice) {
        if (indice >= 0 && indice < enemigos.size()) {
            Personaje p = enemigos.get(indice);
            if (p != null) {
                // Lo sacamos del mapa "lógico" poniendo null en la lista o marcándolo muerto
                // Nota: En el sistema de tablero, es mejor comprobar p.estaVivo()
                enemigosRestantes--;
                if (enemigosRestantes <= 0) completada = true;
            }
        }
    }
    
    private int contarEnemigosVivos() {
        int c = 0;
        for (Personaje p : enemigos) if (p.estaVivo()) c++;
        return c;
    }
    
    private Personaje obtenerJefe() {
        // Busca el personaje con más vida o poder para identificarlo como jefe
        Personaje boss = null;
        double maxPoder = -1;
        for(Personaje p : enemigos) {
            if(p.getPoder() > maxPoder) {
                maxPoder = p.getPoder();
                boss = p;
            }
        }
        return boss;
    }
    
    // Método simulado para la rueda de la fortuna (simplificado)
    public Recompensa girarRuedaFortuna() { return null; } 
}
