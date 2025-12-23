package ModoSupervivencia;
// Archivo: Tienda.java
import java.util.*;

public class Tienda {
    private List<Objeto> inventarioDisponible;
    private Map<String, Integer> precios;
    
    public Tienda() {
        this.inventarioDisponible = new ArrayList<>();
        this.precios = new HashMap<>();
        cargarInventario();
    }
    
    private void cargarInventario() {
        // --- CONSUMIBLES (Efecto Inmediato) ---
        // Curación
        agregarObjeto(new Objeto("Poción de Vida", 0, 0, 0, "objetos/pocion_vida.png"), 50);
        
        // Energía (Stamina)
        // Nota: Asegúrate de que PocionEnergia extienda de Objeto
        agregarObjeto(new PocionEnergia("Poción de Energía", 50), 40); 
        agregarObjeto(new PocionEnergia("Elixir de Energía", 100), 80);

        // --- EQUIPAMIENTO (Mejora Permanente) ---
        
        // ARMAS (Dan mucho PODER)
        // Espada Básica: +20 Daño
        agregarObjeto(new Espada("Espada de Hierro", 20, 0, 0, "objetos/espada_acero.png", 20), 100);
        
        // Espada Avanzada: +45 Daño
        agregarObjeto(new Espada("Sable de Mithril", 45, 10, 0, "objetos/espada_mithril.png", 45), 350);
        
        // ARCOS (Dan PODER y AGILIDAD)
        // Arco Básico: +15 Daño
        agregarObjeto(new Arco("Arco Largo", 15, 15, 0, "objetos/arco_simple.png", 20), 120);
        
        // Arco Avanzado: +40 Daño
        agregarObjeto(new Arco("Arco Compuesto", 40, 20, 0, "objetos/arco_elite.png", 40), 320);

        // DEFENSA (Dan VIDA y AGUANTE)
        // Usamos la stat de 'Inteligencia' o 'Agilidad' como proxy para vida en este ejemplo
        // Escudo Básico: +30 Vida (Simulado)
        agregarObjeto(new Escudo("Escudo Redondo", 5, 0, 15, "objetos/escudo_madera.png", 15), 100);
        
        // Escudo Avanzado: +80 Vida
        agregarObjeto(new Escudo("Escudo Torre", 10, 0, 40, "objetos/escudo_hierro.png", 30), 300);
        
        // ITEM "ROTO" (Para probar que funciona)
        agregarObjeto(new Espada("La Destructora", 100, 100, 100, "objetos/espada_legendaria.png", 100), 1000);
    }
    
    private void agregarObjeto(Objeto objeto, int precio) {
        inventarioDisponible.add(objeto);
        precios.put(objeto.getNombre(), precio);
    }
    
    public boolean comprar(String nombreObjeto, Personaje jugador, int oroDisponible) {
        Objeto objeto = obtenerObjetoPorNombre(nombreObjeto);
        
        if (objeto == null) {
            return false;
        }
        
        int precio = precios.get(nombreObjeto);
        
        if (oroDisponible >= precio && !jugador.getInventario().contains(objeto)) {
            jugador.agregarObjeto(objeto);
            return true;
        }
        
        return false;
    }
    
    private Objeto obtenerObjetoPorNombre(String nombre) {
        for (Objeto obj : inventarioDisponible) {
            if (obj.getNombre().equals(nombre)) {
                return obj;
            }
        }
        return null;
    }
    
    public int getPrecio(String nombreObjeto) {
        return precios.getOrDefault(nombreObjeto, 0);
    }
    
    public List<Objeto> getInventarioDisponible() {
        return new ArrayList<>(inventarioDisponible);
    }
}
