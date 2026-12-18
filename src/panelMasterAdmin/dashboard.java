/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package panelMasterAdmin;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import config.koneksi;
import javax.swing.Box;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import java.sql.CallableStatement;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import models.modelDashboard;
import java.awt.BorderLayout;
import custom.PanelGrafikKehadiran1;
import custom.PanelKalenderDashboard;
import models.modelSekolah;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 *
 * @author ASUS
 */
public class dashboard extends javax.swing.JPanel {

    private static final int min_kalender = 300;
    private int tinggiInfo;

    private final modelDashboard model = new modelDashboard();
    private final PanelGrafikKehadiran1 grafik = new PanelGrafikKehadiran1();
    private final PanelKalenderDashboard kalender = new PanelKalenderDashboard();

    /**
     * Creates new form dashboard
     */
    public dashboard() {
        initComponents();
        if (models.Session.namaPengguna != null) {
            lblSapaan.setText("Selamat Pagi, " + models.Session.namaPengguna); // sesuaikan nama JLabel sapaan di dashboard.java
        }
        
        kalender.setOnLihatSemua(() -> pindah("kalender"));

        radiusPanel();

        iconDashboard();

        setupPanelKanan();

        muatRingkasan();

        panelKalender.removeAll();
        panelKalender.setLayout(new BorderLayout());
        panelKalender.add(kalender, BorderLayout.CENTER);
        kalender.setOnLihatSemua(() -> pindah("kalender akademik")); // samakan dengan nama di frameAdmin.bukaPanel()
        panelKalender.revalidate();
        panelKalender.repaint();

        panelGrafik.removeAll();
        panelGrafik.setLayout(new BorderLayout());
        panelGrafik.add(jLabel1, BorderLayout.NORTH); // pertahankan judul "Rekap Kehadiran Mingguan"
        panelGrafik.add(grafik, BorderLayout.CENTER);
        panelGrafik.revalidate();
        panelGrafik.repaint();
        
        p.setLayout(new javax.swing.BoxLayout(p, javax.swing.BoxLayout.Y_AXIS));
        tblAktivitas.setBorder(null);
        loadDashboard();

        panelInfo.add(Box.createVerticalStrut(16), 1);

        pasangKlikKotak(pTotalSiswa, "siswa");
        pasangKlikKotak(pTotalGuru, "guru");
        pasangKlikKotak(pTotalKelas, "kelas");
        pasangKlikKotak(pTotalMapel, "mata pelajaran");
        pasangKlikKotak(pSekolah, "profil sekolah");
        pasangKlikKotak(pSemester, "tahun ajaran");
        pasangKlikKotak(pAktivitas, "log");
    }

    private void iconDashboard() {
        iconGuru.setIcon(new FlatSVGIcon("iconPanel/iconDashboardGuru.svg", 52, 52));
        iconKelas.setIcon(new FlatSVGIcon("iconPanel/iconDashboardKelas.svg", 52, 52));
        iconSiswa.setIcon(new FlatSVGIcon("iconPanel/iconDashboardSiswa.svg", 52, 52));
        iconMapel.setIcon(new FlatSVGIcon("iconPanel/iconDashboardMapel.svg", 52, 52));

        bSiswa.setIcon(new FlatSVGIcon("iconPanel/arrowDashboard.svg", 32, 32));
        bGuru.setIcon(new FlatSVGIcon("iconPanel/arrowDashboard.svg", 32, 32));
        bKelas.setIcon(new FlatSVGIcon("iconPanel/arrowDashboard.svg", 32, 32));
        bMapel.setIcon(new FlatSVGIcon("iconPanel/arrowDashboard.svg", 32, 32));
        bSekolah.setIcon(new FlatSVGIcon("iconPanel/arrowDashboard.svg", 32, 32));
        bTahun.setIcon(new FlatSVGIcon("iconPanel/arrowDashboard.svg", 32, 32));
        bLog.setIcon(new FlatSVGIcon("iconPanel/arrowDashboard.svg", 32, 32));

        iconAktivitas.setIcon(new FlatSVGIcon("iconPanel/iconAktivitas.svg", 32, 32));
        iconProfilSekolah.setIcon(new FlatSVGIcon("iconPanel/dashboardInfoSekolah.svg", 32, 32));
        iconTahunAjaran.setIcon(new FlatSVGIcon("iconPanel/tahunAjaran.svg", 32, 32));
    }

    private void radiusPanel() {
        pTotalSiswa.putClientProperty("FlatLaf.style", "arc: 15");
        pTotalGuru.putClientProperty("FlatLaf.style", "arc: 15");
        pTotalKelas.putClientProperty("FlatLaf.style", "arc: 15");
        pTotalMapel.putClientProperty("FlatLaf.style", "arc: 15");
        panelGrafik.putClientProperty("FlatLaf.style", "arc: 15");
        pAktivitas.putClientProperty("FlatLaf.style", "arc: 15");
        pSekolah.putClientProperty("FlatLaf.style", "arc: 15");
        pSemester.putClientProperty("FlatLaf.style", "arc: 15");
    }

    private void setupPanelKanan() {
        tinggiInfo = panelInfo.getPreferredSize().height + 16;

        panelKanan.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                aturInfo();
            }
        });
        aturInfo();
    }

    private void aturInfo() {
        boolean cukup = panelKanan.getHeight() >= min_kalender + tinggiInfo;

        if (panelInfo.isVisible() != cukup) {
            panelInfo.setVisible(cukup);
            panelKanan.revalidate();
            panelKanan.repaint();
        }
    }

    private void muatRingkasan() {

        //Query untuk membuat STORED PROCEDURE sp_dashboard_ringkasan()
        //  USE siakadhitakelompok2;
        //  DELIMITER //
        // CREATE PROCEDURE sp_dashboard_ringkasan()
        // BEGIN
        // SELECT
        // (SELECT COUNT(*) FROM siswa WHERE status_siswa = 'A') AS total_siswa,
        // (SELECT COUNT(*) FROM guru  WHERE status_guru  = 'A') AS total_guru,
        // (SELECT COUNT(*) FROM kelas)
        // (SELECT COUNT(*) FROM mapel WHERE status_mapel = 'A') AS total_mapel;
        // END //
        // DELIMITER ;
        // CALL sp_dashboard_ringkasan();
        try {
            //membuka koneksi ke database MySQL
            Connection conn = koneksi.getConnection();
            //Menyiapkan pemanggilan stored procedure sp_dashboard_ringkasan
            CallableStatement cs = conn.prepareCall("{CALL sp_dashboard_ringkasan()}");
            //Menjalankan procedure dan menyimpan hasilnya(1 baris, 4 kolom) ke ResultSet
            ResultSet rs = cs.executeQuery();
            //pindah ke baris hasil pertama, true jika ada datanya
            if (rs.next()) {
                //ambil nilai kolom total_siswa(angka) lalu diubah ke teks, kemudian ditampilkan di label lblTotalSiswa
                lblTotalSiswa.setText(String.valueOf(rs.getInt("total_siswa")));
                //ambil nilai kolom total_guru(angka) lalu diubah ke teks, kemudian ditampilkan di label lblTotalGuru
                lblTotalGuru.setText(String.valueOf(rs.getInt("total_guru")));
                //ambil nilai kolom total_kelas(angka) lalu diubah ke teks, kemudian ditampilkan di label lblTotalKelas
                lblTotalKelas.setText(String.valueOf(rs.getInt("total_kelas")));
                //ambil nilai kolom total_mapel(angka) lalu diubah ke teks, kemudian ditampilkan di label lblTotalMapel
                lblTotalMapel.setText(String.valueOf(rs.getInt("total_mapel")));
            }

        } catch (SQLException sQLException) {
        }
    }

    private void pindah(String namaPanel) {
        java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(this);
        if (w instanceof frame.frameAdmin) {
            ((frame.frameAdmin) w).bukaPanel(namaPanel);
        }
    }

    private void pasangKlikKotak(java.awt.Component comp, String namaPanel) {
        // tombol panah biarkan pakai actionPerformed sendiri
        if (comp instanceof javax.swing.AbstractButton) {
            return;
        }

        comp.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        comp.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (javax.swing.SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 1) {
                    pindah(namaPanel);
                }
            }
        });

        if (comp instanceof java.awt.Container) {
            for (java.awt.Component anak : ((java.awt.Container) comp).getComponents()) {
                pasangKlikKotak(anak, namaPanel);
            }
        }
    }

    void loadDashboard() {
        if (models.Session.namaPengguna != null) {
            lblSapaan.setText(modelDashboard.getSalam() + ", " + models.Session.namaPengguna);
        }

        lblTotalSiswa.setText(String.valueOf(model.getTotalSiswa()));
        lblTotalGuru.setText(String.valueOf(model.getTotalGuru()));
        lblTotalKelas.setText(String.valueOf(model.getTotalKelas()));
        lblTotalMapel.setText(String.valueOf(model.getTotalMapel()));

        modelSekolah s = modelSekolah.tampil();
        if (s != null) {
            lblNamaSekolah.setText(s.getNamaSekolah());
            lblAlamatSekolah.setText(gabungTeks(", ",
                    s.getAlamat(), s.getDesa(), s.getKecamatan(), s.getKabupaten()));
            lblSosmedSekolah.setText(gabungTeks(" | ",
                    s.getWebsite(), s.getEmail(), s.getNoTelepon()));
            tampilkanLogoSekolah(s.getLogo());
        } else {
            lblNamaSekolah.setText("-");
            lblAlamatSekolah.setText("-");
            lblSosmedSekolah.setText("-");
            tampilkanLogoSekolah(null);
        }

        modelDashboard.TahunAjaranAktif t = model.getTahunAjaranAktif();
        lblTahunAjaran.setText("Tahun Ajaran " + t.tahun);
        lblSemester.setText("Semester " + t.semester);

        p.removeAll();
        List<modelDashboard.LogAktivitas> daftar = model.getLogAktivitasHariIni(10);
        if (daftar.isEmpty()) {
            javax.swing.JLabel kosong = new javax.swing.JLabel("Belum ada aktivitas hari ini");
            kosong.setFont(new java.awt.Font("Poppins", 0, 13));
            kosong.setForeground(new java.awt.Color(148, 163, 184));
            p.add(kosong);
        } else {
            for (modelDashboard.LogAktivitas log : daftar) {
                p.add(new card.cardAktivitasDAdmin(
                        log.namaPengguna, log.aksi, log.keterangan, log.waktu));
                p.add(Box.createVerticalStrut(8));
            }
        }
        p.revalidate();
        p.repaint();
        grafik.setData(model.getRekapKehadiranMingguan());
        kalender.muat();
       
    }
    
    private String gabungTeks(String pemisah, String... bagian) {
        StringBuilder sb = new StringBuilder();
        for (String b : bagian) {
            if (b != null && !b.trim().isEmpty()) {
                if (sb.length() > 0) sb.append(pemisah);
                sb.append(b.trim());
            }
        }
        return sb.toString();
    }

    private void tampilkanLogoSekolah(String pathLogo) {
        lLogoSekolah.setText("");
        if (pathLogo == null || pathLogo.trim().isEmpty()) {
            lLogoSekolah.setIcon(null);
            return;
        }

        String normalizedPath = pathLogo.trim()
                .replace("\\", File.separator)
                .replace("/", File.separator);
        File fileLogo = new File(normalizedPath);

        if (!fileLogo.exists()) {
            System.err.println("File logo tidak ditemukan: " + fileLogo.getAbsolutePath());
            lLogoSekolah.setIcon(null);
            return;
        }

        try {
            BufferedImage img = ImageIO.read(fileLogo);
            if (img == null) {
                lLogoSekolah.setIcon(null);
                return;
            }

            int maxUkuran = 88;
            double skala = Math.min(
                    (double) maxUkuran / img.getWidth(),
                    (double) maxUkuran / img.getHeight()
            );
            int lebarBaru = Math.max(1, (int) Math.round(img.getWidth() * skala));
            int tinggiBaru = Math.max(1, (int) Math.round(img.getHeight() * skala));

            BufferedImage hasil = new BufferedImage(lebarBaru, tinggiBaru, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = hasil.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.drawImage(img, 0, 0, lebarBaru, tinggiBaru, null);
            g2.dispose();

            lLogoSekolah.setIcon(new ImageIcon(hasil));
        } catch (Exception e) {
            e.printStackTrace();
            lLogoSekolah.setIcon(null);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        lblSapaan = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        pTotalSiswa = new javax.swing.JPanel();
        iconSiswa = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        lblTotalSiswa = new javax.swing.JLabel();
        bSiswa = new javax.swing.JButton();
        pTotalGuru = new javax.swing.JPanel();
        iconGuru = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        lblTotalGuru = new javax.swing.JLabel();
        bGuru = new javax.swing.JButton();
        pTotalKelas = new javax.swing.JPanel();
        iconKelas = new javax.swing.JLabel();
        jPanel11 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        lblTotalKelas = new javax.swing.JLabel();
        bKelas = new javax.swing.JButton();
        pTotalMapel = new javax.swing.JPanel();
        iconMapel = new javax.swing.JLabel();
        jPanel12 = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        lblTotalMapel = new javax.swing.JLabel();
        bMapel = new javax.swing.JButton();
        jPanel8 = new javax.swing.JPanel();
        panelKanan = new javax.swing.JPanel();
        panelInfo = new javax.swing.JPanel();
        pSekolah = new javax.swing.JPanel();
        pProfilSekolah = new javax.swing.JPanel();
        lLogoSekolah = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        lblNamaSekolah = new javax.swing.JLabel();
        lblSosmedSekolah = new javax.swing.JLabel();
        lblAlamatSekolah = new javax.swing.JLabel();
        jPanel18 = new javax.swing.JPanel();
        bSekolah = new javax.swing.JButton();
        iconProfilSekolah = new javax.swing.JLabel();
        pSemester = new javax.swing.JPanel();
        jPanel19 = new javax.swing.JPanel();
        bTahun = new javax.swing.JButton();
        iconTahunAjaran = new javax.swing.JLabel();
        jPanel20 = new javax.swing.JPanel();
        lblTahunAjaran = new javax.swing.JLabel();
        lblSemester = new javax.swing.JLabel();
        panelKalender = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        panelGrafik = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel15 = new javax.swing.JPanel();
        jPanel16 = new javax.swing.JPanel();
        jPanel17 = new javax.swing.JPanel();
        jProgressBar1 = new javax.swing.JProgressBar();
        jProgressBar2 = new javax.swing.JProgressBar();
        jProgressBar3 = new javax.swing.JProgressBar();
        jProgressBar4 = new javax.swing.JProgressBar();
        pAktivitas = new javax.swing.JPanel();
        jPanel13 = new javax.swing.JPanel();
        iconAktivitas = new javax.swing.JLabel();
        bLog = new javax.swing.JButton();
        tblAktivitas = new javax.swing.JScrollPane();
        p = new javax.swing.JPanel();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                formComponentShown(evt);
            }
        });
        setLayout(new java.awt.BorderLayout());

        jPanel2.setPreferredSize(new java.awt.Dimension(1083, 89));

        lblSapaan.setFont(new java.awt.Font("Poppins SemiBold", 0, 28)); // NOI18N
        lblSapaan.setText("Selamat Pagi, nama yang login");

        jLabel3.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(106, 109, 127));
        jLabel3.setText("Di Sistem Informasi Akademik(HITA)");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 309, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblSapaan, javax.swing.GroupLayout.PREFERRED_SIZE, 517, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(706, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addComponent(lblSapaan, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel3)
                .addGap(18, 18, 18))
        );

        add(jPanel2, java.awt.BorderLayout.PAGE_START);

        jPanel6.setLayout(new java.awt.BorderLayout());

        jPanel1.setMinimumSize(new java.awt.Dimension(1035, 106));
        jPanel1.setPreferredSize(new java.awt.Dimension(1035, 106));
        jPanel1.setLayout(new java.awt.GridLayout(1, 4, 16, 0));

        pTotalSiswa.setBackground(new java.awt.Color(255, 255, 255));
        pTotalSiswa.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        pTotalSiswa.setLayout(new java.awt.BorderLayout(8, 0));

        iconSiswa.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        iconSiswa.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        iconSiswa.setPreferredSize(new java.awt.Dimension(64, 64));
        pTotalSiswa.add(iconSiswa, java.awt.BorderLayout.LINE_START);

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setLayout(new java.awt.BorderLayout());

        jLabel4.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        jLabel4.setText("Total Siswa");
        jPanel5.add(jLabel4, java.awt.BorderLayout.PAGE_START);

        lblTotalSiswa.setFont(new java.awt.Font("Poppins SemiBold", 0, 24)); // NOI18N
        lblTotalSiswa.setText("1000");
        jPanel5.add(lblTotalSiswa, java.awt.BorderLayout.CENTER);

        pTotalSiswa.add(jPanel5, java.awt.BorderLayout.CENTER);

        bSiswa.setBorder(null);
        bSiswa.setContentAreaFilled(false);
        bSiswa.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        bSiswa.setMaximumSize(new java.awt.Dimension(36, 36));
        bSiswa.setMinimumSize(new java.awt.Dimension(36, 36));
        bSiswa.setPreferredSize(new java.awt.Dimension(36, 36));
        bSiswa.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        bSiswa.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        bSiswa.addActionListener(this::bSiswaActionPerformed);
        pTotalSiswa.add(bSiswa, java.awt.BorderLayout.LINE_END);

        jPanel1.add(pTotalSiswa);

        pTotalGuru.setBackground(new java.awt.Color(255, 255, 255));
        pTotalGuru.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        pTotalGuru.setLayout(new java.awt.BorderLayout(8, 0));

        iconGuru.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        iconGuru.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        iconGuru.setPreferredSize(new java.awt.Dimension(64, 64));
        pTotalGuru.add(iconGuru, java.awt.BorderLayout.LINE_START);

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setLayout(new java.awt.BorderLayout());

        jLabel8.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        jLabel8.setText("Total Guru");
        jPanel7.add(jLabel8, java.awt.BorderLayout.PAGE_START);

        lblTotalGuru.setFont(new java.awt.Font("Poppins SemiBold", 0, 24)); // NOI18N
        lblTotalGuru.setText("1000");
        jPanel7.add(lblTotalGuru, java.awt.BorderLayout.CENTER);

        pTotalGuru.add(jPanel7, java.awt.BorderLayout.CENTER);

        bGuru.setBorder(null);
        bGuru.setContentAreaFilled(false);
        bGuru.setMaximumSize(new java.awt.Dimension(36, 36));
        bGuru.setMinimumSize(new java.awt.Dimension(36, 36));
        bGuru.setPreferredSize(new java.awt.Dimension(36, 36));
        bGuru.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        bGuru.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        bGuru.addActionListener(this::bGuruActionPerformed);
        pTotalGuru.add(bGuru, java.awt.BorderLayout.LINE_END);

        jPanel1.add(pTotalGuru);

        pTotalKelas.setBackground(new java.awt.Color(255, 255, 255));
        pTotalKelas.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        pTotalKelas.setLayout(new java.awt.BorderLayout(8, 0));

        iconKelas.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        iconKelas.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        iconKelas.setPreferredSize(new java.awt.Dimension(64, 64));
        pTotalKelas.add(iconKelas, java.awt.BorderLayout.LINE_START);

        jPanel11.setBackground(new java.awt.Color(255, 255, 255));
        jPanel11.setLayout(new java.awt.BorderLayout());

        jLabel11.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        jLabel11.setText("Total Kelas");
        jPanel11.add(jLabel11, java.awt.BorderLayout.PAGE_START);

        lblTotalKelas.setFont(new java.awt.Font("Poppins SemiBold", 0, 24)); // NOI18N
        lblTotalKelas.setText("1000");
        jPanel11.add(lblTotalKelas, java.awt.BorderLayout.CENTER);

        pTotalKelas.add(jPanel11, java.awt.BorderLayout.CENTER);

        bKelas.setBorder(null);
        bKelas.setContentAreaFilled(false);
        bKelas.setMaximumSize(new java.awt.Dimension(36, 36));
        bKelas.setMinimumSize(new java.awt.Dimension(36, 36));
        bKelas.setPreferredSize(new java.awt.Dimension(36, 36));
        bKelas.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        bKelas.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        bKelas.addActionListener(this::bKelasActionPerformed);
        pTotalKelas.add(bKelas, java.awt.BorderLayout.LINE_END);

        jPanel1.add(pTotalKelas);

        pTotalMapel.setBackground(new java.awt.Color(255, 255, 255));
        pTotalMapel.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        pTotalMapel.setLayout(new java.awt.BorderLayout(8, 0));

        iconMapel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        iconMapel.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        iconMapel.setPreferredSize(new java.awt.Dimension(64, 64));
        pTotalMapel.add(iconMapel, java.awt.BorderLayout.LINE_START);

        jPanel12.setBackground(new java.awt.Color(255, 255, 255));
        jPanel12.setLayout(new java.awt.BorderLayout());

        jLabel14.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        jLabel14.setText("Mata Pelajaran");
        jPanel12.add(jLabel14, java.awt.BorderLayout.PAGE_START);

        lblTotalMapel.setFont(new java.awt.Font("Poppins SemiBold", 0, 24)); // NOI18N
        lblTotalMapel.setText("1000");
        jPanel12.add(lblTotalMapel, java.awt.BorderLayout.CENTER);

        pTotalMapel.add(jPanel12, java.awt.BorderLayout.CENTER);

        bMapel.setBorder(null);
        bMapel.setContentAreaFilled(false);
        bMapel.setMaximumSize(new java.awt.Dimension(36, 36));
        bMapel.setMinimumSize(new java.awt.Dimension(36, 36));
        bMapel.setPreferredSize(new java.awt.Dimension(36, 36));
        bMapel.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        bMapel.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        bMapel.addActionListener(this::bMapelActionPerformed);
        pTotalMapel.add(bMapel, java.awt.BorderLayout.LINE_END);

        jPanel1.add(pTotalMapel);

        jPanel6.add(jPanel1, java.awt.BorderLayout.NORTH);

        jPanel8.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 1, 1, 1));
        jPanel8.setLayout(new java.awt.BorderLayout());

        panelKanan.setLayout(new java.awt.BorderLayout(0, 16));

        panelInfo.setPreferredSize(new java.awt.Dimension(556, 320));
        panelInfo.setLayout(new javax.swing.BoxLayout(panelInfo, javax.swing.BoxLayout.Y_AXIS));

        pSekolah.setBackground(new java.awt.Color(255, 255, 255));
        pSekolah.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        pSekolah.setMaximumSize(new java.awt.Dimension(556, 152));
        pSekolah.setMinimumSize(new java.awt.Dimension(556, 152));
        pSekolah.setPreferredSize(new java.awt.Dimension(556, 152));
        pSekolah.setLayout(new java.awt.BorderLayout());

        pProfilSekolah.setBackground(new java.awt.Color(243, 246, 251));
        pProfilSekolah.setLayout(new java.awt.BorderLayout(8, 0));

        lLogoSekolah.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lLogoSekolah.setMaximumSize(new java.awt.Dimension(105, 105));
        lLogoSekolah.setMinimumSize(new java.awt.Dimension(105, 105));
        lLogoSekolah.setPreferredSize(new java.awt.Dimension(105, 105));
        pProfilSekolah.add(lLogoSekolah, java.awt.BorderLayout.WEST);

        jPanel3.setBackground(new java.awt.Color(243, 246, 251));
        jPanel3.setLayout(new java.awt.BorderLayout(8, 0));

        lblNamaSekolah.setFont(new java.awt.Font("Poppins SemiBold", 0, 18)); // NOI18N
        lblNamaSekolah.setText("Nama Sekolah");
        lblNamaSekolah.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        lblNamaSekolah.setMaximumSize(new java.awt.Dimension(37, 37));
        lblNamaSekolah.setMinimumSize(new java.awt.Dimension(37, 37));
        lblNamaSekolah.setPreferredSize(new java.awt.Dimension(37, 37));
        jPanel3.add(lblNamaSekolah, java.awt.BorderLayout.PAGE_START);

        lblSosmedSekolah.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        lblSosmedSekolah.setForeground(new java.awt.Color(130, 130, 130));
        lblSosmedSekolah.setText("sosmet sekolah");
        lblSosmedSekolah.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        lblSosmedSekolah.setPreferredSize(new java.awt.Dimension(37, 34));
        jPanel3.add(lblSosmedSekolah, java.awt.BorderLayout.PAGE_END);

        lblAlamatSekolah.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        lblAlamatSekolah.setForeground(new java.awt.Color(130, 130, 130));
        lblAlamatSekolah.setText("alamat sekolah");
        jPanel3.add(lblAlamatSekolah, java.awt.BorderLayout.CENTER);

        pProfilSekolah.add(jPanel3, java.awt.BorderLayout.CENTER);

        pSekolah.add(pProfilSekolah, java.awt.BorderLayout.CENTER);

        jPanel18.setBackground(new java.awt.Color(255, 255, 255));
        jPanel18.setMaximumSize(new java.awt.Dimension(540, 31));
        jPanel18.setMinimumSize(new java.awt.Dimension(540, 31));
        jPanel18.setPreferredSize(new java.awt.Dimension(540, 31));
        jPanel18.setLayout(new java.awt.BorderLayout());

        bSekolah.setBorder(null);
        bSekolah.setContentAreaFilled(false);
        bSekolah.setMaximumSize(new java.awt.Dimension(36, 36));
        bSekolah.setMinimumSize(new java.awt.Dimension(36, 36));
        bSekolah.setPreferredSize(new java.awt.Dimension(36, 36));
        bSekolah.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        bSekolah.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        bSekolah.addActionListener(this::bSekolahActionPerformed);
        jPanel18.add(bSekolah, java.awt.BorderLayout.LINE_END);

        iconProfilSekolah.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        iconProfilSekolah.setText("Informasi Sekolah");
        iconProfilSekolah.setIconTextGap(8);
        iconProfilSekolah.setMaximumSize(new java.awt.Dimension(37, 31));
        iconProfilSekolah.setMinimumSize(new java.awt.Dimension(37, 31));
        iconProfilSekolah.setPreferredSize(new java.awt.Dimension(37, 31));
        jPanel18.add(iconProfilSekolah, java.awt.BorderLayout.CENTER);

        pSekolah.add(jPanel18, java.awt.BorderLayout.PAGE_START);

        panelInfo.add(pSekolah);

        pSemester.setBackground(new java.awt.Color(255, 255, 255));
        pSemester.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        pSemester.setMaximumSize(new java.awt.Dimension(556, 152));
        pSemester.setMinimumSize(new java.awt.Dimension(556, 152));
        pSemester.setLayout(new java.awt.BorderLayout());

        jPanel19.setBackground(new java.awt.Color(255, 255, 255));
        jPanel19.setMaximumSize(new java.awt.Dimension(540, 31));
        jPanel19.setMinimumSize(new java.awt.Dimension(540, 31));
        jPanel19.setPreferredSize(new java.awt.Dimension(540, 31));
        jPanel19.setLayout(new java.awt.BorderLayout());

        bTahun.setBorder(null);
        bTahun.setContentAreaFilled(false);
        bTahun.setMaximumSize(new java.awt.Dimension(36, 36));
        bTahun.setMinimumSize(new java.awt.Dimension(36, 36));
        bTahun.setPreferredSize(new java.awt.Dimension(36, 36));
        bTahun.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        bTahun.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        bTahun.addActionListener(this::bTahunActionPerformed);
        jPanel19.add(bTahun, java.awt.BorderLayout.LINE_END);

        iconTahunAjaran.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        iconTahunAjaran.setText("Tahun Ajaran Aktif");
        iconTahunAjaran.setIconTextGap(8);
        iconTahunAjaran.setMaximumSize(new java.awt.Dimension(37, 31));
        iconTahunAjaran.setMinimumSize(new java.awt.Dimension(37, 31));
        iconTahunAjaran.setPreferredSize(new java.awt.Dimension(37, 31));
        jPanel19.add(iconTahunAjaran, java.awt.BorderLayout.CENTER);

        pSemester.add(jPanel19, java.awt.BorderLayout.PAGE_START);

        jPanel20.setBackground(new java.awt.Color(255, 255, 255));
        jPanel20.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 47, 18, 47));
        jPanel20.setLayout(new java.awt.BorderLayout());

        lblTahunAjaran.setFont(new java.awt.Font("Poppins SemiBold", 0, 26)); // NOI18N
        lblTahunAjaran.setText("Tahun Ajaran");
        lblTahunAjaran.setMaximumSize(new java.awt.Dimension(43, 24));
        lblTahunAjaran.setMinimumSize(new java.awt.Dimension(43, 24));
        lblTahunAjaran.setPreferredSize(new java.awt.Dimension(43, 24));
        jPanel20.add(lblTahunAjaran, java.awt.BorderLayout.CENTER);

        lblSemester.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        lblSemester.setText("Semester");
        jPanel20.add(lblSemester, java.awt.BorderLayout.PAGE_END);

        pSemester.add(jPanel20, java.awt.BorderLayout.CENTER);

        panelInfo.add(pSemester);

        panelKanan.add(panelInfo, java.awt.BorderLayout.PAGE_END);

        panelKalender.setBackground(new java.awt.Color(255, 255, 255));
        panelKalender.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 16, 1));

        javax.swing.GroupLayout panelKalenderLayout = new javax.swing.GroupLayout(panelKalender);
        panelKalender.setLayout(panelKalenderLayout);
        panelKalenderLayout.setHorizontalGroup(
            panelKalenderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 554, Short.MAX_VALUE)
        );
        panelKalenderLayout.setVerticalGroup(
            panelKalenderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 78, Short.MAX_VALUE)
        );

        panelKanan.add(panelKalender, java.awt.BorderLayout.CENTER);

        jPanel8.add(panelKanan, java.awt.BorderLayout.LINE_END);

        jPanel10.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 16));
        jPanel10.setLayout(new java.awt.GridLayout(2, 1, 0, 16));

        panelGrafik.setBackground(new java.awt.Color(255, 255, 255));
        panelGrafik.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panelGrafik.setLayout(new java.awt.BorderLayout());

        jLabel1.setBackground(new java.awt.Color(255, 255, 255));
        jLabel1.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        jLabel1.setText("Rekap Kehadiran Mingguan");
        jLabel1.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        jLabel1.setPreferredSize(new java.awt.Dimension(37, 25));
        panelGrafik.add(jLabel1, java.awt.BorderLayout.PAGE_START);

        jPanel15.setBackground(new java.awt.Color(255, 255, 255));
        jPanel15.setPreferredSize(new java.awt.Dimension(476, 18));

        javax.swing.GroupLayout jPanel15Layout = new javax.swing.GroupLayout(jPanel15);
        jPanel15.setLayout(jPanel15Layout);
        jPanel15Layout.setHorizontalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 616, Short.MAX_VALUE)
        );
        jPanel15Layout.setVerticalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 18, Short.MAX_VALUE)
        );

        panelGrafik.add(jPanel15, java.awt.BorderLayout.PAGE_END);

        jPanel16.setBackground(new java.awt.Color(255, 255, 255));
        jPanel16.setLayout(new java.awt.GridLayout(1, 6));

        jPanel17.setBackground(new java.awt.Color(255, 255, 255));
        jPanel17.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
        jPanel17.setLayout(new java.awt.GridLayout(1, 4));
        jPanel17.add(jProgressBar1);
        jPanel17.add(jProgressBar2);
        jPanel17.add(jProgressBar3);
        jPanel17.add(jProgressBar4);

        jPanel16.add(jPanel17);

        panelGrafik.add(jPanel16, java.awt.BorderLayout.CENTER);

        jPanel10.add(panelGrafik);

        pAktivitas.setBackground(new java.awt.Color(255, 255, 255));
        pAktivitas.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        pAktivitas.setLayout(new java.awt.BorderLayout());

        jPanel13.setBackground(new java.awt.Color(255, 255, 255));
        jPanel13.setPreferredSize(new java.awt.Dimension(492, 40));

        iconAktivitas.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        iconAktivitas.setText("Aktivitas Terbaru");
        iconAktivitas.setIconTextGap(8);

        bLog.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        bLog.setForeground(new java.awt.Color(46, 120, 249));
        bLog.setText("Lihat Semua");
        bLog.setBorder(null);
        bLog.setContentAreaFilled(false);
        bLog.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        bLog.setIconTextGap(8);
        bLog.setMaximumSize(new java.awt.Dimension(36, 36));
        bLog.setMinimumSize(new java.awt.Dimension(36, 36));
        bLog.setPreferredSize(new java.awt.Dimension(36, 36));
        bLog.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        bLog.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        bLog.addActionListener(this::bLogActionPerformed);

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(iconAktivitas, javax.swing.GroupLayout.PREFERRED_SIZE, 206, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 261, Short.MAX_VALUE)
                .addComponent(bLog, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(bLog, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(iconAktivitas))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pAktivitas.add(jPanel13, java.awt.BorderLayout.PAGE_START);

        p.setBackground(new java.awt.Color(255, 255, 255));
        p.setLayout(new javax.swing.BoxLayout(p, javax.swing.BoxLayout.LINE_AXIS));
        tblAktivitas.setViewportView(p);

        pAktivitas.add(tblAktivitas, java.awt.BorderLayout.CENTER);

        jPanel10.add(pAktivitas);

        jPanel8.add(jPanel10, java.awt.BorderLayout.CENTER);

        jPanel6.add(jPanel8, java.awt.BorderLayout.CENTER);

        add(jPanel6, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void bSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bSiswaActionPerformed
        // TODO add your handling code here:
        pindah("siswa");
    }//GEN-LAST:event_bSiswaActionPerformed

    private void bGuruActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bGuruActionPerformed
        // TODO add your handling code here:
        pindah("guru");
    }//GEN-LAST:event_bGuruActionPerformed

    private void bKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bKelasActionPerformed
        // TODO add your handling code here:
        pindah("kelas");
    }//GEN-LAST:event_bKelasActionPerformed

    private void bMapelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bMapelActionPerformed
        // TODO add your handling code here:
        pindah("mata pelajaran");
    }//GEN-LAST:event_bMapelActionPerformed

    private void bSekolahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bSekolahActionPerformed
        // TODO add your handling code here:
        pindah("profil sekolah");
    }//GEN-LAST:event_bSekolahActionPerformed

    private void bTahunActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bTahunActionPerformed
        // TODO add your handling code here:
        pindah("tahun ajaran");
    }//GEN-LAST:event_bTahunActionPerformed

    private void bLogActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bLogActionPerformed
        // TODO add your handling code here:
        pindah("log");
    }//GEN-LAST:event_bLogActionPerformed

    private void formComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_formComponentShown
        // TODO add your handling code here:
        loadDashboard();
    }//GEN-LAST:event_formComponentShown


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton bGuru;
    private javax.swing.JButton bKelas;
    private javax.swing.JButton bLog;
    private javax.swing.JButton bMapel;
    private javax.swing.JButton bSekolah;
    private javax.swing.JButton bSiswa;
    private javax.swing.JButton bTahun;
    private javax.swing.JLabel iconAktivitas;
    private javax.swing.JLabel iconGuru;
    private javax.swing.JLabel iconKelas;
    private javax.swing.JLabel iconMapel;
    private javax.swing.JLabel iconProfilSekolah;
    private javax.swing.JLabel iconSiswa;
    private javax.swing.JLabel iconTahunAjaran;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JProgressBar jProgressBar1;
    private javax.swing.JProgressBar jProgressBar2;
    private javax.swing.JProgressBar jProgressBar3;
    private javax.swing.JProgressBar jProgressBar4;
    private javax.swing.JLabel lLogoSekolah;
    private javax.swing.JLabel lblAlamatSekolah;
    private javax.swing.JLabel lblNamaSekolah;
    private javax.swing.JLabel lblSapaan;
    private javax.swing.JLabel lblSemester;
    private javax.swing.JLabel lblSosmedSekolah;
    private javax.swing.JLabel lblTahunAjaran;
    private javax.swing.JLabel lblTotalGuru;
    private javax.swing.JLabel lblTotalKelas;
    private javax.swing.JLabel lblTotalMapel;
    private javax.swing.JLabel lblTotalSiswa;
    private javax.swing.JPanel p;
    private javax.swing.JPanel pAktivitas;
    private javax.swing.JPanel pProfilSekolah;
    private javax.swing.JPanel pSekolah;
    private javax.swing.JPanel pSemester;
    private javax.swing.JPanel pTotalGuru;
    private javax.swing.JPanel pTotalKelas;
    private javax.swing.JPanel pTotalMapel;
    private javax.swing.JPanel pTotalSiswa;
    private javax.swing.JPanel panelGrafik;
    private javax.swing.JPanel panelInfo;
    private javax.swing.JPanel panelKalender;
    private javax.swing.JPanel panelKanan;
    private javax.swing.JScrollPane tblAktivitas;
    // End of variables declaration//GEN-END:variables
}
