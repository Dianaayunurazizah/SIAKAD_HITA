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

    // Jumlah kolom yang muat di lebar tersedia, berdasarkan lebar card (bukan jumlah card)
    private int jumlahKolom(int lebarTersedia, int lebarCard) {
        return Math.max(1, (lebarTersedia + getHgap()) / (Math.max(1, lebarCard) + getHgap()));
    }

    // Lebar terbesar di antara komponen yang terlihat (card dianggap berukuran sama)
    private int lebarTerbesar(Container target, boolean preferred) {
        int lebar = 0;
        for (Component c : target.getComponents()) {
            if (c.isVisible()) {
                Dimension d = preferred ? c.getPreferredSize() : c.getMinimumSize();
                lebar = Math.max(lebar, d.width);
            }
        }
        return lebar;
    }

    private List<Component> komponenTerlihat(Container target) {
        List<Component> daftar = new ArrayList<>();
        for (Component c : target.getComponents()) {
            if (c.isVisible()) {
                daftar.add(c);
            }
        }
        return daftar;
    }

    // Susun card per baris, lalu lebarkan card agar satu baris penuh terisi
    @Override
    public void layoutContainer(Container target) {
        synchronized (target.getTreeLock()) {
            Insets insets = target.getInsets();
            int hgap = getHgap();
            int vgap = getVgap();
            int lebarTersedia = Math.max(1,
                    target.getWidth() - insets.left - insets.right - (hgap * 2));

            List<Component> daftar = komponenTerlihat(target);
            if (daftar.isEmpty()) {
                return;
            }

            // Kolom ditentukan lebar jendela, bukan jumlah card
            int kolom = jumlahKolom(lebarTersedia, lebarTerbesar(target, true));
            int totalLebar = Math.max(kolom, lebarTersedia - hgap * (kolom - 1));
            int lebarDasar = totalLebar / kolom;
            int sisa = totalLebar % kolom;

            int y = insets.top + vgap;
            for (int awal = 0; awal < daftar.size(); awal += kolom) {
                int akhir = Math.min(awal + kolom, daftar.size());

                int tinggiBaris = 0;
                for (int i = awal; i < akhir; i++) {
                    tinggiBaris = Math.max(tinggiBaris, daftar.get(i).getPreferredSize().height);
                }

                int x = insets.left + hgap;
                for (int i = awal; i < akhir; i++) {
                    int lebar = lebarDasar + ((i - awal) < sisa ? 1 : 0);
                    daftar.get(i).setBounds(x, y, lebar, tinggiBaris);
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
            int lebarTersedia = Math.max(1, targetWidth - insetDanGap);

            Dimension dim = new Dimension(0, 0);
            List<Component> daftar = komponenTerlihat(target);

            if (!daftar.isEmpty()) {
                int lebarCard = lebarTerbesar(target, preferred);
                int kolom = jumlahKolom(lebarTersedia, lebarCard);
                int kolomTerpakai = Math.min(kolom, daftar.size());
                dim.width = kolomTerpakai * lebarCard + (kolomTerpakai - 1) * hgap;

                int baris = 0;
                for (int awal = 0; awal < daftar.size(); awal += kolom) {
                    int akhir = Math.min(awal + kolom, daftar.size());
                    int tinggiBaris = 0;
                    for (int i = awal; i < akhir; i++) {
                        Dimension d = preferred ? daftar.get(i).getPreferredSize()
                                : daftar.get(i).getMinimumSize();
                        tinggiBaris = Math.max(tinggiBaris, d.height);
                    }
                    dim.height += tinggiBaris + (baris > 0 ? vgap : 0);
                    baris++;
                }
            }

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
}
