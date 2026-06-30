package gui.views;

import dto.CaballoDTO;
import dto.JugadorDTO;
import controllers.ControllerCaballo;
import controllers.ControllerJugador;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

public class PanelPuntajes extends JPanel {
    private final DefaultTableModel modeloTabla;
    private final CardLayout cardLayoutMain;
    private final JPanel panelContenido;
    private final JPanel panelBanner;

    public PanelPuntajes() {
        cardLayoutMain = new CardLayout();
        setLayout(cardLayoutMain);
        setBackground(new Color(248, 250, 252));

        panelContenido = new JPanel(new BorderLayout(12, 12));
        panelContenido.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panelContenido.setBackground(new Color(248, 250, 252));

        JLabel titulo = new JLabel("Puntajes de los jugadores");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));
        panelContenido.add(titulo, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(new Object[]{"Jugador", "Caballo", "Puntaje"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        JTable tabla = new JTable(modeloTabla);
        tabla.setFillsViewportHeight(true);
        panelContenido.add(new JScrollPane(tabla), BorderLayout.CENTER);

        panelBanner = new JPanel(new GridBagLayout());
        panelBanner.setBackground(new Color(248, 250, 252));
        
        JLabel labelBanner = new JLabel("Aun no se ha corrido ninguna carrera. Despues de correr la carrera podra visualizar los puntajes aqui.", SwingConstants.CENTER);
        labelBanner.setFont(new Font("SansSerif", Font.PLAIN, 15));
        labelBanner.setForeground(new Color(100, 116, 139));
        panelBanner.add(labelBanner);

        add(panelContenido, "CONTENIDO");
        add(panelBanner, "BANNER");

        actualizarPuntajes();
    }

    public void actualizarPuntajes() {
        if (controllers.ControllerCarrera.obtenerHistorialPartidas().isEmpty()) {
            cardLayoutMain.show(this, "BANNER");
            return;
        }
        cardLayoutMain.show(this, "CONTENIDO");

        modeloTabla.setRowCount(0);

        Map<String, String> mapaCaballos = new HashMap<>();
        for (CaballoDTO caballo : ControllerCaballo.listarCaballosParaUI()) {
            mapaCaballos.put(caballo.getId(), gui.components.EmojiMapper.getEmoji(caballo.getEmoji()) + " " + caballo.getNombre());
        }

        ControllerJugador.listarJugadoresParaUI().stream()
                .sorted(Comparator.comparingInt(JugadorDTO::getPuntaje).reversed())
                .forEach(jugador -> {
                    String nombreCaballo = mapaCaballos.getOrDefault(jugador.getCaballoId(), "Desconocido");

                    modeloTabla.addRow(new Object[]{
                            jugador.getNombre(),
                            nombreCaballo,
                            jugador.getPuntaje()
                    });
                });
    }
}
