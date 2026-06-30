package gui.components;

import dto.CaballoDTO;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Fila compacta y seleccionable para elegir un caballo en los formularios.
 */
public class FilaCaballoSeleccion extends JPanel {

    private static final Color NORMAL_BG     = Color.WHITE;
    private static final Color SELECTED_BG   = new Color(239, 246, 255);
    private static final Color NORMAL_BORDER = new Color(226, 232, 240);
    private static final Color SEL_BORDER    = new Color(37, 99, 235);
    private static final Color HOVER_BG      = new Color(248, 250, 252);

    private static final Color BADGE_VELOZ       = new Color(239, 68, 68);
    private static final Color BADGE_RESISTENTE  = new Color(59, 130, 246);
    private static final Color BADGE_EQUILIBRADO = new Color(34, 197, 94);

    private final CaballoDTO caballo;
    private boolean seleccionado = false;

    public FilaCaballoSeleccion(CaballoDTO caballo) {
        this.caballo = caballo;
        setLayout(new BorderLayout(8, 0));
        setBackground(NORMAL_BG);
        setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(NORMAL_BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        // Emoji
        JLabel emojiLabel = new JLabel(EmojiMapper.getEmoji(caballo.getEmoji()));
        emojiLabel.setFont(emojiLabel.getFont().deriveFont(20f));
        emojiLabel.setPreferredSize(new Dimension(36, 36));
        emojiLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(emojiLabel, BorderLayout.WEST);

        // Centro: nombre + badge
        JPanel centro = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        centro.setOpaque(false);

        JLabel nombre = new JLabel(caballo.getNombre());
        nombre.setFont(nombre.getFont().deriveFont(Font.BOLD, 13f));
        centro.add(nombre);

        centro.add(crearBadge(caballo));
        add(centro, BorderLayout.CENTER);

        // Derecha: stats numericos
        JPanel stats = new JPanel(new GridLayout(2, 1, 0, 1));
        stats.setOpaque(false);

        JLabel vel = new JLabel("Velocidad: " + (int) caballo.getVelocidadBase());
        vel.setFont(vel.getFont().deriveFont(10f));
        vel.setForeground(new Color(100, 116, 139));
        vel.setHorizontalAlignment(SwingConstants.RIGHT);

        JLabel res = new JLabel("Resistencia: " + (int) caballo.getResistencia());
        res.setFont(res.getFont().deriveFont(10f));
        res.setForeground(new Color(100, 116, 139));
        res.setHorizontalAlignment(SwingConstants.RIGHT);

        stats.add(vel);
        stats.add(res);
        add(stats, BorderLayout.EAST);

        // Hover
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!seleccionado) setBackground(HOVER_BG);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (!seleccionado) setBackground(NORMAL_BG);
            }
        });

        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static JLabel crearBadge(CaballoDTO c) {
        double vel = c.getVelocidadBase();
        double res = c.getResistencia();
        String texto;
        Color color;
        if (vel > res) {
            texto = "VELOZ";
            color = BADGE_VELOZ;
        } else if (res > vel) {
            texto = "RESISTENTE";
            color = BADGE_RESISTENTE;
        } else {
            texto = "EQUILIBRADO";
            color = BADGE_EQUILIBRADO;
        }
        JLabel badge = new JLabel(texto);
        badge.setFont(badge.getFont().deriveFont(Font.BOLD, 9f));
        badge.setForeground(color);
        badge.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        return badge;
    }

    public void setSeleccionado(boolean sel) {
        this.seleccionado = sel;
        if (sel) {
            setBackground(SELECTED_BG);
            setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(SEL_BORDER, 2, true),
                    BorderFactory.createEmptyBorder(7, 9, 7, 9)
            ));
        } else {
            setBackground(NORMAL_BG);
            setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(NORMAL_BORDER, 1, true),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
        }
        repaint();
    }

    public boolean isSeleccionado() { return seleccionado; }
    public CaballoDTO getCaballo()  { return caballo; }
}
