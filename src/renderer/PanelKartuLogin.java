/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package renderer;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 *
 * @author Acer
 */
public class PanelKartuLogin extends JPanel {

    private static final int ARC = 22;
    private static final int SIDE = 20;
    private static final int TOP = 10;
    private static final int BOTTOM = 26;

    public PanelKartuLogin() {
        setOpaque(false);
        setLayout(new BorderLayout());
        // Padding isi kartu (tidak dobel dengan frameLogin)
        setBorder(BorderFactory.createEmptyBorder(TOP + 18, SIDE + 24, BOTTOM + 16, SIDE + 24));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        int w = getWidth();
        int h = getHeight();
        int x = SIDE;
        int y = TOP;
        int cardW = w - SIDE * 2;
        int cardH = h - TOP - BOTTOM;

        // 1. Bayangan lembut kalem (nuansa biru #1c4498, alpha sangat rendah)
        int lapis = 18;
        for (int i = lapis; i >= 1; i--) {
            float t = (float) i / lapis;          // 1 = paling luar, 0 = paling dekat kartu
            int spread = (int) (t * 16);          // sebaran maksimal 16px
            int turun = 3 + (int) (t * 6);        // jatuh ke bawah 3..9px

            // Kurva alpha halus (semakin ke dalam semakin terlihat, tetap tipis)
            int alpha = (int) Math.round(2.2 * Math.pow(1.0 - t, 2.0));
            if (alpha <= 0) {
                continue;
            }

            g2.setColor(new Color(28, 68, 152, alpha));
            g2.fillRoundRect(
                    x - spread,
                    y - spread + turun,
                    cardW + spread * 2,
                    cardH + spread * 2,
                    ARC + spread * 2,
                    ARC + spread * 2
            );
        }

        // 2. Badan kartu putih bersih
        Shape kartu = new RoundRectangle2D.Float(x, y, cardW, cardH, ARC, ARC);
        g2.setColor(Color.WHITE);
        g2.fill(kartu);

        // 3. Border tipis biru keabu-abuan agar tepi kartu tegas namun lembut
        g2.setColor(new Color(223, 234, 249)); // #dfeaf9
        g2.setStroke(new BasicStroke(1.1f));
        g2.draw(kartu);

        // 4. Highlight tipis putih di bagian atas (kesan kaca bersih)
        g2.setColor(new Color(255, 255, 255, 190));
        g2.setStroke(new BasicStroke(1.0f));
        g2.draw(new RoundRectangle2D.Float(x + 1, y + 1, cardW - 2, cardH - 2, ARC, ARC));

        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    protected void paintChildren(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setClip(new RoundRectangle2D.Float(
                SIDE, TOP,
                getWidth() - SIDE * 2,
                getHeight() - TOP - BOTTOM,
                ARC, ARC));
        super.paintChildren(g);
        g2.dispose();
    }
}
