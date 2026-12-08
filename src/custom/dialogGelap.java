/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package custom;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;

/**
 *
 * @author ASUS
 */
public class dialogGelap extends JPanel{
    
    public dialogGelap() {
        setOpaque(false);   // wajib, supaya isi frame di belakangnya tetap terlihat
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(new Color(0, 0, 0, 120));   // hitam, alpha 120 dari 255
        g.fillRect(0, 0, getWidth(), getHeight());
    }
    
    public static void tampilkanDialog(Component asal, JDialog dialog) {
        JRootPane root = SwingUtilities.getRootPane(asal);
        dialogGelap dim = new dialogGelap();
        root.setGlassPane(dim);
        dim.setVisible(true);
        try {
            dialog.setLocationRelativeTo(SwingUtilities.getWindowAncestor(asal));
            dialog.setVisible(true);
        } finally {
            dim.setVisible(false);
        }
    }
    
}
