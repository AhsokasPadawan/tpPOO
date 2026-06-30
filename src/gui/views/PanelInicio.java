package gui.views;

import gui.AppFrame;
import controllers.ControllerCaballo;
import controllers.ControllerCarrera;
import controllers.ControllerJugador;

import javax.swing.*;
import java.awt.*;

/**
 * Pantalla de inicio con hero banner de gradiente y tarjetas de estadisticas.
 */
public class PanelInicio extends JPanel {

    private static final Color MAIN_BG     = new Color(241, 245, 249);
    private static final Color CARD_BORDER = new Color(226, 232, 240);
    private static final Color LABEL_GRAY  = new Color(100, 116, 139);
    private static final Color PRIMARY     = new Color(37, 99, 235);
    private static final Color HERO_FROM   = new Color(99, 102, 241);
    private static final Color HERO_TO     = new Color(37, 99, 235);

    private final AppFrame ventana;

    // Labels de estadisticas (se actualizan al navegar al inicio)
    private JLabel lblValJugadores;
    private JLabel lblValCaballos;
    private JLabel lblValCarreras;

    public PanelInicio(AppFrame ventana) {
        this.ventana = ventana;
        setLayout(new BorderLayout(0, 0));
        setBackground(MAIN_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // ── Hero banner ───────────────────────────────────────────────
        JPanel hero = crearHero();
        add(hero, BorderLayout.NORTH);

        // ── Cuerpo: stats + sabias que ────────────────────────────────
        JPanel cuerpo = new JPanel();
        cuerpo.setLayout(new BoxLayout(cuerpo, BoxLayout.Y_AXIS));
        cuerpo.setBackground(MAIN_BG);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        cuerpo.add(crearStatsRow());
        cuerpo.add(Box.createVerticalStrut(20));
        cuerpo.add(crearSabiasQue());

        add(cuerpo, BorderLayout.CENTER);
    }

    private JPanel crearHero() {
        JPanel hero = new JPanel(new BorderLayout(0, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, HERO_FROM, getWidth(), 0, HERO_TO);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
            }
        };
        hero.setOpaque(false);
        hero.setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));

        JPanel texto = new JPanel();
        texto.setLayout(new BoxLayout(texto, BoxLayout.Y_AXIS));
        texto.setOpaque(false);

        // Badge
        JLabel badge = new JLabel("JUEGO DE SIMULACIÓN");
        badge.setFont(badge.getFont().deriveFont(Font.BOLD, 10f));
        badge.setForeground(new Color(200, 210, 255));
        badge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 210, 255, 80), 1, true),
                BorderFactory.createEmptyBorder(3, 10, 3, 10)
        ));
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);
        texto.add(badge);
        texto.add(Box.createVerticalStrut(10));

        JLabel titulo = new JLabel("Leyendas del Hipódromo");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 32f));
        titulo.setForeground(Color.WHITE);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        texto.add(titulo);
        texto.add(Box.createVerticalStrut(8));

        JLabel desc = new JLabel("<html><p style='width:380px'>¡Bienvenido al hipódromo definitivo! Crea tus caballos legendarios, asigna jugadores expertos, compite en emocionantes carreras con física simulada y domina la tabla de posiciones.</p></html>");
        desc.setFont(desc.getFont().deriveFont(13f));
        desc.setForeground(new Color(220, 225, 255));
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        texto.add(desc);
        texto.add(Box.createVerticalStrut(20));

        // Botones
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        botones.setOpaque(false);
        botones.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnCarrera = new JButton("🏁 Nueva Carrera");
        estilizarBotonHero(btnCarrera, Color.WHITE, PRIMARY, true);
        btnCarrera.addActionListener(e -> ventana.mostrarPanel(AppFrame.CONFIGURACION_CARRERA));

        JButton btnJugadores = new JButton("Gestionar Jugadores");
        estilizarBotonHero(btnJugadores, Color.WHITE, new Color(255, 255, 255, 0), false);
        btnJugadores.addActionListener(e -> ventana.mostrarPanel(AppFrame.JUGADORES));

        botones.add(btnCarrera);
        botones.add(btnJugadores);
        texto.add(botones);

        hero.add(texto, BorderLayout.CENTER);
        return hero;
    }

    private void estilizarBotonHero(JButton btn, Color fg, Color bg, boolean filled) {
        btn.setForeground(fg);
        btn.setFont(btn.getFont().deriveFont(Font.BOLD, 13f));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(175, 38));
        if (filled) {
            btn.setBackground(bg);
            btn.setOpaque(true);
            btn.setBorderPainted(false);
        } else {
            btn.setBackground(new Color(0, 0, 0, 0));
            btn.setOpaque(false);
            btn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1, true));
        }
    }

    private JPanel crearStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 3, 16, 0));
        row.setBackground(MAIN_BG);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblValJugadores = new JLabel("0");
        lblValCaballos  = new JLabel("0");
        lblValCarreras  = new JLabel("0");

        row.add(crearStatCard("👥", lblValJugadores, "JUGADORES REGISTRADOS", new Color(37, 99, 235)));
        row.add(crearStatCard("🐎", lblValCaballos,  "CABALLOS CREADOS",      new Color(16, 185, 129)));
        row.add(crearStatCard("🏆", lblValCarreras,  "CARRERAS SIMULADAS",    new Color(245, 158, 11)));

        return row;
    }

    /** Actualiza las estadisticas de la pantalla de inicio. Llamar al navegar a esta pantalla. */
    public void refresh() {
        lblValJugadores.setText(String.valueOf(ControllerJugador.listarJugadoresParaUI().size()));
        lblValCaballos .setText(String.valueOf(ControllerCaballo.listarCaballosParaUI().size()));
        lblValCarreras .setText(String.valueOf(ControllerCarrera.obtenerHistorialPartidas().size()));
    }

    private JPanel crearStatCard(String emoji, JLabel valLabel, String label, Color iconColor) {
        JPanel card = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(14, 6, 14, 6)
        ));

        JLabel iconLabel = new JLabel(emoji);
        iconLabel.setFont(iconLabel.getFont().deriveFont(26f));
        iconLabel.setForeground(iconColor);
        card.add(iconLabel);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        textPanel.setOpaque(false);

        valLabel.setFont(valLabel.getFont().deriveFont(Font.BOLD, 22f));

        JLabel lbl = new JLabel(label);
        lbl.setFont(lbl.getFont().deriveFont(Font.PLAIN, 10f));
        lbl.setForeground(LABEL_GRAY);

        textPanel.add(valLabel);
        textPanel.add(lbl);
        card.add(textPanel);
        return card;
    }

    private JPanel crearSabiasQue() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBackground(MAIN_BG);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JLabel lblTitulo = new JLabel("💡 ¿Sabías qué?");
        lblTitulo.setFont(lblTitulo.getFont().deriveFont(Font.BOLD, 13f));
        panel.add(lblTitulo, BorderLayout.NORTH);

        JLabel texto = new JLabel("<html>Existen 3 tipos de caballos. Los <font color='#ef4444'><b>Veloces</b></font> agotan energía rápido pero avanzan más en sus turnos; los <font color='#3b82f6'><b>Resistentes</b></font> mantienen una velocidad constante por más tiempo; y los <font color='#22c55e'><b>Equilibrados</b></font> balancean ambos atributos. ¡Elige sabiamente al crear tu caballo!</html>");
        texto.setFont(texto.getFont().deriveFont(12f));
        texto.setForeground(LABEL_GRAY);
        panel.add(texto, BorderLayout.CENTER);

        JPanel btnsRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnsRow.setBackground(MAIN_BG);
        JButton btnCrearCaballo = new JButton("Crear Caballo →");
        btnCrearCaballo.setBackground(PRIMARY);
        btnCrearCaballo.setForeground(Color.WHITE);
        btnCrearCaballo.setFocusPainted(false);
        btnCrearCaballo.setBorderPainted(false);
        btnCrearCaballo.setFont(btnCrearCaballo.getFont().deriveFont(Font.BOLD, 12f));
        btnCrearCaballo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCrearCaballo.addActionListener(e -> ventana.mostrarPanel(AppFrame.CREAR_CABALLO));
        btnsRow.add(btnCrearCaballo);
        panel.add(btnsRow, BorderLayout.EAST);

        return panel;
    }
}
