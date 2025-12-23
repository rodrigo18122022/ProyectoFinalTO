package batallaporTurnos;

public class Habilidad {
    private String nombre;
    private int danio;
    private int curacion;
    private boolean esDefensiva;
    private boolean otorgaInmunidad;
    private boolean usada;
    
    public Habilidad(String nombre, int danio, int curacion, boolean esDefensiva, boolean otorgaInmunidad) {
        this.nombre = nombre;
        this.danio = danio;
        this.curacion = curacion;
        this.esDefensiva = esDefensiva;
        this.otorgaInmunidad = otorgaInmunidad;
        this.usada = false;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public int getDanio() {
        return danio;
    }
    
    public int getCuracion() {
        return curacion;
    }
    
    public boolean esDefensiva() {
        return esDefensiva;
    }
    
    public boolean otorgaInmunidad() {
        return otorgaInmunidad;
    }
    
    public boolean estaDisponible() {
        return !usada;
    }
    
    public void usar() {
        usada = true;
    }
    
    public void desbloquear() {
        usada = false;
    }
    
    public boolean fueUsada() {
        return usada;
    }
    
    public void reducirCooldown() {
        // Método mantenido por compatibilidad
    }
    
    public int getCooldownRestante() {
        return usada ? 1 : 0;
    }
    
    public void resetearCooldown() {
        usada = false;
    }
}