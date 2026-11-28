/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package renderer;

import com.formdev.flatlaf.ui.FlatLineBorder;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
/**
 *
 * @author Acer
 */
public class statusAbsensiCell extends AbstractCellEditor
      implements TableCellRenderer, TableCellEditor{
    
    private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 9));
    private final JButton[] tombol = new JButton[statusAbsensi.values().length];
    private statusAbsensi nilai = statusAbsensi.HADIR;

    public statusAbsensiCell() {
        panel.setOpaque(true);
        for (statusAbsensi s : statusAbsensi.values()) {
            JButton b = new JButton(s.label);
            b.setFont(new Font("Poppins", Font.PLAIN, 13));
            b.setPreferredSize(new Dimension(65, 32));
            b.setFocusPainted(false);
            b.addActionListener(e -> {
                nilai = s;
                tampil(s);
                fireEditingStopped();      
            });
            tombol[s.ordinal()] = b;
            panel.add(b);
        }
    }

    private void tampil(statusAbsensi dipilih) {
        for (statusAbsensi s : statusAbsensi.values()) {
            JButton b = tombol[s.ordinal()];
            boolean aktif = (s == dipilih);
            b.setBackground(aktif ? s.latar : Color.WHITE);
            b.setForeground(aktif ? s.huruf : new Color(0x111827));
            b.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1),
                    aktif ? s.huruf : new Color(0xD1D5DB), 1, 10));
        }
    }

    private statusAbsensi baca(Object v) {
        return (v instanceof statusAbsensi) ? (statusAbsensi) v : statusAbsensi.HADIR;
    }

    @Override
    public Component getTableCellRendererComponent(JTable t, Object v,
            boolean sel, boolean foc, int r, int c) {
        panel.setBackground(sel ? t.getSelectionBackground() : Color.WHITE);
        tampil(baca(v));
        return panel;
    }

    @Override
    public Component getTableCellEditorComponent(JTable t, Object v,
            boolean sel, int r, int c) {
        nilai = baca(v);
        panel.setBackground(Color.WHITE);
        tampil(nilai);
        return panel;
    }

    @Override
    public Object getCellEditorValue() {
        return nilai;
    }
}
