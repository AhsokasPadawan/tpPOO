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

public class PanelEditarJugador extends JPanel {
    private final JPanel contenedorLista;
    private final List<JPanel> panelesFilas = new ArrayList<>();
    private final JTextField campoNombre;
    private final JPanel cuadriculaCaballos;
    private final List<PanelTarjetaCaballo> tarjetasCaballos = new ArrayList<>();
    private final Runnable alCambiarJugadores;
    private CaballoDTO caballoSeleccionado;
    private int indiceSeleccionado = -1;

    private final CardLayout cardLayoutMain;
    private final JPanel panelFormulario;
    private final JPanel panelBanner;

    public PanelEditarJugador(Runnable alCambiarJugadores) {
        this.alCambiarJugadores = alCambiarJugadores;
        
        cardLayoutMain = new CardLayout();
        setLayout(cardLayoutMain);
        setBackground(new Color(248, 250, 252));

        panelFormulario = new JPanel(new BorderLayout(12, 12));
        panelFormulario.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panelFormulario.setBackground(new Color(248, 250, 252));

        JLabel titulo = new JLabel("Editar jugadores");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));
        panelFormulario.add(titulo, BorderLayout.NORTH);

        JPanel contenido = new JPanel(new BorderLayout(12, 12));

        contenedorLista = new JPanel();
        contenedorLista.setLayout(new BoxLayout(contenedorLista, BoxLayout.Y_AXIS));
        contenedorLista.setBackground(Color.WHITE);
        JScrollPane scrollLista = new JScrollPane(contenedorLista);
        scrollLista.setPreferredSize(new Dimension(280, 0));
        contenido.add(scrollLista, BorderLayout.WEST);

        JPanel formularioEdicion = new JPanel(new GridBagLayout());
        formularioEdicion.setBackground(Color.WHITE);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.gridx = 0;
        c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;

        formularioEdicion.add(new JLabel("Nombre del jugador:"), c);
        c.gridx = 1;
        campoNombre = new JTextField(18);
        formularioEdicion.add(campoNombre, c);

        c.gridx = 0;
        c.gridy++;
        c.gridwidth = 2;
        cuadriculaCaballos = new JPanel(new GridLayout(0, 2, 10, 10));
        cuadriculaCaballos.setBackground(new Color(248, 250, 252));
        formularioEdicion.add(new JScrollPane(cuadriculaCaballos), c);

        c.gridy++;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.NONE;

        JButton botonGuardar = new JButton("Guardar cambios");
        botonGuardar.setBackground(new Color(37, 99, 235));
        botonGuardar.setForeground(Color.WHITE);
        botonGuardar.addActionListener(e -> guardarCambios());
        formularioEdicion.add(botonGuardar, c);

        contenido.add(formularioEdicion, BorderLayout.CENTER);
        panelFormulario.add(contenido, BorderLayout.CENTER);

        panelBanner = new JPanel(new GridBagLayout());
        panelBanner.setBackground(new Color(248, 250, 252));
        
        JLabel labelBanner = new JLabel("No hay jugadores creados aún. Cree un jugador para poder editarlo.", SwingConstants.CENTER);
        labelBanner.setFont(new Font("SansSerif", Font.PLAIN, 16));
        labelBanner.setForeground(new Color(100, 116, 139));
        panelBanner.add(labelBanner);

        add(panelFormulario, "FORMULARIO");
        add(panelBanner, "BANNER");

        cargarTarjetasCaballos();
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
        for (PanelTarjetaCaballo tarjetaCaballo : tarjetasCaballos) {
            tarjetaCaballo.setSeleccionado(tarjetaCaballo == tarjeta);
        }
        caballoSeleccionado = tarjeta.getCaballo();
    }

    public void actualizarListaJugadores() {
        List<JugadorDTO> jugadores = ControllerJugador.listarJugadoresParaUI();
        if (jugadores.isEmpty()) {
            cardLayoutMain.show(this, "BANNER");
            return;
        }
        cardLayoutMain.show(this, "FORMULARIO");

        contenedorLista.removeAll();
        panelesFilas.clear();

        Map<String, String> mapaCaballos = new HashMap<>();
        for (CaballoDTO caballo : ControllerCaballo.listarCaballosParaUI()) {
            mapaCaballos.put(caballo.getId(), gui.components.EmojiMapper.getEmoji(caballo.getEmoji()) + " " + caballo.getNombre());
        }
        for (int i = 0; i < jugadores.size(); i++) {
            final int index = i;
            JugadorDTO jugador = jugadores.get(i);
            String nombreCaballo = mapaCaballos.getOrDefault(jugador.getCaballoId(), "Desconocido");

            JPanel fila = new JPanel(new BorderLayout(10, 0));
            fila.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));


            if (index == indiceSeleccionado) {
                fila.setBackground(new Color(219, 234, 254));
            } else {
                fila.setBackground(Color.WHITE);
            }

            JLabel etiqueta = new JLabel(jugador.getNombre() + " — " + nombreCaballo);
            etiqueta.setFont(etiqueta.getFont().deriveFont(Font.PLAIN, 13f));
            fila.add(etiqueta, BorderLayout.CENTER);

            BotonBorrar botonBorrar = new BotonBorrar(e -> {
                borrarJugador(index, jugador.getNombre());
            });
            fila.add(botonBorrar, BorderLayout.EAST);


            fila.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mousePressed(java.awt.event.MouseEvent evt) {
                    seleccionarFila(index);
                }
            });

            contenedorLista.add(fila);
            contenedorLista.add(Box.createVerticalStrut(2));
            panelesFilas.add(fila);
        }

        contenedorLista.revalidate();
        contenedorLista.repaint();
    }

    private void seleccionarFila(int index) {
        indiceSeleccionado = index;


        for (int i = 0; i < panelesFilas.size(); i++) {
            if (i == index) {
                panelesFilas.get(i).setBackground(new Color(219, 234, 254));
            } else {
                panelesFilas.get(i).setBackground(Color.WHITE);
            }
        }

        cargarJugadorSeleccionado();
    }

    private void cargarJugadorSeleccionado() {
        if (indiceSeleccionado < 0) {
            campoNombre.setText("");
            caballoSeleccionado = null;
            tarjetasCaballos.forEach(tarjeta -> tarjeta.setSeleccionado(false));
            return;
        }

        List<JugadorDTO> jugadores = ControllerJugador.listarJugadoresParaUI();
        if (indiceSeleccionado >= jugadores.size()) {
            indiceSeleccionado = -1;
            cargarJugadorSeleccionado();
            return;
        }

        JugadorDTO jugador = jugadores.get(indiceSeleccionado);
        campoNombre.setText(jugador.getNombre());

        caballoSeleccionado = ControllerCaballo.listarCaballosParaUI().stream()
                .filter(caballo -> caballo.getId().equals(jugador.getCaballoId()))
                .findFirst()
                .orElse(null);

        tarjetasCaballos.forEach(tarjeta -> {
            boolean esElCaballoSeleccionado = (caballoSeleccionado != null)
                    && tarjeta.getCaballo().getId().equals(caballoSeleccionado.getId());

            tarjeta.setSeleccionado(esElCaballoSeleccionado);
        });
    }

    private void guardarCambios() {
        if (indiceSeleccionado < 0) {
            AlertaHelper.mostrarAdvertencia(this, "Selecciona un jugador para editar.");
            return;
        }
        String nombre = campoNombre.getText();
        if (nombre.isBlank() || caballoSeleccionado == null) {
            AlertaHelper.mostrarError(this, "Completa el nombre y selecciona un caballo.");
            return;
        }

        try {

            ControllerJugador.actualizarJugador(indiceSeleccionado, nombre, caballoSeleccionado.getId());
            actualizarListaJugadores();

            if (alCambiarJugadores != null) {
                alCambiarJugadores.run();
            }
            AlertaHelper.mostrarExito(this, "Jugador actualizado correctamente.");
        } catch (IllegalArgumentException e) {
            AlertaHelper.mostrarAdvertencia(this, e.getMessage());
        } catch (Exception e) {
            AlertaHelper.mostrarError(this, "Ocurrió un error inesperado: " + e.getMessage());
        }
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
                indiceSeleccionado = -1;
                campoNombre.setText("");
                caballoSeleccionado = null;
                tarjetasCaballos.forEach(tarjeta -> tarjeta.setSeleccionado(false));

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
