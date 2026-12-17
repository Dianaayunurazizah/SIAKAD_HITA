/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package renderer;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.GeneralPath;
import javax.swing.JPanel;

/**
 *
 * @author Acer
 */
public class PanelLatarLogin extends JPanel {

    public PanelLatarLogin() {
        setLayout(new GridBagLayout());
        setOpaque(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        int w = getWidth();
        int h = getHeight();

        // 1. Latar lembut: #dfeaf9 (biru es) ke #f0f5f1 (putih kehijauan lembut)
        g2.setPaint(new GradientPaint(0, 0, new Color(0xDFEAF9), w, h, new Color(0xF0F5F1)));
        g2.fillRect(0, 0, w, h);

        // Pendaran tengah lembut (biar area kartu lebih terang & bersih)
        float radius = Math.max(w, h) * 0.58f;
        g2.setPaint(new RadialGradientPaint(
                w / 2f, h / 2f, radius,
                new float[]{0f, 0.55f, 1f},
                new Color[]{
                    new Color(0xF0F5F1),
                    new Color(244, 249, 246, 170),
                    new Color(0xDFEAF9)
                }
        ));
        g2.fillRect(0, 0, w, h);

        // =====================================================
        // 2. PAPER-CUT KANAN ATAS
        // =====================================================
        // Lapisan krem (#f4f1e6)
        GeneralPath trCream = new GeneralPath();
        trCream.moveTo(w * 0.56, 0);
        trCream.curveTo(w * 0.62, h * 0.24, w * 0.78, h * 0.17, w * 0.86, h * 0.40);
        trCream.curveTo(w * 0.91, h * 0.50, w * 0.96, h * 0.47, w, h * 0.47);
        trCream.lineTo(w, 0);
        trCream.closePath();
        gambarLapisan(g2, trCream, new Color(0xF7F4EC), new Color(0xF4F1E6));

        // Lapisan biru langit lembut
        GeneralPath trSky = new GeneralPath();
        trSky.moveTo(w * 0.65, 0);
        trSky.curveTo(w * 0.70, h * 0.20, w * 0.82, h * 0.13, w * 0.89, h * 0.33);
        trSky.curveTo(w * 0.93, h * 0.41, w * 0.97, h * 0.39, w, h * 0.39);
        trSky.lineTo(w, 0);
        trSky.closePath();
        gambarLapisan(g2, trSky, new Color(0x93C5FD), new Color(0x60A5FA));

        // Lapisan biru utama (#2c5ed7)
        GeneralPath trRoyal = new GeneralPath();
        trRoyal.moveTo(w * 0.74, 0);
        trRoyal.curveTo(w * 0.78, h * 0.16, w * 0.87, h * 0.09, w * 0.93, h * 0.25);
        trRoyal.curveTo(w * 0.96, h * 0.31, w * 0.98, h * 0.29, w, h * 0.29);
        trRoyal.lineTo(w, 0);
        trRoyal.closePath();
        gambarLapisan(g2, trRoyal, new Color(0x2C5ED7), new Color(0x1E48A8));

        // Lapisan biru tua (#1c4498)
        GeneralPath trDeep = new GeneralPath();
        trDeep.moveTo(w * 0.84, 0);
        trDeep.curveTo(w * 0.87, h * 0.10, w * 0.93, h * 0.06, w * 0.96, h * 0.16);
        trDeep.curveTo(w * 0.98, h * 0.20, w * 0.99, h * 0.19, w, h * 0.19);
        trDeep.lineTo(w, 0);
        trDeep.closePath();
        gambarLapisan(g2, trDeep, new Color(0x1C4498), new Color(0x143371));

        // =====================================================
        // 3. PAPER-CUT KIRI BAWAH
        // =====================================================
        // Lapisan krem (#f4f1e6)
        GeneralPath blCream = new GeneralPath();
        blCream.moveTo(0, h * 0.48);
        blCream.curveTo(w * 0.08, h * 0.52, w * 0.09, h * 0.67, w * 0.21, h * 0.74);
        blCream.curveTo(w * 0.30, h * 0.80, w * 0.33, h * 0.90, w * 0.37, h);
        blCream.lineTo(0, h);
        blCream.closePath();
        gambarLapisan(g2, blCream, new Color(0xF7F4EC), new Color(0xF4F1E6));

        // Lapisan biru langit lembut
        GeneralPath blSky = new GeneralPath();
        blSky.moveTo(0, h * 0.56);
        blSky.curveTo(w * 0.06, h * 0.59, w * 0.07, h * 0.72, w * 0.17, h * 0.79);
        blSky.curveTo(w * 0.24, h * 0.85, w * 0.26, h * 0.92, w * 0.29, h);
        blSky.lineTo(0, h);
        blSky.closePath();
        gambarLapisan(g2, blSky, new Color(0x60A5FA), new Color(0x93C5FD));

        // Lapisan biru utama (#2c5ed7)
        GeneralPath blRoyal = new GeneralPath();
        blRoyal.moveTo(0, h * 0.66);
        blRoyal.curveTo(w * 0.05, h * 0.69, w * 0.06, h * 0.80, w * 0.13, h * 0.86);
        blRoyal.curveTo(w * 0.18, h * 0.91, w * 0.20, h * 0.95, w * 0.22, h);
        blRoyal.lineTo(0, h);
        blRoyal.closePath();
        gambarLapisan(g2, blRoyal, new Color(0x2C5ED7), new Color(0x1E48A8));

        // Lapisan biru tua (#1c4498)
        GeneralPath blDeep = new GeneralPath();
        blDeep.moveTo(0, h * 0.75);
        blDeep.curveTo(w * 0.04, h * 0.77, w * 0.05, h * 0.86, w * 0.09, h * 0.91);
        blDeep.curveTo(w * 0.13, h * 0.94, w * 0.14, h * 0.97, w * 0.15, h);
        blDeep.lineTo(0, h);
        blDeep.closePath();
        gambarLapisan(g2, blDeep, new Color(0x1C4498), new Color(0x143371));

        g2.dispose();
    }

    private void gambarLapisan(Graphics2D g2, GeneralPath shape, Color c1, Color c2) {
        // 1. Bayangan jatuh kalem ke bawah (offset 4px, biru #1c4498 alpha rendah)
        AffineTransform old = g2.getTransform();
        g2.translate(0, 4);

        g2.setColor(new Color(28, 68, 152, 9)); // fill bayangan lembut
        g2.fill(shape);

        g2.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(28, 68, 152, 7));
        g2.draw(shape);

        g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(28, 68, 152, 10));
        g2.draw(shape);

        g2.setTransform(old);

        // 2. Isi lapisan dengan gradasi warna
        g2.setPaint(new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2));
        g2.fill(shape);

        // 3. Garis highlight putih tipis 1px di tepi lengkungan agar bersih & tajam
        g2.setColor(new Color(255, 255, 255, 140));
        g2.setStroke(new BasicStroke(1.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(shape);
    }
}
