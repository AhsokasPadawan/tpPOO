package gui.views;

import gui.components.PanelTarjetaCaballo;
import gui.components.AlertaHelper;
import gui.components.BotonBorrar;
import dto.CaballoDTO;
import dto.JugadorDTO;
import controllers.ControllerCaballo;
import controllers.ControllerJugador;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PanelCrearJugador extends JPanel {
    private final JTextField campoNombre;
    private final JPanel cuadriculaCaballos;
    private final JPanel contenedorJugadores;
    private final List<PanelTarjetaCaballo> tarjetasCaballos = new ArrayList<>();
    private final Runnable alCambiarJugadores;
    private CaballoDTO caballoSeleccionado;

    public PanelCrearJugador(Runnable alCambiarJugadores) {
        this.alCambiarJugadores = alCambiarJugadores;
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titulo = new JLabel("Crear jugadores");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));
        add(titulo, BorderLayout.NORTH);

        JPanel panelFormulario = new JPanel(new BorderLayout(12, 12));

        JPanel panelIzquierdo = new JPanel(new GridBagLayout());
        panelIzquierdo.setBackground(Color.WHITE);
        GridBagConstraints cs = new GridBagConstraints();
        cs.gridx = 0;
        cs.gridy = 0;
        cs.anchor = GridBagConstraints.WEST;
        cs.insets = new Insets(6, 6, 6, 6);

        panelIzquierdo.add(new JLabel("Nombre del jugador:"), cs);
        cs.gridy++;
        campoNombre = new JTextField(20);
        panelIzquierdo.add(campoNombre, cs);

        cs.gridy++;
        JButton botonCrear = new JButton("Crear jugador");
        botonCrear.setBackground(new Color(37, 99, 235));
        botonCrear.setForeground(Color.WHITE);
        botonCrear.addActionListener(e -> crearJugador());
        panelIzquierdo.add(botonCrear, cs);

        panelFormulario.add(panelIzquierdo, BorderLayout.WEST);

        cuadriculaCaballos = new JPanel(new GridLayout(0, 2, 10, 10));
        cuadriculaCaballos.setBackground(new Color(248, 250, 252));
        cargarTarjetasCaballos();

        JPanel panelCaballos = new JPanel(new BorderLayout(8, 8));
        panelCaballos.setBackground(new Color(248, 250, 252));
        panelCaballos.setBorder(BorderFactory.createTitledBorder("Seleccionar caballo"));
        panelCaballos.add(cuadriculaCaballos, BorderLayout.CENTER);
        panelFormulario.add(panelCaballos, BorderLayout.CENTER);

        add(panelFormulario, BorderLayout.CENTER);

        contenedorJugadores = new JPanel();
        contenedorJugadores.setLayout(new BoxLayout(contenedorJugadores, BoxLayout.Y_AXIS));
        contenedorJugadores.setBackground(Color.WHITE);
        JScrollPane scrollJugadores = new JScrollPane(contenedorJugadores);
        scrollJugadores.setBorder(BorderFactory.createTitledBorder("Jugadores creados"));
        scrollJugadores.setPreferredSize(new Dimension(0, 180));
        add(scrollJugadores, BorderLayout.SOUTH);

        actualizarListaJugadores();
    }

    public void cargarTarjetasCaballos() {
        cuadriculaCaballos.removeAll();
        tarjetasCaballos.clear();
        caballoSeleccionado = null;


        for (CaballoDTO caballo : ControllerCaballo.listarCaballosParaUI()) {
            PanelTarjetaCaballo tarjeta = new PanelTarjetaCaballo(caballo);
            tarjeta.setListenerSeleccion(() -> seleccionarCaballo(tarjeta));
            tarjetasCaballos.add(tarjeta);
            cuadriculaCaballos.add(tarjeta);
        }
        cuadriculaCaballos.revalidate();
        cuadriculaCaballos.repaint();
    }

    private void seleccionarCaballo(PanelTarjetaCaballo tarjeta) {
        for (PanelTarjetaCaballo panelTarjeta : tarjetasCaballos) {
            panelTarjeta.setSeleccionado(panelTarjeta == tarjeta);
        }
        caballoSeleccionado = tarjeta.getCaballo();
    }

    private void crearJugador() {
        String nombre = campoNombre.getText();
        if (caballoSeleccionado == null) {
            AlertaHelper.mostrarAdvertencia(this, "Selecciona un caballo antes de crear el jugador.");
            return;
        }

        try {

            ControllerJugador.agregarJugador(nombre, caballoSeleccionado.getId());

            campoNombre.setText("");
            actualizarListaJugadores();
            if (alCambiarJugadores != null) {
                alCambiarJugadores.run();
            }
            AlertaHelper.mostrarExito(this, "Jugador creado correctamente.");
        } catch (IllegalArgumentException e) {
            AlertaHelper.mostrarAdvertencia(this, e.getMessage());
        } catch (Exception e) {
            AlertaHelper.mostrarError(this, "Ocurrió un error inesperado: " + e.getMessage());
        }
    }

    public void actualizarListaJugadores() {
        contenedorJugadores.removeAll();

        Map<String, String> mapaCaballos = new HashMap<>();
        for (CaballoDTO caballo : ControllerCaballo.listarCaballosParaUI()) {
            mapaCaballos.put(caballo.getId(), gui.components.EmojiMapper.getEmoji(caballo.getEmoji()) + " " + caballo.getNombre());
        }

        List<JugadorDTO> jugadores = ControllerJugador.listarJugadoresParaUI();
        for (int i = 0; i < jugadores.size(); i++) {
            final int index = i;
            JugadorDTO jugador = jugadores.get(i);
            String nombreCaballo = mapaCaballos.getOrDefault(jugador.getCaballoId(), "Desconocido");

            JPanel fila = new JPanel(new BorderLayout(10, 0));
            fila.setBackground(Color.WHITE);
            fila.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

            JLabel etiqueta = new JLabel(jugador.getNombre() + " — " + nombreCaballo);
            etiqueta.setFont(etiqueta.getFont().deriveFont(Font.PLAIN, 14f));
            fila.add(etiqueta, BorderLayout.CENTER);

            BotonBorrar botonBorrar = new BotonBorrar(e -> borrarJugador(index, jugador.getNombre()));
            fila.add(botonBorrar, BorderLayout.EAST);

            contenedorJugadores.add(fila);
            contenedorJugadores.add(Box.createVerticalStrut(2));
        }

        contenedorJugadores.revalidate();
        contenedorJugadores.repaint();
    }

    private void borrarJugador(int index, String nombre) {
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Estás seguro de que deseas borrar al jugador '" + nombre + "'?",
                "Confirmar Borrado",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (respuesta == JOptionPane.YES_OPTION) {
            try {
                ControllerJugador.borrarJugador(index);
                actualizarListaJugadores();
                if (alCambiarJugadores != null) {
                    alCambiarJugadores.run();
                }
                AlertaHelper.mostrarExito(this, "Jugador borrado correctamente.");
            } catch (IllegalArgumentException e) {
                AlertaHelper.mostrarAdvertencia(this, e.getMessage());
            } catch (Exception e) {
                AlertaHelper.mostrarError(this, "Ocurrió un error inesperado: " + e.getMessage());
            }
        }
    }
}
