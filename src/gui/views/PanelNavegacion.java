package gui.views;

import gui.AppFrame;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

public class PanelNavegacion extends JPanel {

    public interface ListenerNavegacion {
        void alNavegar(String destino);
    }

    private static final Color SIDEBAR_BG     = new Color(30, 36, 51);
    private static final Color ITEM_ACTIVE_BG = new Color(37, 99, 235);
    private static final Color TEXT_INACTIVE  = new Color(148, 163, 184);
    private static final Color TEXT_ACTIVE    = Color.WHITE;
    private static final Color ITEM_HOVER_BG  = new Color(45, 55, 72);

    private final ListenerNavegacion listener;
    private final Map<String, JPanel> items = new LinkedHashMap<>();
    private String destinoActivo = "";

    public PanelNavegacion(ListenerNavegacion listener) {
        this.listener = listener;
        setLayout(new BorderLayout());
        setBackground(SIDEBAR_BG);
        setPreferredSize(new Dimension(165, 0));

        // ── Header ────────────────────────────────────────────────────
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(SIDEBAR_BG);
        header.setBorder(BorderFactory.createEmptyBorder(20, 14, 20, 14));

        JLabel logoLabel = new JLabel("🏇");
        logoLabel.setFont(logoLabel.getFont().deriveFont(28f));
        logoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(logoLabel);
        header.add(Box.createVerticalStrut(8));

        JLabel titleLabel = new JLabel("<html><b>Leyendas del<br>Hipódromo</b></html>");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 13f));
        titleLabel.setForeground(TEXT_ACTIVE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(titleLabel);
        header.add(Box.createVerticalStrut(3));

        JLabel subtitleLabel = new JLabel("CARRERAS DE CABALLOS");
        subtitleLabel.setFont(subtitleLabel.getFont().deriveFont(8f));
        subtitleLabel.setForeground(TEXT_INACTIVE);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(subtitleLabel);

        add(header, BorderLayout.NORTH);

        // ── Items de navegacion ────────────────────────────────────────
        JPanel navItems = new JPanel();
        navItems.setLayout(new BoxLayout(navItems, BoxLayout.Y_AXIS));
        navItems.setBackground(SIDEBAR_BG);
        navItems.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        agregarItem(navItems, "🏠", "Inicio",         AppFrame.INICIO);
        agregarItem(navItems, "👤", "Jugadores",       AppFrame.JUGADORES);
        agregarItem(navItems, "🐎", "Caballos",        AppFrame.CREAR_CABALLO);
        agregarItem(navItems, "🏁", "Nueva Carrera",   AppFrame.CONFIGURACION_CARRERA);
        agregarItem(navItems, "🏆", "Clasificación",   AppFrame.PUNTAJES);
        agregarItem(navItems, "📅", "Historial",       AppFrame.PARTIDAS);

        add(navItems, BorderLayout.CENTER);

        // ── Footer ────────────────────────────────────────────────────
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBackground(SIDEBAR_BG);
        footer.setBorder(BorderFactory.createEmptyBorder(12, 14, 16, 14));

        JPanel footerRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        footerRow.setBackground(SIDEBAR_BG);
        footerRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel footerIcon = new JLabel("🎓");
        footerIcon.setFont(footerIcon.getFont().deriveFont(20f));
        footerRow.add(footerIcon);

        JPanel footerText = new JPanel(new GridLayout(2, 1));
        footerText.setBackground(SIDEBAR_BG);

        JLabel footerTitle = new JLabel("Trabajo Práctico");
        footerTitle.setFont(footerTitle.getFont().deriveFont(Font.BOLD, 11f));
        footerTitle.setForeground(TEXT_ACTIVE);

        JLabel footerSub = new JLabel("Programación OO");
        footerSub.setFont(footerSub.getFont().deriveFont(9f));
        footerSub.setForeground(TEXT_INACTIVE);

        footerText.add(footerTitle);
        footerText.add(footerSub);
        footerRow.add(footerText);
        footer.add(footerRow);

        add(footer, BorderLayout.SOUTH);
    }

    private void agregarItem(JPanel parent, String emoji, String texto, String destino) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        item.setBackground(SIDEBAR_BG);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel iconLabel = new JLabel(emoji);
        iconLabel.setFont(iconLabel.getFont().deriveFont(16f));
        iconLabel.setForeground(TEXT_INACTIVE);

        JLabel textLabel = new JLabel(texto);
        textLabel.setFont(textLabel.getFont().deriveFont(Font.PLAIN, 13f));
        textLabel.setForeground(TEXT_INACTIVE);

        item.add(iconLabel);
        item.add(textLabel);

        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                listener.alNavegar(destino);
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!destino.equals(destinoActivo)) {
                    item.setBackground(ITEM_HOVER_BG);
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (!destino.equals(destinoActivo)) {
                    item.setBackground(SIDEBAR_BG);
                }
            }
        });

        items.put(destino, item);
        parent.add(item);
        parent.add(Box.createVerticalStrut(2));
    }

    public void setBotonActivo(String destino) {
        this.destinoActivo = destino;
        items.forEach((clave, item) -> {
            boolean activo = clave.equals(destino);
            item.setBackground(activo ? ITEM_ACTIVE_BG : SIDEBAR_BG);
            for (Component c : item.getComponents()) {
                if (c instanceof JLabel) {
                    ((JLabel) c).setForeground(activo ? TEXT_ACTIVE : TEXT_INACTIVE);
                }
            }
        });
    }
}
