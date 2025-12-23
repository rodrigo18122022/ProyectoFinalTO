package batallaporTurnos;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BatallaPorTurnos extends JFrame {
    
    private GestorTurnos gestorTurnos;
    private int cantidadEquipoA = 3;
    private int cantidadEquipoB = 3;
    
    public BatallaPorTurnos() {
        setTitle("Batalla por Turnos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        mostrarPantallaBienvenida();
        setVisible(true);
    }
    
    private void mostrarPantallaBienvenida() {
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(new Color(26, 26, 26));
        root.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        
        JLabel titulo = new JLabel("BATALLA POR TURNOS");
        titulo.setFont(new Font("Arial", Font.BOLD, 42));
        titulo.setForeground(new Color(0, 212, 255));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitulo = new JLabel("Sistema de Combate Estrategico");
        subtitulo.setFont(new Font("Arial", Font.PLAIN, 18));
        subtitulo.setForeground(new Color(136, 136, 136));
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JButton btnIniciar = crearBoton("Iniciar Partida", new Color(0, 212, 255));
        btnIniciar.addActionListener(e -> mostrarConfiguracionEquipos());
        
        JButton btnSalir = crearBoton("Salir", new Color(255, 68, 68));
        btnSalir.addActionListener(e -> System.exit(0));
        
        root.add(Box.createVerticalStrut(30));
        root.add(titulo);
        root.add(Box.createVerticalStrut(10));
        root.add(subtitulo);
        root.add(Box.createVerticalStrut(40));
        root.add(btnIniciar);
        root.add(Box.createVerticalStrut(15));
        root.add(btnSalir);
        
        setContentPane(root);
        revalidate();
        repaint();
    }
    
    private void mostrarConfiguracionEquipos() {
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(new Color(26, 26, 26));
        root.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        JLabel titulo = new JLabel("CONFIGURACION DE EQUIPOS");
        titulo.setFont(new Font("Arial", Font.BOLD, 32));
        titulo.setForeground(new Color(0, 212, 255));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Equipo A
        JPanel equipoAPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        equipoAPanel.setBackground(new Color(26, 26, 26));
        equipoAPanel.setMaximumSize(new Dimension(600, 50));
        
        JLabel labelEquipoA = new JLabel("Equipo A:");
        labelEquipoA.setFont(new Font("Arial", Font.BOLD, 20));
        labelEquipoA.setForeground(new Color(76, 175, 80));
        
        SpinnerNumberModel modelA = new SpinnerNumberModel(3, 1, 5, 1);
        JSpinner spinnerA = new JSpinner(modelA);
        spinnerA.setFont(new Font("Arial", Font.PLAIN, 16));
        spinnerA.setPreferredSize(new Dimension(80, 30));
        spinnerA.addChangeListener(e -> cantidadEquipoA = (int) spinnerA.getValue());
        
        equipoAPanel.add(labelEquipoA);
        equipoAPanel.add(spinnerA);
        
        // Equipo B
        JPanel equipoBPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        equipoBPanel.setBackground(new Color(26, 26, 26));
        equipoBPanel.setMaximumSize(new Dimension(600, 50));
        
        JLabel labelEquipoB = new JLabel("Equipo B:");
        labelEquipoB.setFont(new Font("Arial", Font.BOLD, 20));
        labelEquipoB.setForeground(new Color(244, 67, 54));
        
        SpinnerNumberModel modelB = new SpinnerNumberModel(3, 1, 5, 1);
        JSpinner spinnerB = new JSpinner(modelB);
        spinnerB.setFont(new Font("Arial", Font.PLAIN, 16));
        spinnerB.setPreferredSize(new Dimension(80, 30));
        spinnerB.addChangeListener(e -> cantidadEquipoB = (int) spinnerB.getValue());
        
        equipoBPanel.add(labelEquipoB);
        equipoBPanel.add(spinnerB);
        
        JButton btnComenzar = crearBoton("Comenzar Batalla", new Color(0, 212, 255));
        btnComenzar.addActionListener(e -> iniciarBatalla());
        
        JButton btnVolver = crearBoton("Volver", new Color(136, 136, 136));
        btnVolver.addActionListener(e -> mostrarPantallaBienvenida());
        
        root.add(Box.createVerticalStrut(30));
        root.add(titulo);
        root.add(Box.createVerticalStrut(40));
        root.add(equipoAPanel);
        root.add(Box.createVerticalStrut(20));
        root.add(equipoBPanel);
        root.add(Box.createVerticalStrut(40));
        root.add(btnComenzar);
        root.add(Box.createVerticalStrut(15));
        root.add(btnVolver);
        
        setContentPane(root);
        revalidate();
        repaint();
    }
    
    private void iniciarBatalla() {
        List<PersonajeBatalla> equipoA = generarEquipo(cantidadEquipoA, "A");
        List<PersonajeBatalla> equipoB = generarEquipo(cantidadEquipoB, "B");
        
        gestorTurnos = new GestorTurnos(equipoA, equipoB);
        
        int maxPersonajes = Math.max(cantidadEquipoA, cantidadEquipoB);
        int altura = maxPersonajes <= 3 ? 800 : (maxPersonajes == 4 ? 900 : 1000);
        setSize(1400, altura);
        setLocationRelativeTo(null);
        
        InterfazBatalla interfazBatalla = new InterfazBatalla(this, gestorTurnos);
        interfazBatalla.mostrar();
    }
    
    private List<PersonajeBatalla> generarEquipo(int cantidad, String equipo) {
        List<PersonajeBatalla> personajes = new ArrayList<>();
        Random random = new Random();
        String[] tipos = {"Arquero", "Escudero", "Espadachin"};
        
        for (int i = 0; i < cantidad; i++) {
            String tipo = tipos[random.nextInt(tipos.length)];
            PersonajeBatalla personaje;
            
            switch (tipo) {
                case "Arquero":
                    personaje = new Arquero(equipo + "-Arquero-" + (i + 1));
                    break;
                case "Escudero":
                    personaje = new Escudero(equipo + "-Escudero-" + (i + 1));
                    break;
                default:
                    personaje = new Espadachin(equipo + "-Espadachin-" + (i + 1));
                    break;
            }
            
            personajes.add(personaje);
        }
        
        return personajes;
    }
    
    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Arial", Font.BOLD, 18));
        btn.setPreferredSize(new Dimension(300, 50));
        btn.setMaximumSize(new Dimension(300, 50));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(color.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(color);
            }
        });
        
        return btn;
    }
    
    public void reiniciarJuego() {
        setSize(700, 500);
        setLocationRelativeTo(null);
        mostrarConfiguracionEquipos();
    }
    
    public void volverAlMenu() {
        setSize(700, 500);
        setLocationRelativeTo(null);
        mostrarPantallaBienvenida();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BatallaPorTurnos());
    }
}