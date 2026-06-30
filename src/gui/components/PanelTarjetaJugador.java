package gui.components;

import dto.JugadorDTO;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class PanelTarjetaJugador extends JPanel {

    private static final Color CARD_BORDER       = new Color(226, 232, 240);
    private static final Color CARD_HOVER_BORDER  = new Color(37, 99, 235);
    private static final Color LABEL_COLOR        = new Color(100, 116, 139);
    private static final Color ASSIGN_BLUE        = new Color(37, 99, 235);
    private static final Color EMOJI_BG           = new Color(239, 246, 255);

    private final JugadorDTO jugador;
    private final JPanel panelBotones;

    public PanelTarjetaJugador(JugadorDTO jugador,
                                String nombreCaballo,
                                String emojiCaballo,
                                Runnable onEditar,
                                Runnable onBorrar) {
        this.jugador = jugador;

        setLayout(new BorderLayout(0, 0));
        setBackground(Color.WHITE);
        setBorder(new LineBorder(CARD_BORDER, 1, true));
        setPreferredSize(new Dimension(0, 115));

        // Fila superior: nombre + botones de accion
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.setBorder(BorderFactory.createEmptyBorder(14, 16, 0, 12));

        JLabel nombreLabel = new JLabel(jugador.getNombre());
        nombreLabel.setFont(nombreLabel.getFont().deriveFont(Font.BOLD, 15f));
        topRow.add(nombreLabel, BorderLayout.WEST);

        panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        panelBotones.setOpaque(false);
        panelBotones.setVisible(false);

        JButton btnEditar = crearBotonIcono("✏", ASSIGN_BLUE);
        btnEditar.addActionListener(e -> onEditar.run());
        JButton btnBorrar = crearBotonIcono("🗑", new Color(239, 68, 68));
        btnBorrar.addActionListener(e -> onBorrar.run());

        panelBotones.add(btnEditar);
        panelBotones.add(btnBorrar);
        topRow.add(panelBotones, BorderLayout.EAST);
        add(topRow, BorderLayout.NORTH);

        // Fila media: puntos
        JPanel midPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        midPanel.setOpaque(false);
        midPanel.setBorder(BorderFactory.createEmptyBorder(3, 0, 0, 0));
        JLabel puntosLabel = new JLabel("PUNTOS: " + jugador.getPuntaje());
        puntosLabel.setFont(puntosLabel.getFont().deriveFont(Font.BOLD, 10f));
        puntosLabel.setForeground(LABEL_COLOR);
        midPanel.add(puntosLabel);
        add(midPanel, BorderLayout.CENTER);

        // Fila inferior: caballo
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(4, 12, 14, 12));

        JLabel emojiLabel = new JLabel(EmojiMapper.getEmoji(emojiCaballo));
        emojiLabel.setFont(emojiLabel.getFont().deriveFont(22f));
        emojiLabel.setOpaque(true);
        emojiLabel.setBackground(EMOJI_BG);
        emojiLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        bottomPanel.add(emojiLabel);

        JPanel horseInfo = new JPanel(new GridLayout(2, 1, 0, 1));
        horseInfo.setOpaque(false);

        JLabel assignLabel = new JLabel("CABALLO ASIGNADO");
        assignLabel.setFont(assignLabel.getFont().deriveFont(Font.BOLD, 9f));
        assignLabel.setForeground(ASSIGN_BLUE);

        JLabel horseNameLabel = new JLabel(nombreCaballo);
        horseNameLabel.setFont(horseNameLabel.getFont().deriveFont(Font.PLAIN, 13f));

        horseInfo.add(assignLabel);
        horseInfo.add(horseNameLabel);
        bottomPanel.add(horseInfo);
        add(bottomPanel, BorderLayout.SOUTH);

        // Hover — getMousePosition(true) devuelve null solo cuando el mouse
        // sale del componente Y de todos sus hijos, solucionando el bug de los botones
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                panelBotones.setVisible(true);
                setBorder(new LineBorder(CARD_HOVER_BORDER, 1, true));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (getMousePosition(true) == null) {
                    panelBotones.setVisible(false);
                    setBorder(new LineBorder(CARD_BORDER, 1, true));
                }
            }
        });
    }

    private static JButton crearBotonIcono(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setForeground(color);
        btn.setFont(btn.getFont().deriveFont(14f));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(0, 4, 0, 4));
        return btn;
    }

    public JugadorDTO getJugador() {
        return jugador;
    }
}
