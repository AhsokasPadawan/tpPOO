package gui.views;

import gui.AppFrame;
import dto.CaballoDTO;
import dto.JugadorDTO;
import controllers.ControllerCaballo;
import controllers.ControllerJugador;
import gui.components.EmojiMapper;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class PanelPodio extends JPanel {
    private final AppFrame ventanaPrincipal;
    private final JPanel contenedorPodio;

    public PanelPodio(AppFrame ventanaPrincipal) {
        this.ventanaPrincipal = ventanaPrincipal;
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setBackground(new Color(248, 250, 252));

        JLabel titulo = new JLabel("🏆 Podio de Ganadores", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 28f));
        titulo.setForeground(new Color(15, 23, 42));
        add(titulo, BorderLayout.NORTH);

        contenedorPodio = new JPanel(new GridBagLayout());
        contenedorPodio.setOpaque(false);
        add(contenedorPodio, BorderLayout.CENTER);

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panelAcciones.setOpaque(false);

        JButton botonPuntajes = new JButton("Ver Tabla de Puntajes");
        botonPuntajes.setBackground(new Color(37, 99, 235));
        botonPuntajes.setForeground(Color.WHITE);
        botonPuntajes.setFont(botonPuntajes.getFont().deriveFont(Font.BOLD, 14f));
        botonPuntajes.setFocusPainted(false);
        botonPuntajes.setPreferredSize(new Dimension(200, 40));
        botonPuntajes.addActionListener(e -> ventanaPrincipal.mostrarPanel(AppFrame.PUNTAJES));
        panelAcciones.add(botonPuntajes);

        JButton botonNuevaCarrera = new JButton("Nueva Carrera");
        botonNuevaCarrera.setBackground(new Color(16, 185, 129));
        botonNuevaCarrera.setForeground(Color.WHITE);
        botonNuevaCarrera.setFont(botonNuevaCarrera.getFont().deriveFont(Font.BOLD, 14f));
        botonNuevaCarrera.setFocusPainted(false);
        botonNuevaCarrera.setPreferredSize(new Dimension(200, 40));
        botonNuevaCarrera.addActionListener(e -> ventanaPrincipal.mostrarPanel(AppFrame.CONFIGURACION_CARRERA));
        panelAcciones.add(botonNuevaCarrera);

        add(panelAcciones, BorderLayout.SOUTH);
    }

    public void cargarPodio(List<String> ordenLlegada) {
        contenedorPodio.removeAll();


        Map<String, CaballoDTO> mapaCaballos = new HashMap<>();
        for (CaballoDTO c : ControllerCaballo.listarCaballosParaUI()) {
            mapaCaballos.put(c.getId(), c);
        }


        Map<String, JugadorDTO> mapaJugadores = new HashMap<>();
        for (JugadorDTO j : ControllerJugador.listarJugadoresParaUI()) {
            mapaJugadores.put(j.getNombre(), j);
        }

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(16, 16, 16, 16);
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1.0;


        int lugares = Math.min(3, ordenLlegada.size());


        Color colorOro = new Color(254, 243, 199);
        Color colorOroBorde = new Color(245, 158, 11);
        Color colorPlata = new Color(241, 245, 249);
        Color colorPlataBorde = new Color(148, 163, 184);
        Color colorBronce = new Color(255, 237, 213);
        Color colorBronceBorde = new Color(217, 119, 6);





        for (int posicionRelativa = 0; posicionRelativa < lugares; posicionRelativa++) {
            int puesto;
            int gridX;

            if (lugares == 1) {
                puesto = 0;
                gridX = 1;
            } else if (lugares == 2) {
                if (posicionRelativa == 0) {
                    puesto = 1;
                    gridX = 0;
                } else {
                    puesto = 0;
                    gridX = 1;
                }
            } else {
                if (posicionRelativa == 0) {
                    puesto = 1;
                    gridX = 0;
                } else if (posicionRelativa == 1) {
                    puesto = 0;
                    gridX = 1;
                } else {
                    puesto = 2;
                    gridX = 2;
                }
            }

            String nombreJugador = ordenLlegada.get(puesto);
            JugadorDTO jugador = mapaJugadores.get(nombreJugador);
            String nombreCaballo = "Desconocido";
            String emojiStr = "🐎";

            if (jugador != null) {
                CaballoDTO caballo = mapaCaballos.get(jugador.getCaballoId());
                if (caballo != null) {
                    nombreCaballo = caballo.getNombre();
                    emojiStr = EmojiMapper.getEmoji(caballo.getEmoji());
                }
            }


            JPanel tarjeta = new JPanel(new BorderLayout(8, 8));
            tarjeta.setPreferredSize(new Dimension(200, puesto == 0 ? 240 : 200));

            Color bg, border;
            String corona, tituloPuesto;

            if (puesto == 0) {
                bg = colorOro;
                border = colorOroBorde;
                corona = "👑";
                tituloPuesto = "1º PUESTO";
                tarjeta.setFont(tarjeta.getFont().deriveFont(Font.BOLD));
            } else if (puesto == 1) {
                bg = colorPlata;
                border = colorPlataBorde;
                corona = "🥈";
                tituloPuesto = "2º PUESTO";
            } else {
                bg = colorBronce;
                border = colorBronceBorde;
                corona = "🥉";
                tituloPuesto = "3º PUESTO";
            }

            tarjeta.setBackground(bg);
            tarjeta.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(border, puesto == 0 ? 3 : 2, true),
                    BorderFactory.createEmptyBorder(16, 16, 16, 16)
            ));

            JLabel lblPuesto = new JLabel(tituloPuesto, SwingConstants.CENTER);
            lblPuesto.setFont(lblPuesto.getFont().deriveFont(Font.BOLD, puesto == 0 ? 16f : 14f));
            lblPuesto.setForeground(border);
            tarjeta.add(lblPuesto, BorderLayout.NORTH);

            JPanel panelCentro = new JPanel(new GridLayout(3, 1, 4, 4));
            panelCentro.setOpaque(false);

            JLabel lblCorona = new JLabel(corona, SwingConstants.CENTER);
            lblCorona.setFont(lblCorona.getFont().deriveFont(puesto == 0 ? 48f : 36f));
            panelCentro.add(lblCorona);

            JLabel lblJugador = new JLabel(nombreJugador, SwingConstants.CENTER);
            lblJugador.setFont(lblJugador.getFont().deriveFont(Font.BOLD, puesto == 0 ? 18f : 15f));
            lblJugador.setForeground(new Color(15, 23, 42));
            panelCentro.add(lblJugador);

            JLabel lblCaballo = new JLabel(emojiStr + " " + nombreCaballo, SwingConstants.CENTER);
            lblCaballo.setFont(lblCaballo.getFont().deriveFont(Font.ITALIC, puesto == 0 ? 14f : 13f));
            lblCaballo.setForeground(new Color(71, 85, 105));
            panelCentro.add(lblCaballo);

            tarjeta.add(panelCentro, BorderLayout.CENTER);

            c.gridx = gridX;
            c.gridy = 0;
            c.weightx = 1.0;
            contenedorPodio.add(tarjeta, c);
        }


        if (ordenLlegada.size() > 3) {
            JPanel panelRestantes = new JPanel();
            panelRestantes.setLayout(new BoxLayout(panelRestantes, BoxLayout.Y_AXIS));
            panelRestantes.setOpaque(false);
            panelRestantes.setBorder(BorderFactory.createTitledBorder("Otros competidores"));

            for (int i = 3; i < ordenLlegada.size(); i++) {
                String nombreJugador = ordenLlegada.get(i);
                JugadorDTO jugador = mapaJugadores.get(nombreJugador);
                String nombreCaballo = "Desconocido";
                String emojiStr = "🐎";

                if (jugador != null) {
                    CaballoDTO caballo = mapaCaballos.get(jugador.getCaballoId());
                    if (caballo != null) {
                        nombreCaballo = caballo.getNombre();
                        emojiStr = EmojiMapper.getEmoji(caballo.getEmoji());
                    }
                }

                JLabel lblResto = new JLabel((i + 1) + "º Lugar: " + nombreJugador + " con " + emojiStr + " " + nombreCaballo);
                lblResto.setFont(lblResto.getFont().deriveFont(13f));
                lblResto.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
                panelRestantes.add(lblResto);
            }

            GridBagConstraints cResto = new GridBagConstraints();
            cResto.gridx = 0;
            cResto.gridy = 1;
            cResto.gridwidth = 3;
            cResto.fill = GridBagConstraints.HORIZONTAL;
            cResto.insets = new Insets(16, 16, 16, 16);
            contenedorPodio.add(panelRestantes, cResto);
        }

        contenedorPodio.revalidate();
        contenedorPodio.repaint();
    }
}
