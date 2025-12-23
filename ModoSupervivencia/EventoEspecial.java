package ModoSupervivencia;
public class EventoEspecial {
    private TipoEvento tipo;
    private String nombre;
    private String descripcion;
    private String efecto;
    private int duracion; // En oleadas
    private boolean activo;
    
    public EventoEspecial(TipoEvento tipo) {
        this.tipo = tipo;
        this.activo = true;
        this.duracion = 1; // Por defecto dura 1 oleada
        
        switch(tipo) {
            case RUEDA_FORTUNA:
                this.nombre = "🎡 RUEDA DE LA FORTUNA";
                this.descripcion = "Gira la rueda para obtener recompensas especiales";
                this.efecto = "Posibilidad de obtener objetos raros, oro extra o mejoras temporales";
                break;
                
            case MERCADO_NEGRO:
                this.nombre = "🛒 MERCADO NEGRO";
                this.descripcion = "Objetos con descuentos exclusivos";
                this.efecto = "Todos los objetos en la tienda tienen 50% de descuento";
                break;
                
            case INVASION_MASIVA:
                this.nombre = "👥 INVASIÓN MASIVA";
                this.descripcion = "Oleada con el doble de enemigos débiles";
                this.efecto = "2x enemigos, pero con 50% menos de poder";
                break;
                
            case ENEMIGOS_ELITE:
                this.nombre = "⭐ ENEMIGOS DE ÉLITE";
                this.descripcion = "Enemigos más fuertes con mejores recompensas";
                this.efecto = "Enemigos con 2x poder, pero dan 3x oro y experiencia";
                break;
                
            case LLUVIA_MONEDAS:
                this.nombre = "💰 LLUVIA DE MONEDAS";
                this.descripcion = "Oro extra por cada enemigo derrotado";
                this.efecto = "Cada enemigo da 50% más oro";
                break;
                
            case POCIONES_GRATIS:
                this.nombre = "🧪 POCIONES GRATUITAS";
                this.descripcion = "Pociones de energía gratuitas";
                this.efecto = "Recibe 3 pociones de energía gratis al inicio de la oleada";
                break;
                
            case STAMINA_INFINITA:
                this.nombre = "⚡ STAMINA INFINITA";
                this.descripcion = "No gastas stamina en esta oleada";
                this.efecto = "Todas las acciones son gratuitas";
                this.duracion = 3; // Dura más porque es muy útil
                break;
                
            case DOBLE_EXPERIENCIA:
                this.nombre = "📈 DOBLE EXPERIENCIA";
                this.descripcion = "Gana el doble de puntos de experiencia";
                this.efecto = "2x puntos por enemigos derrotados";
                this.duracion = 2;
                break;
                
            case EVENTO_SORPRESA:
                this.nombre = "🎁 EVENTO SORPRESA";
                this.descripcion = "¡Sorpresa! Puede ser bueno o malo";
                this.efecto = "Efecto aleatorio (50% positivo, 50% negativo)";
                break;
                
            default:
                this.nombre = "Evento Normal";
                this.descripcion = "Oleada estándar";
                this.efecto = "Sin efectos especiales";
        }
    }
    
    public void aplicarEvento(Personaje jugador, OleadaMejorada oleada) {
        System.out.println("Aplicando evento: " + nombre);
        
        switch(tipo) {
            case RUEDA_FORTUNA:
                // Se manejará en la interfaz
                break;
                
            case MERCADO_NEGRO:
                // Se aplica en la tienda
                break;
                
            case POCIONES_GRATIS:
                // Dar pociones al jugador
                for (int i = 0; i < 3; i++) {
                    jugador.agregarObjeto(new PocionEnergia("Poción de Energía Gratuita", 30));
                }
                break;
                
            case STAMINA_INFINITA:
                jugador.setStamina(1000); // Stamina muy alta
                break;
        }
    }
    
    public void finalizarEvento(Personaje jugador) {
        if (tipo == TipoEvento.STAMINA_INFINITA) {
            jugador.setStamina(Math.min(100, jugador.getStamina())); // Resetear a máximo normal
        }
        activo = false;
    }
    
    // Getters
    public TipoEvento getTipo() { return tipo; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public String getEfecto() { return efecto; }
    public int getDuracion() { return duracion; }
    public boolean isActivo() { return activo; }
    
    public void reducirDuracion() {
        duracion--;
        if (duracion <= 0) {
            activo = false;
        }
    }
}
