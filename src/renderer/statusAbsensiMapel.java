/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package renderer;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
/**
 *
 * @author Acer
 */
public class statusAbsensiMapel extends AbstractCellEditor
        implements TableCellRenderer, TableCellEditor{
    
    // warna tombol tidak terpilih
    private static final Color ABU_LATAR = new Color(0xF3F4F6);
    private static final Color ABU_HOVER = new Color(0xE5E7EB);
    private static final Color ABU_GARIS = new Color(0xD1D5DB);
    private static final Color TEKS = new Color(0x111827);

    private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
    private final JButton[] tombol = new JButton[statusAbsensi.values().length];
    private final String[] gayaAktif = new String[statusAbsensi.values().length];
    private final String gayaNonaktif = gaya(ABU_LATAR, TEKS, ABU_GARIS, ABU_HOVER);
    private statusAbsensi nilai = statusAbsensi.HADIR;

    public statusAbsensiMapel() {
        panel.setOpaque(true);
        panel.setBackground(Color.WHITE);

        for (statusAbsensi s : statusAbsensi.values()) {
            gayaAktif[s.ordinal()] = gaya(s.latar, s.huruf, s.latar, s.latar);

            JButton b = new JButton(s.label);
            b.setFont(new Font("Poppins", Font.PLAIN, 13));
            b.setPreferredSize(new Dimension(75, 30));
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

    private static String hex(Color c) {
        return String.format("#%06X", c.getRGB() & 0xFFFFFF);
    }

    private static String gaya(Color latar, Color huruf, Color garis, Color hover) {
        return "arc: 12; borderWidth: 1; focusWidth: 0; innerFocusWidth: 0; "
                + "background: " + hex(latar) + "; foreground: " + hex(huruf) + "; "
                + "borderColor: " + hex(garis) + "; "
                + "hoverBackground: " + hex(hover) + "; pressedBackground: " + hex(hover);
    }

    private void tampil(statusAbsensi dipilih) {
        for (statusAbsensi s : statusAbsensi.values()) {
            tombol[s.ordinal()].putClientProperty("FlatLaf.style",
                    s == dipilih ? gayaAktif[s.ordinal()] : gayaNonaktif);
        }
    }

    private statusAbsensi baca(Object v) {
        return (v instanceof statusAbsensi) ? (statusAbsensi) v : statusAbsensi.HADIR;
    }

    @Override
    public Component getTableCellRendererComponent(JTable t, Object v,
            boolean sel, boolean foc, int r, int c) {
        tampil(baca(v));
        return panel;
    }

    @Override
    public Component getTableCellEditorComponent(JTable t, Object v,
            boolean sel, int r, int c) {
        nilai = baca(v);
        tampil(nilai);
        return panel;
    }

    @Override
    public Object getCellEditorValue() {
        return nilai;
    }
    
}
