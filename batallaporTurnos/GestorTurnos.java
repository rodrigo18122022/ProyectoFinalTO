package batallaporTurnos;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;

public class GestorTurnos {
    private Queue<PersonajeBatalla> colaTurnos;
    private List<PersonajeBatalla> equipoA;
    private List<PersonajeBatalla> equipoB;
    private String equipoActual;
    private Random random;
    private int turnoEquipoA;
    private int turnoEquipoB;
    
    public GestorTurnos(List<PersonajeBatalla> equipoA, List<PersonajeBatalla> equipoB) {
        this.equipoA = equipoA;
        this.equipoB = equipoB;
        this.colaTurnos = new LinkedList<>();
        this.random = new Random();
        this.turnoEquipoA = 0;
        this.turnoEquipoB = 0;
        inicializarTurnos();
    }
    
    private void inicializarTurnos() {
        equipoActual = random.nextBoolean() ? "A" : "B";
    }
    
    public PersonajeBatalla obtenerSiguienteTurno() {
        // El jugador seleccionará qué personaje usar en su turno
        return null; // Se maneja desde la interfaz
    }
    
    public List<PersonajeBatalla> getPersonajesDisponibles() {
        List<PersonajeBatalla> equipo = equipoActual.equals("A") ? equipoA : equipoB;
        return equipo.stream()
                .filter(PersonajeBatalla::estaVivo)
                .collect(java.util.stream.Collectors.toList());
    }
    
    public void cambiarTurno() {
        equipoActual = equipoActual.equals("A") ? "B" : "A";
        
        // Incrementar contador de turnos para el equipo actual
        if (equipoActual.equals("A")) {
            turnoEquipoA++;
        } else {
            turnoEquipoB++;
        }
    }
    
    public int getTurnoEquipoActual() {
        return equipoActual.equals("A") ? turnoEquipoA : turnoEquipoB;
    }
    
    public String getEquipoActual() {
        return equipoActual;
    }
    
    public List<PersonajeBatalla> getEquipoA() {
        return equipoA;
    }
    
    public List<PersonajeBatalla> getEquipoB() {
        return equipoB;
    }
    
    public boolean hayGanador() {
        boolean equipoAVivo = equipoA.stream().anyMatch(PersonajeBatalla::estaVivo);
        boolean equipoBVivo = equipoB.stream().anyMatch(PersonajeBatalla::estaVivo);
        return !equipoAVivo || !equipoBVivo;
    }
    
    public String getEquipoGanador() {
        boolean equipoAVivo = equipoA.stream().anyMatch(PersonajeBatalla::estaVivo);
        return equipoAVivo ? "A" : "B";
    }
    
    public List<PersonajeBatalla> getSupervivientes() {
        String ganador = getEquipoGanador();
        List<PersonajeBatalla> equipoGanador = ganador.equals("A") ? equipoA : equipoB;
        return equipoGanador.stream()
                .filter(PersonajeBatalla::estaVivo)
                .collect(java.util.stream.Collectors.toList());
    }
}
