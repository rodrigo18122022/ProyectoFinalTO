package batallaporTurnos;

import java.util.ArrayList;
import java.util.List;

public abstract class PersonajeBatalla extends Personaje {
    protected List<Habilidad> habilidades;
    protected String tipo;
    protected String rutaImagen;
    protected boolean inmune;
    protected int turnosInmune;
    
    public PersonajeBatalla(String nombre, String tipo, String rutaImagen) {
        super(nombre);
        this.tipo = tipo;
        this.rutaImagen = rutaImagen;
        this.habilidades = new ArrayList<>();
        this.inmune = false;
        this.turnosInmune = 0;
        inicializarHabilidades();
    }
    
    protected abstract void inicializarHabilidades();
    
    public List<Habilidad> getHabilidades() {
        return habilidades;
    }
    
    public String getTipo() {
        return tipo;
    }
    
    public String getRutaImagen() {
        return rutaImagen;
    }
    
    public int recibirDanio(int danio) {
        if (inmune && turnosInmune > 0) {
            System.out.println(nombre + " es inmune al daño!");
            return 0;
        }
        int vidaAnterior = getStamina();
        setStamina(getStamina() - danio);
        return vidaAnterior - getStamina(); // Retorna el daño real aplicado
    }
    
    public int curar(int cantidad) {
        int vidaAnterior = getStamina();
        int nuevaVida = Math.min(vidaAnterior + cantidad, 100);
        setStamina(nuevaVida);
        return nuevaVida - vidaAnterior; // Retorna la curación real aplicada
    }
    
    public void activarInmunidad() {
        this.inmune = true;
        this.turnosInmune = 1;
    }
    
    public void procesarTurno() {
        if (turnosInmune > 0) {
            turnosInmune--;
            if (turnosInmune == 0) {
                inmune = false;
            }
        }
        
        // Contar cuántas habilidades han sido usadas
        int habilidadesUsadas = 0;
        for (Habilidad hab : habilidades) {
            if (hab.fueUsada()) {
                habilidadesUsadas++;
            }
        }
        
        // Si las 3 habilidades fueron usadas, desbloquear todas
        if (habilidadesUsadas >= 3) {
            for (Habilidad hab : habilidades) {
                hab.desbloquear();
            }
        }
        
        for (Habilidad hab : habilidades) {
            hab.reducirCooldown();
        }
    }
    
    public boolean esInmune() {
        return inmune && turnosInmune > 0;
    }
}
