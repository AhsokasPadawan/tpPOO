package gui.views;

import gui.AppFrame;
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

public class PanelConfiguracionCarrera extends JPanel {
    private final AppFrame ventanaPrincipal;
    private final JPanel panelCheckboxesJugadores;
    private final List<JCheckBox> checkboxesJugadores = new ArrayList<>();
    private final JTextField campoNombreCarrera;
    private final JTextField campoDistancia;

    private final CardLayout cardLayoutMain;
    private final JPanel panelFormulario;
    private final JPanel panelBanner;

    public PanelConfiguracionCarrera(AppFrame ventanaPrincipal) {
        this.ventanaPrincipal = ventanaPrincipal;
        
        cardLayoutMain = new CardLayout();
        setLayout(cardLayoutMain);
        setBackground(new Color(248, 250, 252));

        panelFormulario = new JPanel(new BorderLayout(12, 12));
        panelFormulario.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panelFormulario.setBackground(new Color(248, 250, 252));

        JLabel titulo = new JLabel("Iniciar nueva carrera");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));
        panelFormulario.add(titulo, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(Color.WHITE);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;

        formulario.add(new JLabel("Nombre de la carrera:"), c);
        c.gridx = 1;
        campoNombreCarrera = new JTextField("Gran Derby", 18);
        formulario.add(campoNombreCarrera, c);

        c.gridx = 0;
        c.gridy++;
        formulario.add(new JLabel("Distancia (metros):"), c);
        c.gridx = 1;
        campoDistancia = new JTextField("1200", 18);
        formulario.add(campoDistancia, c);

        c.gridx = 0;
        c.gridy++;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;

        JPanel panelEtiquetaYSeleccion = new JPanel(new BorderLayout(8, 0));
        panelEtiquetaYSeleccion.setOpaque(false);

        JLabel lblSeleccion = new JLabel("Selecciona los jugadores para la carrera:");
        panelEtiquetaYSeleccion.add(lblSeleccion, BorderLayout.WEST);

        JPanel panelBotonesSeleccion = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        panelBotonesSeleccion.setOpaque(false);

        JButton btnSeleccionarTodos = new JButton("Seleccionar todos");
        btnSeleccionarTodos.setBackground(new Color(241, 245, 249));
        btnSeleccionarTodos.setForeground(new Color(51, 65, 85));
        btnSeleccionarTodos.setFont(btnSeleccionarTodos.getFont().deriveFont(11f));
        btnSeleccionarTodos.setFocusPainted(false);
        btnSeleccionarTodos.addActionListener(e -> establecerEstadoCheckboxes(true));
        panelBotonesSeleccion.add(btnSeleccionarTodos);

        JButton btnDeseccionarTodos = new JButton("Deseccionar todos");
        btnDeseccionarTodos.setBackground(new Color(241, 245, 249));
        btnDeseccionarTodos.setForeground(new Color(51, 65, 85));
        btnDeseccionarTodos.setFont(btnDeseccionarTodos.getFont().deriveFont(11f));
        btnDeseccionarTodos.setFocusPainted(false);
        btnDeseccionarTodos.addActionListener(e -> establecerEstadoCheckboxes(false));
        panelBotonesSeleccion.add(btnDeseccionarTodos);

        panelEtiquetaYSeleccion.add(panelBotonesSeleccion, BorderLayout.EAST);
        formulario.add(panelEtiquetaYSeleccion, c);

        c.fill = GridBagConstraints.BOTH;
        panelCheckboxesJugadores = new JPanel(new GridLayout(0, 1, 4, 4));
        panelCheckboxesJugadores.setBorder(BorderFactory.createLineBorder(new Color(148, 163, 184)));
        panelCheckboxesJugadores.setBackground(new Color(248, 250, 252));
        c.gridy++;
        formulario.add(panelCheckboxesJugadores, c);

        JButton botonIniciar = new JButton("Iniciar carrera");
        botonIniciar.setBackground(new Color(37, 99, 235));
        botonIniciar.setForeground(Color.WHITE);
        botonIniciar.addActionListener(e -> iniciarCarrera());
        c.gridy++;
        formulario.add(botonIniciar, c);

        panelFormulario.add(formulario, BorderLayout.CENTER);

        panelBanner = new JPanel(new GridBagLayout());
        panelBanner.setBackground(new Color(248, 250, 252));
        
        JLabel labelBanner = new JLabel("Se necesitan al menos dos jugadores para empezar una carrera, cree los jugadores y vuelva para iniciar la partida.", SwingConstants.CENTER);
        labelBanner.setFont(new Font("SansSerif", Font.PLAIN, 15));
        labelBanner.setForeground(new Color(100, 116, 139));
        panelBanner.add(labelBanner);

        add(panelFormulario, "FORMULARIO");
        add(panelBanner, "BANNER");

        actualizarListaJugadores();
    }

    public void actualizarListaJugadores() {
        List<JugadorDTO> todosLosJugadores = ControllerJugador.listarJugadoresParaUI();
        if (todosLosJugadores.size() < 2) {
            cardLayoutMain.show(this, "BANNER");
            return;
        }
        cardLayoutMain.show(this, "FORMULARIO");

        panelCheckboxesJugadores.removeAll();
        checkboxesJugadores.clear();

        Map<String, String> mapaCaballos = new HashMap<>();
        for (CaballoDTO caballo : ControllerCaballo.listarCaballosParaUI()) {
            mapaCaballos.put(caballo.getId(), gui.components.EmojiMapper.getEmoji(caballo.getEmoji()) + " " + caballo.getNombre());
        }

        for (JugadorDTO jugador : todosLosJugadores) {
            String nombreCaballo = mapaCaballos.getOrDefault(jugador.getCaballoId(), "Desconocido");

            JCheckBox checkbox = new JCheckBox(jugador.getNombre() + " — " + nombreCaballo);
            checkbox.setBackground(new Color(248, 250, 252));

            panelCheckboxesJugadores.add(checkbox);
            checkboxesJugadores.add(checkbox);
        }

        revalidate();
        repaint();
    }

    private void iniciarCarrera() {
        List<String> jugadoresSeleccionados = new ArrayList<>();
        List<JugadorDTO> todosLosJugadores = ControllerJugador.listarJugadoresParaUI();

        for (int i = 0; i < checkboxesJugadores.size(); i++) {
            if (checkboxesJugadores.get(i).isSelected()) {
                jugadoresSeleccionados.add(todosLosJugadores.get(i).getNombre());
            }
        }

        int seleccionados = jugadoresSeleccionados.size();
        if (seleccionados < 2) {
            int faltantes = 2 - seleccionados;
            String msg = "Se necesitan al menos dos jugadores para iniciar una carrera. Por favor, selecciona al menos " +
                         (faltantes == 2 ? "dos jugadores más." : "un jugador más.");
            JOptionPane.showMessageDialog(this, msg, "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double distancia = 1200;
        try {
            distancia = Double.parseDouble(campoDistancia.getText().trim());
            if (distancia <= 0) {
                JOptionPane.showMessageDialog(this, "La distancia de la carrera debe ser mayor a 0 metros.", "Error de Configuración", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "La distancia de la carrera debe ser un número válido.", "Error de Configuración", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String nombreCarrera = campoNombreCarrera.getText().trim();
        if (nombreCarrera.isEmpty()) {
            nombreCarrera = "Carrera sin nombre";
        }

        ventanaPrincipal.iniciarCarreraConJugadores(jugadoresSeleccionados, nombreCarrera, distancia);
    }

    private void establecerEstadoCheckboxes(boolean seleccionado) {
        for (JCheckBox cb : checkboxesJugadores) {
            cb.setSelected(seleccionado);
        }
    }
}
