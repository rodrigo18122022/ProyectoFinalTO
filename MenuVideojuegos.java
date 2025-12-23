import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class MenuVideojuegos extends JFrame {

    private static final Color BG = new Color(40, 60, 100);

    public MenuVideojuegos() {
        setTitle("Menú de Videojuegos — Proyecto Final");
        setSize(540, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel();
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(30, 30, 30, 30));
        root.setLayout(new GridLayout(5, 1, 16, 16));

        JLabel titulo = new JLabel("SELECCIONA UN VIDEOJUEGO", SwingConstants.CENTER);
        titulo.setForeground(Color.WHITE);
        titulo.setFont(gamingFont(Font.BOLD, 26));
        titulo.setBorder(new EmptyBorder(10, 10, 18, 10));

        JButton btn2 = new GamingButton("Laberinto MazeGame");
        JButton btn3 = new GamingButton("ModoSupervivencia");
        JButton btn4 = new GamingButton("Batalla por Turnos");
        JButton btn5 = new GamingButton("Carrera de Obstaculos");

        btn2.addActionListener(e -> ejecutarJavaFX("laberinto.MazeGame"));
        btn3.addActionListener(e -> ejecutarJavaFX("ModoSupervivencia.MainSupervivencia"));
        btn4.addActionListener(e -> ejecutarJavaFX("batallaporTurnos.BatallaPorTurnos"));
        btn5.addActionListener(e -> ejecutarJavaFX("CarreraObstaculos.MainCarreraObstaculos"));

        root.add(titulo);
        root.add(btn2);
        root.add(btn3);
        root.add(btn4);
        root.add(btn5);

        setContentPane(root);
        setVisible(true);
    }

    // Fuente “gaming”: intenta Orbitron -> Rajdhani -> Segoe UI -> Arial
    private static Font gamingFont(int style, int size) {
        String[] prefs = {"Orbitron", "Rajdhani", "Segoe UI", "Arial"};
        for (String name : prefs) {
            Font f = new Font(name, style, size);
            if (f.getFamily() != null && f.getFamily().equalsIgnoreCase(name)) return f;
        }
        return new Font("SansSerif", style, size);
    }

    // BOTÓN GAMING (redondeado + neón + hover)
    static class GamingButton extends JButton {
        private boolean hover = false;

        private final Color base1 = new Color(20, 35, 70);
        private final Color base2 = new Color(45, 75, 150);
        private final Color hover1 = new Color(30, 55, 105);
        private final Color hover2 = new Color(80, 140, 255);

        private final Color neon = new Color(120, 220, 255);

        public GamingButton(String text) {
            super(text);
            setFont(gamingFont(Font.BOLD, 18));
            setForeground(new Color(235, 245, 255));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(0, 64));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int arc = 28;

            // Glow (neón) cuando hover
            if (hover) {
                g2.setColor(new Color(neon.getRed(), neon.getGreen(), neon.getBlue(), 70));
                g2.fillRoundRect(4, 4, w - 8, h - 8, arc, arc);
            }

            // Fondo con degradado
            Color c1 = hover ? hover1 : base1;
            Color c2 = hover ? hover2 : base2;
            GradientPaint gp = new GradientPaint(0, 0, c1, w, h, c2);
            g2.setPaint(gp);
            g2.fillRoundRect(6, 6, w - 12, h - 12, arc, arc);

            // Borde neón
            g2.setStroke(new BasicStroke(2.2f));
            g2.setColor(hover ? neon : new Color(neon.getRed(), neon.getGreen(), neon.getBlue(), 160));
            g2.drawRoundRect(6, 6, w - 12, h - 12, arc, arc);

            // Texto
            FontMetrics fm = g2.getFontMetrics(getFont());
            String text = getText();
            int textW = fm.stringWidth(text);
            int textH = fm.getAscent();
            int x = (w - textW) / 2;
            int y = (h + textH) / 2 - 2;

            // Sombra ligera del texto
            g2.setColor(new Color(0, 0, 0, 120));
            g2.drawString(text, x + 1, y + 1);

            g2.setColor(getForeground());
            g2.drawString(text, x, y);

            g2.dispose();
        }
    }

    // EJECUTAR APLICACIONES JAVAFX
    private void ejecutarJavaFX(String clase) {
        try {
            String java = System.getProperty("java.home") + "\\bin\\java.exe";
            String classpath = System.getProperty("java.class.path");

            String javafxPath = "C:\\UNSA\\6SEMESTRE\\TO\\javafx-sdk-25.0.1\\lib";

            ProcessBuilder pb = new ProcessBuilder(
                    java,
                    "--module-path", javafxPath,
                    "--add-modules", "javafx.controls,javafx.fxml",
                    "-cp", classpath,
                    clase
            );

            pb.inheritIO();
            pb.start();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error al ejecutar el juego: " + clase + "\n" + ex,
                    "❌ Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void main(String[] args) {
        new MenuVideojuegos();
    }
}
