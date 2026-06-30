package gui.views;

import gui.AppFrame;
import gui.components.EmojiMapper;
import dto.CaballoDTO;
import dto.JugadorDTO;
import controllers.ControllerCaballo;
import controllers.ControllerJugador;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PanelConfiguracionCarrera extends JPanel {

    private static final Color MAIN_BG     = new Color(241, 245, 249);
    private static final Color CARD_BG     = Color.WHITE;
    private static final Color CARD_BORDER = new Color(226, 232, 240);
    private static final Color PRIMARY     = new Color(37, 99, 235);
    private static final Color SEL_BORDER  = new Color(37, 99, 235);
    private static final Color SEL_BG      = new Color(239, 246, 255);
    private static final Color LABEL_GRAY  = new Color(100, 116, 139);
    private static final Color ASSIGN_BLUE = new Color(37, 99, 235);
    private static final Color EMOJI_BG    = new Color(239, 246, 255);

    private final AppFrame ventanaPrincipal;

    private final JTextField campoNombreCarrera;
    private final JTextField campoDistancia;
    private final JButton botonIniciar;
    private final JLabel lblSeleccionados;

    private final JPanel cuadriculaJugadores;
    private final List<PanelTarjetaSeleccionable> tarjetasJugadores = new ArrayList<>();

    private final CardLayout cardLayoutMain;
    private final JPanel panelFormulario;
    private final JPanel panelBanner;

    public PanelConfiguracionCarrera(AppFrame ventanaPrincipal) {
        this.ventanaPrincipal = ventanaPrincipal;

        cardLayoutMain = new CardLayout();
        setLayout(cardLayoutMain);
        setBackground(MAIN_BG);

        // ── Panel principal ────────────────────────────────────────────
        panelFormulario = new JPanel(new BorderLayout(0, 0));
        panelFormulario.setBackground(MAIN_BG);
        panelFormulario.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Encabezado
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setBackground(MAIN_BG);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JLabel titulo = new JLabel("Preparar Nueva Carrera");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 26f));

        JLabel sub = new JLabel("Elige la pista, la distancia y los jinetes competidores");
        sub.setFont(sub.getFont().deriveFont(13f));
        sub.setForeground(LABEL_GRAY);

        header.add(titulo);
        header.add(sub);
        panelFormulario.add(header, BorderLayout.NORTH);

        // Dos columnas
        JPanel dosColumnas = new JPanel(new BorderLayout(20, 0));
        dosColumnas.setBackground(MAIN_BG);

        // ── Columna izquierda: config de pista ─────────────────────────
        JPanel pistaCard = new JPanel(new BorderLayout(0, 0));
        pistaCard.setBackground(CARD_BG);
        pistaCard.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        pistaCard.setPreferredSize(new Dimension(270, 0));

        JPanel pistaBody = new JPanel();
        pistaBody.setLayout(new BoxLayout(pistaBody, BoxLayout.Y_AXIS));
        pistaBody.setBackground(CARD_BG);

        JPanel pistaHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pistaHeader.setBackground(CARD_BG);
        pistaHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel pistaIcon = new JLabel("🏁");
        pistaIcon.setFont(pistaIcon.getFont().deriveFont(16f));
        JLabel pistaTitulo = new JLabel("Configuración de la Pista");
        pistaTitulo.setFont(pistaTitulo.getFont().deriveFont(Font.BOLD, 15f));
        pistaHeader.add(pistaIcon);
        pistaHeader.add(pistaTitulo);
        pistaBody.add(pistaHeader);
        pistaBody.add(Box.createVerticalStrut(18));

        pistaBody.add(crearLabel("NOMBRE DE LA CARRERA"));
        pistaBody.add(Box.createVerticalStrut(6));

        campoNombreCarrera = new JTextField("Carrera de la Leyenda");
        campoNombreCarrera.setFont(campoNombreCarrera.getFont().deriveFont(13f));
        campoNombreCarrera.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        campoNombreCarrera.setAlignmentX(Component.LEFT_ALIGNMENT);
        pistaBody.add(campoNombreCarrera);
        pistaBody.add(Box.createVerticalStrut(14));

        pistaBody.add(crearLabel("DISTANCIA META (METROS)"));
        pistaBody.add(Box.createVerticalStrut(6));

        campoDistancia = new JTextField("500");
        campoDistancia.setFont(campoDistancia.getFont().deriveFont(13f));
        campoDistancia.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        campoDistancia.setAlignmentX(Component.LEFT_ALIGNMENT);
        pistaBody.add(campoDistancia);
        pistaBody.add(Box.createVerticalStrut(4));

        JLabel hint = new JLabel("Rango recomendado: 100m a 2000m.");
        hint.setFont(hint.getFont().deriveFont(10f));
        hint.setForeground(LABEL_GRAY);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        pistaBody.add(hint);
        pistaBody.add(Box.createVerticalStrut(20));

        botonIniciar = new JButton("▶  Comenzar Carrera (0)");
        botonIniciar.setBackground(PRIMARY);
        botonIniciar.setForeground(Color.WHITE);
        botonIniciar.setFont(botonIniciar.getFont().deriveFont(Font.BOLD, 13f));
        botonIniciar.setFocusPainted(false);
        botonIniciar.setBorderPainted(false);
        botonIniciar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        botonIniciar.setAlignmentX(Component.LEFT_ALIGNMENT);
        botonIniciar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botonIniciar.addActionListener(e -> iniciarCarrera());
        pistaBody.add(botonIniciar);

        pistaCard.add(pistaBody, BorderLayout.CENTER);
        dosColumnas.add(pistaCard, BorderLayout.WEST);

        // ── Columna derecha: seleccion de competidores ─────────────────
        JPanel rightPanel = new JPanel(new BorderLayout(0, 10));
        rightPanel.setBackground(MAIN_BG);

        JPanel rightHeader = new JPanel(new BorderLayout());
        rightHeader.setBackground(MAIN_BG);

        JPanel rightTitleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        rightTitleRow.setBackground(MAIN_BG);
        JLabel compIcon = new JLabel("👥");
        compIcon.setFont(compIcon.getFont().deriveFont(16f));
        JLabel compTitulo = new JLabel("Seleccionar Competidores");
        compTitulo.setFont(compTitulo.getFont().deriveFont(Font.BOLD, 15f));
        rightTitleRow.add(compIcon);
        rightTitleRow.add(compTitulo);
        rightHeader.add(rightTitleRow, BorderLayout.WEST);

        lblSeleccionados = new JLabel("0 Seleccionados");
        lblSeleccionados.setFont(lblSeleccionados.getFont().deriveFont(Font.BOLD, 12f));
        lblSeleccionados.setForeground(PRIMARY);
        rightHeader.add(lblSeleccionados, BorderLayout.EAST);
        rightPanel.add(rightHeader, BorderLayout.NORTH);

        cuadriculaJugadores = new JPanel(new GridLayout(0, 2, 14, 14));
        cuadriculaJugadores.setBackground(MAIN_BG);

        JScrollPane scroll = new JScrollPane(cuadriculaJugadores);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(MAIN_BG);
        rightPanel.add(scroll, BorderLayout.CENTER);

        dosColumnas.add(rightPanel, BorderLayout.CENTER);
        panelFormulario.add(dosColumnas, BorderLayout.CENTER);

        // ── Panel banner (sin jugadores) ───────────────────────────────
        panelBanner = new JPanel(new GridBagLayout());
        panelBanner.setBackground(MAIN_BG);
        JLabel bannerLabel = new JLabel(
                "Se necesitan al menos dos jugadores para empezar una carrera.",
                SwingConstants.CENTER);
        bannerLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        bannerLabel.setForeground(LABEL_GRAY);
        panelBanner.add(bannerLabel);

        add(panelFormulario, "FORMULARIO");
        add(panelBanner, "BANNER");

        actualizarListaJugadores();
    }

    public void actualizarListaJugadores() {
        List<JugadorDTO> jugadores = ControllerJugador.listarJugadoresParaUI();
        if (jugadores.size() < 2) {
            cardLayoutMain.show(this, "BANNER");
            return;
        }
        cardLayoutMain.show(this, "FORMULARIO");

        Map<String, CaballoDTO> mapaCaballos = new HashMap<>();
        for (CaballoDTO c : ControllerCaballo.listarCaballosParaUI()) {
            mapaCaballos.put(c.getId(), c);
        }

        cuadriculaJugadores.removeAll();
        tarjetasJugadores.clear();

        for (JugadorDTO j : jugadores) {
            CaballoDTO c = mapaCaballos.get(j.getCaballoId());
            String nombreC = (c != null) ? c.getNombre() : "Desconocido";
            String emojiC  = (c != null) ? c.getEmoji()  : "rayo";

            PanelTarjetaSeleccionable tarjeta = new PanelTarjetaSeleccionable(j, nombreC, emojiC);
            tarjeta.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    tarjeta.toggleSeleccion();
                    actualizarContadorSeleccion();
                }
            });
            tarjetasJugadores.add(tarjeta);
            cuadriculaJugadores.add(tarjeta);
        }

        cuadriculaJugadores.revalidate();
        cuadriculaJugadores.repaint();
        actualizarContadorSeleccion();
    }

    private void actualizarContadorSeleccion() {
        long n = tarjetasJugadores.stream().filter(PanelTarjetaSeleccionable::isSeleccionado).count();
        lblSeleccionados.setText(n + " Seleccionados");
        botonIniciar.setText("▶  Comenzar Carrera (" + n + ")");
    }

    private void iniciarCarrera() {
        List<String> seleccionados = new ArrayList<>();
        List<JugadorDTO> jugadores = ControllerJugador.listarJugadoresParaUI();

        for (int i = 0; i < tarjetasJugadores.size(); i++) {
            if (tarjetasJugadores.get(i).isSeleccionado()) {
                seleccionados.add(jugadores.get(i).getNombre());
            }
        }

        if (seleccionados.size() < 2) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona al menos 2 jugadores para iniciar la carrera.",
                    "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double distancia = 500;
        try {
            distancia = Double.parseDouble(campoDistancia.getText().trim());
            if (distancia <= 0) {
                JOptionPane.showMessageDialog(this, "La distancia debe ser mayor a 0.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "La distancia debe ser un número válido.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String nombreCarrera = campoNombreCarrera.getText().trim();
        if (nombreCarrera.isEmpty()) nombreCarrera = "Carrera sin nombre";

        ventanaPrincipal.iniciarCarreraConJugadores(seleccionados, nombreCarrera, distancia);
    }

    // ── Tarjeta seleccionable interna ─────────────────────────────────────
    private static JLabel crearLabel(String txt) {
        JLabel l = new JLabel(txt);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 10f));
        l.setForeground(new Color(100, 116, 139));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private static class PanelTarjetaSeleccionable extends JPanel {
        private static final Color NORMAL_BORDER = new Color(226, 232, 240);
        private static final Color SEL_BORDER    = new Color(37, 99, 235);
        private static final Color SEL_BG        = new Color(239, 246, 255);
        private static final Color ASSIGN_BLUE   = new Color(37, 99, 235);
        private static final Color EMOJI_BG      = new Color(239, 246, 255);

        private boolean seleccionado = false;
        private final JLabel checkLabel;

        PanelTarjetaSeleccionable(JugadorDTO jugador, String nombreCaballo, String emojiCaballo) {
            setLayout(new BorderLayout(0, 0));
            setBackground(Color.WHITE);
            setBorder(new LineBorder(NORMAL_BORDER, 1, true));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            // Top row
            JPanel topRow = new JPanel(new BorderLayout());
            topRow.setOpaque(false);
            topRow.setBorder(BorderFactory.createEmptyBorder(14, 16, 0, 12));

            JLabel nombreLabel = new JLabel(jugador.getNombre());
            nombreLabel.setFont(nombreLabel.getFont().deriveFont(Font.BOLD, 15f));
            topRow.add(nombreLabel, BorderLayout.WEST);

            checkLabel = new JLabel("✓");
            checkLabel.setFont(checkLabel.getFont().deriveFont(Font.BOLD, 14f));
            checkLabel.setForeground(ASSIGN_BLUE);
            checkLabel.setVisible(false);
            topRow.add(checkLabel, BorderLayout.EAST);
            add(topRow, BorderLayout.NORTH);

            // Puntos
            JPanel midPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
            midPanel.setOpaque(false);
            midPanel.setBorder(BorderFactory.createEmptyBorder(3, 0, 0, 0));
            JLabel puntosLabel = new JLabel("PUNTOS: " + jugador.getPuntaje());
            puntosLabel.setFont(puntosLabel.getFont().deriveFont(Font.BOLD, 10f));
            puntosLabel.setForeground(new Color(100, 116, 139));
            midPanel.add(puntosLabel);
            add(midPanel, BorderLayout.CENTER);

            // Caballo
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

            JLabel assignLabel = new JLabel("CABALLO");
            assignLabel.setFont(assignLabel.getFont().deriveFont(Font.BOLD, 9f));
            assignLabel.setForeground(ASSIGN_BLUE);

            JLabel horseNameLabel = new JLabel(nombreCaballo);
            horseNameLabel.setFont(horseNameLabel.getFont().deriveFont(Font.PLAIN, 13f));

            horseInfo.add(assignLabel);
            horseInfo.add(horseNameLabel);
            bottomPanel.add(horseInfo);
            add(bottomPanel, BorderLayout.SOUTH);
        }

        void toggleSeleccion() {
            seleccionado = !seleccionado;
            checkLabel.setVisible(seleccionado);
            if (seleccionado) {
                setBackground(SEL_BG);
                setBorder(new LineBorder(SEL_BORDER, 2, true));
            } else {
                setBackground(Color.WHITE);
                setBorder(new LineBorder(NORMAL_BORDER, 1, true));
            }
            repaint();
        }

        boolean isSeleccionado() { return seleccionado; }
    }
}
