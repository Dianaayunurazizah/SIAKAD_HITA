/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package renderer;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.text.StyleConstants;

/**
 *
 * @author Acer
 */
public class fotoRenderer extends DefaultTableCellRenderer {

    private static final int UKURAN = 36;
    private static final int SKALA = 4;
    private final Map<String, Icon> cache = new HashMap<>();

    @Override
    public Component getTableCellRendererComponent(JTable t, Object v,
            boolean sel, boolean foc, int r, int c) {
        super.getTableCellRendererComponent(t, "", sel, false, r, c);
        setHorizontalAlignment(LEFT);
        setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        String path = (v == null) ? "" : v.toString();
        setIcon(cache.computeIfAbsent(path, p -> buatIcon(p, UKURAN)));
        return this;
    }

    public static Icon buatIcon(String path, int ukuran) {
        int big = UKURAN * SKALA;

        BufferedImage src = null;
        if (!path.isEmpty()) {
            try {
                java.io.File f = new java.io.File(path);
                if (f.exists()) {
                    src = javax.imageio.ImageIO.read(f);
                }
            } catch (java.io.IOException e) {
                // jatuh ke placeholder
            }
        }

        // 1. kanvas besar berisi gambar (atau abu-abu)
        BufferedImage besar = new BufferedImage(big, big, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = besar.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        if (src != null) {
            int s = Math.min(src.getWidth(), src.getHeight());
            int x = (src.getWidth() - s) / 2;
            int y = (src.getHeight() - s) / 2;
            g.drawImage(src, 0, 0, big, big, x, y, x + s, y + s, null);
        } else {
            g.setColor(new Color(0xD1D5DB));
            g.fillRect(0, 0, big, big);
        }

        // 2. potong bulat memakai topeng seukuran penuh
        BufferedImage mask = new BufferedImage(big, big, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gm = mask.createGraphics();
        gm.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        gm.setColor(Color.WHITE);
        gm.fill(new Ellipse2D.Float(0, 0, big, big));
        gm.dispose();

        g.setComposite(AlphaComposite.DstIn);
        g.drawImage(mask, 0, 0, null);
        g.dispose();

        // 3. perkecil ke ukuran akhir secara bertahap
        BufferedImage hasil = besar;
        int w = big;
        while (w > ukuran) {
            w = Math.max(ukuran, w / 2);
            BufferedImage kecil = new BufferedImage(w, w, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = kecil.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(hasil, 0, 0, w, w, null);
            g2.dispose();
            hasil = kecil;
        }
        return new ImageIcon(hasil);
    }

    public void bersihkanCache() {
        cache.clear();
    }

    public static Icon buatAvatarProfil(String role, String nama, String pathFoto, int ukuran) {
        if ("A".equalsIgnoreCase(role)) {
            String huruf = "?";
            if (nama != null && !nama.trim().isEmpty()) {
                huruf = nama.trim().substring(0, 1).toUpperCase();
            }
            return buatInisial(huruf, ukuran);
        }
        return buatIcon(pathFoto != null ? pathFoto : "", ukuran);
    }

    public static Icon buatInisial(String huruf, int ukuran) {
        int big = ukuran * SKALA;
        BufferedImage besar = new BufferedImage(big, big, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = besar.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Lingkaran biru serasi dengan tema SIAKAD-HITA
        g.setColor(new Color(0x237FEA));
        g.fill(new Ellipse2D.Float(0, 0, big, big));

        // Huruf inisial putih tepat di tengah lingkaran
        g.setColor(Color.WHITE);
        g.setFont(new Font("Poppins SemiBold", Font.BOLD, (int) (big * 0.48)));
        FontMetrics fm = g.getFontMetrics();
        int x = (big - fm.stringWidth(huruf)) / 2;
        int y = ((big - fm.getHeight()) / 2) + fm.getAscent();
        g.drawString(huruf, x, y);
        g.dispose();

        // Perkecil bertahap ke ukuran akhir agar tetap tajam (HD)
        BufferedImage hasil = besar;
        int w = big;
        while (w > ukuran) {
            w = Math.max(ukuran, w / 2);
            BufferedImage kecil = new BufferedImage(w, w, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = kecil.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(hasil, 0, 0, w, w, null);
            g2.dispose();
            hasil = kecil;
        }
        return new ImageIcon(hasil);
    }
}
