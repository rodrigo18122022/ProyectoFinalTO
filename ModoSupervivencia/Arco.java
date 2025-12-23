package ModoSupervivencia;
public class Arco extends Objeto{
    private int precision;
    
    public Arco(String nombre, int fuerza, int agilidad, int inteligencia, String imagen, int precision){
        super(nombre, fuerza, agilidad, inteligencia, imagen);
        this.precision = precision;
    }
    
    public void setPrecision(int precision){
        this.precision = precision;
    }
    
    public int getPrecision(){
        return this.precision;
    }
    
    public double nivelPoder(){
        return ((agilidad * 2 + inteligencia) * 1.0 / fuerza) * precision;
    }
} 
