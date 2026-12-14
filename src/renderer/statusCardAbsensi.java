/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package renderer;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
/**
 *
 * @author Acer
 */
public class statusCardAbsensi extends JLabel{
       private static final Color SELESAI_LATAR = new Color(0xDCFCE7);
    private static final Color SELESAI_HURUF = new Color(0x16A34A);
    private static final Color BELUM_LATAR = new Color(0xFFEDD5);
    private static final Color BELUM_HURUF = new Color(0xEA580C);

    private Color latar = Color.LIGHT_GRAY;

    public statusCardAbsensi() {
        setOpaque(false);
        setHorizontalAlignment(CENTER);
        setFont(new Font("Poppins Medium", Font.PLAIN, 12));
        setBorder(BorderFactory.createEmptyBorder(3, 12, 3, 12));
    }
//
    public void tampil(boolean sudahDiabsen) {
        if (sudahDiabsen) {
            atur("Selesai", SELESAI_LATAR, SELESAI_HURUF);
        } else {
            atur("Belum diabsen", BELUM_LATAR, BELUM_HURUF);
        }
    }

//
    public void atur(String teks, Color latar, Color huruf) {
        setText(teks);
        setForeground(huruf);
        this.latar = latar;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(latar);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }
}
