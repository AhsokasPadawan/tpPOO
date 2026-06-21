package gui.views;

import controllers.CarreraPasoListener;
import gui.components.PanelCarrilCarrera;
import controllers.ControllerCarrera;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class PanelAnimacionCarrera extends JPanel {
    private final JPanel contenedorCarriles;
    private final JButton botonOtraVez;
    private final java.util.function.Consumer<List<String>> alCompletarCarrera;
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

    public void prepararEIniciarCarrera(List<models.Jugador> jugadores, String nombreCarrera, double distanciaMeta) {
        contenedorCarriles.removeAll();
        mapaCarriles.clear();

        if (jugadores.isEmpty()) {
            repaint();
            return;
        }

        int[] index = {1};
        jugadores.forEach(jugador -> {
            String nombreJugador = jugador.getNombre();
            String nombreCaballo = jugador.getCaballo() != null ? jugador.getCaballo().getNombre() : "Desconocido";
            String emojiCaballo = jugador.getCaballo() != null ? jugador.getCaballo().getEmoji() : "rayo";

            PanelCarrilCarrera carril = new PanelCarrilCarrera(nombreJugador, nombreCaballo, emojiCaballo, index[0]++);
            mapaCarriles.put(nombreJugador, carril);
            contenedorCarriles.add(carril);
            contenedorCarriles.add(Box.createVerticalStrut(10));
        });

        botonOtraVez.setEnabled(false);
        revalidate();
        repaint();

        // Llamamos al Controller pasándole nuestra interfaz anónima para escuchar en tiempo real
        ControllerCarrera.simularCarreraTiempoReal(jugadores, nombreCarrera, distanciaMeta, new CarreraPasoListener() {
            @Override
            public void onPasoCalculado(Map<String, Integer> progresoPorJugador) {
                // Actualizamos los carriles ni bien llega la info nueva
                progresoPorJugador.forEach((jugadorStr, porcentaje) -> {
                    PanelCarrilCarrera carril = mapaCarriles.get(jugadorStr);
                    if (carril != null) {
                        carril.actualizarProgreso(porcentaje);
                    }
                });
            }

            @Override
            public void onCarreraTerminada(List<String> ordenLlegada) {
                ControllerCarrera.asignarPuntaje(ordenLlegada);
                botonOtraVez.setEnabled(true);
                alCompletarCarrera.accept(ordenLlegada);
            }
        });
    }
}