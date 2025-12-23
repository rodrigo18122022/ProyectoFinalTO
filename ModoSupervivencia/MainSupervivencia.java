package ModoSupervivencia;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.*;

public class MainSupervivencia {
    // Paleta de colores moderna
    private static final Color COLOR_FONDO_OSCURO = new Color(15, 23, 42);
    private static final Color COLOR_FONDO_MEDIO = new Color(30, 41, 59);
    private static final Color COLOR_PANEL = new Color(51, 65, 85);
    private static final Color COLOR_PRIMARIO = new Color(59, 130, 246);
    private static final Color COLOR_EXITO = new Color(34, 197, 94);
    private static final Color COLOR_ADVERTENCIA = new Color(251, 191, 36);
    private static final Color COLOR_PELIGRO = new Color(239, 68, 68);
    private static final Color COLOR_TEXTO = new Color(248, 250, 252);
    private static final Color COLOR_TEXTO_SECUNDARIO = new Color(148, 163, 184);
    private static final Color COLOR_BORDE = new Color(71, 85, 105);
    
    private JFrame frame;
    private ArrayList<Personaje> personajes;

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) { e.printStackTrace(); }
        
        SwingUtilities.invokeLater(() -> new MainSupervivencia().iniciar());
    }

    public void iniciar() {
        personajes = new ArrayList<>();
        
        // 1. Crear al Escudero
        Escudero marta = new Escudero("Marta", 'F', 25, 1.75, 58.5, 20, "imagenes/Marta.png");
        // Le damos un escudo básico de inicio
        marta.setPoder(30);
        marta.setVida(100);
        marta.setVidaMaxima(150);
        marta.agregarObjeto(new Escudo("Escudo Viejo", 5, 2, 10, "imagenes/items/escudo_b.png", 5));
        personajes.add(marta);


        // 2. Crear al Espadachín
        Espadachin lucas = new Espadachin("Lucas", 'M', 27, 1.78, 74.2, 15, "imagenes/Lucas.png");
        // Le damos una espada básica
        lucas.setPoder(35);
        lucas.setVida(110);
        lucas.setVidaMaxima(130);
        lucas.agregarObjeto(new Espada("Espada Oxidada", 10, 5, 0, "imagenes/items/espada_b.png", 5));
        personajes.add(lucas);

        // 3. Crear al Arquero
        Arquero carlos = new Arquero("Carlos", 'M', 24, 1.72, 68.0, 18, "imagenes/Arquero.png");
        // Le damos un arco básico
        carlos.setPoder(40);
        carlos.setVida(80); 
        carlos.setVidaMaxima(90);
        carlos.agregarObjeto(new Arco("Arco de Caza", 8, 12, 0, "imagenes/items/arco_b.png", 5));
        personajes.add(carlos);

        // ...
        
        crearVentanaPrincipal();
    }

    private void crearVentanaPrincipal() {
        frame = new JFrame("Modo Supervivencia - Selección");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(950, 720);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(COLOR_FONDO_OSCURO);

        // Panel principal con gradiente
        JPanel panelPrincipal = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, COLOR_FONDO_OSCURO, 0, getHeight(), COLOR_FONDO_MEDIO);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panelPrincipal.setLayout(new BorderLayout());
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        panelPrincipal.add(crearHeader(), BorderLayout.NORTH);
        
        JPanel contenidoPanel = new JPanel(new BorderLayout());
        contenidoPanel.setOpaque(false);
        contenidoPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        
        contenidoPanel.add(crearInstrucciones(), BorderLayout.NORTH);
        contenidoPanel.add(crearGridPersonajes(), BorderLayout.CENTER);

        panelPrincipal.add(contenidoPanel, BorderLayout.CENTER);

        frame.add(panelPrincipal);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel crearHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JButton btnVolver = crearBotonModerno("← Volver", COLOR_PANEL, 13, 10, 20);
        btnVolver.addActionListener(e -> frame.dispose()); // Simplemente cierra por ahora

        JPanel tituloPanel = new JPanel();
        tituloPanel.setLayout(new BoxLayout(tituloPanel, BoxLayout.Y_AXIS));
        tituloPanel.setOpaque(false);

        JLabel titulo = new JLabel("MODO TÁCTICO");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titulo.setForeground(COLOR_TEXTO);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitulo = new JLabel("Selecciona tu comandante");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitulo.setForeground(COLOR_TEXTO_SECUNDARIO);
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        tituloPanel.add(titulo);
        tituloPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        tituloPanel.add(subtitulo);

        JButton btnAyuda = crearBotonIcono("?", COLOR_PRIMARIO);
        btnAyuda.addActionListener(e -> mostrarAyuda());

        headerPanel.add(btnVolver, BorderLayout.WEST);
        headerPanel.add(tituloPanel, BorderLayout.CENTER);
        headerPanel.add(btnAyuda, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel crearInstrucciones() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 25, 0));

        JPanel cardPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        cardPanel.setOpaque(false);
        cardPanel.setMaximumSize(new Dimension(850, 80));

        cardPanel.add(crearMiniCard("♟️", "Combate Táctico", "Muévete por el tablero"));
        cardPanel.add(crearMiniCard("🏹", "Rangos y Alcance", "Posiciónate sabiamente"));
        cardPanel.add(crearMiniCard("🛡️", "Mejora y Sobrevive", "Compra equipo entre rondas"));

        panel.add(cardPanel);
        return panel;
    }

    private JPanel crearMiniCard(String icono, String titulo, String descripcion) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COLOR_PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(12, COLOR_BORDE),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel iconoLabel = new JLabel(icono);
        iconoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        iconoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tituloLabel = new JLabel(titulo);
        tituloLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tituloLabel.setForeground(COLOR_TEXTO);
        tituloLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel descLabel = new JLabel(descripcion);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        descLabel.setForeground(COLOR_TEXTO_SECUNDARIO);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(iconoLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(tituloLabel);
        panel.add(descLabel);
        return panel;
    }

    private JPanel crearGridPersonajes() {
        JPanel containerPanel = new JPanel(new BorderLayout());
        containerPanel.setOpaque(false);
        // Aumentamos el espacio entre tarjetas (Hgap, Vgap)
        JPanel gridPanel = new JPanel(new GridLayout(2, 2, 30, 30));
        gridPanel.setOpaque(false);
        // Margen exterior para que no pegue con los bordes
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        for (Personaje p : personajes) {
            gridPanel.add(crearTarjetaPersonaje(p));
        }
        containerPanel.add(gridPanel, BorderLayout.CENTER);
        return containerPanel;
    }

    private JPanel crearTarjetaPersonaje(Personaje p) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(51, 65, 85, 240));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(new Color(255, 255, 255, 30));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
            }
        };
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        // Ajustamos márgenes internos
        panel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // --- ICONO Y TEXTO ---
        Color colorTipo = (p instanceof Arquero) ? COLOR_EXITO : 
                          (p instanceof Escudero) ? COLOR_ADVERTENCIA : COLOR_PRIMARIO;
        String icono = (p instanceof Arquero) ? "🏹" : 
                       (p instanceof Escudero) ? "🛡️" : "⚔️";
        String clase = p.getClass().getSimpleName().toUpperCase();

        JLabel iconoLabel = new JLabel(icono);
        iconoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        iconoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nombreLabel = new JLabel(p.getNombre());
        nombreLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        nombreLabel.setForeground(COLOR_TEXTO);
        nombreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel claseLabel = new JLabel(clase);
        claseLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        claseLabel.setForeground(colorTipo);
        claseLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(iconoLabel);
        panel.add(nombreLabel);
        panel.add(claseLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        // --- STATS ---
        JPanel statsPanel = new JPanel(new GridLayout(3, 1, 0, 5));
        statsPanel.setOpaque(false);
        // Barra HP
        statsPanel.add(crearBarraStat("HP", p.getMaxVida(), 160, COLOR_PELIGRO));
        // Barra ATK
        statsPanel.add(crearBarraStat("ATK", p.getPoder(), 50, colorTipo));
        // Barra STA
        statsPanel.add(crearBarraStat("STA", p.getStamina(), 100, COLOR_PRIMARIO));
        
        panel.add(statsPanel);
        
        // Empuja el botón hacia abajo
        panel.add(Box.createVerticalGlue()); 

        // --- BOTÓN ---
        JButton btnSeleccionar = crearBotonModerno("SELECCIONAR", colorTipo, 12, 8, 20);
        btnSeleccionar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnSeleccionar.setMaximumSize(new Dimension(1000, 35)); // Ancho máximo
        
        // ACCIÓN DEL BOTÓN
        btnSeleccionar.addActionListener(e -> {
            System.out.println("Seleccionado: " + p.getNombre());
            frame.dispose(); // Cierra ventana de selección
            iniciarModoSupervivencia(p); // Inicia el juego
        });

        panel.add(btnSeleccionar);
        return panel;
    }

    private JPanel crearBarraStat(String nombre, double valor, double max, Color color) {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setOpaque(false);
        JLabel label = new JLabel(nombre);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(COLOR_TEXTO_SECUNDARIO);
        label.setPreferredSize(new Dimension(60, 20));

        JProgressBar barra = new JProgressBar(0, (int)max);
        barra.setValue((int)valor);
        barra.setPreferredSize(new Dimension(0, 6));
        barra.setBackground(new Color(30, 41, 59));
        barra.setForeground(color);
        barra.setBorderPainted(false);
        
        panel.add(label, BorderLayout.WEST);
        panel.add(barra, BorderLayout.CENTER);
        return panel;
    }
    
    private void mostrarAyuda() {
        JDialog dialog = new JDialog(frame, "Guía Táctica", true);
        dialog.setSize(500, 600);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(COLOR_FONDO_OSCURO);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(COLOR_FONDO_OSCURO);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel titulo = new JLabel("🎮 Guía de Combate Táctico");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(COLOR_TEXTO);
        
        contentPanel.add(titulo);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        contentPanel.add(crearSeccionAyuda("♟️ MOVIMIENTO Y POSICIÓN", 
            "El combate se desarrolla en un tablero 8x8.\n" +
            "• Tu turno: Elige moverte (si tienes stamina) o atacar.\n" +
            "• Rango: Los Arqueros atacan desde lejos (4 casillas), los demás cuerpo a cuerpo (1 casilla)."));
            
        contentPanel.add(crearSeccionAyuda("⚔️ COMBATE", 
            "• Atacar consume stamina.\n" +
            "• ¡Cuidado! Si te quedas sin stamina no podrás defenderte.\n" +
            "• Piedra-Papel-Tijera: Espadachín > Arquero > Escudero > Espadachín."));

        JButton btnCerrar = crearBotonModerno("ENTENDIDO", COLOR_PRIMARIO, 14, 12, 40);
        btnCerrar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnCerrar.addActionListener(e -> dialog.dispose());

        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        contentPanel.add(btnCerrar);

        dialog.add(contentPanel);
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }
    
    private JPanel crearSeccionAyuda(String titulo, String contenido) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JLabel tituloLabel = new JLabel(titulo);
        tituloLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tituloLabel.setForeground(COLOR_PRIMARIO);
        tituloLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea textoArea = new JTextArea(contenido);
        textoArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        textoArea.setForeground(COLOR_TEXTO_SECUNDARIO);
        textoArea.setBackground(COLOR_FONDO_OSCURO);
        textoArea.setEditable(false);
        textoArea.setLineWrap(true);
        textoArea.setWrapStyleWord(true);
        
        panel.add(tituloLabel);
        panel.add(textoArea);
        return panel;
    }

    // En MainSupervivencia.java

private void iniciarModoSupervivencia(Personaje personajeSeleccionado) {
    System.out.println("--- INTENTANDO INICIAR PARTIDA ---");
    System.out.println("Personaje seleccionado: " + personajeSeleccionado.getNombre());
    
    try {
        System.out.println("PASO 1: Creando Modelo...");
        ModoSupervivencia modelo = new ModoSupervivencia(personajeSeleccionado);
        System.out.println("-> Modelo creado correctamente.");

        System.out.println("PASO 2: Creando Controlador y Vista...");
        ControladorSupervivencia controlador = new ControladorSupervivencia(modelo);
        System.out.println("-> Controlador creado correctamente.");

        System.out.println("PASO 3: Iniciando juego...");
        controlador.iniciarJuego();
        
    } catch (Throwable e) {
        // 'Throwable' atrapa tanto Exceptions como Errors (ej. falta de clases)
        System.err.println("\n!!! ERROR FATAL AL INICIAR !!!");
        System.err.println("Causa: " + e.getClass().getName());
        System.err.println("Mensaje: " + e.getMessage());
        
        // Imprimir la traza completa para saber la línea exacta
        e.printStackTrace();
        
        // Mostrar alerta visual también
        javax.swing.JOptionPane.showMessageDialog(frame, 
            "Error al iniciar: " + e.toString() + "\nRevisa la consola para más detalles.",
            "Error Crítico", 
            javax.swing.JOptionPane.ERROR_MESSAGE);
    }
}
    
    // Métodos auxiliares de UI (Botones, Bordes) se mantienen igual...
    private JButton crearBotonModerno(String texto, Color color, int fontSize, int vPad, int hPad) {
        JButton boton = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) g2.setColor(color.darker());
                else if (getModel().isRollover()) g2.setColor(color.brighter());
                else g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                super.paintComponent(g);
            }
        };
        boton.setFont(new Font("Segoe UI", Font.BOLD, fontSize));
        boton.setForeground(Color.WHITE);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createEmptyBorder(vPad, hPad, vPad, hPad));
        return boton;
    }
    
    private JButton crearBotonIcono(String texto, Color color) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        boton.setForeground(Color.WHITE);
        boton.setBackground(color);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(40, 40));
        boton.setBorder(new RoundedBorder(20, color));
        boton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { boton.setBackground(color.brighter()); }
            public void mouseExited(MouseEvent e) { boton.setBackground(color); }
        });
        return boton;
    }

    static class RoundedBorder extends AbstractBorder {
        private int radius;
        private Color color;
        RoundedBorder(int radius, Color color) { this.radius = radius; this.color = color; }
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
        }
        public Insets getBorderInsets(Component c) { return new Insets(radius/2, radius/2, radius/2, radius/2); }
    }
}
