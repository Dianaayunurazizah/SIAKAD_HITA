/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package renderer;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.TableCellRenderer;
/**
 *
 * @author Acer
 */
public class statusAbsensiRenderer extends JPanel implements TableCellRenderer{
        // label bulat berwarna; latar digambar sendiri supaya sudutnya membulat
    private final JLabel label = new JLabel("", SwingConstants.CENTER) {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    };

    public statusAbsensiRenderer() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 0, 10));
        setOpaque(true);
        label.setOpaque(false);
        label.setFont(new Font("Poppins", Font.PLAIN, 13));
        label.setPreferredSize(new Dimension(80, 32));
        add(label);
    }

    @Override
    public Component getTableCellRendererComponent(JTable t, Object v,
            boolean sel, boolean foc, int r, int c) {
        setBackground(sel ? t.getSelectionBackground() : Color.WHITE);

        String teks = v == null ? "" : v.toString();
        label.setText(teks);

        try {
            statusAbsensi s = statusAbsensi.valueOf(teks.trim().toUpperCase());
            label.setBackground(s.latar);
            label.setForeground(s.huruf);
        } catch (IllegalArgumentException e) {
            // teks di luar empat status: tampil abu-abu
            label.setBackground(new Color(0xF3F4F6));
            label.setForeground(new Color(0x6B7280));
        }
        return this;
    }
}
