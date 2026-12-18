/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package custom;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.geom.RectangularShape;
import java.awt.geom.RoundRectangle2D;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import javax.swing.JPanel;
import models.modelDashboard.KehadiranHarian;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarPainter;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.title.LegendTitle;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.ui.RectangleEdge;
import org.jfree.ui.RectangleInsets;

/**
 *
 * @author Eka Melawan ERROR
 */
public class PanelGrafikKehadiran1 extends JPanel {

    private final DefaultCategoryDataset dataset = new DefaultCategoryDataset();
    private final JFreeChart chart;
    private final ChartPanel chartPanel;

    private static final Color C_HADIR = new Color(35, 128, 234);  // #2380EA Biru
    private static final Color C_IZIN = new Color(34, 197, 94);   // #22C55E Hijau
    private static final Color C_SAKIT = new Color(245, 158, 11);  // #F59E0B Amber
    private static final Color C_ALPA = new Color(239, 68, 68);   // #EF4444 Merah Koral

    public PanelGrafikKehadiran1() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setOpaque(true);

        chart = ChartFactory.createBarChart(
                null, null, null, dataset,
                PlotOrientation.VERTICAL, true, true, false
        );

        chart.setBackgroundPaint(Color.WHITE);
        chart.setBorderVisible(false);
        chart.setPadding(new RectangleInsets(8, 4, 4, 8));

        // Legend di bawah tanpa border
        LegendTitle legend = chart.getLegend();
        legend.setPosition(RectangleEdge.BOTTOM);
        legend.setBorder(0, 0, 0, 0);
        legend.setBackgroundPaint(Color.WHITE);
        legend.setItemFont(new Font("Poppins", Font.PLAIN, 12));
        legend.setItemPaint(new Color(71, 85, 105));
        legend.setMargin(new RectangleInsets(8, 0, 0, 0));

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setNoDataMessage("Belum ada data kehadiran");
        plot.setNoDataMessageFont(new Font("Poppins", Font.PLAIN, 13));
        plot.setNoDataMessagePaint(new Color(148, 163, 184));

        // Garis bantu horizontal putus-putus abu-abu tipis
        plot.setRangeGridlinesVisible(true);
        plot.setRangeGridlinePaint(new Color(229, 231, 235));
        plot.setRangeGridlineStroke(new BasicStroke(
                1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{4f, 4f}, 0));
        plot.setDomainGridlinesVisible(false);

        // Sumbu X (Nama Hari)
        CategoryAxis xAxis = plot.getDomainAxis();
        xAxis.setTickLabelFont(new Font("Poppins", Font.PLAIN, 12));
        xAxis.setTickLabelPaint(new Color(100, 116, 139));
        xAxis.setAxisLineVisible(true);
        xAxis.setAxisLinePaint(new Color(226, 232, 240));
        xAxis.setTickMarksVisible(false);
        xAxis.setCategoryMargin(0.28);
        xAxis.setLowerMargin(0.03);
        xAxis.setUpperMargin(0.03);

        // Sumbu Y (Angka)
        NumberAxis yAxis = (NumberAxis) plot.getRangeAxis();
        yAxis.setTickLabelFont(new Font("Poppins", Font.PLAIN, 12));
        yAxis.setTickLabelPaint(new Color(100, 116, 139));
        yAxis.setAxisLineVisible(false);
        yAxis.setTickMarksVisible(false);
        yAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
        yAxis.setAutoRange(true);
        yAxis.setAutoRangeIncludesZero(true);
        yAxis.setUpperMargin(0.15);

        // Renderer flat + sudut atas membulat
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setBarPainter(new RoundedBarPainter(10));
        renderer.setShadowVisible(false);
        renderer.setDrawBarOutline(false);
        renderer.setItemMargin(0.08);

        renderer.setSeriesPaint(0, C_HADIR);
        renderer.setSeriesPaint(1, C_IZIN);
        renderer.setSeriesPaint(2, C_SAKIT);
        renderer.setSeriesPaint(3, C_ALPA);

        // Bentuk legend kotak membulat
        renderer.setBaseLegendShape(new RoundRectangle2D.Double(-5, -5, 10, 10, 4, 4));

        chartPanel = new ChartPanel(chart);
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setBorder(null);
        chartPanel.setMouseWheelEnabled(false);
        chartPanel.setPopupMenu(null); // hilangkan menu klik kanan bawaan JFreeChart

        add(chartPanel, BorderLayout.CENTER);
    }

    // Custom painter supaya ujung atas batang membulat (flat, tanpa gradasi/bayangan)
    private static class RoundedBarPainter implements BarPainter {

        private final double radius;

        RoundedBarPainter(double radius) {
            this.radius = radius;
        }

        @Override
        public void paintBar(Graphics2D g2, BarRenderer renderer, int row, int column,
                RectangularShape bar, RectangleEdge base) {
            Paint paint = renderer.getItemPaint(row, column);
            g2.setPaint(paint);

            double x = bar.getX();
            double y = bar.getY();
            double w = bar.getWidth();
            double h = bar.getHeight();
            if (h <= 0 || w <= 0) {
                return;
            }

            double r = Math.min(radius, Math.min(w, h));
            RoundRectangle2D round = new RoundRectangle2D.Double(x, y, w, h + r, r, r);
            java.awt.Shape oldClip = g2.getClip();
            g2.clipRect((int) Math.floor(x), (int) Math.floor(y),
                    (int) Math.ceil(w) + 1, (int) Math.ceil(h));
            g2.fill(round);
            g2.setClip(oldClip);
        }

        @Override
        public void paintBarShadow(Graphics2D g2, BarRenderer renderer, int row, int column,
                RectangularShape bar, RectangleEdge base, boolean pegShadow) {
            // sengaja dikosongkan agar tidak ada bayangan
        }
    }
    
    public void setData(List<KehadiranHarian> data) {
        dataset.clear();
        if (data == null || data.isEmpty()) {
            return;
        }

        Locale id = Locale.forLanguageTag("id-ID");
        for (KehadiranHarian k : data) {
            if (k.tanggal.getDayOfWeek() == java.time.DayOfWeek.SUNDAY) { // <-- TAMBAHKAN
                continue;                                                 // <-- TAMBAHKAN
            }                                                             // <-- TAMBAHKAN
            String hari = k.tanggal.getDayOfWeek().getDisplayName(TextStyle.FULL, id);
            dataset.addValue(k.hadir, "Hadir", hari);
            dataset.addValue(k.izin, "Izin", hari);
            dataset.addValue(k.sakit, "Sakit", hari);
            dataset.addValue(k.alpa, "Alpa", hari);
        }
    }    
}
