package ModoSupervivencia;
import java.util.Random;

public class TiendaEspecial {
    private Random random;
    
    public TiendaEspecial() {
        this.random = new Random();
    }
    
    public Objeto generarObjetoEspecial(int nivelOleada) {
        // Probabilidad basada en el nivel
        double probabilidad = Math.min(0.25, 0.05 + (nivelOleada * 0.005));
        
        if (random.nextDouble() > probabilidad) {
            return null;
        }
        
        String[] nombresEspeciales = {
            "Daga del Alba", "Escudo del Ocaso", "Arco Celestial",
            "Armadura Etérea", "Botas del Viento", "Capa de la Invisibilidad",
            "Guanteletes del Poder", "Corona de la Sabiduría", "Anillo del Destino"
        };
        
        String nombre = nombresEspeciales[random.nextInt(nombresEspeciales.length)];
        int statBase = 15 + (nivelOleada * 3);
        
        // Determinar tipo de objeto
        if (nombre.contains("Daga") || nombre.contains("Arco") || nombre.contains("Guanteletes")) {
            // Objetos ofensivos
            return new Espada(nombre, statBase, statBase/2, statBase/3, 
                            "objetos/especiales/" + nombre.toLowerCase().replace(" ", "_") + ".png",
                            statBase/2);
        } else if (nombre.contains("Escudo") || nombre.contains("Armadura")) {
            // Objetos defensivos
            return new Escudo(nombre, statBase/2, statBase/3, statBase, 
                            "objetos/especiales/" + nombre.toLowerCase().replace(" ", "_") + ".png",
                            statBase);
        } else if (nombre.contains("Botas") || nombre.contains("Capa")) {
            // Objetos de utilidad
            return new Objeto(nombre, statBase/3, statBase, statBase/3, 
                            "objetos/especiales/" + nombre.toLowerCase().replace(" ", "_") + ".png");
        } else {
            // Objetos mágicos
            return new Objeto(nombre, statBase/4, statBase/4, statBase, 
                            "objetos/especiales/" + nombre.toLowerCase().replace(" ", "_") + ".png");
        }
    }
    
    public Objeto generarObjetoEvento(TipoEvento evento) {
        switch(evento) {
            case RUEDA_FORTUNA:
                return crearObjetoRuedaFortuna();
            case ENEMIGOS_ELITE:
                return crearObjetoElite();
            case INVASION_MASIVA:
                return crearObjetoInvasivo();
            default:
                return null;
        }
    }
    
    private Objeto crearObjetoRuedaFortuna() {
        String[] premios = {
            "Moneda de la Fortuna", "Trébol de 4 Hojas", "Piedra Filosofal",
            "Llave Dorada", "Mapa del Tesoro", "Cristal Arcoíris"
        };
        
        String nombre = premios[random.nextInt(premios.length)];
        int poder = 25 + random.nextInt(50);
        
        return new Objeto(nombre, poder, poder, poder, "objetos/eventos/rueda_fortuna.png");
    }
    
    private Objeto crearObjetoElite() {
        String nombre = "Trofeo de Élite";
        int poder = 40;
        
        return new Objeto(nombre, poder, poder, poder, "objetos/eventos/trofeo_elite.png");
    }
    
    private Objeto crearObjetoInvasivo() {
        String nombre = "Esencia de Multitudes";
        int poder = 30;
        
        return new Objeto(nombre, poder/2, poder, poder/2, "objetos/eventos/esencia_multitudes.png");
    }
}
