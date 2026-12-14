/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import custom.WrapLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Rectangle;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

/**
 *
 * @author ASUS
 */
public class panelWrap extends JPanel implements Scrollable {

    public panelWrap(int jarakH, int jarakV) {
        super(new WrapLayout(FlowLayout.LEFT, jarakH, jarakV));
    }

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
        return true;                    // lebar mengikuti viewport, jadi WrapLayout bisa membungkus
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;                   // tinggi bebas, sehingga bisa di-scroll
    }
}
