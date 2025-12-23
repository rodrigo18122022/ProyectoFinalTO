package ModoSupervivencia;
import java.util.ArrayList;
import java.util.List;

public class Oleada {
    private int numeroOleada;
    private List<Personaje> enemigos;
    private List<Boolean> enemigosProtegidos;
    private int enemigosRestantes;
    private boolean tieneJefe;
    private boolean completada;
    private Personaje jefe;
    
    public Oleada(int numero, FabricaEnemigos fabrica) {
        this.numeroOleada = numero;
        this.enemigos = new ArrayList<>();
        this.enemigosProtegidos = new ArrayList<>();
        generarEnemigosConFormacion(numero, fabrica);
        this.enemigosRestantes = contarEnemigosVivos();
        this.tieneJefe = (numero % 5 == 0);
        this.completada = false;
        this.jefe = tieneJefe ? obtenerJefe() : null;
    }
    
    private int contarEnemigosVivos() {
        int count = 0;
        for (Personaje enemigo : enemigos) {
            if (enemigo != null) count++;
        }
        return count;
    }
    
    private void generarEnemigosConFormacion(int numeroOleada, FabricaEnemigos fabrica) {
        int cantidad = BalanceadorDificultad.getCantidadEnemigos(numeroOleada);
        
        if (tieneJefe) {
            // Oleada con jefe - formación protectora
            generarOleadaConJefe(numeroOleada, fabrica, cantidad);
        } else if (numeroOleada % 3 == 0) {
            // Oleada con formación en V
            generarOleadaFormacionV(numeroOleada, fabrica, cantidad);
        } else {
            // Oleada estándar - línea frontal
            generarOleadaLineal(numeroOleada, fabrica, cantidad);
        }
    }
    
    private void generarOleadaConJefe(int nivel, FabricaEnemigos fabrica, int cantidad) {
        // Crear jefe (siempre protegido inicialmente)
        jefe = fabrica.crearJefe(nivel);
        enemigos.add(jefe);
        enemigosProtegidos.add(true); // Jefe protegido
        
        // Crear protectores (no protegidos - se pueden atacar primero)
        int protectores = Math.min(4, cantidad - 1);
        for (int i = 0; i < protectores; i++) {
            Personaje protector;
            if (i % 2 == 0) {
                protector = fabrica.crearEnemigoElite(nivel);
            } else {
                protector = fabrica.crearEnemigoBasico(nivel);
            }
            enemigos.add(protector);
            enemigosProtegidos.add(false); // Protectores NO protegidos
        }
    }
    
    private void generarOleadaFormacionV(int nivel, FabricaEnemigos fabrica, int cantidad) {
        // Formación en V - enemigos del centro protegidos por los laterales
        for (int i = 0; i < cantidad; i++) {
            Personaje enemigo;
            boolean protegido = false;
            
            if (i == cantidad / 2) {
                // Centro - elite y protegido
                enemigo = fabrica.crearEnemigoElite(nivel);
                protegido = (cantidad > 1); // Solo protegido si hay otros enemigos
            } else if (i < cantidad / 2) {
                // Lado izquierdo - básicos, no protegidos
                enemigo = fabrica.crearEnemigoBasico(nivel);
                protegido = false;
            } else {
                // Lado derecho - básicos, no protegidos  
                enemigo = fabrica.crearEnemigoBasico(nivel);
                protegido = false;
            }
            
            enemigos.add(enemigo);
            enemigosProtegidos.add(protegido);
        }
    }
    
    private void generarOleadaLineal(int nivel, FabricaEnemigos fabrica, int cantidad) {
        // Formación lineal - primeros enemigos protegen a los de atrás
        for (int i = 0; i < cantidad; i++) {
            Personaje enemigo;
            boolean protegido = (i >= 2); // Los primeros 2 no están protegidos
            
            if (i < 2) {
                // Vanguardia - se pueden atacar primero
                enemigo = fabrica.crearEnemigoBasico(nivel);
            } else {
                // Retaguardia - protegidos hasta que la vanguardia caiga
                enemigo = fabrica.crearEnemigoElite(nivel);
            }
            
            enemigos.add(enemigo);
            enemigosProtegidos.add(protegido);
        }
    }
    
    public void enemigoDerrotado(int indice) {
        if (indice >= 0 && indice < enemigos.size()) {
            Personaje enemigo = enemigos.get(indice);
            if (enemigo != null) {
                enemigos.set(indice, null); // Marcar como derrotado
                enemigosRestantes = contarEnemigosVivos();
                
                // Actualizar protecciones después de derrotar un enemigo
                actualizarProtecciones();
                
                if (enemigosRestantes <= 0) {
                    completada = true;
                }
            }
        }
    }
    
    private void actualizarProtecciones() {
        // Para formación con jefe
        if (tieneJefe && jefe != null) {
            actualizarProteccionJefe();
        }
        
        // Para formación lineal
        if (!tieneJefe && numeroOleada % 3 != 0) {
            actualizarProteccionLineal();
        }
        
        // Para formación en V
        if (numeroOleada % 3 == 0) {
            actualizarProteccionFormacionV();
        }
    }
    
    private void actualizarProteccionJefe() {
        // Buscar el índice del jefe
        int indiceJefe = -1;
        for (int i = 0; i < enemigos.size(); i++) {
            if (enemigos.get(i) == jefe) {
                indiceJefe = i;
                break;
            }
        }
        
        if (indiceJefe != -1) {
            // Verificar si quedan protectores vivos
            boolean quedanProtectores = false;
            for (int i = 0; i < enemigos.size(); i++) {
                if (i != indiceJefe && enemigos.get(i) != null) {
                    quedanProtectores = true;
                    break;
                }
            }
            
            // Si no quedan protectores, el jefe queda expuesto
            enemigosProtegidos.set(indiceJefe, quedanProtectores);
            
            // Debug info
            System.out.println("Jefe en indice " + indiceJefe + " - Protegido: " + quedanProtectores);
        }
    }
    
    private void actualizarProteccionLineal() {
        // En formación lineal, los enemigos de atrás están protegidos si hay enemigos del frente vivos
        boolean vanguardiaViva = false;
        
        // Verificar si la vanguardia (primeros 2) sigue viva
        for (int i = 0; i < Math.min(2, enemigos.size()); i++) {
            if (enemigos.get(i) != null) {
                vanguardiaViva = true;
                break;
            }
        }
        
        // Actualizar protección de la retaguardia
        for (int i = 2; i < enemigos.size(); i++) {
            if (enemigos.get(i) != null) {
                enemigosProtegidos.set(i, vanguardiaViva);
            }
        }
    }
    
    private void actualizarProteccionFormacionV() {
        // En formación V, el centro está protegido si hay laterales vivos
        int centro = enemigos.size() / 2;
        boolean lateralesVivos = false;
        
        // Verificar si hay laterales vivos
        for (int i = 0; i < enemigos.size(); i++) {
            if (i != centro && enemigos.get(i) != null) {
                lateralesVivos = true;
                break;
            }
        }
        
        // El centro está protegido solo si hay laterales vivos
        if (centro < enemigos.size() && enemigos.get(centro) != null) {
            enemigosProtegidos.set(centro, lateralesVivos);
        }
    }
    
    public boolean puedeAtacar(int indice) {
        if (indice < 0 || indice >= enemigos.size()) {
            return false;
        }
        
        // Si el enemigo no existe o ya fue derrotado
        if (enemigos.get(indice) == null) {
            return false;
        }
        
        // Si el enemigo está protegido, no se puede atacar
        if (enemigosProtegidos.get(indice)) {
            return false;
        }
        
        return true;
    }
    
    public Personaje getEnemigo(int indice) {
        if (indice >= 0 && indice < enemigos.size()) {
            return enemigos.get(indice);
        }
        return null;
    }
    
    public List<Personaje> getEnemigosDisponibles() {
        List<Personaje> disponibles = new ArrayList<>();
        for (int i = 0; i < enemigos.size(); i++) {
            if (puedeAtacar(i)) {
                disponibles.add(enemigos.get(i));
            }
        }
        return disponibles;
    }
    
    public List<Integer> getIndicesDisponibles() {
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < enemigos.size(); i++) {
            if (puedeAtacar(i)) {
                indices.add(i);
            }
        }
        return indices;
    }
    
    public String getFormacionInfo() {
        if (tieneJefe) {
            int protectoresVivos = contarProtectoresVivos();
            return "Formacion: Jefe con " + protectoresVivos + " protectores";
        } else if (numeroOleada % 3 == 0) {
            return "Formacion: Linea en V (centro protegido)";
        } else {
            return "Formacion: Linea frontal (retaguardia protegida)";
        }
    }
    
    private int contarProtectoresVivos() {
        int count = 0;
        for (int i = 0; i < enemigos.size(); i++) {
            if (enemigos.get(i) != null && enemigos.get(i) != jefe) {
                count++;
            }
        }
        return count;
    }
    
    public String getEstadoProteccion(int indice) {
        if (enemigos.get(indice) == null) {
            return "DERROTADO";
        } else if (enemigosProtegidos.get(indice)) {
            return "PROTEGIDO";
        } else {
            return "VULNERABLE";
        }
    }
    
    public boolean esJefe(int indice) {
        return enemigos.get(indice) == jefe;
    }
    
    // Getters
    public int getNumeroOleada() { return numeroOleada; }
    public List<Personaje> getEnemigos() { return new ArrayList<>(enemigos); }
    public int getEnemigosRestantes() { return enemigosRestantes; }
    public boolean isTieneJefe() { return tieneJefe; }
    public boolean estaCompleta() { return completada; }
    public int getTotalEnemigos() { return enemigos.size(); }
    public Personaje getJefe() { return jefe; }
    
    private Personaje obtenerJefe() {
        for (Personaje enemigo : enemigos) {
            if (enemigo != null && (enemigo.getNombre().contains("Dragón") || 
                enemigo.getNombre().contains("Titán") || 
                enemigo.getNombre().contains("Rey") || 
                enemigo.getNombre().contains("Señor"))) {
                return enemigo;
            }
        }
        return null;
    }
}
