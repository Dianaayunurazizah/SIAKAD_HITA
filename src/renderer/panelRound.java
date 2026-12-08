/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package renderer;

import java.awt.*;
import javax.swing.border.AbstractBorder;
/**
 *
 * @author Acer
 */
public class panelRound extends AbstractBorder{
    private final int arc, shadow, pad;
    
    public panelRound(int arc, int shadow, int pad) {
        this.arc = arc;
        this.shadow= shadow;
        this.pad = pad;
    }
    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(pad,shadow+pad,shadow + pad, pad);
    }
    
    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        for (int i = shadow; i >= 0; i--) {
            g2.setColor(i == 0 ? c.getBackground() : new Color(0,0,0,Math.max(2, 8-i /2)));
            g2.fillRoundRect(x + shadow - i, y, w - shadow + i, h - shadow + i, arc + i, arc + i);
        }
        g2.dispose();
    }
}
