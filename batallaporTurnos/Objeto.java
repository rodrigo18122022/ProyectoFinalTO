package batallaporTurnos;

public class Objeto {
    protected String nombre;
    protected int fuerza;
    protected int agilidad;
    protected int inteligencia;
    protected String imagen;
    
    public Objeto(String nombre, int fuerza, int agilidad, int inteligencia, String imagen) {
        this.nombre = nombre;
        this.fuerza = fuerza;
        this.agilidad = agilidad;
        this.inteligencia = inteligencia;
        this.imagen = imagen;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public int getFuerza() {
        return fuerza;
    }
    
    public int getAgilidad() {
        return agilidad;
    }
    
    public int getInteligencia() {
        return inteligencia;
    }
    
    public String getImagen() {
        return imagen;
    }
    
    public double nivelPoder() {
        return (fuerza + agilidad + inteligencia) / 3.0;
    }
}
