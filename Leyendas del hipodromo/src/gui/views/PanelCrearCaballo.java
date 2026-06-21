package gui.views;

import gui.components.AlertaHelper;
import gui.components.EmojiMapper;
import gui.components.BotonBorrar;
import dto.CaballoDTO;
import controllers.ControllerCaballo;

import javax.swing.*;
import java.awt.*;
import java.util.List;


public class PanelCrearCaballo extends JPanel {
    private final JTextField campoNombre;
    private final JSpinner spinnerVelocidad;
    private final JSpinner spinnerResistencia;
    private final JComboBox<String> comboTipo;
    private final JComboBox<String> comboEmoji;
    private final JPanel contenedorCaballos;
    private final Runnable alCambiarCaballos;

    public PanelCrearCaballo(Runnable alCambiarCaballos) {
        this.alCambiarCaballos = alCambiarCaballos;
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titulo = new JLabel("Crear nuevo caballo");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));
        add(titulo, BorderLayout.NORTH);

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;

        panelFormulario.add(new JLabel("Nombre:"), c);
        c.gridx = 1;
        campoNombre = new JTextField(20);
        panelFormulario.add(campoNombre, c);

        c.gridx = 0;
        c.gridy++;
        panelFormulario.add(new JLabel("Velocidad Base:"), c);
        c.gridx = 1;
        spinnerVelocidad = new JSpinner(new SpinnerNumberModel(75, 1, 150, 5));
        panelFormulario.add(spinnerVelocidad, c);

        c.gridx = 0;
        c.gridy++;
        panelFormulario.add(new JLabel("Resistencia:"), c);
        c.gridx = 1;
        spinnerResistencia = new JSpinner(new SpinnerNumberModel(75, 1, 150, 5));
        panelFormulario.add(spinnerResistencia, c);

        c.gridx = 0;
        c.gridy++;
        panelFormulario.add(new JLabel("Tipo de Caballo:"), c);
        c.gridx = 1;
        comboTipo = new JComboBox<>(new String[]{"Equilibrado", "Veloz", "Resistente"});
        panelFormulario.add(comboTipo, c);

        c.gridx = 0;
        c.gridy++;
        panelFormulario.add(new JLabel("Emoji/Icono:"), c);
        c.gridx = 1;
        String[] keys = EmojiMapper.getClaves();
        String[] items = new String[keys.length];
        for (int idx = 0; idx < keys.length; idx++) {
            items[idx] = keys[idx] + " (" + EmojiMapper.getEmoji(keys[idx]) + ")";
        }
        comboEmoji = new JComboBox<>(items);
        panelFormulario.add(comboEmoji, c);

        c.gridx = 0;
        c.gridy++;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.CENTER;
        JButton botonCrear = new JButton("Crear Caballo");
        botonCrear.setBackground(new Color(37, 99, 235));
        botonCrear.setForeground(Color.WHITE);
        botonCrear.setFont(botonCrear.getFont().deriveFont(Font.BOLD, 14f));
        botonCrear.setFocusPainted(false);
        botonCrear.addActionListener(e -> crearCaballo());
        panelFormulario.add(botonCrear, c);

        add(panelFormulario, BorderLayout.CENTER);

        contenedorCaballos = new JPanel();
        contenedorCaballos.setLayout(new BoxLayout(contenedorCaballos, BoxLayout.Y_AXIS));
        contenedorCaballos.setBackground(Color.WHITE);
        JScrollPane scroll = new JScrollPane(contenedorCaballos);
        scroll.setBorder(BorderFactory.createTitledBorder("Caballos disponibles"));
        scroll.setPreferredSize(new Dimension(0, 200));
        add(scroll, BorderLayout.SOUTH);

        actualizarListaCaballos();
    }

    private void crearCaballo() {
        String nombre = campoNombre.getText();
        double velocidad = ((Number) spinnerVelocidad.getValue()).doubleValue();
        double resistencia = ((Number) spinnerResistencia.getValue()).doubleValue();
        String tipo = (String) comboTipo.getSelectedItem();
        String selectedEmojiItem = (String) comboEmoji.getSelectedItem();
        String emojiKey = selectedEmojiItem != null ? selectedEmojiItem.split(" ")[0] : "rayo";

        try {
            ControllerCaballo.agregarCaballo(nombre, tipo, velocidad, resistencia, emojiKey);
            campoNombre.setText("");
            spinnerVelocidad.setValue(75);
            spinnerResistencia.setValue(75);
            comboTipo.setSelectedIndex(0);
            comboEmoji.setSelectedIndex(0);

            actualizarListaCaballos();

            if (alCambiarCaballos != null) {
                alCambiarCaballos.run();
            }

            AlertaHelper.mostrarExito(this, "Caballo creado correctamente.");
        } catch (IllegalArgumentException e) {
            AlertaHelper.mostrarAdvertencia(this, e.getMessage());
        } catch (Exception e) {
            AlertaHelper.mostrarError(this, "Error al crear el caballo: " + e.getMessage());
        }
    }

    public void actualizarListaCaballos() {
        contenedorCaballos.removeAll();
        List<CaballoDTO> caballos = ControllerCaballo.listarCaballosParaUI();
        for (CaballoDTO c : caballos) {
            JPanel fila = new JPanel(new BorderLayout(10, 0));
            fila.setBackground(Color.WHITE);
            fila.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

            JLabel etiqueta = new JLabel(EmojiMapper.getEmoji(c.getEmoji()) + "  " + c.getNombre() + " — Tipo: " + parsearTipo(c.getVelocidadBase(), c.getResistencia()) + " (Velocidad Base: " + (int)c.getVelocidadBase() + ", Resistencia: " + (int)c.getResistencia() + ")");
            etiqueta.setFont(etiqueta.getFont().deriveFont(Font.PLAIN, 14f));
            fila.add(etiqueta, BorderLayout.CENTER);

            BotonBorrar botonBorrar = new BotonBorrar(e -> {
                borrarCaballo(c.getId(), c.getNombre());
            });
            fila.add(botonBorrar, BorderLayout.EAST);

            contenedorCaballos.add(fila);
            contenedorCaballos.add(Box.createVerticalStrut(2));
        }
        contenedorCaballos.revalidate();
        contenedorCaballos.repaint();
    }

    private void borrarCaballo(String id, String nombre) {
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Estás seguro de que deseas borrar al caballo '" + nombre + "'?",
                "Confirmar Borrado",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (respuesta == JOptionPane.YES_OPTION) {
            try {
                ControllerCaballo.borrarCaballo(id);
                actualizarListaCaballos();

                if (alCambiarCaballos != null) {
                    alCambiarCaballos.run();
                }
                AlertaHelper.mostrarExito(this, "Caballo borrado correctamente.");
            } catch (IllegalArgumentException e) {
                AlertaHelper.mostrarAdvertencia(this, e.getMessage());
            } catch (Exception e) {
                AlertaHelper.mostrarError(this, "Ocurrió un error inesperado: " + e.getMessage());
            }
        }
    }

    private String parsearTipo(double velocidad, double resistencia) {
        if (velocidad > resistencia) return "Veloz";
        if (resistencia > velocidad) return "Resistente";
        return "Equilibrado";
    }
}
