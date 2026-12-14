/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package custom;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

/**
 *
 * @author ASUS
 */
public class WrapLayout extends FlowLayout {

    public WrapLayout() {
        super();
    }

    public WrapLayout(int align) {
        super(align);
    }

    public WrapLayout(int align, int hgap, int vgap) {
        super(align, hgap, vgap);
    }

    // Susun komponen per baris, lalu lebarkan komponen supaya satu baris terisi penuh
    @Override
    public void layoutContainer(Container target) {
        synchronized (target.getTreeLock()) {
            Insets insets = target.getInsets();
            int hgap = getHgap();
            int vgap = getVgap();
            int lebarTersedia = Math.max(1,
                    target.getWidth() - insets.left - insets.right - (hgap * 2));

            // 1. Kelompokkan komponen ke baris berdasarkan preferred width
            List<List<Component>> baris = new ArrayList<>();
            List<Component> barisIni = new ArrayList<>();
            int lebarBaris = 0;
            for (Component c : target.getComponents()) {
                if (!c.isVisible()) {
                    continue;
                }
                int lebarC = c.getPreferredSize().width;
                int tambah = lebarC + (barisIni.isEmpty() ? 0 : hgap);
                if (!barisIni.isEmpty() && lebarBaris + tambah > lebarTersedia) {
                    baris.add(barisIni);
                    barisIni = new ArrayList<>();
                    lebarBaris = 0;
                    tambah = lebarC;
                }
                barisIni.add(c);
                lebarBaris += tambah;
            }
            if (!barisIni.isEmpty()) {
                baris.add(barisIni);
            }

            // 2. Jumlah kolom = baris terpanjang, supaya baris terakhir yang tidak penuh
            //    tetap selebar baris lainnya (card tidak melar sendirian)
            int kolom = 0;
            for (List<Component> b : baris) {
                kolom = Math.max(kolom, b.size());
            }
            if (kolom == 0) {
                return;
            }

            int totalLebar = Math.max(kolom, lebarTersedia - hgap * (kolom - 1));
            int lebarDasar = totalLebar / kolom;
            int sisa = totalLebar % kolom;

            // 3. Tempatkan: lebar dibagi rata, tinggi = preferred height tertinggi di baris itu
            int y = insets.top + vgap;
            for (List<Component> b : baris) {
                int tinggiBaris = 0;
                for (Component c : b) {
                    tinggiBaris = Math.max(tinggiBaris, c.getPreferredSize().height);
                }
                int x = insets.left + hgap;
                for (int i = 0; i < b.size(); i++) {
                    int lebar = lebarDasar + (i < sisa ? 1 : 0);
                    b.get(i).setBounds(x, y, lebar, tinggiBaris);
                    x += lebar + hgap;
                }
                y += tinggiBaris + vgap;
            }
        }
    }

    @Override
    public Dimension preferredLayoutSize(Container target) {
        return layoutSize(target, true);
    }

    @Override
    public Dimension minimumLayoutSize(Container target) {
        Dimension minimum = layoutSize(target, false);
        minimum.width -= (getHgap() + 1);
        return minimum;
    }

    private Dimension layoutSize(Container target, boolean preferred) {
        synchronized (target.getTreeLock()) {
            // Lebar acuan: kalau lebar target masih 0 (belum pernah ditata), pakai lebar induknya
            Container container = target;
            while (container.getSize().width == 0 && container.getParent() != null) {
                container = container.getParent();
            }
            int targetWidth = container.getSize().width;
            if (targetWidth == 0) {
                targetWidth = Integer.MAX_VALUE;
            }

            int hgap = getHgap();
            int vgap = getVgap();
            Insets insets = target.getInsets();
            int insetDanGap = insets.left + insets.right + (hgap * 2);
            int maxWidth = targetWidth - insetDanGap;

            Dimension dim = new Dimension(0, 0);
            int rowWidth = 0;
            int rowHeight = 0;

            for (Component m : target.getComponents()) {
                if (!m.isVisible()) {
                    continue;
                }
                Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();

                // Sama persis dengan aturan di layoutContainer: gap ikut dihitung
                int tambah = d.width + (rowWidth == 0 ? 0 : hgap);
                if (rowWidth != 0 && rowWidth + tambah > maxWidth) {
                    addRow(dim, rowWidth, rowHeight);
                    rowWidth = 0;
                    rowHeight = 0;
                    tambah = d.width;
                }
                rowWidth += tambah;
                rowHeight = Math.max(rowHeight, d.height);
            }
            addRow(dim, rowWidth, rowHeight);

            dim.width += insetDanGap;
            dim.height += insets.top + insets.bottom + vgap * 2;

            // Di dalam scroll pane, buat preferred width sedikit lebih kecil supaya panel bisa menyusut
            Container scrollPane = SwingUtilities.getAncestorOfClass(JScrollPane.class, target);
            if (scrollPane != null && target.isValid()) {
                dim.width -= (hgap + 1);
            }
            return dim;
        }
    }

    private void addRow(Dimension dim, int rowWidth, int rowHeight) {
        dim.width = Math.max(dim.width, rowWidth);
        if (dim.height > 0) {
            dim.height += getVgap();
        }
        dim.height += rowHeight;
    }
}
