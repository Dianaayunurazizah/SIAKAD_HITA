/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package custom;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import javax.swing.JPanel;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

/**
 *
 * @author ASUS
 */
public class GridResponsif extends JPanel implements Scrollable {

    private final int lebarMin;              // lebar minimum satu card
    private final int jarak;                 // jarak antar card
    private final boolean tinggiIkutLebar;   // true = tinggi card ikut membesar seperti thumbnail

    public GridResponsif(int lebarMin, int jarak, boolean tinggiIkutLebar) {
        this.lebarMin = lebarMin;
        this.jarak = jarak;
        this.tinggiIkutLebar = tinggiIkutLebar;
        setLayout(new Pengatur());
    }

    private int jumlahKolom(int lebarTersedia) {
        return Math.max(1, (lebarTersedia + jarak) / (lebarMin + jarak));
    }

    // Selalu dihitung ulang, karena tinggi bergantung pada lebar viewport
    @Override
    public Dimension getPreferredSize() {
        return getLayout().preferredLayoutSize(this);
    }

    private class Pengatur implements LayoutManager {

        @Override
        public void addLayoutComponent(String nama, Component c) {
        }

        @Override
        public void removeLayoutComponent(Component c) {
        }

        // Tinggi satu card untuk lebar tertentu
        private int tinggiCard(Container t, int lebarCard) {
            int prefW = 0;
            int prefH = 0;
            for (Component c : t.getComponents()) {
                if (c.isVisible()) {
                    Dimension d = c.getPreferredSize();
                    prefW = Math.max(prefW, d.width);
                    prefH = Math.max(prefH, d.height);
                }
            }
            if (!tinggiIkutLebar || prefW == 0) {
                return prefH;
            }
            return Math.max(prefH, Math.round(prefH * (float) lebarCard / prefW));
        }

        @Override
        public Dimension preferredLayoutSize(Container t) {
            synchronized (t.getTreeLock()) {
                Insets in = t.getInsets();
                Container p = t.getParent();
                int lebarLuar = (p instanceof JViewport) ? p.getWidth() : t.getWidth();
                int lebar = lebarLuar - in.left - in.right;
                if (lebar <= 0) {
                    lebar = lebarMin;                       // belum tampil
                }

                int kolom = jumlahKolom(lebar);
                int lebarCard = (lebar - (kolom - 1) * jarak) / kolom;

                int n = 0;
                for (Component c : t.getComponents()) {
                    if (c.isVisible()) {
                        n++;
                    }
                }
                int baris = (n + kolom - 1) / kolom;
                int tinggi = (baris == 0) ? 0
                        : baris * tinggiCard(t, lebarCard) + (baris - 1) * jarak;
                return new Dimension(lebarMin + in.left + in.right, tinggi + in.top + in.bottom);
            }
        }

        @Override
        public Dimension minimumLayoutSize(Container t) {
            return preferredLayoutSize(t);
        }

        @Override
        public void layoutContainer(Container t) {
            synchronized (t.getTreeLock()) {
                Insets in = t.getInsets();
                int lebar = t.getWidth() - in.left - in.right;
                if (lebar <= 0) {
                    return;
                }
                int kolom = jumlahKolom(lebar);
                int lebarCard = (lebar - (kolom - 1) * jarak) / kolom;
                int tinggiCard = tinggiCard(t, lebarCard);

                int i = 0;
                for (Component c : t.getComponents()) {
                    if (!c.isVisible()) {
                        continue;
                    }
                    int baris = i / kolom;
                    int kol = i % kolom;
                    c.setBounds(in.left + kol * (lebarCard + jarak),
                            in.top + baris * (tinggiCard + jarak),
                            lebarCard, tinggiCard);
                    i++;
                }
            }
        }
    }

    // ===== Scrollable: lebar mengikuti viewport, tinggi bebas (di-scroll) =====
    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle area, int orientasi, int arah) {
        return 24;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle area, int orientasi, int arah) {
        return orientasi == SwingConstants.VERTICAL ? area.height : area.width;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
