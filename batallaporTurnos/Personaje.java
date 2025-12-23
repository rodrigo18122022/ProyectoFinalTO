package batallaporTurnos;

import java.util.ArrayList;

public class Personaje {
    protected String nombre;
    protected int stamina;
    protected boolean vivo;
    protected ArrayList<Objeto> inventario;
    
    public Personaje(String nombre) {
        this.nombre = nombre;
        this.stamina = 100;
        this.vivo = true;
        this.inventario = new ArrayList<>();
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public int getStamina() {
        return stamina;
    }
    
    public void setStamina(int stamina) {
        this.stamina = Math.max(0, Math.min(100, stamina));
        if (this.stamina == 0) {
            this.vivo = false;
        }
    }
    
    public boolean estaVivo() {
        return vivo;
    }
    
    public void agregarObjeto(Objeto objeto) {
        inventario.add(objeto);
    }
    
    public double calcularPoder() {
        double poder = stamina;
        for (Objeto obj : inventario) {
            poder += obj.nivelPoder();
        }
        return poder;
    }
}
