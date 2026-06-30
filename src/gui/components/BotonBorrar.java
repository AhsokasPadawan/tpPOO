package gui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;


public class BotonBorrar extends JButton {

    public BotonBorrar(ActionListener actionListener) {
        super("❌");
        setToolTipText("Borrar jugador");
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(2, 2, 2, 2));


        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                setForeground(Color.RED);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                setForeground(Color.BLACK);
            }
        });

        addActionListener(actionListener);
    }
}
