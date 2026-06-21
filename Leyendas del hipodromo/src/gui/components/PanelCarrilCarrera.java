package gui.components;

import gui.components.EmojiMapper;
import javax.swing.*;
import java.awt.*;


public class PanelCarrilCarrera extends JPanel {
    private final PanelPista panelPista;

    public PanelCarrilCarrera(String nombreJugador, String nombreCaballo, String emojiCaballo, int numeroCarril) {
        setLayout(new BorderLayout(12, 0));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));


        JPanel panelInfo = new JPanel(new GridLayout(2, 1, 2, 2));
        panelInfo.setOpaque(false);
        panelInfo.setPreferredSize(new Dimension(180, 50));

        JLabel lblJugador = new JLabel(nombreJugador);
        lblJugador.setFont(lblJugador.getFont().deriveFont(Font.BOLD, 14f));
        lblJugador.setForeground(new Color(15, 23, 42));

        String emojiStr = EmojiMapper.getEmoji(emojiCaballo);
        JLabel lblCaballoInfo = new JLabel(emojiStr + " " + nombreCaballo);
        lblCaballoInfo.setFont(lblCaballoInfo.getFont().deriveFont(Font.ITALIC, 13f));
        lblCaballoInfo.setForeground(new Color(71, 85, 105));

        panelInfo.add(lblJugador);
        panelInfo.add(lblCaballoInfo);

        add(panelInfo, BorderLayout.WEST);


        panelPista = new PanelPista(numeroCarril);
        add(panelPista, BorderLayout.CENTER);
    }

    public void actualizarProgreso(int porcentaje) {
        panelPista.setPorcentaje(porcentaje);
    }


    private static class PanelPista extends JPanel {
        private final int numeroCarril;
        private int porcentaje = 0;
        private boolean bounce = false;

        public PanelPista(int numeroCarril) {
            this.numeroCarril = numeroCarril;
            setBackground(new Color(241, 245, 249));

            setBorder(BorderFactory.createMatteBorder(3, 0, 3, 0, new Color(120, 53, 4)));
        }

        public void setPorcentaje(int porcentaje) {
            this.porcentaje = porcentaje;
            this.bounce = !this.bounce;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();


            g2.setColor(new Color(234, 179, 8));
            int yCentral = height / 2;
            g2.fillRect(0, yCentral - 1, width, 2);


            int xInicio = 45;
            g2.setColor(new Color(16, 185, 129));
            g2.fillRect(xInicio, 3, 4, height - 6);

            g2.setFont(new Font("SansSerif", Font.BOLD, 9));
            g2.setColor(new Color(4, 120, 87));
            int textWidthInicio = g2.getFontMetrics().stringWidth("INICIO");
            g2.drawString("INICIO", xInicio - textWidthInicio - 8, 13);


            int xMeta = width - 45;
            g2.setColor(new Color(153, 27, 27));
            g2.fillRect(xMeta, 3, 4, height - 6);

            g2.setFont(new Font("SansSerif", Font.BOLD, 9));
            g2.setColor(new Color(153, 27, 27));
            g2.drawString("META", xMeta + 8, 13);


            Font font = new Font("Segoe UI Emoji", Font.PLAIN, 28);
            g2.setFont(font);
            FontMetrics fm = g2.getFontMetrics();
            int horseWidth = fm.stringWidth("🐎");
            int horseHeight = fm.getHeight();
            int ascent = fm.getAscent();

            int xStart = 45;
            int xFinish = width - 45;
            int endX = xFinish;


            int x = xStart + (int) ((endX - xStart) * (porcentaje / 100.0));


            int y = (height - horseHeight) / 2;
            if (bounce && porcentaje < 100) {
                y -= 4;
            }


            java.awt.geom.AffineTransform oldTransform = g2.getTransform();
            g2.translate(x + horseWidth, y);
            g2.scale(-1, 1);
            g2.drawString("🐎", 0, ascent);
            g2.setTransform(oldTransform);


            int xBadge = x + 10;
            int yBadge = y + 10;
            int badgeSize = 14;

            g2.setColor(getCarrilColor(numeroCarril));
            g2.fillOval(xBadge, yBadge, badgeSize, badgeSize);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 9));
            FontMetrics bfm = g2.getFontMetrics();
            String numStr = String.valueOf(numeroCarril);
            int textX = xBadge + (badgeSize - bfm.stringWidth(numStr)) / 2;
            int textY = yBadge + (badgeSize - bfm.getHeight()) / 2 + bfm.getAscent();
            g2.drawString(numStr, textX, textY);
        }

        private Color getCarrilColor(int numero) {
            switch (numero) {
                case 1: return new Color(239, 68, 68);
                case 2: return new Color(59, 130, 246);
                case 3: return new Color(16, 185, 129);
                case 4: return new Color(139, 92, 246);
                case 5: return new Color(245, 158, 11);
                case 6: return new Color(236, 72, 153);
                case 7: return new Color(20, 184, 166);
                default: return new Color(100, 116, 139);
            }
        }
    }
}
