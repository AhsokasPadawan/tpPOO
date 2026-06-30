package gui.components;

import dto.CaballoDTO;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Tarjeta de caballo para la grilla de gestion (PanelCrearCaballo).
 * Muestra emoji grande, nombre, badge de tipo y barras de estadisticas.
 */
public class PanelTarjetaCaballo extends JPanel {

    private static final Color CARD_BORDER       = new Color(226, 232, 240);
    private static final Color CARD_SEL_BORDER   = new Color(37, 99, 235);
    private static final Color CARD_SEL_BG       = new Color(239, 246, 255);
    private static final Color BADGE_VELOZ       = new Color(239, 68, 68);
    private static final Color BADGE_RESISTENTE  = new Color(59, 130, 246);
    private static final Color BADGE_EQUILIBRADO = new Color(34, 197, 94);
    private static final Color BAR_VEL           = new Color(249, 115, 22);
    private static final Color BAR_RES           = new Color(59, 130, 246);
    private static final Color BAR_TRACK         = new Color(226, 232, 240);
    private static final Color LABEL_GRAY        = new Color(100, 116, 139);

    private final CaballoDTO caballo;
    private boolean seleccionado;

    public PanelTarjetaCaballo(CaballoDTO caballo) {
        this.caballo = caballo;
        setLayout(new BorderLayout(0, 6));
        setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));
        setBackground(Color.WHITE);

        // Fila superior: emoji + nombre + badge
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        header.setOpaque(false);

        JLabel emojiLabel = new JLabel(EmojiMapper.getEmoji(caballo.getEmoji()));
        emojiLabel.setFont(emojiLabel.getFont().deriveFont(26f));
        header.add(emojiLabel);

        JPanel nameCol = new JPanel(new GridLayout(2, 1, 0, 2));
        nameCol.setOpaque(false);

        JLabel nombreLabel = new JLabel(caballo.getNombre());
        nombreLabel.setFont(nombreLabel.getFont().deriveFont(Font.BOLD, 14f));
        nameCol.add(nombreLabel);
        nameCol.add(crearBadgeTipo(caballo));
        header.add(nameCol);
        add(header, BorderLayout.NORTH);

        // Barras de stats
        JPanel stats = new JPanel(new GridLayout(2, 1, 0, 6));
        stats.setOpaque(false);
        stats.add(crearFilaStat("VELOCIDAD BASE", (int) caballo.getVelocidadBase(), BAR_VEL));
        stats.add(crearFilaStat("RESISTENCIA",    (int) caballo.getResistencia(),    BAR_RES));
        add(stats, BorderLayout.CENTER);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { alternarSeleccion(); }
        });
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private JPanel crearFilaStat(String etiqueta, int valor, Color color) {
        JPanel panel = new JPanel(new BorderLayout(6, 0));
        panel.setOpaque(false);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(lbl.getFont().deriveFont(Font.PLAIN, 9f));
        lbl.setForeground(LABEL_GRAY);
        JLabel valLbl = new JLabel(String.valueOf(valor));
        valLbl.setFont(valLbl.getFont().deriveFont(Font.BOLD, 10f));
        topRow.add(lbl, BorderLayout.WEST);
        topRow.add(valLbl, BorderLayout.EAST);
        panel.add(topRow, BorderLayout.NORTH);

        JProgressBar bar = new JProgressBar(0, 150);
        bar.setValue(valor);
        bar.setForeground(color);
        bar.setBackground(BAR_TRACK);
        bar.setBorderPainted(false);
        bar.setPreferredSize(new Dimension(0, 5));
        bar.setStringPainted(false);
        panel.add(bar, BorderLayout.SOUTH);
        return panel;
    }

    private static JLabel crearBadgeTipo(CaballoDTO c) {
        double vel = c.getVelocidadBase();
        double res = c.getResistencia();
        String texto;
        Color color;
        if (vel > res)       { texto = "VELOZ";       color = BADGE_VELOZ; }
        else if (res > vel)  { texto = "RESISTENTE";  color = BADGE_RESISTENTE; }
        else                 { texto = "EQUILIBRADO"; color = BADGE_EQUILIBRADO; }
        JLabel lbl = new JLabel(texto);
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 9f));
        lbl.setForeground(color);
        return lbl;
    }

    public void setSeleccionado(boolean sel) {
        this.seleccionado = sel;
        if (sel) {
            setBackground(CARD_SEL_BG);
            setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(CARD_SEL_BORDER, 2, true),
                    BorderFactory.createEmptyBorder(13, 13, 13, 13)
            ));
        } else {
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(CARD_BORDER, 1, true),
                    BorderFactory.createEmptyBorder(14, 14, 14, 14)
            ));
        }
        repaint();
    }

    public boolean isSeleccionado()  { return seleccionado; }
    public CaballoDTO getCaballo()   { return caballo; }

    public void setListenerSeleccion(Runnable listener) {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { listener.run(); }
        });
    }

    private void alternarSeleccion() { setSeleccionado(!seleccionado); }
}
