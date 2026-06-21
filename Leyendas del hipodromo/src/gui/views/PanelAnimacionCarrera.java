package gui.views;

import gui.components.PanelCarrilCarrera;
import controllers.ControllerCaballo;
import controllers.ControllerJugador;
import controllers.ControllerCarrera;
import dto.CaballoDTO;
import dto.JugadorDTO;
import models.MomentoCarrera;
import models.ProgresoCarrera;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PanelAnimacionCarrera extends JPanel {
    private final JPanel contenedorCarriles;
    private final JButton botonOtraVez;
    private final java.util.function.Consumer<List<String>> alCompletarCarrera;
    private Timer temporizador;
    private ProgresoCarrera progresoCarrera;
    private int indiceActual;
    private final Map<String, PanelCarrilCarrera> mapaCarriles = new java.util.LinkedHashMap<>();

    public PanelAnimacionCarrera(java.util.function.Consumer<List<String>> alCompletarCarrera, Runnable alIniciarOtraCarrera) {
        this.alCompletarCarrera = alCompletarCarrera;

        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        setBackground(new Color(248, 250, 252));

        JLabel titulo = new JLabel("Animación de la carrera");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));
        add(titulo, BorderLayout.NORTH);

        contenedorCarriles = new JPanel();
        contenedorCarriles.setLayout(new BoxLayout(contenedorCarriles, BoxLayout.Y_AXIS));
        contenedorCarriles.setBackground(new Color(248, 250, 252));
        add(new JScrollPane(contenedorCarriles), BorderLayout.CENTER);

        JPanel pieDePagina = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pieDePagina.setBackground(new Color(248, 250, 252));

        botonOtraVez = new JButton("Iniciar otra carrera");
        botonOtraVez.setBackground(new Color(37, 99, 235));
        botonOtraVez.setForeground(Color.WHITE);
        botonOtraVez.setEnabled(false);
        botonOtraVez.addActionListener(e -> alIniciarOtraCarrera.run());
        pieDePagina.add(botonOtraVez);

        add(pieDePagina, BorderLayout.SOUTH);
    }

    public void iniciarAnimacion(ProgresoCarrera progreso) {
        this.progresoCarrera = progreso;
        contenedorCarriles.removeAll();
        mapaCarriles.clear();

        List<String> jugadores = new ArrayList<>();
        if (!progreso.getMomentos().isEmpty()) {
            jugadores.addAll(progreso.getMomentos().get(0).getProgresoPorJugador().keySet());
        }

        if (jugadores.isEmpty()) {
            repaint();
            return;
        }


        java.util.Map<String, CaballoDTO> mapaCaballos = new java.util.HashMap<>();
        for (CaballoDTO caballo : ControllerCaballo.listarCaballosParaUI()) {
            mapaCaballos.put(caballo.getId(), caballo);
        }


        int[] index = {1};
        jugadores.forEach(nombreJugador -> {
            String caballoId = ControllerJugador.listarJugadoresParaUI().stream()
                    .filter(jugador -> jugador.getNombre().equals(nombreJugador))
                    .map(JugadorDTO::getCaballoId)
                    .findFirst()
                    .orElse(null);

            CaballoDTO caballo = mapaCaballos.get(caballoId);
            String nombreCaballo = (caballo != null) ? caballo.getNombre() : "Desconocido";
            String emojiCaballo = (caballo != null) ? caballo.getEmoji() : "rayo";

            PanelCarrilCarrera carril = new PanelCarrilCarrera(nombreJugador, nombreCaballo, emojiCaballo, index[0]++);
            mapaCarriles.put(nombreJugador, carril);
            contenedorCarriles.add(carril);
            contenedorCarriles.add(Box.createVerticalStrut(10));
        });

        indiceActual = 0;
        botonOtraVez.setEnabled(false);
        revalidate();
        repaint();

        if (temporizador != null && temporizador.isRunning()) {
            temporizador.stop();
        }


        temporizador = new Timer(900, e -> avanzarAnimacion());
        temporizador.start();
    }

    private void avanzarAnimacion() {
        if (progresoCarrera == null || indiceActual >= progresoCarrera.getMomentos().size()) {
            if (temporizador != null) {
                temporizador.stop();
            }
            botonOtraVez.setEnabled(true);
            return;
        }

        MomentoCarrera momento = progresoCarrera.getMomentos().get(indiceActual);
        momento.getProgresoPorJugador().forEach((jugador, porcentaje) -> {
            PanelCarrilCarrera carril = mapaCarriles.get(jugador);
            if (carril != null) {
                carril.actualizarProgreso(porcentaje);
            }
        });

        if (indiceActual == progresoCarrera.getMomentos().size() - 1) {
            List<String> orden = progresoCarrera.getOrdenLlegada();
            ControllerCarrera.asignarPuntaje(orden);

            botonOtraVez.setEnabled(true);
            alCompletarCarrera.accept(orden);
        }
        indiceActual++;
    }
}
