/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package renderer;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
/**
 *
 * @author Acer
 */
public class KeteranganRenderer extends DefaultTableCellRenderer{
    private final int kolomStatus;

    // Default: kolom status ada di index 1
    public KeteranganRenderer() {
        this(1);
    }

    // Bisa dipakai fleksibel kalau kolom status bukan di index 1
    public KeteranganRenderer(int kolomStatus) {
        this.kolomStatus = kolomStatus;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {

        // hasFocus = false supaya tidak ada garis hitam tipis di tepi sel
        JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                table, value, isSelected, false, row, column);

        lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        lbl.setOpaque(true);
        lbl.setBackground(Color.WHITE);

        Object statusObj = table.getValueAt(row, kolomStatus);
        String status = statusObj == null ? "" : statusObj.toString().trim();
        String ket = value == null ? "" : value.toString().trim();

        boolean bisaIsi = status.equalsIgnoreCase("IZIN") || status.equalsIgnoreCase("SAKIT");

        if (bisaIsi && ket.isEmpty()) {
            lbl.setText("Isi keterangan");
            lbl.setForeground(new Color(160, 160, 160));
            lbl.setFont(new Font("Poppins", Font.ITALIC, 14));
        } else {
            lbl.setText(ket);
            lbl.setForeground(new Color(40, 40, 40));
            lbl.setFont(new Font("Poppins", Font.PLAIN, 14));
        }

        return lbl;
    }
}
