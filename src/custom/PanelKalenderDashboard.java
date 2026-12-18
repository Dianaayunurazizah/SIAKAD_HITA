/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package custom;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import models.modelKalenderAkademik;
import models.modelKegiatanAkademik;

/**
 *
 * @author Eka Melawan ERROR
 */
public class PanelKalenderDashboard extends JPanel {

    private static final Color BIRU = new Color(46, 120, 249);
    private static final Color MERAH = new Color(239, 68, 68);
    private static final Color ORANYE = new Color(245, 158, 11);
    private static final Color TEKS = new Color(40, 44, 60);
    private static final Color ABU = new Color(190, 192, 202);
    private static final Color ABU_HEADER = new Color(106, 109, 127);
    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final String[] HARI = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};

    private YearMonth bulan = YearMonth.now();
    private Map<LocalDate, List<modelKegiatanAkademik>> agenda = new HashMap<>();

    private final JLabel lblJudul = new JLabel("Kalender Akademik");
    private final JButton bLihatSemua = new JButton("Lihat Semua \u2192");
    private final JLabel lblBulan = new JLabel("", SwingConstants.CENTER);
    private final JPanel grid = new JPanel(new GridLayout(7, 7, 0, 2));

    private Runnable aksiLihatSemua;

    public PanelKalenderDashboard() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // header: judul + "Lihat Semua"
        lblJudul.setFont(new java.awt.Font("Poppins Medium", 0, 16));
        bLihatSemua.setFont(new java.awt.Font("Poppins", 0, 12));
        bLihatSemua.setForeground(BIRU);
        bLihatSemua.setBorder(null);
        bLihatSemua.setContentAreaFilled(false);
        bLihatSemua.setFocusPainted(false);
        bLihatSemua.setCursor(new Cursor(Cursor.HAND_CURSOR));
        bLihatSemua.addActionListener(e -> {
            if (aksiLihatSemua != null) {
                aksiLihatSemua.run();
            }
        });

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(lblJudul, BorderLayout.WEST);
        header.add(bLihatSemua, BorderLayout.EAST);

        // navigasi bulan: <  April 2025  >
        JButton prev = tombolNav("\u2039");
        JButton next = tombolNav("\u203A");
        prev.addActionListener(e -> gantiBulan(-1));
        next.addActionListener(e -> gantiBulan(1));
        lblBulan.setFont(new java.awt.Font("Poppins Medium", 0, 14));

        JPanel nav = new JPanel(new BorderLayout());
        nav.setOpaque(false);
        nav.add(prev, BorderLayout.WEST);
        nav.add(lblBulan, BorderLayout.CENTER);
        nav.add(next, BorderLayout.EAST);

        JPanel atas = new JPanel(new BorderLayout(0, 8));
        atas.setOpaque(false);
        atas.add(header, BorderLayout.NORTH);
        atas.add(nav, BorderLayout.CENTER);

        grid.setOpaque(false);

        add(atas, BorderLayout.NORTH);
        add(grid, BorderLayout.CENTER);

        gambarUlang();
        muat();
    }

    // ---------- API publik ----------
    /**
     * Aksi saat link "Lihat Semua" diklik (mis. pindah ke panel kalender
     * akademik).
     */
    public void setOnLihatSemua(Runnable aksi) {
        this.aksiLihatSemua = aksi;
    }

    /**
     * Ikon kecil di sebelah judul (opsional).
     */
    public void setIkonJudul(Icon icon) {
        lblJudul.setIcon(icon);
        lblJudul.setIconTextGap(8);
    }

    /**
     * Ambil ulang agenda dari database (dipanggil saat dashboard tampil).
     */
    public void muat() {
        new SwingWorker<Map<LocalDate, List<modelKegiatanAkademik>>, Void>() {
            @Override
            protected Map<LocalDate, List<modelKegiatanAkademik>> doInBackground() {
                return modelKalenderAkademik.agendaPerTanggal(modelKalenderAkademik.idTahunAktif());
            }

            @Override
            protected void done() {
                try {
                    agenda = get();
                } catch (Exception ex) {
                    agenda = new HashMap<>();
                }
                gambarUlang();
            }
        }.execute();
    }

    // ---------- internal ----------
    private JButton tombolNav(String teks) {
        JButton b = new JButton(teks);
        b.setFont(new java.awt.Font("Poppins", 0, 18));
        b.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void gantiBulan(int selisih) {
        bulan = bulan.plusMonths(selisih);
        gambarUlang();
    }

    private void gambarUlang() {
        lblBulan.setText(bulan.getMonth().getDisplayName(TextStyle.FULL, ID) + " " + bulan.getYear());
        grid.removeAll();

        // baris nama hari
        for (String h : HARI) {
            JLabel l = new JLabel(h, SwingConstants.CENTER);
            l.setFont(new java.awt.Font("Poppins Medium", 0, 11));
            l.setForeground(ABU_HEADER);
            grid.add(l);
        }

        // 6 minggu x 7 hari, mulai Senin
        LocalDate awal = bulan.atDay(1).with(DayOfWeek.MONDAY);
        LocalDate hariIni = LocalDate.now();
        for (int i = 0; i < 42; i++) {
            LocalDate tgl = awal.plusDays(i);
            grid.add(new SelHari(tgl, YearMonth.from(tgl).equals(bulan), tgl.equals(hariIni)));
        }
        grid.revalidate();
        grid.repaint();
    }

    /**
     * Satu sel tanggal.
     */
    private class SelHari extends JComponent {

        private final LocalDate tgl;
        private final boolean bulanIni;
        private final boolean hariIni;
        private final List<Color> titik = new ArrayList<>();

        SelHari(LocalDate tgl, boolean bulanIni, boolean hariIni) {
            this.tgl = tgl;
            this.bulanIni = bulanIni;
            this.hariIni = hariIni;
            setPreferredSize(new Dimension(32, 32));

            List<modelKegiatanAkademik> daftar = agenda.getOrDefault(tgl, Collections.emptyList());
            if (!daftar.isEmpty()) {
                Set<Color> warna = new LinkedHashSet<>();
                StringBuilder html = new StringBuilder("<html>");
                for (modelKegiatanAkademik k : daftar) {
                    warna.add(warnaEfek(k.getEfek()));
                    html.append("\u2022 ").append(escape(k.getJudul())).append("<br>");
                }
                html.append("</html>");
                titik.addAll(warna);
                if (titik.size() > 3) {
                    titik.subList(3, titik.size()).clear();
                }
                setToolTipText(html.toString());
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int cy = h / 2 - 3;
            int d = Math.max(16, Math.min(28, Math.min(w, h - 6)));

            if (hariIni) {
                g2.setColor(BIRU);
                g2.fillOval((w - d) / 2, cy - d / 2, d, d);
            }

            g2.setFont(new java.awt.Font("Poppins", 0, 15));
            boolean libur = titik.contains(MERAH);
            g2.setColor(hariIni ? Color.WHITE : (bulanIni ? (libur ? MERAH : TEKS) : ABU));
            String s = String.valueOf(tgl.getDayOfMonth());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(s, (w - fm.stringWidth(s)) / 2, cy + (fm.getAscent() - fm.getDescent()) / 2);

            // titik penanda agenda
            int n = titik.size();
            if (n > 0) {
                int ds = 8;
                int gap = 4;
                int total = n * ds + (n - 1) * gap;
                int x = (w - total) / 2;
                int y = cy + d / 2 + 2;
                for (Color c : titik) {
                    g2.setColor(bulanIni ? c : ABU);
                    g2.fillOval(x, y, ds, ds);
                    x += ds + gap;
                }
            }
            g2.dispose();
        }
    }

    private static Color warnaEfek(String efek) {
        if ("libur_total".equals(efek)) {
            return MERAH;
        }
        if ("ujian".equals(efek)) {
            return ORANYE;
        }
        return BIRU;
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
