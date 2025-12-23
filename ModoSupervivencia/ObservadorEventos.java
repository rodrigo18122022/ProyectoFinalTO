package ModoSupervivencia;
public interface ObservadorEventos extends ObservadorOleada {
    void onEventoEspecial(EventoEspecial evento);
    void onObjetoEspecialObtenido(Objeto objeto);
    void onRuedaFortunaGirada(Recompensa premio);
}
