package gui.views;

import gui.AppFrame;
import controllers.ControllerCarrera;
import models.Partida;
import models.ResultadoPartida;
import gui.components.EmojiMapper;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;


public class PanelPartidas extends JPanel {
    private final AppFrame ventanaPrincipal;
    private final JList<Partida> listaPartidas;
    private final DefaultListModel<Partida> modeloLista;
    private final JPanel panelDetalleContenedor;
    private final CardLayout cardLayout;
    
    private final JPanel panelDetalleContenido;

    private final CardLayout cardLayoutMain;
    private final JPanel panelContenido;
    private final JPanel panelBanner;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public PanelPartidas(AppFrame ventanaPrincipal) {
        this.ventanaPrincipal = ventanaPrincipal;
        
        cardLayoutMain = new CardLayout();
        setLayout(cardLayoutMain);
        setBackground(new Color(248, 250, 252));

        panelContenido = new JPanel(new BorderLayout());
        panelContenido.setBackground(new Color(248, 250, 252));

        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(new Color(37, 99, 235));
        panelHeader.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        
        JLabel titulo = new JLabel("Historial de Partidas Disputadas");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));
        panelHeader.add(titulo, BorderLayout.WEST);
        panelContenido.add(panelHeader, BorderLayout.NORTH);

        modeloLista = new DefaultListModel<>();
        listaPartidas = new JList<>(modeloLista);
        listaPartidas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaPartidas.setBackground(Color.WHITE);
        listaPartidas.setFont(listaPartidas.getFont().deriveFont(13f));
        listaPartidas.setCellRenderer(new PartidaCellRenderer());
        
        listaPartidas.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarDetallePartida(listaPartidas.getSelectedValue());
            }
        });

        JScrollPane scrollLista = new JScrollPane(listaPartidas);
        scrollLista.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(203, 213, 225)));
        scrollLista.setPreferredSize(new Dimension(280, 0));

        cardLayout = new CardLayout();
        panelDetalleContenedor = new JPanel(cardLayout);
        panelDetalleContenedor.setBackground(new Color(248, 250, 252));

        JPanel panelVacio = new JPanel(new GridBagLayout());
        panelVacio.setBackground(new Color(248, 250, 252));
        JLabel labelVacio = new JLabel("Selecciona una carrera del historial", SwingConstants.CENTER);
        labelVacio.setFont(labelVacio.getFont().deriveFont(Font.ITALIC, 16f));
        labelVacio.setForeground(new Color(100, 116, 139));
        panelVacio.add(labelVacio);
        panelDetalleContenedor.add(panelVacio, "VACIO");

        panelDetalleContenido = new JPanel(new BorderLayout(16, 16));
        panelDetalleContenido.setBackground(new Color(248, 250, 252));
        panelDetalleContenido.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        
        JScrollPane scrollDetalle = new JScrollPane(panelDetalleContenido);
        scrollDetalle.setBorder(BorderFactory.createEmptyBorder());
        scrollDetalle.setBackground(new Color(248, 250, 252));
        scrollDetalle.getVerticalScrollBar().setUnitIncrement(16);
        panelDetalleContenedor.add(scrollDetalle, "DETALLE");

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollLista, panelDetalleContenedor);
        splitPane.setDividerLocation(300);
        splitPane.setBorder(BorderFactory.createEmptyBorder());
        splitPane.setDividerSize(5);
        panelContenido.add(splitPane, BorderLayout.CENTER);

        panelBanner = new JPanel(new GridBagLayout());
        panelBanner.setBackground(new Color(248, 250, 252));
        
        JLabel labelBanner = new JLabel("Aun no se ha corrido ninguna carrera. Despues de correr la carrera podra visualizar las carreras aqui.", SwingConstants.CENTER);
        labelBanner.setFont(new Font("SansSerif", Font.PLAIN, 15));
        labelBanner.setForeground(new Color(100, 116, 139));
        panelBanner.add(labelBanner);

        add(panelContenido, "CONTENIDO");
        add(panelBanner, "BANNER");

        cardLayout.show(panelDetalleContenedor, "VACIO");
    }

    public void actualizarListaPartidas() {
        modeloLista.clear();
        try {
            List<Partida> partidas = ControllerCarrera.obtenerHistorialPartidas();
            if (partidas.isEmpty()) {
                cardLayoutMain.show(this, "BANNER");
                return;
            }
            cardLayoutMain.show(this, "CONTENIDO");

            for (Partida p : partidas) {
                modeloLista.addElement(p);
            }
        } catch (Exception e) {
            System.err.println("Error al cargar el historial de partidas: " + e.getMessage());
        }
        listaPartidas.clearSelection();
        cardLayout.show(panelDetalleContenedor, "VACIO");
    }

    private void mostrarDetallePartida(Partida partida) {
        if (partida == null) {
            cardLayout.show(panelDetalleContenedor, "VACIO");
            return;
        }

        panelDetalleContenido.removeAll();


        JPanel panelHeaderDetalle = new JPanel(new BorderLayout(8, 4));
        panelHeaderDetalle.setOpaque(false);

        JLabel lblTitulo = new JLabel("🏁 " + partida.getNombre());
        lblTitulo.setFont(lblTitulo.getFont().deriveFont(Font.BOLD, 22f));
        lblTitulo.setForeground(new Color(15, 23, 42));
        panelHeaderDetalle.add(lblTitulo, BorderLayout.NORTH);

        JLabel lblMeta = new JLabel("Meta: " + (int)partida.getDistancia() + " metros  •  Fecha: " + partida.getFecha().format(FORMATTER));
        lblMeta.setFont(lblMeta.getFont().deriveFont(13f));
        lblMeta.setForeground(new Color(71, 85, 105));
        panelHeaderDetalle.add(lblMeta, BorderLayout.CENTER);

        panelDetalleContenido.add(panelHeaderDetalle, BorderLayout.NORTH);


        JPanel contenedorPodio = new JPanel(new GridBagLayout());
        contenedorPodio.setOpaque(false);
        panelDetalleContenido.add(contenedorPodio, BorderLayout.CENTER);

        List<ResultadoPartida> resultados = partida.getResultados();
        resultados.sort(Comparator.comparingInt(ResultadoPartida::getPuesto));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(16, 16, 16, 16);
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1.0;

        int lugares = Math.min(3, resultados.size());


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

            ResultadoPartida resultado = resultados.get(puesto);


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

            JLabel lblJugador = new JLabel(resultado.getNombreJugador(), SwingConstants.CENTER);
            lblJugador.setFont(lblJugador.getFont().deriveFont(Font.BOLD, puesto == 0 ? 18f : 15f));
            lblJugador.setForeground(new Color(15, 23, 42));
            panelCentro.add(lblJugador);

            String emojiStr = EmojiMapper.getEmoji(resultado.getEmojiCaballo());
            JLabel lblCaballo = new JLabel(emojiStr + " " + resultado.getNombreCaballo(), SwingConstants.CENTER);
            lblCaballo.setFont(lblCaballo.getFont().deriveFont(Font.ITALIC, puesto == 0 ? 14f : 13f));
            lblCaballo.setForeground(new Color(71, 85, 105));
            panelCentro.add(lblCaballo);

            tarjeta.add(panelCentro, BorderLayout.CENTER);

            c.gridx = gridX;
            c.gridy = 0;
            c.weightx = 1.0;
            contenedorPodio.add(tarjeta, c);
        }


        if (resultados.size() > 3) {
            JPanel panelRestantes = new JPanel();
            panelRestantes.setLayout(new BoxLayout(panelRestantes, BoxLayout.Y_AXIS));
            panelRestantes.setOpaque(false);
            panelRestantes.setBorder(BorderFactory.createTitledBorder("Otros competidores"));

            for (int i = 3; i < resultados.size(); i++) {
                ResultadoPartida r = resultados.get(i);
                String emojiStr = EmojiMapper.getEmoji(r.getEmojiCaballo());

                JLabel lblResto = new JLabel((i + 1) + "º Lugar: " + r.getNombreJugador() + " con " + emojiStr + " " + r.getNombreCaballo() + " (" + r.getPuntosObtenidos() + " pts)");
                lblResto.setFont(lblResto.getFont().deriveFont(13f));
                lblResto.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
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

        panelDetalleContenido.revalidate();
        panelDetalleContenido.repaint();
        cardLayout.show(panelDetalleContenedor, "DETALLE");
    }


    private static class PartidaCellRenderer extends DefaultListCellRenderer {
        private static final DateTimeFormatter CELL_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            JPanel panel = new JPanel(new BorderLayout(8, 4));
            panel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

            if (isSelected) {
                panel.setBackground(new Color(239, 246, 255));
                panel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(59, 130, 246), 1),
                        BorderFactory.createEmptyBorder(9, 11, 9, 11)
                ));
            } else {
                panel.setBackground(Color.WHITE);
                panel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(241, 245, 249)),
                        BorderFactory.createEmptyBorder(10, 12, 9, 12)
                ));
            }

            if (value instanceof Partida) {
                Partida p = (Partida) value;

                JLabel lblNombre = new JLabel("🏁 " + p.getNombre());
                lblNombre.setFont(lblNombre.getFont().deriveFont(Font.BOLD, 13f));
                lblNombre.setForeground(new Color(15, 23, 42));
                panel.add(lblNombre, BorderLayout.NORTH);

                JLabel lblSub = new JLabel(p.getFecha().format(CELL_FORMATTER) + "  •  " + (int)p.getDistancia() + "m");
                lblSub.setFont(lblSub.getFont().deriveFont(11f));
                lblSub.setForeground(new Color(100, 116, 139));
                panel.add(lblSub, BorderLayout.SOUTH);
            }

            return panel;
        }
    }
}
