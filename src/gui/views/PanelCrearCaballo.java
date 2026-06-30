package gui.views;

import gui.components.AlertaHelper;
import gui.components.EmojiMapper;
import gui.components.PanelTarjetaCaballo;
import dto.CaballoDTO;
import controllers.ControllerCaballo;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PanelCrearCaballo extends JPanel {

    private static final Color MAIN_BG     = new Color(241, 245, 249);
    private static final Color CARD_BG     = Color.WHITE;
    private static final Color CARD_BORDER = new Color(226, 232, 240);
    private static final Color PRIMARY     = new Color(37, 99, 235);
    private static final Color LABEL_GRAY  = new Color(100, 116, 139);
    private static final Color BAR_VEL     = new Color(249, 115, 22);
    private static final Color BAR_RES     = new Color(59, 130, 246);
    private static final Color BADGE_V     = new Color(239, 68, 68);
    private static final Color BADGE_R     = new Color(59, 130, 246);
    private static final Color BADGE_E     = new Color(34, 197, 94);

    private final JTextField campoNombre;
    private final JSlider sliderVelocidad;
    private final JSlider sliderResistencia;
    private final JLabel lblValVel;
    private final JLabel lblValRes;
    private final JProgressBar barPresupuesto;
    private final JLabel lblPresupuesto;
    private final JLabel lblTipoAuto;
    private final JPanel panelEmojis;
    private final JPanel cuadriculaCaballos;
    private final Runnable alCambiarCaballos;

    private String emojiSeleccionado = "rayo";
    private final List<JButton> botonesEmoji = new ArrayList<>();

    public PanelCrearCaballo(Runnable alCambiarCaballos) {
        this.alCambiarCaballos = alCambiarCaballos;
        setLayout(new BorderLayout(0, 0));
        setBackground(MAIN_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // ── Encabezado ─────────────────────────────────────────────────
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setBackground(MAIN_BG);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JLabel titulo = new JLabel("Gestión de Caballos");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 26f));

        JLabel sub = new JLabel("Diseña y personaliza tus caballos de carrera");
        sub.setFont(sub.getFont().deriveFont(13f));
        sub.setForeground(LABEL_GRAY);

        header.add(titulo);
        header.add(sub);
        add(header, BorderLayout.NORTH);

        // ── Dos columnas ───────────────────────────────────────────────
        JPanel dosColumnas = new JPanel(new BorderLayout(20, 0));
        dosColumnas.setBackground(MAIN_BG);

        // ── Columna izquierda: formulario ──────────────────────────────
        JPanel formCard = new JPanel(new BorderLayout(0, 0));
        formCard.setBackground(CARD_BG);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        formCard.setPreferredSize(new Dimension(290, 0));

        JPanel formBody = new JPanel();
        formBody.setLayout(new BoxLayout(formBody, BoxLayout.Y_AXIS));
        formBody.setBackground(CARD_BG);

        JLabel formTitulo = new JLabel("+ Crear Nuevo Caballo");
        formTitulo.setFont(formTitulo.getFont().deriveFont(Font.BOLD, 15f));
        formTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        formBody.add(formTitulo);
        formBody.add(Box.createVerticalStrut(16));

        // Nombre
        formBody.add(crearLabel("NOMBRE DEL CABALLO"));
        formBody.add(Box.createVerticalStrut(6));
        campoNombre = new JTextField("Ej. Relámpago");
        campoNombre.setForeground(Color.GRAY);
        campoNombre.setFont(campoNombre.getFont().deriveFont(13f));
        campoNombre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        campoNombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        campoNombre.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) {
                if (campoNombre.getText().equals("Ej. Relámpago")) { campoNombre.setText(""); campoNombre.setForeground(Color.BLACK); }
            }
            @Override public void focusLost(java.awt.event.FocusEvent e) {
                if (campoNombre.getText().isEmpty()) { campoNombre.setText("Ej. Relámpago"); campoNombre.setForeground(Color.GRAY); }
            }
        });
        formBody.add(campoNombre);
        formBody.add(Box.createVerticalStrut(14));

        // Velocidad slider
        JPanel rowVel = new JPanel(new BorderLayout());
        rowVel.setOpaque(false);
        rowVel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        rowVel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lVel = crearLabel("VELOCIDAD BASE");
        lVel.setBorder(null);
        rowVel.add(lVel, BorderLayout.WEST);
        lblValVel = new JLabel("75");
        lblValVel.setFont(lblValVel.getFont().deriveFont(Font.BOLD, 11f));
        rowVel.add(lblValVel, BorderLayout.EAST);
        formBody.add(rowVel);
        formBody.add(Box.createVerticalStrut(6));

        sliderVelocidad = crearSlider(BAR_VEL, 75);
        formBody.add(sliderVelocidad);
        formBody.add(Box.createVerticalStrut(12));

        // Resistencia slider
        JPanel rowRes = new JPanel(new BorderLayout());
        rowRes.setOpaque(false);
        rowRes.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        rowRes.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lRes = crearLabel("RESISTENCIA");
        lRes.setBorder(null);
        rowRes.add(lRes, BorderLayout.WEST);
        lblValRes = new JLabel("75");
        lblValRes.setFont(lblValRes.getFont().deriveFont(Font.BOLD, 11f));
        rowRes.add(lblValRes, BorderLayout.EAST);
        formBody.add(rowRes);
        formBody.add(Box.createVerticalStrut(6));

        sliderResistencia = crearSlider(BAR_RES, 75);
        formBody.add(sliderResistencia);
        formBody.add(Box.createVerticalStrut(12));

        // Presupuesto
        JPanel rowPres = new JPanel(new BorderLayout());
        rowPres.setOpaque(false);
        rowPres.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        rowPres.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lPres = crearLabel("PRESUPUESTO DE ESTADÍSTICAS (MAX 150)");
        lPres.setBorder(null);
        rowPres.add(lPres, BorderLayout.WEST);
        lblPresupuesto = new JLabel("150/150");
        lblPresupuesto.setFont(lblPresupuesto.getFont().deriveFont(Font.BOLD, 11f));
        rowPres.add(lblPresupuesto, BorderLayout.EAST);
        formBody.add(rowPres);
        formBody.add(Box.createVerticalStrut(6));

        barPresupuesto = new JProgressBar(0, 150);
        barPresupuesto.setValue(150);
        barPresupuesto.setForeground(PRIMARY);
        barPresupuesto.setBackground(new Color(226, 232, 240));
        barPresupuesto.setBorderPainted(false);
        barPresupuesto.setPreferredSize(new Dimension(0, 8));
        barPresupuesto.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
        barPresupuesto.setAlignmentX(Component.LEFT_ALIGNMENT);
        formBody.add(barPresupuesto);
        formBody.add(Box.createVerticalStrut(8));

        // Tipo auto-detectado
        JPanel rowTipo = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        rowTipo.setOpaque(false);
        rowTipo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        rowTipo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lTipo = new JLabel("Tipo auto-detectado:");
        lTipo.setFont(lTipo.getFont().deriveFont(11f));
        lTipo.setForeground(LABEL_GRAY);
        rowTipo.add(lTipo);
        lblTipoAuto = new JLabel("EQUILIBRADO");
        lblTipoAuto.setFont(lblTipoAuto.getFont().deriveFont(Font.BOLD, 11f));
        lblTipoAuto.setForeground(BADGE_E);
        rowTipo.add(lblTipoAuto);
        formBody.add(rowTipo);
        formBody.add(Box.createVerticalStrut(14));

        // Seleccion de emoji
        formBody.add(crearLabel("SELECCIONA UN ICONO / EMOJI"));
        formBody.add(Box.createVerticalStrut(8));
        panelEmojis = new JPanel(new GridLayout(0, 4, 6, 6));
        panelEmojis.setBackground(CARD_BG);
        panelEmojis.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        panelEmojis.setAlignmentX(Component.LEFT_ALIGNMENT);
        cargarEmojis();
        formBody.add(panelEmojis);
        formBody.add(Box.createVerticalStrut(16));

        // Boton crear
        JButton botonCrear = new JButton("+ Crear Caballo");
        botonCrear.setBackground(PRIMARY);
        botonCrear.setForeground(Color.WHITE);
        botonCrear.setFont(botonCrear.getFont().deriveFont(Font.BOLD, 13f));
        botonCrear.setFocusPainted(false);
        botonCrear.setBorderPainted(false);
        botonCrear.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        botonCrear.setAlignmentX(Component.LEFT_ALIGNMENT);
        botonCrear.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botonCrear.addActionListener(e -> crearCaballo());
        formBody.add(botonCrear);

        formCard.add(formBody, BorderLayout.CENTER);
        dosColumnas.add(formCard, BorderLayout.WEST);

        // ── Columna derecha: grilla de caballos ────────────────────────
        cuadriculaCaballos = new JPanel(new GridLayout(0, 2, 14, 14));
        cuadriculaCaballos.setBackground(MAIN_BG);

        JScrollPane scrollCaballos = new JScrollPane(cuadriculaCaballos);
        scrollCaballos.setBorder(BorderFactory.createEmptyBorder());
        scrollCaballos.getViewport().setBackground(MAIN_BG);
        dosColumnas.add(scrollCaballos, BorderLayout.CENTER);

        add(dosColumnas, BorderLayout.CENTER);

        // Listeners de sliders
        ChangeListener sliderListener = e -> actualizarStats();
        sliderVelocidad.addChangeListener(sliderListener);
        sliderResistencia.addChangeListener(sliderListener);

        actualizarListaCaballos();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Helpers UI
    // ─────────────────────────────────────────────────────────────────────────

    private JLabel crearLabel(String txt) {
        JLabel l = new JLabel(txt);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 10f));
        l.setForeground(LABEL_GRAY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JSlider crearSlider(Color color, int valor) {
        JSlider s = new JSlider(0, 150, valor);
        s.setPaintTicks(false);
        s.setPaintLabels(false);
        s.setBackground(CARD_BG);
        s.setForeground(color);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        return s;
    }

    private void cargarEmojis() {
        panelEmojis.removeAll();
        botonesEmoji.clear();
        for (String clave : EmojiMapper.getClaves()) {
            JButton btn = new JButton(EmojiMapper.getEmoji(clave));
            btn.setFont(btn.getFont().deriveFont(18f));
            btn.setFocusPainted(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setToolTipText(clave);
            btn.setPreferredSize(new Dimension(44, 44));
            actualizarEstiloBotonEmoji(btn, clave.equals(emojiSeleccionado));
            btn.addActionListener(e -> {
                emojiSeleccionado = clave;
                botonesEmoji.forEach(b -> actualizarEstiloBotonEmoji(b, b.getToolTipText().equals(emojiSeleccionado)));
            });
            botonesEmoji.add(btn);
            panelEmojis.add(btn);
        }
        panelEmojis.revalidate();
        panelEmojis.repaint();
    }

    private void actualizarEstiloBotonEmoji(JButton btn, boolean activo) {
        if (activo) {
            btn.setBackground(PRIMARY);
            btn.setOpaque(true);
            btn.setBorderPainted(false);
        } else {
            btn.setBackground(new Color(241, 245, 249));
            btn.setOpaque(true);
            btn.setBorderPainted(false);
        }
    }

    private void actualizarStats() {
        int vel = sliderVelocidad.getValue();
        int res = sliderResistencia.getValue();

        // Aplicar restriccion de presupuesto
        if (vel + res > 150) {
            if (sliderVelocidad.getValueIsAdjusting()) {
                sliderVelocidad.removeChangeListener(sliderVelocidad.getChangeListeners()[0]);
                sliderVelocidad.setValue(150 - res);
                sliderVelocidad.addChangeListener(e -> actualizarStats());
                vel = 150 - res;
            } else {
                sliderResistencia.removeChangeListener(sliderResistencia.getChangeListeners()[0]);
                sliderResistencia.setValue(150 - vel);
                sliderResistencia.addChangeListener(e -> actualizarStats());
                res = 150 - vel;
            }
        }

        lblValVel.setText(String.valueOf(vel));
        lblValRes.setText(String.valueOf(res));
        int total = vel + res;
        barPresupuesto.setValue(total);
        lblPresupuesto.setText(total + "/150");

        // Tipo auto
        if (vel > res) {
            lblTipoAuto.setText("VELOZ");
            lblTipoAuto.setForeground(BADGE_V);
        } else if (res > vel) {
            lblTipoAuto.setText("RESISTENTE");
            lblTipoAuto.setForeground(BADGE_R);
        } else {
            lblTipoAuto.setText("EQUILIBRADO");
            lblTipoAuto.setForeground(BADGE_E);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Logica
    // ─────────────────────────────────────────────────────────────────────────

    private void crearCaballo() {
        String nombre = campoNombre.getText().trim();
        if (nombre.equals("Ej. Relámpago") || nombre.isEmpty()) {
            AlertaHelper.mostrarAdvertencia(this, "Ingresa un nombre para el caballo.");
            return;
        }
        double vel = sliderVelocidad.getValue();
        double res = sliderResistencia.getValue();
        String tipo = lblTipoAuto.getText().toLowerCase();
        // Mapear a nombres que espera el controller
        if (tipo.equals("veloz")) tipo = "Veloz";
        else if (tipo.equals("resistente")) tipo = "Resistente";
        else tipo = "Equilibrado";

        try {
            ControllerCaballo.agregarCaballo(nombre, tipo, vel, res, emojiSeleccionado);
            campoNombre.setText("Ej. Relámpago");
            campoNombre.setForeground(Color.GRAY);
            sliderVelocidad.setValue(75);
            sliderResistencia.setValue(75);
            actualizarListaCaballos();
            if (alCambiarCaballos != null) alCambiarCaballos.run();
            AlertaHelper.mostrarExito(this, "Caballo creado correctamente.");
        } catch (IllegalArgumentException e) {
            AlertaHelper.mostrarAdvertencia(this, e.getMessage());
        } catch (Exception e) {
            AlertaHelper.mostrarError(this, "Error al crear caballo: " + e.getMessage());
        }
    }

    public void actualizarListaCaballos() {
        cuadriculaCaballos.removeAll();
        for (CaballoDTO c : ControllerCaballo.listarCaballosParaUI()) {
            PanelTarjetaCaballo tarjeta = new PanelTarjetaCaballo(c);
            // Boton de borrar al hacer click derecho via popup
            JPopupMenu popup = new JPopupMenu();
            JMenuItem itemBorrar = new JMenuItem("🗑 Borrar caballo");
            itemBorrar.addActionListener(e -> borrarCaballo(c.getId(), c.getNombre()));
            popup.add(itemBorrar);
            tarjeta.setComponentPopupMenu(popup);
            cuadriculaCaballos.add(tarjeta);
        }
        cuadriculaCaballos.revalidate();
        cuadriculaCaballos.repaint();
    }

    private void borrarCaballo(String id, String nombre) {
        int resp = JOptionPane.showConfirmDialog(this,
                "¿Borrar el caballo '" + nombre + "'?",
                "Confirmar borrado", JOptionPane.YES_NO_OPTION);
        if (resp == JOptionPane.YES_OPTION) {
            try {
                ControllerCaballo.borrarCaballo(id);
                actualizarListaCaballos();
                if (alCambiarCaballos != null) alCambiarCaballos.run();
                AlertaHelper.mostrarExito(this, "Caballo borrado.");
            } catch (IllegalArgumentException e) {
                AlertaHelper.mostrarAdvertencia(this, e.getMessage());
            } catch (Exception e) {
                AlertaHelper.mostrarError(this, "Error: " + e.getMessage());
            }
        }
    }
}
