/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package panelMasterAdmin;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JPanel;
import models.modelDashboard.KehadiranHarian;

/**
 
 * @author Eka Melawan ERROR
 */
public class PanelGrafikKehadiran extends JPanel {
  private List<KehadiranHarian> data = new ArrayList<>();
  
  private static final Color C_HADIR = new Color (34, 160, 90);
  private static final Color C_IZIN = new Color (52, 120, 220);
  private static final Color C_SAKIT = new Color (235, 170, 30);
  private static final Color C_ALPA = new Color (220, 70, 70);
  
  public PanelGrafikKehadiran(){
      setOpaque(false);
  }
  
  public void setData(List<KehadiranHarian> data){
      this.data = (data == null) ? new ArrayList<>() : data;
      repaint();
  }
  
  @Override
  
  protected void paintComponent(Graphics g){
      super.paintComponent(g);
      Graphics2D g2 = (Graphics2D) g.create();

  
g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

int w = getWidth(), h = getHeight();
int kiri = 36, kanan = 10,atas = 24, bawah = 24;
int areaW = w - kiri - kanan;
int areaH = h - atas - bawah;
if (areaW <= 0 || areaH <= 0) { g2.dispose(); 
return ; 
}

    g2.setFont(getFont().deriveFont(Font.PLAIN, 11f));
    FontMetrics fm = g2.getFontMetrics();
    
    String[] nama = {"Hadir", "Izin", "Sakit", "Alpa"};
    
    Color[] warna = {C_HADIR, C_IZIN, C_SAKIT, C_ALPA};
    
    int lx = kiri;
    for (int i = 0; i <nama.length; i++){
    g2.setColor(warna[i]);
    g2.fillRoundRect(lx,6, 10, 10, 3, 3);
    g2.setColor(new Color(90,90,90));
    g2.drawString(nama[i], lx + 14, 15);
    lx += 14 + fm.stringWidth(nama[i]) + 14;
}
    
 int maks = 1;
 for (KehadiranHarian k : data){
 maks = Math.max(maks, k.hadir + k.izin + k.sakit + k.alpa);
}
 
 int langkah = Math.max(1, (int) Math.ceil(maks / 4.0));
 
 int puncak = langkah * 4;
 
 g2.setStroke(new BasicStroke(1f));
 for (int i = 0; i<=4; i++){
 int y = atas + areaH - (areaH * i/4);
 g2.setColor(new Color(230,230,230));
 g2.drawLine(kiri, y, kiri+areaW, y);
 g2.setColor(new Color(120,120,120));
 String lbl = String.valueOf(langkah * i);
g2.drawString(lbl, kiri - 6 - fm.stringWidth(lbl), y + 4);
 
}
 
 if (data.isEmpty()) { g2.dispose(); return; 
}
 
 int n = data.size();
 int slot = areaW / n;
 int lebarBatang = Math.max(8, slot * 6 / 10);
 for (int i = 0; i < n; i++){
 KehadiranHarian k = data.get(i);
 int x = kiri + i * slot + (slot-lebarBatang)/2;
 
 int yDasar = atas + areaH;
 
 int[] nilai = {k.hadir, k.izin, k.sakit, k.alpa};
 
 for (int j = 0; j<nilai.length;  j++){
 int tinggi = (int) Math.round((double) nilai[j] / puncak * areaH);

if (tinggi <= 0) continue;

yDasar -= tinggi;
g2.setColor(warna[j]);
g2.fillRect(x, yDasar, lebarBatang, tinggi);
}

String hari = k.tanggal.getDayOfWeek().getDisplayName(TextStyle.SHORT, new Locale("id", "ID"));
g2.setColor(new Color(90,90,90));
g2.drawString(hari, x + (lebarBatang - fm.stringWidth(hari)) / 2, atas + areaH + 16);
}
g2.dispose();
}
}



