package batallaporTurnos;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.plaf.basic.BasicScrollBarUI;

public class InterfazBatalla {
    
    private BatallaPorTurnos ventanaPrincipal;
    private GestorTurnos gestorTurnos;
    private PersonajeBatalla personajeSeleccionado;
    private Habilidad habilidadSeleccionada;
    private JPanel panelEquipoA;
    private JPanel panelEquipoB;
    private JLabel labelTurno;
    private JPanel panelHabilidades;
    private boolean esperandoSeleccionPersonaje;
    private boolean esperandoSeleccionObjetivo;
    private JTextArea registroMovimientos;
    
    public InterfazBatalla(BatallaPorTurnos ventanaPrincipal, GestorTurnos gestorTurnos) {
        this.ventanaPrincipal = ventanaPrincipal;
        this.gestorTurnos = gestorTurnos;
        this.esperandoSeleccionPersonaje = false;
        this.esperandoSeleccionObjetivo = false;
    }
    
    public void mostrar() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(10, 10, 25));
        
        // Panel superior con botón volver
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(20, 20, 40));
        topPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 3, 0, new Color(0, 255, 255, 50)),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        
        // Botón volver a configuración
        JButton btnVolver = new JButton("< Volver a Configuracion");
        btnVolver.setFont(new Font("Arial", Font.BOLD, 14));
        btnVolver.setBackground(new Color(60, 60, 80));
        btnVolver.setForeground(new Color(200, 200, 255));
        btnVolver.setFocusPainted(false);
        btnVolver.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(100, 100, 150), 2),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        btnVolver.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVolver.addActionListener(e -> {
            int confirmacion = JOptionPane.showConfirmDialog(
                ventanaPrincipal,
                "Seguro que quieres volver? Se perdera el progreso de la batalla.",
                "Confirmar",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );
            if (confirmacion == JOptionPane.YES_OPTION) {
                ventanaPrincipal.reiniciarJuego();
            }
        });
        
        btnVolver.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnVolver.setBackground(new Color(80, 80, 120));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnVolver.setBackground(new Color(60, 60, 80));
            }
        });
        
        labelTurno = new JLabel("Iniciando batalla...", SwingConstants.CENTER);
        labelTurno.setFont(new Font("Arial", Font.BOLD, 28));
        labelTurno.setForeground(new Color(0, 255, 255));
        
        topPanel.add(btnVolver, BorderLayout.WEST);
        topPanel.add(labelTurno, BorderLayout.CENTER);
        root.add(topPanel, BorderLayout.NORTH);
        
        // Panel principal con equipos y registro
        JPanel mainPanel = new JPanel(new BorderLayout(20, 0));
        mainPanel.setBackground(new Color(10, 10, 25));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Panel central con los dos equipos
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 40, 0));
        centerPanel.setBackground(new Color(10, 10, 25));
        
        // Equipo A
        JPanel equipoAContainer = new JPanel(new BorderLayout(0, 15));
        equipoAContainer.setBackground(new Color(10, 10, 25));
        
        JLabel labelA = new JLabel("EQUIPO A", SwingConstants.CENTER);
        labelA.setFont(new Font("Arial", Font.BOLD, 26));
        labelA.setForeground(new Color(100, 200, 255));
        
        panelEquipoA = new JPanel();
        panelEquipoA.setLayout(new BoxLayout(panelEquipoA, BoxLayout.Y_AXIS));
        panelEquipoA.setBackground(new Color(10, 10, 25));
        
        JPanel scrollContentA = new JPanel(new BorderLayout());
        scrollContentA.setBackground(new Color(10, 10, 25));
        scrollContentA.add(panelEquipoA, BorderLayout.NORTH);
        
        equipoAContainer.add(labelA, BorderLayout.NORTH);
        equipoAContainer.add(scrollContentA, BorderLayout.CENTER);
        
        // Equipo B
        JPanel equipoBContainer = new JPanel(new BorderLayout(0, 15));
        equipoBContainer.setBackground(new Color(10, 10, 25));
        
        JLabel labelB = new JLabel("EQUIPO B", SwingConstants.CENTER);
        labelB.setFont(new Font("Arial", Font.BOLD, 26));
        labelB.setForeground(new Color(255, 100, 100));
        
        panelEquipoB = new JPanel();
        panelEquipoB.setLayout(new BoxLayout(panelEquipoB, BoxLayout.Y_AXIS));
        panelEquipoB.setBackground(new Color(10, 10, 25));
        
        JPanel scrollContentB = new JPanel(new BorderLayout());
        scrollContentB.setBackground(new Color(10, 10, 25));
        scrollContentB.add(panelEquipoB, BorderLayout.NORTH);
        
        equipoBContainer.add(labelB, BorderLayout.NORTH);
        equipoBContainer.add(scrollContentB, BorderLayout.CENTER);
        
        centerPanel.add(equipoAContainer);
        centerPanel.add(equipoBContainer);
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        JPanel registroPanel = new JPanel(new BorderLayout(0, 10));
        registroPanel.setBackground(new Color(20, 20, 40));
        registroPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 200, 0), 3),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        registroPanel.setPreferredSize(new Dimension(380, 600));
        
        JLabel labelRegistro = new JLabel("REGISTRO DE MOVIMIENTOS");
        labelRegistro.setFont(new Font("Arial", Font.BOLD, 20));
        labelRegistro.setForeground(new Color(255, 200, 0));
        labelRegistro.setHorizontalAlignment(SwingConstants.CENTER);
        
        registroMovimientos = new JTextArea();
        registroMovimientos.setEditable(false);
        registroMovimientos.setFont(new Font("Monospaced", Font.BOLD, 13));
        registroMovimientos.setBackground(new Color(15, 15, 30));
        registroMovimientos.setForeground(new Color(220, 220, 220));
        registroMovimientos.setLineWrap(true);
        registroMovimientos.setWrapStyleWord(true);
        registroMovimientos.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane scrollRegistro = new JScrollPane(registroMovimientos);
        scrollRegistro.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollRegistro.setBorder(BorderFactory.createLineBorder(new Color(255, 200, 0, 50), 2));
        scrollRegistro.getVerticalScrollBar().setBackground(new Color(30, 30, 50));
        scrollRegistro.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(255, 200, 0);
                this.trackColor = new Color(30, 30, 50);
            }
        });
        
        registroPanel.add(labelRegistro, BorderLayout.NORTH);
        registroPanel.add(scrollRegistro, BorderLayout.CENTER);
        
        mainPanel.add(registroPanel, BorderLayout.EAST);
        
        root.add(mainPanel, BorderLayout.CENTER);
        
        // Panel de habilidades en la parte inferior
        panelHabilidades = new JPanel();
        panelHabilidades.setLayout(new BoxLayout(panelHabilidades, BoxLayout.Y_AXIS));
        panelHabilidades.setBackground(new Color(20, 20, 40));
        panelHabilidades.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(3, 0, 0, 0, new Color(0, 255, 255, 50)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        root.add(panelHabilidades, BorderLayout.SOUTH);
        
        ventanaPrincipal.setContentPane(root);
        ventanaPrincipal.revalidate();
        ventanaPrincipal.repaint();
        
        agregarMensajeRegistro("====================================\n");
        agregarMensajeRegistro("       BATALLA INICIADA\n");
        agregarMensajeRegistro("====================================\n\n");
        String equipoInicial = gestorTurnos.getEquipoActual();
        agregarMensajeRegistro("Equipo " + equipoInicial + " comienza!\n");
        agregarMensajeRegistro("------------------------------------\n\n");
        
        actualizarInterfaz();
        iniciarNuevoTurno();
    }
    
    private void agregarMensajeRegistro(String mensaje) {
        registroMovimientos.append(mensaje);
        registroMovimientos.setCaretPosition(registroMovimientos.getDocument().getLength());
    }
    
    private void iniciarNuevoTurno() {
        if (gestorTurnos.hayGanador()) {
            mostrarPantallaVictoria();
            return;
        }
        
        personajeSeleccionado = null;
        habilidadSeleccionada = null;
        esperandoSeleccionPersonaje = true;
        esperandoSeleccionObjetivo = false;
        
        String equipoActual = gestorTurnos.getEquipoActual();
        
        if (equipoActual.equals("A")) {
            labelTurno.setText("TURNO DEL EQUIPO A - Selecciona un personaje");
            labelTurno.setForeground(new Color(100, 200, 255));
        } else {
            labelTurno.setText("TURNO DEL EQUIPO B - Selecciona un personaje");
            labelTurno.setForeground(new Color(255, 100, 100));
        }
        
        panelHabilidades.removeAll();
        panelHabilidades.revalidate();
        panelHabilidades.repaint();
        
        actualizarInterfaz();
    }
    
    private void actualizarInterfaz() {
        panelEquipoA.removeAll();
        panelEquipoB.removeAll();
        
        int maxPersonajes = Math.max(gestorTurnos.getEquipoA().size(), gestorTurnos.getEquipoB().size());
        int tamañoPersonaje = maxPersonajes <= 3 ? 200 : (maxPersonajes == 4 ? 170 : 145);
        int tamañoImagen = maxPersonajes <= 3 ? 110 : (maxPersonajes == 4 ? 90 : 70);
        
        for (PersonajeBatalla p : gestorTurnos.getEquipoA()) {
            JPanel panel = crearPanelPersonaje(p, "A", tamañoPersonaje, tamañoImagen);
            panelEquipoA.add(panel);
            panelEquipoA.add(Box.createVerticalStrut(10));
        }
        
        for (PersonajeBatalla p : gestorTurnos.getEquipoB()) {
            JPanel panel = crearPanelPersonaje(p, "B", tamañoPersonaje, tamañoImagen);
            panelEquipoB.add(panel);
            panelEquipoB.add(Box.createVerticalStrut(10));
        }
        
        panelEquipoA.revalidate();
        panelEquipoA.repaint();
        panelEquipoB.revalidate();
        panelEquipoB.repaint();
    }
    
    private JPanel crearPanelPersonaje(PersonajeBatalla personaje, String equipo, int altura, int tamañoImg) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(30, 30, 50));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 255, 255, 30), 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.setMaximumSize(new Dimension(280, altura));
        panel.setPreferredSize(new Dimension(280, altura));
        
        JLabel imageLabel = new JLabel();
        imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        try {
            File imgFile = new File(personaje.getRutaImagen());
            if (imgFile.exists()) {
                Image img = ImageIO.read(imgFile);
                Image scaledImg = img.getScaledInstance(tamañoImg, tamañoImg, Image.SCALE_SMOOTH);
                ImageIcon icon = new ImageIcon(scaledImg);
                imageLabel.setIcon(icon);
            }
        } catch (Exception e) {
            imageLabel.setText("[IMG]");
            imageLabel.setFont(new Font("Arial", Font.PLAIN, tamañoImg - 20));
            imageLabel.setForeground(Color.WHITE);
        }
        
        if (!personaje.estaVivo()) {
            imageLabel.setEnabled(false);
            panel.setBackground(new Color(20, 20, 25));
            panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 50, 50), 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
            ));
        }
        
        JLabel labelNombre = new JLabel(personaje.getNombre());
        labelNombre.setFont(new Font("Arial", Font.BOLD, altura > 150 ? 14 : 13));
        if (personaje.estaVivo()) {
            labelNombre.setForeground(equipo.equals("A") ? new Color(100, 200, 255) : new Color(255, 100, 100));
        } else {
            labelNombre.setForeground(Color.GRAY);
        }
        labelNombre.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JPanel barraHPContainer = new JPanel();
        barraHPContainer.setLayout(new BoxLayout(barraHPContainer, BoxLayout.Y_AXIS));
        barraHPContainer.setBackground(new Color(30, 30, 50));
        barraHPContainer.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel labelHP = new JLabel(personaje.getStamina() + " HP");
        labelHP.setFont(new Font("Arial", Font.BOLD, altura > 150 ? 14 : 12));
        labelHP.setForeground(Color.WHITE);
        labelHP.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JProgressBar barraHP = new JProgressBar(0, 100);
        barraHP.setValue(personaje.getStamina());
        int anchoBarraHP = 240;
        int altoBarraHP = altura > 150 ? 25 : 20;
        barraHP.setPreferredSize(new Dimension(anchoBarraHP, altoBarraHP));
        barraHP.setMaximumSize(new Dimension(anchoBarraHP, altoBarraHP));
        barraHP.setStringPainted(false);
        
        Color colorBarra = getColorHP(personaje.getStamina());
        barraHP.setForeground(colorBarra);
        barraHP.setBackground(new Color(40, 40, 60));
        barraHP.setBorder(BorderFactory.createLineBorder(new Color(0, 255, 255, 50), 2));
        
        barraHPContainer.add(labelHP);
        barraHPContainer.add(Box.createVerticalStrut(5));
        barraHPContainer.add(barraHP);
        
        if (personaje.esInmune()) {
            JLabel labelInmune = new JLabel("INMUNE");
            labelInmune.setFont(new Font("Arial", Font.BOLD, 11));
            labelInmune.setForeground(new Color(255, 215, 0));
            labelInmune.setAlignmentX(Component.CENTER_ALIGNMENT);
            panel.add(labelInmune);
            panel.add(Box.createVerticalStrut(3));
        }
        
        panel.add(imageLabel);
        panel.add(Box.createVerticalStrut(8));
        panel.add(labelNombre);
        panel.add(Box.createVerticalStrut(8));
        panel.add(barraHPContainer);
        
        String equipoActual = gestorTurnos.getEquipoActual();
        boolean esDelEquipoActual = (equipoActual.equals("A") && equipo.equals("A")) || 
                                     (equipoActual.equals("B") && equipo.equals("B"));
        
        if (personaje.estaVivo()) {
            if (esperandoSeleccionPersonaje && esDelEquipoActual) {
                panel.setCursor(new Cursor(Cursor.HAND_CURSOR));
                panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0, 255, 200), 3),
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)
                ));
                
                panel.addMouseListener(new java.awt.event.MouseAdapter() {
                    public void mouseClicked(java.awt.event.MouseEvent evt) {
                        seleccionarPersonaje(personaje);
                    }
                    public void mouseEntered(java.awt.event.MouseEvent evt) {
                        panel.setBackground(new Color(40, 60, 80));
                    }
                    public void mouseExited(java.awt.event.MouseEvent evt) {
                        panel.setBackground(new Color(30, 30, 50));
                    }
                });
            }
            
            if (esperandoSeleccionObjetivo && !esDelEquipoActual) {
                panel.setCursor(new Cursor(Cursor.HAND_CURSOR));
                panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(255, 50, 50), 3),
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)
                ));
                
                panel.addMouseListener(new java.awt.event.MouseAdapter() {
                    public void mouseClicked(java.awt.event.MouseEvent evt) {
                        seleccionarObjetivo(personaje);
                    }
                    public void mouseEntered(java.awt.event.MouseEvent evt) {
                        panel.setBackground(new Color(80, 40, 40));
                    }
                    public void mouseExited(java.awt.event.MouseEvent evt) {
                        panel.setBackground(new Color(30, 30, 50));
                    }
                });
            }
        }
        
        return panel;
    }
    
    private Color getColorHP(int hp) {
        if (hp >= 80) return new Color(50, 255, 100);
        if (hp >= 50) return new Color(255, 220, 50);
        if (hp >= 30) return new Color(255, 150, 50);
        return new Color(255, 50, 50);
    }
    
    private void seleccionarPersonaje(PersonajeBatalla personaje) {
        if (!esperandoSeleccionPersonaje) return;
        
        personajeSeleccionado = personaje;
        esperandoSeleccionPersonaje = false;
        
        personaje.procesarTurno();
        
        String equipoActual = gestorTurnos.getEquipoActual();
        Color colorEquipo = equipoActual.equals("A") ? new Color(100, 200, 255) : new Color(255, 100, 100);
        
        labelTurno.setText(personaje.getNombre() + " - Selecciona una habilidad");
        labelTurno.setForeground(colorEquipo);
        
        mostrarHabilidades();
        actualizarInterfaz();
    }
    
    private void mostrarHabilidades() {
        panelHabilidades.removeAll();
        
        JLabel labelInfo = new JLabel("Selecciona una habilidad:");
        labelInfo.setFont(new Font("Arial", Font.BOLD, 20));
        labelInfo.setForeground(new Color(0, 255, 255));
        labelInfo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JPanel habilidadesBox = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        habilidadesBox.setBackground(new Color(20, 20, 40));
        
        List<Habilidad> habilidades = personajeSeleccionado.getHabilidades();
        for (int i = 0; i < habilidades.size(); i++) {
            Habilidad hab = habilidades.get(i);
            JButton btnHab = crearBotonHabilidad(hab, i + 1);
            habilidadesBox.add(btnHab);
        }
        
        // BOTÓN NUEVO: VOLVER A SELECCIONAR ATACANTE
        JButton btnVolverAtacante = new JButton("Volver a Seleccionar Atacante");
        btnVolverAtacante.setFont(new Font("Arial", Font.BOLD, 16));
        btnVolverAtacante.setBackground(new Color(150, 100, 50));
        btnVolverAtacante.setForeground(Color.WHITE);
        btnVolverAtacante.setFocusPainted(false);
        btnVolverAtacante.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 150, 50), 2),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        btnVolverAtacante.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVolverAtacante.addActionListener(e -> volverASeleccionarAtacante());
        
        btnVolverAtacante.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnVolverAtacante.setBackground(new Color(180, 130, 70));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnVolverAtacante.setBackground(new Color(150, 100, 50));
            }
        });
        
        JPanel botonesBox = new JPanel();
        botonesBox.setLayout(new BoxLayout(botonesBox, BoxLayout.Y_AXIS));
        botonesBox.setBackground(new Color(20, 20, 40));
        
        botonesBox.add(habilidadesBox);
        botonesBox.add(Box.createVerticalStrut(15));
        
        JPanel btnVolverPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        btnVolverPanel.setBackground(new Color(20, 20, 40));
        btnVolverPanel.add(btnVolverAtacante);
        
        botonesBox.add(btnVolverPanel);
        
        panelHabilidades.add(labelInfo);
        panelHabilidades.add(Box.createVerticalStrut(15));
        panelHabilidades.add(botonesBox);
        
        panelHabilidades.revalidate();
        panelHabilidades.repaint();
    }
    
    private void volverASeleccionarAtacante() {
        // Volver al estado inicial de selección de personaje
        personajeSeleccionado = null;
        habilidadSeleccionada = null;
        esperandoSeleccionPersonaje = true;
        esperandoSeleccionObjetivo = false;
        
        String equipoActual = gestorTurnos.getEquipoActual();
        
        if (equipoActual.equals("A")) {
            labelTurno.setText("TURNO DEL EQUIPO A - Selecciona un personaje");
            labelTurno.setForeground(new Color(100, 200, 255));
        } else {
            labelTurno.setText("TURNO DEL EQUIPO B - Selecciona un personaje");
            labelTurno.setForeground(new Color(255, 100, 100));
        }
        
        panelHabilidades.removeAll();
        panelHabilidades.revalidate();
        panelHabilidades.repaint();
        
        actualizarInterfaz();
        
        // Agregar mensaje al registro
        agregarMensajeRegistro("*** Jugador canceló la selección de atacante ***\n");
        agregarMensajeRegistro("*** Puede seleccionar otro personaje ***\n");
        agregarMensajeRegistro("------------------------------------\n\n");
    }
    
    private JButton crearBotonHabilidad(Habilidad habilidad, int numero) {
        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setOpaque(false);
        
        JLabel nombre = new JLabel(numero + ". " + habilidad.getNombre());
        nombre.setFont(new Font("Arial", Font.BOLD, 16));
        nombre.setForeground(Color.WHITE);
        nombre.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        String efecto = "";
        if (habilidad.getDanio() > 0) {
            efecto = "Daño: " + habilidad.getDanio();
        } else if (habilidad.getCuracion() > 0) {
            efecto = "Cura: +" + habilidad.getCuracion() + " HP";
        } else if (habilidad.otorgaInmunidad()) {
            efecto = "Inmunidad";
        }
        
        JLabel efectoLabel = new JLabel(efecto);
        efectoLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        efectoLabel.setForeground(new Color(200, 200, 200));
        efectoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        contenido.add(nombre);
        contenido.add(Box.createVerticalStrut(5));
        contenido.add(efectoLabel);
        
        JButton btn = new JButton();
        btn.setLayout(new BorderLayout());
        btn.add(contenido, BorderLayout.CENTER);
        btn.setPreferredSize(new Dimension(220, 70));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        if (habilidad.estaDisponible()) {
            btn.setBackground(new Color(50, 100, 150));
            btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 200, 255), 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
            ));
            btn.setEnabled(true);
            
            btn.addActionListener(e -> seleccionarHabilidad(habilidad));
            
            btn.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    btn.setBackground(new Color(70, 130, 180));
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    btn.setBackground(new Color(50, 100, 150));
                }
            });
        } else {
            btn.setBackground(new Color(40, 40, 50));
            btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 70), 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
            ));
            btn.setEnabled(false);
        }
        
        return btn;
    }
    
    private void seleccionarHabilidad(Habilidad habilidad) {
        habilidadSeleccionada = habilidad;
        esperandoSeleccionObjetivo = true;
        
        String equipoActual = gestorTurnos.getEquipoActual();
        Color colorEquipo = equipoActual.equals("A") ? new Color(100, 200, 255) : new Color(255, 100, 100);
        
        labelTurno.setText(habilidad.getNombre() + " - Selecciona un objetivo");
        labelTurno.setForeground(colorEquipo);
        
        actualizarInterfaz();
    }
    
    private void seleccionarObjetivo(PersonajeBatalla objetivo) {
        if (!esperandoSeleccionObjetivo) return;
        
        esperandoSeleccionObjetivo = false;
        
        int dañoRealizado = 0;
        int curacionRealizada = 0;
        boolean inmunidadOtorgada = false;
        
        String equipoAtacante = gestorTurnos.getEquipoActual();
        String equipoDefensor = equipoAtacante.equals("A") ? "B" : "A";
        
        if (habilidadSeleccionada.getDanio() > 0) {
            dañoRealizado = (int) objetivo.recibirDanio(habilidadSeleccionada.getDanio());
            
            agregarMensajeRegistro("EQUIPO " + equipoAtacante + " - " + personajeSeleccionado.getNombre() + "\n");
            agregarMensajeRegistro("   Uso: " + habilidadSeleccionada.getNombre() + "\n");
            agregarMensajeRegistro("   Objetivo: " + objetivo.getNombre() + " (Equipo " + equipoDefensor + ")\n");
            agregarMensajeRegistro("   Daño: " + dañoRealizado + " HP\n");
            agregarMensajeRegistro("   HP restante: " + objetivo.getStamina() + "/100\n");
            if (!objetivo.estaVivo()) {
                agregarMensajeRegistro("   " + objetivo.getNombre() + " ha sido derrotado!\n");
            }
            agregarMensajeRegistro("------------------------------------\n\n");
            
        } else if (habilidadSeleccionada.getCuracion() > 0) {
            curacionRealizada = (int) personajeSeleccionado.curar(habilidadSeleccionada.getCuracion());
            
            agregarMensajeRegistro("EQUIPO " + equipoAtacante + " - " + personajeSeleccionado.getNombre() + "\n");
            agregarMensajeRegistro("   Uso: " + habilidadSeleccionada.getNombre() + "\n");
            agregarMensajeRegistro("   Curacion: +" + curacionRealizada + " HP\n");
            agregarMensajeRegistro("   HP actual: " + personajeSeleccionado.getStamina() + "/100\n");
            agregarMensajeRegistro("------------------------------------\n\n");
            
        } else if (habilidadSeleccionada.otorgaInmunidad()) {
            personajeSeleccionado.activarInmunidad();
            inmunidadOtorgada = true;
            
            agregarMensajeRegistro("EQUIPO " + equipoAtacante + " - " + personajeSeleccionado.getNombre() + "\n");
            agregarMensajeRegistro("   Uso: " + habilidadSeleccionada.getNombre() + "\n");
            agregarMensajeRegistro("   Inmunidad activada por 1 turno\n");
            agregarMensajeRegistro("------------------------------------\n\n");
        }
        
        habilidadSeleccionada.usar();
        
        actualizarInterfaz();
        
        gestorTurnos.cambiarTurno();
        iniciarNuevoTurno();
    }
    
    private void mostrarPantallaVictoria() {
        String equipoGanador = gestorTurnos.getEquipoGanador();
        List<PersonajeBatalla> supervivientes = gestorTurnos.getSupervivientes();
        
        agregarMensajeRegistro("\n====================================\n");
        agregarMensajeRegistro("   EQUIPO " + equipoGanador + " GANO!\n");
        agregarMensajeRegistro("====================================\n");
        
        JPanel panelVictoria = new JPanel();
        panelVictoria.setLayout(new BoxLayout(panelVictoria, BoxLayout.Y_AXIS));
        panelVictoria.setBackground(new Color(10, 10, 25));
        panelVictoria.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        
        JLabel titulo = new JLabel("EQUIPO " + equipoGanador + " GANO!");
        titulo.setFont(new Font("Arial", Font.BOLD, 40));
        titulo.setForeground(equipoGanador.equals("A") ? new Color(100, 200, 255) : new Color(255, 100, 100));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitulo = new JLabel("Supervivientes:");
        subtitulo.setFont(new Font("Arial", Font.BOLD, 26));
        subtitulo.setForeground(new Color(0, 255, 255));
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        panelVictoria.add(titulo);
        panelVictoria.add(Box.createVerticalStrut(30));
        panelVictoria.add(subtitulo);
        panelVictoria.add(Box.createVerticalStrut(20));
        
        for (PersonajeBatalla p : supervivientes) {
            JLabel info = new JLabel(p.getNombre() + " - " + p.getStamina() + " HP restantes");
            info.setFont(new Font("Arial", Font.PLAIN, 20));
            info.setForeground(Color.WHITE);
            info.setAlignmentX(Component.CENTER_ALIGNMENT);
            panelVictoria.add(info);
            panelVictoria.add(Box.createVerticalStrut(10));
        }
        
        panelVictoria.add(Box.createVerticalStrut(30));
        
        JPanel botoneraPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        botoneraPanel.setBackground(new Color(10, 10, 25));
        
        JButton btnReiniciar = new JButton("Nueva Partida");
        btnReiniciar.setFont(new Font("Arial", Font.BOLD, 18));
        btnReiniciar.setBackground(new Color(50, 150, 50));
        btnReiniciar.setForeground(Color.WHITE);
        btnReiniciar.setFocusPainted(false);
        btnReiniciar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(100, 255, 100), 2),
            BorderFactory.createEmptyBorder(15, 30, 15, 30)
        ));
        btnReiniciar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnReiniciar.addActionListener(e -> ventanaPrincipal.reiniciarJuego());
        
        btnReiniciar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnReiniciar.setBackground(new Color(70, 180, 70));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnReiniciar.setBackground(new Color(50, 150, 50));
            }
        });
        
        JButton btnMenu = new JButton("Menu Principal");
        btnMenu.setFont(new Font("Arial", Font.BOLD, 18));
        btnMenu.setBackground(new Color(80, 80, 120));
        btnMenu.setForeground(Color.WHITE);
        btnMenu.setFocusPainted(false);
        btnMenu.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(150, 150, 200), 2),
            BorderFactory.createEmptyBorder(15, 30, 15, 30)
        ));
        btnMenu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnMenu.addActionListener(e -> {
            ventanaPrincipal.dispose();
        });
        
        btnMenu.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnMenu.setBackground(new Color(100, 100, 150));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnMenu.setBackground(new Color(80, 80, 120));
            }
        });
        
        botoneraPanel.add(btnReiniciar);
        botoneraPanel.add(btnMenu);
        
        panelVictoria.add(botoneraPanel);
        
        ventanaPrincipal.setContentPane(panelVictoria);
        ventanaPrincipal.revalidate();
        ventanaPrincipal.repaint();
    }
}