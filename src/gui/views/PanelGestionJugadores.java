package gui.views;

import gui.components.AlertaHelper;
import gui.components.FilaCaballoSeleccion;
import gui.components.PanelTarjetaJugador;
import dto.CaballoDTO;
import dto.JugadorDTO;
import controllers.ControllerCaballo;
import controllers.ControllerJugador;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Vista unificada de gestion de jugadores.
 * Columna izquierda: formulario crear / editar.
 * Columna derecha: grilla 2xN de tarjetas de jugadores.
 */
public class PanelGestionJugadores extends JPanel {

    private static final Color MAIN_BG     = new Color(241, 245, 249);
    private static final Color CARD_BG     = Color.WHITE;
    private static final Color CARD_BORDER = new Color(226, 232, 240);
    private static final Color PRIMARY     = new Color(37, 99, 235);
    private static final Color LABEL_GRAY  = new Color(100, 116, 139);

    private final Runnable alCambiarJugadores;

    // Formulario izquierdo
    private final JTextField campoNombre;
    private final JPanel listaFilasCaballos;
    private final List<FilaCaballoSeleccion> filasCaballos = new ArrayList<>();
    private CaballoDTO caballoSeleccionado;

    private final JLabel tituloFormulario;
    private final JButton botonAccion;

    // Estado de edicion
    private boolean modoEdicion = false;
    private int indiceEditando  = -1;

    // Grilla derecha
    private final JPanel cuadriculaJugadores;

    public PanelGestionJugadores(Runnable alCambiarJugadores) {
        this.alCambiarJugadores = alCambiarJugadores;
        setLayout(new BorderLayout(0, 0));
        setBackground(MAIN_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // ── Encabezado de la vista ─────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(MAIN_BG);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBlock.setBackground(MAIN_BG);

        JLabel titulo = new JLabel("Gestión de Jugadores");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 26f));

        JLabel sub = new JLabel("Registra y edita a los participantes de las carreras");
        sub.setFont(sub.getFont().deriveFont(13f));
        sub.setForeground(LABEL_GRAY);

        titleBlock.add(titulo);
        titleBlock.add(sub);
        header.add(titleBlock, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // ── Layout de dos columnas ─────────────────────────────────────
        JPanel dosColumnas = new JPanel(new BorderLayout(20, 0));
        dosColumnas.setBackground(MAIN_BG);

        // ── Columna izquierda: formulario ──────────────────────────────
        JPanel formCard = new JPanel(new BorderLayout(0, 14));
        formCard.setBackground(CARD_BG);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        formCard.setPreferredSize(new Dimension(340, 0));

        // Titulo del formulario
        JPanel formHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        formHeader.setBackground(CARD_BG);
        JLabel formIcon = new JLabel("👤");
        formIcon.setFont(formIcon.getFont().deriveFont(16f));
        tituloFormulario = new JLabel("Crear Jugador");
        tituloFormulario.setFont(tituloFormulario.getFont().deriveFont(Font.BOLD, 15f));
        formHeader.add(formIcon);
        formHeader.add(tituloFormulario);
        formCard.add(formHeader, BorderLayout.NORTH);

        JPanel formBody = new JPanel();
        formBody.setLayout(new BoxLayout(formBody, BoxLayout.Y_AXIS));
        formBody.setBackground(CARD_BG);

        // Campo nombre
        JLabel lblNombre = new JLabel("NOMBRE DEL JUGADOR");
        lblNombre.setFont(lblNombre.getFont().deriveFont(Font.BOLD, 10f));
        lblNombre.setForeground(LABEL_GRAY);
        lblNombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        formBody.add(lblNombre);
        formBody.add(Box.createVerticalStrut(6));

        campoNombre = new JTextField();
        campoNombre.setFont(campoNombre.getFont().deriveFont(13f));
        campoNombre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        campoNombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        // Placeholder
        campoNombre.setText("Ej. Juan Pérez");
        campoNombre.setForeground(Color.GRAY);
        campoNombre.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (campoNombre.getText().equals("Ej. Juan Pérez")) {
                    campoNombre.setText("");
                    campoNombre.setForeground(Color.BLACK);
                }
            }
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (campoNombre.getText().isEmpty()) {
                    campoNombre.setText("Ej. Juan Pérez");
                    campoNombre.setForeground(Color.GRAY);
                }
            }
        });
        formBody.add(campoNombre);
        formBody.add(Box.createVerticalStrut(14));

        // Seccion de caballos
        JLabel lblCaballo = new JLabel("ASIGNAR CABALLO");
        lblCaballo.setFont(lblCaballo.getFont().deriveFont(Font.BOLD, 10f));
        lblCaballo.setForeground(LABEL_GRAY);
        lblCaballo.setAlignmentX(Component.LEFT_ALIGNMENT);
        formBody.add(lblCaballo);
        formBody.add(Box.createVerticalStrut(8));

        listaFilasCaballos = new JPanel();
        listaFilasCaballos.setLayout(new BoxLayout(listaFilasCaballos, BoxLayout.Y_AXIS));
        listaFilasCaballos.setBackground(CARD_BG);

        JScrollPane scrollCaballos = new JScrollPane(listaFilasCaballos);
        scrollCaballos.setBorder(BorderFactory.createEmptyBorder());
        scrollCaballos.setPreferredSize(new Dimension(0, 200));
        scrollCaballos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        scrollCaballos.setAlignmentX(Component.LEFT_ALIGNMENT);
        formBody.add(scrollCaballos);
        formBody.add(Box.createVerticalStrut(16));

        // Boton de accion
        botonAccion = new JButton("✓  Registrar Jugador");
        botonAccion.setBackground(PRIMARY);
        botonAccion.setForeground(Color.WHITE);
        botonAccion.setFont(botonAccion.getFont().deriveFont(Font.BOLD, 13f));
        botonAccion.setFocusPainted(false);
        botonAccion.setBorderPainted(false);
        botonAccion.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        botonAccion.setAlignmentX(Component.LEFT_ALIGNMENT);
        botonAccion.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botonAccion.addActionListener(e -> {
            if (modoEdicion) guardarEdicion();
            else crearJugador();
        });
        formBody.add(botonAccion);

        // Boton cancelar (solo en modo edicion)
        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btnCancelar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnCancelar.setFocusPainted(false);
        btnCancelar.setFont(btnCancelar.getFont().deriveFont(12f));
        btnCancelar.setForeground(LABEL_GRAY);
        btnCancelar.setBackground(new Color(241, 245, 249));
        btnCancelar.setBorderPainted(false);
        btnCancelar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCancelar.setVisible(false);
        btnCancelar.addActionListener(e -> salirDeEdicion());
        formBody.add(Box.createVerticalStrut(6));
        formBody.add(btnCancelar);

        // Guardar referencia para mostrarlo/ocultarlo
        botonAccion.putClientProperty("cancelar", btnCancelar);

        formCard.add(formBody, BorderLayout.CENTER);
        dosColumnas.add(formCard, BorderLayout.WEST);

        // ── Columna derecha: grilla de tarjetas ────────────────────────
        JPanel rightPanel = new JPanel(new BorderLayout(0, 12));
        rightPanel.setBackground(MAIN_BG);

        cuadriculaJugadores = new JPanel(new GridLayout(0, 2, 14, 14));
        cuadriculaJugadores.setBackground(MAIN_BG);

        // Envuelve la grilla en un panel con NORTH para que GridLayout no estire las tarjetas
        JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.setBackground(MAIN_BG);
        gridWrapper.add(cuadriculaJugadores, BorderLayout.NORTH);

        JScrollPane scrollJugadores = new JScrollPane(gridWrapper);
        scrollJugadores.setBorder(BorderFactory.createEmptyBorder());
        scrollJugadores.getViewport().setBackground(MAIN_BG);
        rightPanel.add(scrollJugadores, BorderLayout.CENTER);
        dosColumnas.add(rightPanel, BorderLayout.CENTER);

        add(dosColumnas, BorderLayout.CENTER);

        // Carga inicial
        cargarTarjetasCaballos();
        actualizarListaJugadores();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // API publica
    // ─────────────────────────────────────────────────────────────────────────

    public void cargarTarjetasCaballos() {
        listaFilasCaballos.removeAll();
        filasCaballos.clear();
        caballoSeleccionado = null;

        for (CaballoDTO c : ControllerCaballo.listarCaballosParaUI()) {
            FilaCaballoSeleccion fila = new FilaCaballoSeleccion(c);
            fila.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    seleccionarCaballo(fila);
                }
            });
            filasCaballos.add(fila);
            listaFilasCaballos.add(fila);
            listaFilasCaballos.add(Box.createVerticalStrut(6));
        }
        listaFilasCaballos.revalidate();
        listaFilasCaballos.repaint();
    }

    public void actualizarListaJugadores() {
        cuadriculaJugadores.removeAll();

        Map<String, CaballoDTO> mapaCaballos = new HashMap<>();
        for (CaballoDTO c : ControllerCaballo.listarCaballosParaUI()) {
            mapaCaballos.put(c.getId(), c);
        }

        List<JugadorDTO> jugadores = ControllerJugador.listarJugadoresParaUI();
        for (int i = 0; i < jugadores.size(); i++) {
            final int idx = i;
            JugadorDTO j = jugadores.get(i);
            CaballoDTO c = mapaCaballos.get(j.getCaballoId());
            String nombreC = (c != null) ? c.getNombre() : "Desconocido";
            String emojiC  = (c != null) ? c.getEmoji()  : "rayo";

            PanelTarjetaJugador tarjeta = new PanelTarjetaJugador(
                    j, nombreC, emojiC,
                    () -> comenzarEdicion(idx),
                    () -> borrarJugador(idx, j.getNombre())
            );
            cuadriculaJugadores.add(tarjeta);
        }

        cuadriculaJugadores.revalidate();
        cuadriculaJugadores.repaint();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Logica interna
    // ─────────────────────────────────────────────────────────────────────────

    private void seleccionarCaballo(FilaCaballoSeleccion fila) {
        filasCaballos.forEach(f -> f.setSeleccionado(f == fila));
        caballoSeleccionado = fila.getCaballo();
    }

    private String getNombreFromCampo() {
        String t = campoNombre.getText().trim();
        return t.equals("Ej. Juan Pérez") ? "" : t;
    }

    private void crearJugador() {
        String nombre = getNombreFromCampo();
        if (caballoSeleccionado == null) {
            AlertaHelper.mostrarAdvertencia(this, "Selecciona un caballo antes de registrar el jugador.");
            return;
        }
        try {
            ControllerJugador.agregarJugador(nombre, caballoSeleccionado.getId());
            campoNombre.setText("Ej. Juan Pérez");
            campoNombre.setForeground(Color.GRAY);
            filasCaballos.forEach(f -> f.setSeleccionado(false));
            caballoSeleccionado = null;
            actualizarListaJugadores();
            if (alCambiarJugadores != null) alCambiarJugadores.run();
            AlertaHelper.mostrarExito(this, "Jugador registrado correctamente.");
        } catch (IllegalArgumentException e) {
            AlertaHelper.mostrarAdvertencia(this, e.getMessage());
        } catch (Exception e) {
            AlertaHelper.mostrarError(this, "Error inesperado: " + e.getMessage());
        }
    }

    private void comenzarEdicion(int idx) {
        List<JugadorDTO> jugadores = ControllerJugador.listarJugadoresParaUI();
        if (idx < 0 || idx >= jugadores.size()) return;
        JugadorDTO j = jugadores.get(idx);

        modoEdicion    = true;
        indiceEditando = idx;

        campoNombre.setText(j.getNombre());
        campoNombre.setForeground(Color.BLACK);
        tituloFormulario.setText("Editar Jugador");
        botonAccion.setText("💾  Guardar cambios");

        // Pre-seleccionar caballo actual
        filasCaballos.forEach(f -> {
            boolean esEste = f.getCaballo().getId().equals(j.getCaballoId());
            f.setSeleccionado(esEste);
            if (esEste) caballoSeleccionado = f.getCaballo();
        });

        // Mostrar boton cancelar
        JButton btnCancelar = (JButton) botonAccion.getClientProperty("cancelar");
        if (btnCancelar != null) btnCancelar.setVisible(true);
    }

    private void guardarEdicion() {
        String nombre = getNombreFromCampo();
        if (caballoSeleccionado == null) {
            AlertaHelper.mostrarAdvertencia(this, "Selecciona un caballo.");
            return;
        }
        try {
            ControllerJugador.actualizarJugador(indiceEditando, nombre, caballoSeleccionado.getId());
            salirDeEdicion();
            actualizarListaJugadores();
            if (alCambiarJugadores != null) alCambiarJugadores.run();
            AlertaHelper.mostrarExito(this, "Jugador actualizado correctamente.");
        } catch (IllegalArgumentException e) {
            AlertaHelper.mostrarAdvertencia(this, e.getMessage());
        } catch (Exception e) {
            AlertaHelper.mostrarError(this, "Error inesperado: " + e.getMessage());
        }
    }

    private void salirDeEdicion() {
        modoEdicion    = false;
        indiceEditando = -1;
        tituloFormulario.setText("Crear Jugador");
        botonAccion.setText("✓  Registrar Jugador");
        campoNombre.setText("Ej. Juan Pérez");
        campoNombre.setForeground(Color.GRAY);
        filasCaballos.forEach(f -> f.setSeleccionado(false));
        caballoSeleccionado = null;
        JButton btnCancelar = (JButton) botonAccion.getClientProperty("cancelar");
        if (btnCancelar != null) btnCancelar.setVisible(false);
    }

    private void borrarJugador(int idx, String nombre) {
        int resp = JOptionPane.showConfirmDialog(this,
                "¿Borrar al jugador '" + nombre + "'?",
                "Confirmar borrado", JOptionPane.YES_NO_OPTION);
        if (resp == JOptionPane.YES_OPTION) {
            try {
                ControllerJugador.borrarJugador(idx);
                if (modoEdicion && indiceEditando == idx) salirDeEdicion();
                actualizarListaJugadores();
                if (alCambiarJugadores != null) alCambiarJugadores.run();
                AlertaHelper.mostrarExito(this, "Jugador borrado.");
            } catch (Exception e) {
                AlertaHelper.mostrarError(this, "Error: " + e.getMessage());
            }
        }
    }
}
