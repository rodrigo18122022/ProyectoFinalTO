package ModoSupervivencia;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GestorEventos {
    private List<EventoEspecial> eventosActivos;
    private Random random;
    private int oleadaActual;
    
    public GestorEventos() {
        this.eventosActivos = new ArrayList<>();
        this.random = new Random();
        this.oleadaActual = 0;
    }
    
    public EventoEspecial generarEventoParaOleada(int numeroOleada) {
        this.oleadaActual = numeroOleada;
        
        // Eventos fijos en oleadas específicas
        if (numeroOleada % 10 == 0) {
            return new EventoEspecial(TipoEvento.RUEDA_FORTUNA); // Cada 10 oleadas
        }
        if (numeroOleada % 7 == 0) {
            return new EventoEspecial(TipoEvento.MERCADO_NEGRO); // Cada 7 oleadas
        }
        if (numeroOleada % 15 == 0) {
            return new EventoEspecial(TipoEvento.STAMINA_INFINITA); // Cada 15 oleadas
        }
        
        // Eventos aleatorios (30% de probabilidad)
        if (random.nextDouble() < 0.3 && numeroOleada > 5) {
            return generarEventoAleatorio();
        }
        
        // Sin evento especial
        return null;
    }
    
    private EventoEspecial generarEventoAleatorio() {
        TipoEvento[] eventosPosibles = {
            TipoEvento.INVASION_MASIVA,
            TipoEvento.ENEMIGOS_ELITE,
            TipoEvento.LLUVIA_MONEDAS,
            TipoEvento.POCIONES_GRATIS,
            TipoEvento.DOBLE_EXPERIENCIA,
            TipoEvento.EVENTO_SORPRESA
        };
        
        int indice = random.nextInt(eventosPosibles.length);
        return new EventoEspecial(eventosPosibles[indice]);
    }
    
    public void agregarEventoActivo(EventoEspecial evento) {
        eventosActivos.add(evento);
    }
    
    public void actualizarEventos() {
        List<EventoEspecial> eventosFinalizados = new ArrayList<>();
        
        for (EventoEspecial evento : eventosActivos) {
            evento.reducirDuracion();
            if (!evento.isActivo()) {
                eventosFinalizados.add(evento);
            }
        }
        
        eventosActivos.removeAll(eventosFinalizados);
    }
    
    public List<EventoEspecial> getEventosActivos() {
        return new ArrayList<>(eventosActivos);
    }
    
    public double getMultiplicadorOro() {
        double multiplicador = 1.0;
        for (EventoEspecial evento : eventosActivos) {
            if (evento.getTipo() == TipoEvento.LLUVIA_MONEDAS) {
                multiplicador *= 1.5;
            }
        }
        return multiplicador;
    }
    
    public double getMultiplicadorExperiencia() {
        double multiplicador = 1.0;
        for (EventoEspecial evento : eventosActivos) {
            if (evento.getTipo() == TipoEvento.DOBLE_EXPERIENCIA) {
                multiplicador *= 2.0;
            }
        }
        return multiplicador;
    }
    
    public boolean hayDescuentoTienda() {
        for (EventoEspecial evento : eventosActivos) {
            if (evento.getTipo() == TipoEvento.MERCADO_NEGRO) {
                return true;
            }
        }
        return false;
    }
}
