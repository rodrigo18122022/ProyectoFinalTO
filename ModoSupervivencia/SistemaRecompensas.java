package ModoSupervivencia;
import java.util.Random;

public class SistemaRecompensas {
    private static final Random random = new Random();
    
    // Método original (mantener para compatibilidad)
    public static Recompensa calcularRecompensa(int oleada, boolean jefeDerrotado) {
        return calcularRecompensa(oleada, jefeDerrotado, 1.0, 1.0);
    }
    
    // Nuevo método con multiplicadores
    public static Recompensa calcularRecompensa(int oleada, boolean jefeDerrotado, 
                                               double multiplicadorOro, double multiplicadorExperiencia) {
        int oroBase = calcularOroBase(oleada, jefeDerrotado);
        int puntosBase = calcularPuntosBase(oleada, jefeDerrotado);
        
        // Aplicar multiplicadores
        int oroFinal = (int)(oroBase * multiplicadorOro);
        int puntosFinal = (int)(puntosBase * multiplicadorExperiencia);
        
        Objeto objeto = generarObjetoAleatorio(oleada, jefeDerrotado);
        
        return new Recompensa(oroFinal, puntosFinal, objeto);
    }
    
    private static int calcularOroBase(int oleada, boolean jefeDerrotado) {
        int oroBase = 50 + (oleada * 10);
        
        if (jefeDerrotado) {
            oroBase *= 3;
        }
        
        // Bonus por oleadas consecutivas
        if (oleada > 5) {
            oroBase += (oleada - 5) * 5;
        }
        
        // Bonus aleatorio (10-30%)
        double bonusAleatorio = 1.0 + (random.nextDouble() * 0.2);
        oroBase = (int)(oroBase * bonusAleatorio);
        
        return Math.max(10, oroBase); // Mínimo 10 de oro
    }
    
    private static int calcularPuntosBase(int oleada, boolean jefeDerrotado) {
        int puntosBase = oleada * 100;
        
        if (jefeDerrotado) {
            puntosBase *= 2;
        }
        
        // Bonus por oleadas consecutivas
        if (oleada > 10) {
            puntosBase += (oleada - 10) * 50;
        }
        
        return puntosBase;
    }
    
    private static Objeto generarObjetoAleatorio(int nivel, boolean jefeDerrotado) {
        // Mayor probabilidad de objeto si derrotó jefe
        double probabilidad = jefeDerrotado ? 0.6 : 0.3;
        
        if (random.nextDouble() > probabilidad) {
            return null;
        }
        
        String[] objetosBasicos = {"Poción Menor", "Poción de Fuerza", "Poción de Agilidad"};
        String[] objetosIntermedios = {"Poción Mayor", "Amuleto de Poder", "Anillo de Vitalidad"};
        String[] objetosAvanzados = {"Poción Épica", "Talismán Legendario", "Reliquia Ancestral"};
        String[] objetosJefe = {"Corazón del Dragón", "Fragmento de Estrella", "Lágrima de Fénix"};
        
        String nombreObjeto;
        int poder = 5 + (nivel * 2);
        
        // Determinar calidad del objeto
        if (jefeDerrotado && random.nextDouble() < 0.4) {
            // Objeto especial de jefe
            nombreObjeto = objetosJefe[random.nextInt(objetosJefe.length)];
            poder *= 4;
        } else if (nivel < 5) {
            nombreObjeto = objetosBasicos[random.nextInt(objetosBasicos.length)];
        } else if (nivel < 10) {
            nombreObjeto = objetosIntermedios[random.nextInt(objetosIntermedios.length)];
            poder *= 2;
        } else {
            nombreObjeto = objetosAvanzados[random.nextInt(objetosAvanzados.length)];
            poder *= 3;
        }
        
        // Crear objeto según el tipo
        if (nombreObjeto.contains("Poción")) {
            if (nombreObjeto.contains("Fuerza")) {
                return new Objeto(nombreObjeto, poder, 0, 0, "objetos/pocion_fuerza.png");
            } else if (nombreObjeto.contains("Agilidad")) {
                return new Objeto(nombreObjeto, 0, poder, 0, "objetos/pocion_agilidad.png");
            } else {
                return new PocionEnergia(nombreObjeto, poder * 10);
            }
        } else if (nombreObjeto.contains("Amuleto") || nombreObjeto.contains("Anillo")) {
            return new AmuletoRegeneracion(nombreObjeto, poder / 2);
        } else if (nombreObjeto.contains("Talismán") || nombreObjeto.contains("Reliquia")) {
            return new Objeto(nombreObjeto, poder, poder, poder, "objetos/objeto_legendario.png");
        } else {
            // Objetos especiales de jefe
            return new Objeto(nombreObjeto, poder * 2, poder * 2, poder * 2, "objetos/objeto_jefe.png");
        }
    }
    
    // Método para recompensas especiales de eventos
    public static Recompensa calcularRecompensaEvento(TipoEvento tipoEvento, int oleada) {
        int oroExtra = 0;
        int puntosExtra = 0;
        Objeto objetoEspecial = null;
        
        switch(tipoEvento) {
            case RUEDA_FORTUNA:
                // La rueda maneja sus propias recompensas
                return null;
                
            case LLUVIA_MONEDAS:
                oroExtra = 100 + (oleada * 20);
                puntosExtra = 50 + (oleada * 10);
                break;
                
            case DOBLE_EXPERIENCIA:
                puntosExtra = 200 + (oleada * 30);
                break;
                
            case POCIONES_GRATIS:
                objetoEspecial = new PocionEnergia("Poción de Evento Especial", 75);
                puntosExtra = 100;
                break;
                
            case MERCADO_NEGRO:
                oroExtra = 50 + (oleada * 5);
                break;
                
            case STAMINA_INFINITA:
                objetoEspecial = new ElixirVitalidad("Elixir de Energía Eterna", 25);
                puntosExtra = 150;
                break;
                
            default:
                oroExtra = 25 + (oleada * 3);
                puntosExtra = 25 + (oleada * 5);
        }
        
        return new Recompensa(oroExtra, puntosExtra, objetoEspecial);
    }
}
