package ModoSupervivencia;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;

public class VistaSupervivencia {
    private ControladorSupervivencia controlador;
    private JFrame frame;
    
    // --- CONFIGURACIÓN DEL TABLERO ---
    private static final int TAMANO_TABLERO = 8; // 8x8 casillas
    private Casilla[][] casillasTablero;
    private JPanel panelTablero;
    private PanelEfectos panelEfectos;
    private JPanel panelInspeccion;
    private JLabel inspIcono, inspNombre, inspVida, inspPoder, inspDesc;
    // Paleta de colores moderna
    private static final Color COLOR_FONDO_OSCURO = new Color(15, 23, 42);
    private static final Color COLOR_FONDO_MEDIO = new Color(30, 41, 59);
    private static final Color COLOR_PANEL = new Color(51, 65, 85);
    private static final Color COLOR_PRIMARIO = new Color(59, 130, 246); // Azul Jugador
    private static final Color COLOR_EXITO = new Color(34, 197, 94);
    private static final Color COLOR_ADVERTENCIA = new Color(251, 191, 36);
    private static final Color COLOR_PELIGRO = new Color(239, 68, 68); // Rojo Enemigo
    private static final Color COLOR_TEXTO = new Color(248, 250, 252);
    private static final Color COLOR_TEXTO_SECUNDARIO = new Color(148, 163, 184);
    private static final Color COLOR_BORDE = new Color(71, 85, 105);
    private static final Color COLOR_JEFE = new Color(168, 85, 247); // Morado Jefe
    
    // Componentes de UI
    private JLabel oleadaValor, vidaValor, oroValor, puntuacionValor, enemigosValor;
    private JTextArea logCombate;
    private JLabel infoFormacionLabel;
    private JProgressBar barraVida;
    
    // Componentes del Panel Jugador (Refrescables)
    private JLabel jugadorNombre, jugadorPoder, jugadorStamina;

    public VistaSupervivencia(ControladorSupervivencia controlador) {
        this.controlador = controlador;
        initialize();
    }
    
    private void initialize() {
        frame = new JFrame("Modo Supervivencia - Táctico");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(1200, 850); // Un poco más ancho para acomodar el tablero
        frame.setLayout(new BorderLayout(0, 0));
        frame.getContentPane().setBackground(COLOR_FONDO_OSCURO);
        
        crearPanelSuperior();
        crearPanelCentral(); // Aquí está el cambio principal (Tablero)
        crearPanelInferior();
        frame.pack();
        frame.setLocationRelativeTo(null);
    }
    
    // --- PANEL SUPERIOR (ESTADÍSTICAS) ---
    private void crearPanelSuperior() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(COLOR_FONDO_MEDIO);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, COLOR_PRIMARIO),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 0));
        statsPanel.setOpaque(false);
        
        statsPanel.add(crearStatCard("OLEADA", "1"));
        statsPanel.add(crearStatCard("ENEMIGOS", "0/0"));
        statsPanel.add(crearStatCardVida());
        statsPanel.add(crearStatCard("ORO", "100"));
        statsPanel.add(crearStatCard("PUNTOS", "0"));
        
        infoFormacionLabel = new JLabel("TURNO DEL JUGADOR", JLabel.CENTER);
        infoFormacionLabel.setForeground(COLOR_ADVERTENCIA);
        infoFormacionLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        panel.add(statsPanel, BorderLayout.CENTER);
        panel.add(infoFormacionLabel, BorderLayout.SOUTH);
        
        frame.add(panel, BorderLayout.NORTH);
    }
    

    private void crearPanelCentral() {
        JPanel panelCentral = new JPanel(new BorderLayout(15, 0));
        panelCentral.setBackground(COLOR_FONDO_OSCURO);
        // Quitamos el borde inferior para ganar espacio
        panelCentral.setBorder(BorderFactory.createEmptyBorder(20, 20, 5, 20));
        
        // 1. Panel Izquierdo (Info y Log)
        JPanel panelIzquierdo = new JPanel(new BorderLayout(0, 15));
        panelIzquierdo.setOpaque(false);
        panelIzquierdo.setPreferredSize(new Dimension(260, 0)); // Un poco más estrecho
        JPanel panelesInfo = new JPanel(new GridLayout(2, 1, 0, 10)); // 2 filas (Jugador y Objetivo)
        panelesInfo.setOpaque(false);
        
        panelesInfo.add(crearPanelJugador());     // Tu info
        panelesInfo.add(crearPanelInspeccion());  // Info del enemigo (NUEVO)
        
        panelIzquierdo.add(panelesInfo, BorderLayout.NORTH);
        panelIzquierdo.add(crearPanelLog(), BorderLayout.CENTER);
        
        // 2. CENTRO: Tablero + Efectos + SCROLL
        
        // A) Crear los componentes del tablero
        crearPanelTablero(); 
        panelEfectos = new PanelEfectos(TAMANO_TABLERO, TAMANO_TABLERO);
        panelEfectos.setOpaque(false);
        
        // B) Configurar capas
        JLayeredPane capas = new JLayeredPane();
        capas.setLayout(new OverlayLayout(capas));
        
        // Reducimos un poco el tablero para asegurar que quepa (550x550)
        Dimension tamanoTablero = new Dimension(550, 550);
        capas.setPreferredSize(tamanoTablero);
        
        // Borde visual alrededor del tablero (botones + efectos)
        capas.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 4));
        
        capas.add(panelEfectos); // Arriba
        capas.add(panelTablero); // Abajo
        
        // C) Wrapper para centrar el tablero dentro del ScrollPane
        JPanel wrapperTablero = new JPanel(new GridBagLayout());
        wrapperTablero.setBackground(COLOR_FONDO_OSCURO);
        wrapperTablero.add(capas);
        
        // D) SOLUCIÓN: JScrollPane
        // Esto evita que el panel inferior tape el tablero si la ventana es pequeña
        JScrollPane scrollCentral = new JScrollPane(wrapperTablero);
        scrollCentral.setBorder(null); // Sin borde feo del scroll
        scrollCentral.getViewport().setBackground(COLOR_FONDO_OSCURO);
        scrollCentral.getVerticalScrollBar().setUnitIncrement(16); // Scroll más fluido

        panelCentral.add(panelIzquierdo, BorderLayout.WEST);
        panelCentral.add(scrollCentral, BorderLayout.CENTER);
        
        frame.add(panelCentral, BorderLayout.CENTER);
    }
    
    // --- LÓGICA DEL TABLERO (NUEVO) ---
    private void crearPanelTablero() {
        panelTablero = new JPanel(new GridLayout(TAMANO_TABLERO, TAMANO_TABLERO, 2, 2));
        panelTablero.setBackground(COLOR_BORDE);
        panelTablero.setPreferredSize(new Dimension(600, 600)); 
        panelTablero.setMinimumSize(new Dimension(600, 600));
        panelTablero.setMaximumSize(new Dimension(600, 600));
        casillasTablero = new Casilla[TAMANO_TABLERO][TAMANO_TABLERO];

        for (int i = 0; i < TAMANO_TABLERO; i++) {
            for (int j = 0; j < TAMANO_TABLERO; j++) {
                Casilla casilla = new Casilla(i, j); // Usamos nuestra nueva clase
                
                final int x = i;
                final int y = j;
                
                casilla.addActionListener(e -> {
                    controlador.procesarClickTablero(x, y);
                });

                casillasTablero[i][j] = casilla;
                panelTablero.add(casilla);
            }
        }
    }

    /**
     * ESTE ES EL MÉTODO CLAVE.
     * Llama a esto cada vez que alguien se mueva o ataque.
     */
    public void actualizarTablero(Personaje jugador, List<Personaje> enemigos) {
        // 1. Limpiar
        for (int i = 0; i < TAMANO_TABLERO; i++) {
            for (int j = 0; j < TAMANO_TABLERO; j++) {
                casillasTablero[i][j].setText("");
                casillasTablero[i][j].setEstadoNormal(); // Esto borra la barra vieja
            }
        }

        // 2. Pintar Jugador
        if (jugador != null && jugador.estaVivo()) {
            int x = jugador.getX();
            int y = jugador.getY();
            if (validarCoordenada(x, y)) {
                casillasTablero[x][y].setText("HEROE");
                casillasTablero[x][y].setPersonaje(jugador);
                // --- NUEVO: ENVIAR VIDA ---
                casillasTablero[x][y].setDatosVida(jugador.getVida(), jugador.getMaxVida()); 
                // --------------------------
                casillasTablero[x][y].setToolTipText("Tu Héroe | HP: " + jugador.getVida());
            }
        }

        // 3. Pintar Enemigos
        if (enemigos != null) {
            for (Personaje e : enemigos) {
                if (e.estaVivo()) {
                    int x = e.getX();
                    int y = e.getY();
                    if (validarCoordenada(x, y)) {
                        casillasTablero[x][y].setText("ENEM");
                        casillasTablero[x][y].setPersonaje(e);
                        // --- NUEVO: ENVIAR VIDA ---
                        casillasTablero[x][y].setDatosVida(e.getVida(), e.getMaxVida());
                        // --------------------------
                        casillasTablero[x][y].setToolTipText(e.getNombre() + " | HP: " + e.getVida());
                    }
                }
            }
        }
        
        panelTablero.repaint();
        actualizarDatosJugador(jugador);
    }
    public void resaltarRangoMovimiento(int jx, int jy, int rangoMov, int rangoAtk) {
        for (int i = 0; i < TAMANO_TABLERO; i++) {
            for (int j = 0; j < TAMANO_TABLERO; j++) {
                int distancia = Math.abs(jx - i) + Math.abs(jy - j);
                
                // Iluminar movimiento (Verde)
                if (distancia <= rangoMov && casillasTablero[i][j].getText().isEmpty()) {
                    casillasTablero[i][j].setPosibleMovimiento(true);
                }
                
                // Iluminar ataque (Rojo) - Solo si hay enemigo
                if (distancia <= rangoAtk && (casillasTablero[i][j].getText().contains("ENEM") || casillasTablero[i][j].getText().contains("JEFE"))) {
                    casillasTablero[i][j].setPosibleAtaque(true);
                }
            }
        }
    }
    
    private boolean validarCoordenada(int x, int y) {
        return x >= 0 && x < TAMANO_TABLERO && y >= 0 && y < TAMANO_TABLERO;
    }

    // --- PANELES AUXILIARES ---
    
    private JPanel crearPanelJugador() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COLOR_PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_EXITO, 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel titulo = new JLabel("ESTADO DEL HÉROE");
        titulo.setForeground(COLOR_EXITO);
        titulo.setFont(new Font("Arial", Font.BOLD, 12));
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        jugadorNombre = new JLabel("Nombre Jugador");
        jugadorNombre.setForeground(COLOR_TEXTO);
        jugadorNombre.setFont(new Font("Arial", Font.BOLD, 18));
        
        jugadorPoder = new JLabel("Poder: --");
        jugadorPoder.setForeground(COLOR_TEXTO_SECUNDARIO);
        
        jugadorStamina = new JLabel("Stamina: --");
        jugadorStamina.setForeground(COLOR_TEXTO_SECUNDARIO);
        
        panel.add(titulo);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(jugadorNombre);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(jugadorPoder);
        panel.add(jugadorStamina);
        
        return panel;
    }
    
    public void actualizarDatosJugador(Personaje jugador) {
        if (jugador != null) {
            jugadorNombre.setText(jugador.getNombre());
            jugadorPoder.setText("Poder: " + String.format("%.1f", jugador.getPoder()));
            jugadorStamina.setText("Stamina: " + jugador.getStamina());
        }
    }
    
    private JPanel crearPanelLog() {
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBackground(COLOR_PANEL);
        logPanel.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
        
        JLabel logTitulo = new JLabel(" REGISTRO DE COMBATE");
        logTitulo.setForeground(COLOR_TEXTO);
        logTitulo.setFont(new Font("Arial", Font.BOLD, 12));
        logTitulo.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        logTitulo.setBackground(COLOR_FONDO_MEDIO);
        logTitulo.setOpaque(true);
        
        logCombate = new JTextArea();
        logCombate.setEditable(false);
        logCombate.setBackground(COLOR_PANEL);
        logCombate.setForeground(COLOR_TEXTO);
        logCombate.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logCombate.setLineWrap(true);
        logCombate.setWrapStyleWord(true);
        
        JScrollPane scrollLog = new JScrollPane(logCombate);
        scrollLog.setBorder(null);
        
        logPanel.add(logTitulo, BorderLayout.NORTH);
        logPanel.add(scrollLog, BorderLayout.CENTER);
        
        return logPanel;
    }

    // --- STAT CARDS (Igual que antes) ---
    private JPanel crearStatCard(String titulo, String valorInicial) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COLOR_PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDE, 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        panel.setPreferredSize(new Dimension(120, 70));
        
        JLabel tituloLabel = new JLabel(titulo);
        tituloLabel.setForeground(COLOR_TEXTO_SECUNDARIO);
        tituloLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        tituloLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel valorLabel = new JLabel(valorInicial);
        valorLabel.setForeground(COLOR_TEXTO);
        valorLabel.setFont(new Font("Arial", Font.BOLD, 20));
        valorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        panel.add(tituloLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(valorLabel);
        
        if (titulo.equals("OLEADA")) oleadaValor = valorLabel;
        else if (titulo.equals("ENEMIGOS")) enemigosValor = valorLabel;
        else if (titulo.equals("ORO")) oroValor = valorLabel;
        else if (titulo.equals("PUNTOS")) puntuacionValor = valorLabel;
        
        return panel;
    }
    
    private JPanel crearStatCardVida() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COLOR_PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDE, 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        panel.setPreferredSize(new Dimension(120, 70));
        
        JLabel tituloLabel = new JLabel("VIDA");
        tituloLabel.setForeground(COLOR_TEXTO_SECUNDARIO);
        tituloLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        tituloLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        vidaValor = new JLabel("100/100");
        vidaValor.setForeground(COLOR_EXITO);
        vidaValor.setFont(new Font("Arial", Font.BOLD, 16));
        vidaValor.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        barraVida = new JProgressBar(0, 100);
        barraVida.setValue(100);
        barraVida.setPreferredSize(new Dimension(90, 6));
        barraVida.setMaximumSize(new Dimension(90, 6));
        barraVida.setForeground(COLOR_EXITO);
        barraVida.setBackground(COLOR_FONDO_OSCURO);
        barraVida.setBorderPainted(false);
        barraVida.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        panel.add(tituloLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 3)));
        panel.add(vidaValor);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(barraVida);
        
        return panel;
    }

    // --- PANEL INFERIOR (BOTONES) ---
    private void crearPanelInferior() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 12));
        panel.setBackground(COLOR_FONDO_MEDIO);
        panel.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, COLOR_BORDE));
        
        JButton btnHabilidad = crearBotonModerno("HABILIDAD ESPECIAL", COLOR_ADVERTENCIA);
        btnHabilidad.addActionListener(e -> controlador.usarHabilidadEspecial());
        
        btnHabilidad.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnHabilidad.setBackground(COLOR_ADVERTENCIA.brighter()); // Efecto botón
                controlador.previsualizarHabilidad(true); // <--- LLAMA AL CONTROLADOR
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnHabilidad.setBackground(COLOR_ADVERTENCIA); // Efecto botón
                controlador.previsualizarHabilidad(false); // <--- LIMPIA PREVIEW
            }
        });

        JButton btnTienda = crearBotonModerno("IR A TIENDA", COLOR_EXITO);
        btnTienda.addActionListener(e -> {
             if (controlador.getModelo().getEstadoActual() == EstadoJuego.EN_TIENDA) {
                mostrarTienda();
            } else {
                actualizarCombate("Completa la oleada primero para acceder a la tienda");
            }
        });
        
        JButton btnMenu = crearBotonModerno("MENU PRINCIPAL", COLOR_BORDE);
        btnMenu.addActionListener(e -> frame.dispose());
        
        panel.add(btnHabilidad);
        panel.add(btnTienda);
        panel.add(btnMenu);
        
        frame.add(panel, BorderLayout.SOUTH);
    }
    
    private JButton crearBotonModerno(String texto, Color color) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Arial", Font.BOLD, 13));
        boton.setForeground(Color.WHITE);
        boton.setBackground(color);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        boton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                boton.setBackground(color.brighter());
            }
            public void mouseExited(MouseEvent e) {
                boton.setBackground(color);
            }
        });
        
        return boton;
    }
    
    // --- MÉTODOS DE UTILIDAD PÚBLICA ---
    public void mostrar() {
        frame.setVisible(true);
    }
    
    public void actualizarCombate(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            logCombate.append("> " + mensaje + "\n");
            // Auto-scroll al final
            logCombate.setCaretPosition(logCombate.getDocument().getLength());
        });
    }

    public void actualizarOleada(int oleada) {
        SwingUtilities.invokeLater(() -> {
            if (oleadaValor != null) oleadaValor.setText(String.valueOf(oleada));
        });
    }
    
    public void actualizarVida(int vida) {
        SwingUtilities.invokeLater(() -> {
            int maxVida = controlador.getModelo().getMaxVida();
            vidaValor.setText(vida + "/" + maxVida);
            int porcentaje = (vida * 100) / maxVida;
            barraVida.setValue(porcentaje);
            
            if (vida < 30) {
                vidaValor.setForeground(COLOR_PELIGRO);
                barraVida.setForeground(COLOR_PELIGRO);
            } else if (vida < 60) {
                vidaValor.setForeground(COLOR_ADVERTENCIA);
                barraVida.setForeground(COLOR_ADVERTENCIA);
            } else {
                vidaValor.setForeground(COLOR_EXITO);
                barraVida.setForeground(COLOR_EXITO);
            }
        });
    }
    
    public void actualizarOro(int oro) {
        SwingUtilities.invokeLater(() -> { if (oroValor != null) oroValor.setText(String.valueOf(oro)); });
    }
    
    public void actualizarPuntuacion(int puntuacion) {
        SwingUtilities.invokeLater(() -> { if (puntuacionValor != null) puntuacionValor.setText(String.valueOf(puntuacion)); });
    }
    
    public void actualizarEnemigosRestantes(int enemigosRestantes) {
        SwingUtilities.invokeLater(() -> {
            if (enemigosValor != null && controlador.getModelo().getOleadaActualObj() != null) {
                enemigosValor.setText(enemigosRestantes + "/" + 
                    controlador.getModelo().getOleadaActualObj().getTotalEnemigos());
            }
        });
    }

    // --- PANTALLAS MODALES (TIENDA Y GAME OVER) ---
    // (Estas se mantienen prácticamente igual, solo actualizadas para usar las variables correctas)
    
    private void mostrarTienda() {
        JDialog tiendaDialog = new JDialog(frame, "Tienda de Equipamiento", true);
        tiendaDialog.setSize(650, 550);
        tiendaDialog.setLocationRelativeTo(frame);
        tiendaDialog.setLayout(new BorderLayout());
        tiendaDialog.getContentPane().setBackground(COLOR_FONDO_OSCURO);
        
        JPanel mainPanel = new JPanel(new BorderLayout(0, 10));
        mainPanel.setBackground(COLOR_FONDO_OSCURO);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel titulo = new JLabel("TIENDA DE EQUIPAMIENTO");
        titulo.setForeground(COLOR_TEXTO);
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        JLabel oroDisponible = new JLabel("Oro: " + controlador.getModelo().getOro());
        oroDisponible.setForeground(COLOR_ADVERTENCIA);
        oroDisponible.setFont(new Font("Arial", Font.BOLD, 16));
        headerPanel.add(titulo, BorderLayout.WEST);
        headerPanel.add(oroDisponible, BorderLayout.EAST);
        
        // Lista
        JPanel listaPanel = new JPanel();
        listaPanel.setLayout(new BoxLayout(listaPanel, BoxLayout.Y_AXIS));
        listaPanel.setBackground(COLOR_FONDO_OSCURO);
        
        Tienda tienda = controlador.getTienda();
        for (Objeto objeto : tienda.getInventarioDisponible()) {
            listaPanel.add(crearItemTienda(objeto, tiendaDialog, oroDisponible));
            listaPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }
        
        JScrollPane scrollPane = new JScrollPane(listaPanel);
        scrollPane.setBorder(null);
        scrollPane.setBackground(COLOR_FONDO_OSCURO);
        scrollPane.getViewport().setBackground(COLOR_FONDO_OSCURO);
        
        // Footer
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setOpaque(false);
        JButton btnContinuar = crearBotonModerno("CONTINUAR A LA SIGUIENTE OLEADA", COLOR_EXITO);
        btnContinuar.addActionListener(e -> {
            tiendaDialog.dispose();
            controlador.continuarSiguienteOleada();
        });
        footerPanel.add(btnContinuar);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);
        
        tiendaDialog.add(mainPanel);
        tiendaDialog.setVisible(true);
    }

    private JPanel crearItemTienda(Objeto objeto, JDialog dialog, JLabel oroLabel) {
        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setBackground(COLOR_PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDE, 1),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        panel.setMaximumSize(new Dimension(600, 80));
        
        // Info
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);
        JLabel nombreLabel = new JLabel(objeto.getNombre());
        nombreLabel.setForeground(COLOR_TEXTO);
        nombreLabel.setFont(new Font("Arial", Font.BOLD, 14));
        JLabel statsLabel = new JLabel("Poder: " + objeto.nivelPoder());
        statsLabel.setForeground(COLOR_TEXTO_SECUNDARIO);
        infoPanel.add(nombreLabel);
        infoPanel.add(statsLabel);
        
        // Compra
        JPanel compraPanel = new JPanel();
        compraPanel.setLayout(new BoxLayout(compraPanel, BoxLayout.Y_AXIS));
        compraPanel.setOpaque(false);
        int precio = controlador.getTienda().getPrecio(objeto.getNombre());
        JLabel precioLabel = new JLabel(precio + " ORO");
        precioLabel.setForeground(COLOR_ADVERTENCIA);
        
        JButton btnComprar = new JButton("COMPRAR");
        btnComprar.setBackground(COLOR_EXITO);
        btnComprar.setForeground(Color.WHITE);
        btnComprar.addActionListener(e -> {
            if (controlador.comprarObjeto(objeto.getNombre())) {
                btnComprar.setText("COMPRADO");
                btnComprar.setEnabled(false);
                oroLabel.setText("Oro: " + controlador.getModelo().getOro());
                actualizarOro(controlador.getModelo().getOro());
            }
        });
        
        compraPanel.add(precioLabel);
        compraPanel.add(btnComprar);
        
        panel.add(infoPanel, BorderLayout.CENTER);
        panel.add(compraPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    public void mostrarGameOver(int puntuacionFinal, int oleadaAlcanzada) {
        SwingUtilities.invokeLater(() -> {
            JDialog gameOverDialog = new JDialog(frame, "Game Over", true);
            gameOverDialog.setSize(400, 300);
            gameOverDialog.setLocationRelativeTo(frame);
            gameOverDialog.setLayout(new BorderLayout());
            gameOverDialog.getContentPane().setBackground(COLOR_FONDO_OSCURO);
            
            JLabel titulo = new JLabel("GAME OVER", JLabel.CENTER);
            titulo.setForeground(COLOR_PELIGRO);
            titulo.setFont(new Font("Arial", Font.BOLD, 24));
            
            JLabel info = new JLabel("Oleada: " + oleadaAlcanzada + " | Puntos: " + puntuacionFinal, JLabel.CENTER);
            info.setForeground(COLOR_TEXTO);
            
            JButton btnSalir = crearBotonModerno("SALIR", COLOR_BORDE);
            btnSalir.addActionListener(e -> {
                gameOverDialog.dispose();
                frame.dispose();
            });
            
            gameOverDialog.add(titulo, BorderLayout.NORTH);
            gameOverDialog.add(info, BorderLayout.CENTER);
            gameOverDialog.add(btnSalir, BorderLayout.SOUTH);
            gameOverDialog.setVisible(true);
        });
    }
    
    public void mostrarPantallaInicio() {
        JDialog inicioDialog = new JDialog(frame, "Preparacion", true);
        inicioDialog.setSize(400, 300);
        inicioDialog.setLocationRelativeTo(null);
        inicioDialog.getContentPane().setBackground(COLOR_FONDO_OSCURO);
        inicioDialog.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 50));
        
        JButton btnStart = crearBotonModerno("COMENZAR BATALLA TÁCTICA", COLOR_PRIMARIO);
        btnStart.setPreferredSize(new Dimension(250, 60));
        btnStart.addActionListener(e -> {
            inicioDialog.dispose();
            controlador.comenzarNuevaPartida(controlador.getModelo().getJugador());
            mostrar();
        });
        
        inicioDialog.add(btnStart);
        inicioDialog.setVisible(true);
    }

    public JLabel getInfoFormacionLabel() {
        return infoFormacionLabel;
    }
    public PanelEfectos getPanelEfectos() {
        return panelEfectos;
    }
    public void mostrarZonaPeligro(boolean[][] mapaPeligro) {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                casillasTablero[i][j].setZonaPeligro(mapaPeligro[i][j]);
            }
        }
    }
    
    public void mostrarPrevisualizacion(boolean[][] mapaPreview) {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                casillasTablero[i][j].setPrevisualizacion(mapaPreview[i][j]);
            }
        }
    }
    
    public void limpiarPrevisualizacion() {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                casillasTablero[i][j].setPrevisualizacion(false);
            }
        }
    }
    private JPanel crearPanelInspeccion() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COLOR_PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_BORDE), 
                " OBJETIVO SELECCIONADO ", 
                javax.swing.border.TitledBorder.CENTER,
                javax.swing.border.TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 12),
                COLOR_TEXTO_SECUNDARIO
            ),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        
        // 1. Icono Grande
        inspIcono = new JLabel("?", SwingConstants.CENTER);
        inspIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        inspIcono.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // 2. Nombre
        inspNombre = new JLabel("Ninguno");
        inspNombre.setFont(new Font("Arial", Font.BOLD, 16));
        inspNombre.setForeground(COLOR_TEXTO);
        inspNombre.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // 3. Stats (Panel pequeño)
        JPanel statsP = new JPanel(new GridLayout(1, 2, 5, 0));
        statsP.setOpaque(false);
        statsP.setMaximumSize(new Dimension(200, 20));
        
        inspVida = new JLabel("HP: -/-");
        inspVida.setForeground(COLOR_PELIGRO);
        inspPoder = new JLabel("ATK: -");
        inspPoder.setForeground(COLOR_ADVERTENCIA);
        
        statsP.add(inspVida);
        statsP.add(inspPoder);
        
        // 4. Descripción
        inspDesc = new JLabel("Selecciona un personaje en el tablero.");
        inspDesc.setFont(new Font("Arial", Font.PLAIN, 11));
        inspDesc.setForeground(COLOR_TEXTO_SECUNDARIO);
        inspDesc.setAlignmentX(Component.CENTER_ALIGNMENT);
        // Permitir múltiples líneas en HTML
        inspDesc.setPreferredSize(new Dimension(220, 100)); 
        
        panel.add(inspIcono);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(inspNombre);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(statsP);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(inspDesc);
        
        return panel;
    }

    // Método público para actualizar este panel
    public void actualizarInspeccion(Personaje p) {
        if (p == null) {
            inspIcono.setText("?");
            inspNombre.setText("Ninguno");
            inspNombre.setForeground(COLOR_TEXTO_SECUNDARIO);
            inspVida.setText("HP: -/-");
            inspPoder.setText("ATK: -");
            inspDesc.setText("Selecciona una unidad.");
            return;
        }
        
        // Icono según clase
        String icono = (p instanceof Arquero) ? "🏹" : (p instanceof Escudero) ? "🛡️" : "⚔️";
        if (p.getNombre().toUpperCase().contains("JEFE") || p.getNombre().toUpperCase().contains("REY")) icono = "👹";
        
        inspIcono.setText(icono);
        inspNombre.setText(p.getNombre());
        
        // Color del nombre: Verde si eres tú, Rojo si es enemigo
        // (Asumimos que si no es instancia de tu clase Jugador es enemigo, o por posición)
        // Simple: Si el nombre coincide con tu jugador es verde
        inspNombre.setForeground(COLOR_ADVERTENCIA); 
        
        inspVida.setText("HP: " + p.getVida() + "/" + p.getMaxVida());
        inspPoder.setText("ATK: " + (int)p.getPoder());
        
        // Usar la descripción táctica
        inspDesc.setText(p.getDescripcionTactiva());
    }
    // En VistaSupervivencia.java
    public void marcarSeleccionado(int x, int y) {
        if (x >= 0 && x < 8 && y >= 0 && y < 8) {
            casillasTablero[x][y].setSeleccionado(true);
        }
    }
}
