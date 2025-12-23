package ModoSupervivencia;
// Archivo: AmuletoRegeneracion.java
public class AmuletoRegeneracion extends Objeto {
    private int regeneracionPorcentaje;
    
    public AmuletoRegeneracion(String nombre, int regeneracionPorcentaje) {
        super(nombre, 0, 0, 0, "objetos/amuleto_regeneracion.png");
        this.regeneracionPorcentaje = regeneracionPorcentaje;
    }
    
    public int getRegeneracionPorcentaje() {
        return regeneracionPorcentaje;
    }
    
    public void equipar(Personaje personaje) {
        personaje.setRegeneracionPorOleada(personaje.getRegeneracionPorOleada() + regeneracionPorcentaje);
        System.out.println(personaje.getNombre() + " equipo " + getNombre() + 
                          " - Regeneracion aumentada en " + regeneracionPorcentaje + "%");
    }
    
    @Override
    public double nivelPoder() {
        return regeneracionPorcentaje * 2.0;
    }
}

