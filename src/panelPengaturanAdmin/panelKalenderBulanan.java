/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package panelPengaturanAdmin;

import card.cardAgenda;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import helper.agendaUI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import models.modelHariLibur;
import models.modelKegiatanAkademik;
import models.modelTahunAjaran;
import popUp.popUpKegiatan;

/**
 *
 * @author ASUS
 */
public class panelKalenderBulanan extends javax.swing.JPanel {

    private static final Locale ID = new Locale("id", "ID");
    private static final String[] HARI = {"Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab"};
    private static final int MAKS_CHIP = 2;

    private YearMonth bulan = YearMonth.now();
    private String idTahun;
    private final List<String> idTahunDaftar = new ArrayList<>();
    private List<modelKegiatanAkademik> semua = new ArrayList<>();
    private Consumer<modelKegiatanAkademik> bukaUjian;
    private boolean memuatCombo = false;

    // bagian dinamis, dibuat lewat kode lalu dimasukkan ke panelTampilan
    private final JPanel bulananPanel = new JPanel(new BorderLayout());
    private final JPanel gridHari = new JPanel(new GridLayout(0, 7, 1, 1));
    private final JPanel daftarPanel = new JPanel();
    private final JScrollPane scrollDaftar = new JScrollPane(daftarPanel);

    /**
     * Creates new form panelKalenderBulanan
     */
    public panelKalenderBulanan() {
        initComponents();

        siapkan();
    }

    private final cardAgenda.Aksi aksi = new cardAgenda.Aksi() {
        @Override
        public void ubah(modelKegiatanAkademik k) {
            ubahAgenda(k);
        }

        @Override
        public void hapus(modelKegiatanAkademik k) {
            hapusAgenda(k);
        }

        @Override
        public void buka(modelKegiatanAkademik k) {
            if (bukaUjian != null) {
                bukaUjian.accept(k);
            }
        }
    };

    public void setBukaUjian(Consumer<modelKegiatanAkademik> bukaUjian) {
        this.bukaUjian = bukaUjian;
    }

    // ---------------------------------------------------------------- persiapan
    private void siapkan() {
        panelKartuKalender.putClientProperty("FlatLaf.style", "arc: 20");
        panelKartuAgenda.putClientProperty("FlatLaf.style", "arc: 20");
        btnTambah.setIcon(new FlatSVGIcon("iconPanel/icon_tambah.svg", 20, 20));
        btnPrev.setText("<");
        btnNext.setText(">");

        panelAgenda.setLayout(new BoxLayout(panelAgenda, BoxLayout.Y_AXIS));
        scrollAgenda.setBorder(null);
        scrollAgenda.getVerticalScrollBar().setUnitIncrement(16);
        scrollAgenda.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        susunLegenda();
        susunAreaTampilan();

        btnPrev.addActionListener(e -> {
            bulan = bulan.minusMonths(1);
            gambar();
        });
        btnNext.addActionListener(e -> {
            bulan = bulan.plusMonths(1);
            gambar();
        });
        bBulanan.addActionListener(e -> tampilkanMode(true));
        bDaftar.addActionListener(e -> tampilkanMode(false));
        btnTambah.addActionListener(e -> tambahAgenda(null));
        btnSalin.addActionListener(e -> salinDariTahunLalu());
        cTahun.addActionListener(e -> {
            int i = cTahun.getSelectedIndex();
            if (!memuatCombo && i >= 0 && i < idTahunDaftar.size()) {
                idTahun = idTahunDaftar.get(i);
                muat();
                lompatKeBulanAgenda();
            }
        });

        segarkan();
        lompatKeBulanAgenda();
    }

    // legenda: titik berwarna + nama jenis
    private void susunLegenda() {
        panelLegenda.setLayout(new FlowLayout(FlowLayout.LEFT, 16, 0));
        panelLegenda.setOpaque(false);
        for (String j : agendaUI.JENIS) {
            JLabel l = new JLabel(agendaUI.labelJenis(j));
            l.setIcon(new Titik(agendaUI.garis(j)));
            l.setIconTextGap(6);
            l.setFont(new Font("Poppins", Font.PLAIN, 12));
            l.setForeground(new Color(0x444444));
            panelLegenda.add(l);
        }
    }

    // tampilan bulanan (nama hari + 35/42 sel) dan tampilan daftar dibuat lewat kode
    private void susunAreaTampilan() {
        JPanel headerHari = new JPanel(new GridLayout(1, 7, 1, 1));
        headerHari.setBackground(Color.WHITE);
        for (String h : HARI) {
            JLabel l = new JLabel(h);
            l.setFont(new Font("Poppins", Font.PLAIN, 12));
            l.setForeground(new Color(0x6B6B6B));
            l.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 0));
            headerHari.add(l);
        }
        gridHari.setBackground(new Color(0xE3E6EA));
        bulananPanel.setOpaque(false);
        bulananPanel.add(headerHari, BorderLayout.NORTH);
        bulananPanel.add(gridHari, BorderLayout.CENTER);
        bulananPanel.setBorder(BorderFactory.createLineBorder(new Color(0xE3E6EA)));

        daftarPanel.setLayout(new BoxLayout(daftarPanel, BoxLayout.Y_AXIS));
        daftarPanel.setBackground(Color.WHITE);
        scrollDaftar.setBorder(null);
        scrollDaftar.getVerticalScrollBar().setUnitIncrement(16);
        scrollDaftar.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        panelTampilan.setLayout(new BorderLayout());
        tampilkanMode(true);
    }

    // bulanan <-> daftar: isi panelTampilan ditukar
    private void tampilkanMode(boolean bulanan) {
        panelTampilan.removeAll();
        panelTampilan.add(bulanan ? bulananPanel : scrollDaftar, BorderLayout.CENTER);
        btnPrev.setVisible(bulanan);        // daftar memuat semua agenda tahun ajaran
        lBulan.setVisible(bulanan);
        btnNext.setVisible(bulanan);
        panelTampilan.revalidate();
        panelTampilan.repaint();
    }

    // titik berwarna untuk legenda
    private static class Titik implements javax.swing.Icon {

        private final Color warna;

        Titik(Color warna) {
            this.warna = warna;
        }

        @Override
        public int getIconWidth() {
            return 10;
        }

        @Override
        public int getIconHeight() {
            return 10;
        }

        @Override
        public void paintIcon(java.awt.Component c, java.awt.Graphics g, int x, int y) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(warna);
            g2.fillOval(x, y, 10, 10);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------- data
    // muat ulang daftar tahun ajaran dan agenda (dipanggil saat menu dibuka)
    public void segarkan() {
        String pilihan = idTahun;
        memuatCombo = true;
        cTahun.removeAllItems();
        idTahunDaftar.clear();
        int aktif = -1;
        int dipilih = -1;
        List<modelTahunAjaran> daftar;
        try {
            daftar = new modelTahunAjaran().tampilsemua();
        } catch (RuntimeException e) {
            daftar = new ArrayList<>();     // database belum tersambung
        }
        for (int i = 0; i < daftar.size(); i++) {
            modelTahunAjaran t = daftar.get(i);
            idTahunDaftar.add(t.getIdTahun());
            String smt = "Ga".equals(t.getSemester()) ? "Ganjil" : "Genap";
            cTahun.addItem("Tahun ajaran: " + t.getNamaTahun() + " - " + smt);
            if ("A".equals(t.getStatus())) {
                aktif = i;
            }
            if (t.getIdTahun().equals(pilihan)) {
                dipilih = i;
            }
        }
        int pakai = dipilih >= 0 ? dipilih : (aktif >= 0 ? aktif : (daftar.isEmpty() ? -1 : 0));
        if (pakai >= 0) {
            cTahun.setSelectedIndex(pakai);
            idTahun = idTahunDaftar.get(pakai);
        } else {
            idTahun = null;
        }
        memuatCombo = false;
        muat();
    }

    private void muat() {
        semua = (idTahun == null) ? new ArrayList<>() : modelKegiatanAkademik.tampilSemua(idTahun);
        gambar();
    }

    // kalau bulan yang tampil kosong, pindah ke bulan agenda pertama
    private void lompatKeBulanAgenda() {
        if (!semua.isEmpty() && agendaDiBulan().isEmpty()) {
            bulan = YearMonth.from(semua.get(0).getTanggalMulai().toLocalDate());
            gambar();
        }
    }

    private List<modelKegiatanAkademik> agendaDiHari(LocalDate tgl) {
        List<modelKegiatanAkademik> hasil = new ArrayList<>();
        for (modelKegiatanAkademik k : semua) {
            if (!tgl.isBefore(k.getTanggalMulai().toLocalDate())
                    && !tgl.isAfter(k.getTanggalSelesai().toLocalDate())) {
                hasil.add(k);
            }
        }
        return hasil;
    }

    private List<modelKegiatanAkademik> agendaDiBulan() {
        List<modelKegiatanAkademik> hasil = new ArrayList<>();
        LocalDate awal = bulan.atDay(1);
        LocalDate akhir = bulan.atEndOfMonth();
        for (modelKegiatanAkademik k : semua) {
            if (!k.getTanggalMulai().toLocalDate().isAfter(akhir)
                    && !k.getTanggalSelesai().toLocalDate().isBefore(awal)) {
                hasil.add(k);
            }
        }
        return hasil;
    }

    // -------------------------------------------------------------- menggambar
    private void gambar() {
        String nama = bulan.getMonth().getDisplayName(TextStyle.FULL, ID);
        lBulan.setText(Character.toUpperCase(nama.charAt(0)) + nama.substring(1) + " " + bulan.getYear());
        gambarBulan();
        gambarAgendaBulan();
        gambarDaftar();
    }

    private void gambarBulan() {
        gridHari.removeAll();
        LocalDate awal = bulan.atDay(1);
        int geser = awal.getDayOfWeek().getValue() % 7;            // Minggu = 0
        int minggu = (int) Math.ceil((geser + bulan.lengthOfMonth()) / 7.0);
        LocalDate mulaiGrid = awal.minusDays(geser);
        LocalDate hariIni = LocalDate.now();

        for (int i = 0; i < minggu * 7; i++) {
            LocalDate tgl = mulaiGrid.plusDays(i);
            boolean bulanIni = YearMonth.from(tgl).equals(bulan);

            List<modelKegiatanAkademik> hari = agendaDiHari(tgl);
            boolean libur = modelHariLibur.mingguan(tgl)
                    || hari.stream().anyMatch(k -> "libur_total".equals(k.getEfek()) && k.getTingkat() == null);
            if (libur) {
                hari.removeIf(k -> "ujian".equals(k.getEfek()));   // ujian tidak mengisi hari libur
            }

            JPanel sel = new JPanel();
            sel.setLayout(new BoxLayout(sel, BoxLayout.Y_AXIS));
            sel.setBackground(libur && bulanIni ? new Color(0xFDF1F1)
                    : (bulanIni ? Color.WHITE : new Color(0xF7F8FA)));
            sel.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
            sel.setPreferredSize(new Dimension(90, 78));

            JLabel angka = new JLabel(String.valueOf(tgl.getDayOfMonth()));
            angka.setFont(new Font("Poppins", Font.PLAIN, 12));
            angka.setAlignmentX(LEFT_ALIGNMENT);
            if (tgl.equals(hariIni)) {
                angka.setOpaque(true);
                angka.setBackground(new Color(35, 127, 234));
                angka.setForeground(Color.WHITE);
                angka.setBorder(BorderFactory.createEmptyBorder(2, 7, 2, 7));
                angka.putClientProperty("FlatLaf.style", "arc: 999");
                angka.setMaximumSize(angka.getPreferredSize());
            } else {
                angka.setForeground(!bulanIni ? new Color(0xB0B0B0)
                        : libur ? new Color(0xD64545) : new Color(0x333333));
                angka.setBorder(BorderFactory.createEmptyBorder(2, 3, 2, 0));
            }
            sel.add(angka);
            sel.add(javax.swing.Box.createVerticalStrut(2));

            for (int c = 0; c < hari.size() && c < MAKS_CHIP; c++) {
                sel.add(chip(hari.get(c)));
                sel.add(javax.swing.Box.createVerticalStrut(2));
            }
            if (hari.size() > MAKS_CHIP) {
                JLabel lagi = new JLabel("+" + (hari.size() - MAKS_CHIP) + " lagi");
                lagi.setFont(new Font("Poppins", Font.PLAIN, 11));
                lagi.setForeground(new Color(0x6B6B6B));
                lagi.setAlignmentX(LEFT_ALIGNMENT);
                sel.add(lagi);
            }

            if (bulanIni) {
                final LocalDate tglSel = tgl;
                sel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                sel.setToolTipText("Klik untuk menambah agenda di tanggal ini");
                sel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        tambahAgenda(tglSel);
                    }
                });
            }
            gridHari.add(sel);
        }
        gridHari.revalidate();
        gridHari.repaint();
    }

    private JLabel chip(modelKegiatanAkademik k) {
        JLabel c = new JLabel((k.isPerluDicek() ? "! " : "") + k.getJudul());
        c.setFont(new Font("Poppins", Font.PLAIN, 11));
        c.setOpaque(true);
        c.setBackground(agendaUI.latar(k.getJenis()));
        c.setForeground(agendaUI.teks(k.getJenis()));
        c.setBorder(BorderFactory.createEmptyBorder(1, 5, 1, 5));
        c.putClientProperty("FlatLaf.style", "arc: 6");
        c.setToolTipText(k.getJudul() + " (" + agendaUI.periode(k.getTanggalMulai(), k.getTanggalSelesai()) + ")");
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        c.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                ubahAgenda(k);
            }
        });
        return c;
    }

    private void gambarAgendaBulan() {
        panelAgenda.removeAll();
        List<modelKegiatanAkademik> daftar = agendaDiBulan();
        if (daftar.isEmpty()) {
            panelAgenda.add(pesanKosong("Belum ada agenda bulan ini."));
        }
        for (modelKegiatanAkademik k : daftar) {
            panelAgenda.add(new cardAgenda(k, aksi, false));
        }
        panelAgenda.revalidate();
        panelAgenda.repaint();
    }

    private void gambarDaftar() {
        daftarPanel.removeAll();
        if (semua.isEmpty()) {
            daftarPanel.add(pesanKosong("Belum ada agenda. Klik Tambah Agenda untuk memulai."));
        }
        for (modelKegiatanAkademik k : semua) {
            daftarPanel.add(new cardAgenda(k, aksi, true));
        }
        daftarPanel.revalidate();
        daftarPanel.repaint();
    }

    private JLabel pesanKosong(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(new Font("Poppins", Font.PLAIN, 13));
        l.setForeground(new Color(141, 143, 155));
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    // ------------------------------------------------------------------- aksi
    private Frame jendela() {
        return (Frame) SwingUtilities.getWindowAncestor(this);
    }

    private void tambahAgenda(LocalDate tanggalAwal) {
        if (idTahun == null) {
            JOptionPane.showMessageDialog(this,
                    "Atur tahun ajaran aktif dulu di menu Tahun Ajaran.",
                    "Kalender akademik", JOptionPane.WARNING_MESSAGE);
            return;
        }
        popUpKegiatan dialog = new popUpKegiatan(jendela(), true, idTahun, null, tanggalAwal);
        custom.dialogGelap.tampilkanDialog(this, dialog);
        if (dialog.isBerhasil()) {
            muat();
        }
    }

    private void ubahAgenda(modelKegiatanAkademik k) {
        popUpKegiatan dialog = new popUpKegiatan(jendela(), true, idTahun, k, null);
        dialog.setBukaJadwal(() -> {
            if (bukaUjian != null) {
                bukaUjian.accept(k);
            }
        });
        custom.dialogGelap.tampilkanDialog(this, dialog);
        muat();     // selalu muat ulang, supaya data kembali sama dengan database
    }

    private void hapusAgenda(modelKegiatanAkademik k) {
        String pesan = "Hapus agenda \"" + k.getJudul() + "\"?";
        int jadwal = "ujian".equals(k.getJenis())
                ? modelKegiatanAkademik.jumlahJadwalUjian(k.getIdKegiatan()) : 0;
        if (jadwal > 0) {
            pesan += "\n" + jadwal + " jadwal ujian di dalamnya ikut terhapus.";
        }
        int pilih = JOptionPane.showConfirmDialog(this, pesan, "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (pilih == JOptionPane.YES_OPTION) {
            if (!k.hapus()) {
                JOptionPane.showMessageDialog(this, "Agenda belum terhapus. Coba lagi.",
                        "Kalender akademik", JOptionPane.WARNING_MESSAGE);
            }
            muat();
        }
    }

    private void salinDariTahunLalu() {
        if (idTahun == null) {
            return;
        }
        String asal = modelKegiatanAkademik.tahunSebelumnya(idTahun);
        if (asal == null) {
            JOptionPane.showMessageDialog(this,
                    "Belum ada tahun ajaran sebelumnya dengan semester yang sama.",
                    "Salin dari tahun lalu", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String pesan = "Salin semua agenda tahun ajaran sebelumnya ke tahun ajaran ini?\n"
                + "Tanggal digeser mengikuti tahun dan ditandai \"perlu dicek\".";
        int ada = modelKegiatanAkademik.jumlah(idTahun);
        if (ada > 0) {
            pesan += "\nTahun ajaran ini sudah punya " + ada + " agenda, salinan akan ditambahkan.";
        }
        int pilih = JOptionPane.showConfirmDialog(this, pesan, "Salin dari tahun lalu",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (pilih != JOptionPane.YES_OPTION) {
            return;
        }
        int n = modelKegiatanAkademik.salinDariTahun(asal, idTahun);
        if (n < 0) {
            JOptionPane.showMessageDialog(this, "Agenda belum tersalin. Coba lagi.",
                    "Salin dari tahun lalu", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    n + " agenda tersalin. Periksa tanggalnya, terutama libur nasional.",
                    "Salin dari tahun lalu", JOptionPane.INFORMATION_MESSAGE);
        }
        muat();
        lompatKeBulanAgenda();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        gBulan = new javax.swing.ButtonGroup();
        mainPanel = new javax.swing.JPanel();
        panelUtama = new javax.swing.JPanel();
        panelKartuAgenda = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        scrollAgenda = new javax.swing.JScrollPane();
        panelAgenda = new javax.swing.JPanel();
        panelKartuKalender = new javax.swing.JPanel();
        panelTampilan = new javax.swing.JPanel();
        panelLegenda = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        lBulan = new javax.swing.JLabel();
        btnNext = new javax.swing.JButton();
        btnPrev = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        bBulanan = new javax.swing.JToggleButton();
        bDaftar = new javax.swing.JToggleButton();
        cTahun = new javax.swing.JComboBox<>();
        jPanel2 = new javax.swing.JPanel();
        lSelamatNama = new javax.swing.JLabel();
        btnTambah = new javax.swing.JButton();
        btnSalin = new javax.swing.JButton();
        btnHariLibur = new javax.swing.JButton();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setLayout(new java.awt.BorderLayout());

        mainPanel.setLayout(new java.awt.BorderLayout());

        panelUtama.setLayout(new java.awt.BorderLayout(24, 0));

        panelKartuAgenda.setBackground(new java.awt.Color(255, 255, 255));
        panelKartuAgenda.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panelKartuAgenda.setPreferredSize(new java.awt.Dimension(350, 584));

        jLabel1.setFont(new java.awt.Font("Poppins Medium", 0, 18)); // NOI18N
        jLabel1.setText("Agenda bulan ini");

        panelAgenda.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout panelAgendaLayout = new javax.swing.GroupLayout(panelAgenda);
        panelAgenda.setLayout(panelAgendaLayout);
        panelAgendaLayout.setHorizontalGroup(
            panelAgendaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 315, Short.MAX_VALUE)
        );
        panelAgendaLayout.setVerticalGroup(
            panelAgendaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 245, Short.MAX_VALUE)
        );

        scrollAgenda.setViewportView(panelAgenda);

        javax.swing.GroupLayout panelKartuAgendaLayout = new javax.swing.GroupLayout(panelKartuAgenda);
        panelKartuAgenda.setLayout(panelKartuAgendaLayout);
        panelKartuAgendaLayout.setHorizontalGroup(
            panelKartuAgendaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKartuAgendaLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 236, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(66, Short.MAX_VALUE))
            .addGroup(panelKartuAgendaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(scrollAgenda, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
        );
        panelKartuAgendaLayout.setVerticalGroup(
            panelKartuAgendaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKartuAgendaLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(scrollAgenda, javax.swing.GroupLayout.DEFAULT_SIZE, 168, Short.MAX_VALUE)
                .addGap(299, 299, 299))
        );

        panelUtama.add(panelKartuAgenda, java.awt.BorderLayout.LINE_END);

        panelKartuKalender.setBackground(new java.awt.Color(255, 255, 255));
        panelKartuKalender.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panelKartuKalender.setLayout(new java.awt.BorderLayout(0, 16));

        panelTampilan.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout panelTampilanLayout = new javax.swing.GroupLayout(panelTampilan);
        panelTampilan.setLayout(panelTampilanLayout);
        panelTampilanLayout.setHorizontalGroup(
            panelTampilanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 688, Short.MAX_VALUE)
        );
        panelTampilanLayout.setVerticalGroup(
            panelTampilanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 391, Short.MAX_VALUE)
        );

        panelKartuKalender.add(panelTampilan, java.awt.BorderLayout.CENTER);

        panelLegenda.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout panelLegendaLayout = new javax.swing.GroupLayout(panelLegenda);
        panelLegenda.setLayout(panelLegendaLayout);
        panelLegendaLayout.setHorizontalGroup(
            panelLegendaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 688, Short.MAX_VALUE)
        );
        panelLegendaLayout.setVerticalGroup(
            panelLegendaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 24, Short.MAX_VALUE)
        );

        panelKartuKalender.add(panelLegenda, java.awt.BorderLayout.SOUTH);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        lBulan.setFont(new java.awt.Font("Poppins Medium", 0, 18)); // NOI18N
        lBulan.setText("November 2026");

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setLayout(new java.awt.GridLayout(1, 0, 16, 0));

        gBulan.add(bBulanan);
        bBulanan.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        bBulanan.setText("Bulanan");
        bBulanan.setPreferredSize(new java.awt.Dimension(116, 41));
        jPanel3.add(bBulanan);

        gBulan.add(bDaftar);
        bDaftar.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        bDaftar.setText("Daftar");
        bDaftar.setPreferredSize(new java.awt.Dimension(116, 41));
        jPanel3.add(bDaftar);

        cTahun.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cTahun.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cTahun, javax.swing.GroupLayout.PREFERRED_SIZE, 351, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btnPrev, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(lBulan, javax.swing.GroupLayout.PREFERRED_SIZE, 172, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnNext, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(71, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnPrev, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNext, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lBulan, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 12, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cTahun))
                .addContainerGap())
        );

        panelKartuKalender.add(jPanel1, java.awt.BorderLayout.NORTH);

        panelUtama.add(panelKartuKalender, java.awt.BorderLayout.CENTER);

        mainPanel.add(panelUtama, java.awt.BorderLayout.CENTER);

        jPanel2.setPreferredSize(new java.awt.Dimension(1083, 89));

        lSelamatNama.setFont(new java.awt.Font("Poppins SemiBold", 0, 28)); // NOI18N
        lSelamatNama.setText("Kalender Akademik");

        btnTambah.setBackground(new java.awt.Color(35, 127, 234));
        btnTambah.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnTambah.setForeground(new java.awt.Color(255, 255, 255));
        btnTambah.setText("Tambah Agenda");
        btnTambah.setIconTextGap(8);
        btnTambah.setMaximumSize(new java.awt.Dimension(232, 56));
        btnTambah.setMinimumSize(new java.awt.Dimension(232, 56));
        btnTambah.setPreferredSize(new java.awt.Dimension(232, 56));
        btnTambah.addActionListener(this::btnTambahActionPerformed);

        btnSalin.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnSalin.setText("Salin dari tahun lalu");

        btnHariLibur.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnHariLibur.setText("Hari Libur Mingguan");
        btnHariLibur.addActionListener(this::btnHariLiburActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(lSelamatNama)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 92, Short.MAX_VALUE)
                .addComponent(btnHariLibur, javax.swing.GroupLayout.PREFERRED_SIZE, 214, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addComponent(btnSalin, javax.swing.GroupLayout.PREFERRED_SIZE, 214, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29)
                .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(lSelamatNama)
                .addGap(0, 46, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSalin, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHariLibur, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16))
        );

        mainPanel.add(jPanel2, java.awt.BorderLayout.PAGE_START);

        add(mainPanel, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnTambahActionPerformed

    private void btnHariLiburActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHariLiburActionPerformed
        // TODO add your handling code here:
        JPanel p = new JPanel(new GridLayout(0, 1));
        p.add(new JLabel("Pilih hari libur mingguan:"));
        javax.swing.JCheckBox[] cb = new javax.swing.JCheckBox[7];
        for (java.time.DayOfWeek d : java.time.DayOfWeek.values()) {
            cb[d.getValue() - 1] = new javax.swing.JCheckBox(modelHariLibur.namaHari(d),
                    modelHariLibur.hariMingguan().contains(d));
            p.add(cb[d.getValue() - 1]);
        }
        int ok = JOptionPane.showConfirmDialog(this, p, "Hari Libur Mingguan",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) {
            return;
        }
        java.util.Set<java.time.DayOfWeek> pilih = java.util.EnumSet.noneOf(java.time.DayOfWeek.class);
        for (java.time.DayOfWeek d : java.time.DayOfWeek.values()) {
            if (cb[d.getValue() - 1].isSelected()) {
                pilih.add(d);
            }
        }
        if (modelHariLibur.simpanHariMingguan(pilih)) {
            gambar();
        } else {
            JOptionPane.showMessageDialog(this, "Pengaturan belum tersimpan.");
        }
    }//GEN-LAST:event_btnHariLiburActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JToggleButton bBulanan;
    private javax.swing.JToggleButton bDaftar;
    private javax.swing.JButton btnHariLibur;
    private javax.swing.JButton btnNext;
    private javax.swing.JButton btnPrev;
    private javax.swing.JButton btnSalin;
    private javax.swing.JButton btnTambah;
    private javax.swing.JComboBox<String> cTahun;
    private javax.swing.ButtonGroup gBulan;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JLabel lBulan;
    private javax.swing.JLabel lSelamatNama;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JPanel panelAgenda;
    private javax.swing.JPanel panelKartuAgenda;
    private javax.swing.JPanel panelKartuKalender;
    private javax.swing.JPanel panelLegenda;
    private javax.swing.JPanel panelTampilan;
    private javax.swing.JPanel panelUtama;
    private javax.swing.JScrollPane scrollAgenda;
    // End of variables declaration//GEN-END:variables
}
