/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package popUp;

import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.ui.FlatLineBorder;
import helper.foto;
import java.awt.Color;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import javax.swing.JOptionPane;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import models.Session;

/**
 *
 * @author ASUS
 */
public class popUpProfilSaya extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(popUpProfilSaya.class.getName());

    /**
     * Creates new form popUpGuru
     */
    public popUpProfilSaya(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        radiusPanel();
        setReadOnly();
        tampilProfilSaya();

        setShape(new java.awt.geom.RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 30, 30));
        setLocationRelativeTo(parent);

        // Pastikan scrollbar selalu mulai dari paling atas
        javax.swing.SwingUtilities.invokeLater(() -> jScrollPane1.getVerticalScrollBar().setValue(0));
    }

    private void radiusPanel() {
        pFoto.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 25));
        pTTD.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 25));

        // Badge Status & Role melengkung seperti kapsul/pil
        jLabel2.putClientProperty("FlatLaf.style", "arc: 999");
        jLabel6.putClientProperty("FlatLaf.style", "arc: 999");

        panelUtama.putClientProperty("FlatLaf.style", "arc: 30");
    }

    // Kunci semua field agar murni view-only (tidak bisa diedit)
    private void setReadOnly() {
        tNamaGuru.setEditable(false);
        tNIP.setEditable(false);
        tJeniskelamin.setEditable(false);
        tStatusGuru.setEditable(false);
        tTempatLahir.setEditable(false);
        tTanggalLahir.setEditable(false);
        tAlamat.setEditable(false);
        tEmail.setEditable(false);
        tNoHP.setEditable(false);
    }

    private void tampilProfilSaya() {
        if (!Session.isLogin()) {
            return;
        }

        String role = Session.role != null ? Session.role : "";
        SimpleDateFormat sdf = new SimpleDateFormat("dd / MM / yyyy");

        try (Connection conn = config.koneksi.getConnection()) {
            if ("A".equalsIgnoreCase(role)) {
                // Login sebagai Admin -> khusus ambil dari tabel pengguna sesuai struktur database
                String sqlAdmin = "SELECT * FROM pengguna WHERE id_pengguna = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlAdmin)) {
                    ps.setString(1, Session.idPengguna);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        String nama = rs.getString("nama_pengguna");
                        String username = rs.getString("username");
                        String email = rs.getString("email") != null ? rs.getString("email") : "-";
                        String statusText = "A".equals(rs.getString("status_aktif")) ? "Aktif" : "Nonaktif";

                        // Header profil
                        jLabel3.setText(nama);
                        jLabel4.setText("Username : " + username);
                        setBadgeStatus(statusText);
                        jLabel6.setText("Admin");

                        // Sembunyikan TTD & hapus baris 3, 4, 5 dari panelForm agar GridLayout 2 baris penuh
                        jLabel5.setVisible(false);
                        pTTD.setVisible(false);
                        panelForm.remove(baris3);
                        panelForm.remove(baris4);
                        panelForm.remove(baris5);

                        // Judul & 2 baris field (2 kolom per baris) sesuai tabel pengguna
                        jLabel8.setText("Data Admin");
                        jLabel7.setText("Nama Pengguna");
                        jLabel9.setText("Username");
                        jLabel10.setText("Email");
                        jLabel11.setText("Status Akun");

                        tNamaGuru.setText(nama);
                        tNIP.setText(username);
                        tJeniskelamin.setText(email);
                        tStatusGuru.setText(statusText);

                        // Atur GridLayout menjadi 2 baris x 1 kolom penuh
                        panelForm.setLayout(new java.awt.GridLayout(2, 1, 0, 14));
                        panelForm.setPreferredSize(new java.awt.Dimension(974, 172));
                        panelForm.setMaximumSize(new java.awt.Dimension(974, 172));

                        // Avatar lingkaran inisial 1 huruf tanpa kotak pembungkus
                        pFoto.setOpaque(false);
                        pFoto.setBorder(null);
                        lFoto.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                        lFoto.setIcon(renderer.fotoRenderer.buatAvatarProfil(
                                "A", nama, "", 175
                        ));

                        // Lebarkan tinggi scroll pane & dialog agar pas dan tidak terpotong
                        jPanel3.setMinimumSize(new java.awt.Dimension(1054, 520));
                        jPanel3.setPreferredSize(new java.awt.Dimension(1054, 520));
                        jScrollPane1.setPreferredSize(new java.awt.Dimension(1054, 525));
                        jScrollPane1.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);

                        panelUtama.setMinimumSize(new java.awt.Dimension(1060, 700));
                        panelUtama.setPreferredSize(new java.awt.Dimension(1060, 700));
                        setMinimumSize(new java.awt.Dimension(1060, 700));
                        setPreferredSize(new java.awt.Dimension(1060, 700));
                        pack();
                        setShape(new java.awt.geom.RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 30, 30));
                    }
                }
            } else if ("S".equalsIgnoreCase(role)) {
                // Login sebagai Siswa -> ambil dari v_siswa
                String sql = "SELECT * FROM v_siswa WHERE id_pengguna = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, Session.idPengguna);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        String nama = rs.getString("nama_siswa");
                        String nisn = rs.getString("nisn") != null ? rs.getString("nisn") : "-";
                        String kelas = rs.getString("kelas") != null ? rs.getString("kelas") : "-";
                        String statusText = mapStatusSiswa(rs.getString("status_siswa"));

                        jLabel8.setText("Data Siswa");
                        jLabel7.setText("Nama Siswa");
                        jLabel9.setText("NISN");
                        jLabel11.setText("Status Siswa");
                        jLabel5.setVisible(false);
                        pTTD.setVisible(false);

                        jLabel3.setText(nama);
                        jLabel4.setText("NISN : " + nisn + "  •  Kelas : " + kelas);
                        setBadgeStatus(statusText);
                        jLabel6.setText("Siswa");

                        tNamaGuru.setText(nama);
                        tNIP.setText(nisn);
                        tJeniskelamin.setText("L".equals(rs.getString("jenis_kelamin")) ? "Laki-Laki" : "Perempuan");
                        tStatusGuru.setText(statusText);
                        tTempatLahir.setText(rs.getString("tempat_lahir"));
                        tTanggalLahir.setText(rs.getDate("tgl_lahir") != null ? sdf.format(rs.getDate("tgl_lahir")) : "-");
                        tAlamat.setText(rs.getString("alamat"));
                        tEmail.setText(rs.getString("email") != null ? rs.getString("email") : "-");
                        tNoHP.setText(rs.getString("no_telepon"));

                        tampilkanGambar(lFoto, rs.getString("foto_siswa"), 189, 238);
                    }
                }
            } else {
                // Login sebagai Guru ('G') -> ambil dari v_guru
                String sqlGuru = "SELECT * FROM v_guru WHERE id_pengguna = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlGuru)) {
                    ps.setString(1, Session.idPengguna);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        String nama = rs.getString("nama_guru");
                        String nip = rs.getString("nip_niy") != null ? rs.getString("nip_niy") : "-";
                        String statusText = mapStatusGuru(rs.getString("status_guru"));

                        jLabel8.setText("Data Guru");
                        jLabel7.setText("Nama Guru");
                        jLabel9.setText("NIP/NIY");
                        jLabel11.setText("Status Guru");

                        jLabel3.setText(nama);
                        jLabel4.setText("NIP/NIY : " + nip);
                        setBadgeStatus(statusText);
                        jLabel6.setText("Guru");

                        tNamaGuru.setText(nama);
                        tNIP.setText(nip);
                        tJeniskelamin.setText("L".equals(rs.getString("jenis_kelamin")) ? "Laki-Laki" : "Perempuan");
                        tStatusGuru.setText(statusText);
                        tTempatLahir.setText(rs.getString("tmpt_lahir"));
                        tTanggalLahir.setText(rs.getDate("tgl_lahir") != null ? sdf.format(rs.getDate("tgl_lahir")) : "-");
                        tAlamat.setText(rs.getString("alamat"));
                        tEmail.setText(rs.getString("email") != null ? rs.getString("email") : "-");
                        tNoHP.setText(rs.getString("no_telepon"));

                        tampilkanGambar(lFoto, rs.getString("foto_guru"), 189, 238);
                        tampilkanGambar(lTTD, rs.getString("ttd"), 247, 152);
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat profil: " + e.getMessage());
        }
    }

    private void tampilkanGambar(javax.swing.JLabel label, String path, int w, int h) {
        if (path != null && !path.isBlank() && !"default.jpg".equalsIgnoreCase(path) && new java.io.File(path).exists()) {
            foto.preview(label, path, w, h);
        } else if (label == lFoto) {
            pFoto.setOpaque(false);
            pFoto.setBorder(null);
            lFoto.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            lFoto.setIcon(renderer.fotoRenderer.buatAvatarProfil(
                    Session.role, Session.namaPengguna, "", 175
            ));
        } else {
            label.setIcon(null);
        }
    }

    private void setBadgeStatus(String status) {
        jLabel2.setText(status);
        if ("Aktif".equalsIgnoreCase(status)) {
            jLabel2.setBackground(new Color(209, 250, 229));
            jLabel2.setForeground(new Color(16, 185, 129));
        } else if ("Cuti".equalsIgnoreCase(status)) {
            jLabel2.setBackground(new Color(254, 243, 199));
            jLabel2.setForeground(new Color(217, 119, 6));
        } else {
            jLabel2.setBackground(new Color(254, 226, 226));
            jLabel2.setForeground(new Color(220, 38, 38));
        }
    }

    private String mapStatusGuru(String kode) {
        if ("A".equals(kode)) {
            return "Aktif";
        }
        if ("C".equals(kode)) {
            return "Cuti";
        }
        return "Nonaktif";
    }

    private String mapStatusSiswa(String kode) {
        if ("A".equals(kode)) {
            return "Aktif";
        }
        if ("L".equals(kode)) {
            return "Lulus";
        }
        if ("P".equals(kode)) {
            return "Pindah";
        }
        return "Keluar";
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tPathFoto = new javax.swing.JLabel();
        tTTDPath = new javax.swing.JLabel();
        gJenisKelamin = new javax.swing.ButtonGroup();
        tPathTTD = new javax.swing.JLabel();
        tID = new javax.swing.JLabel();
        panelUtama = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jPanel3 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        pFoto = new javax.swing.JPanel();
        lFoto = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        pTTD = new javax.swing.JPanel();
        lTTD = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        panelForm = new javax.swing.JPanel();
        baris1 = new javax.swing.JPanel();
        pLabel1 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        pInput1 = new javax.swing.JPanel();
        tNamaGuru = new javax.swing.JTextField();
        tNIP = new javax.swing.JTextField();
        baris2 = new javax.swing.JPanel();
        pLabel2 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        pInput2 = new javax.swing.JPanel();
        tJeniskelamin = new javax.swing.JTextField();
        tStatusGuru = new javax.swing.JTextField();
        baris3 = new javax.swing.JPanel();
        pLabel3 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        pInput3 = new javax.swing.JPanel();
        tTempatLahir = new javax.swing.JTextField();
        tTanggalLahir = new javax.swing.JTextField();
        baris4 = new javax.swing.JPanel();
        pLabel4 = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        pInput4 = new javax.swing.JPanel();
        tAlamat = new javax.swing.JTextField();
        baris5 = new javax.swing.JPanel();
        pLabel5 = new javax.swing.JPanel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        pInput5 = new javax.swing.JPanel();
        tEmail = new javax.swing.JTextField();
        tNoHP = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        panelBtn = new javax.swing.JPanel();
        btnBatal = new javax.swing.JButton();

        tPathFoto.setText("jLabel1");

        tTTDPath.setText("jLabel1");

        tPathTTD.setText("jLabel1");

        tID.setText("jLabel1");

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(1070, 884));
        setUndecorated(true);

        panelUtama.setBackground(new java.awt.Color(255, 255, 255));
        panelUtama.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 1, 24, 1));
        panelUtama.setMaximumSize(new java.awt.Dimension(1060, 845));
        panelUtama.setMinimumSize(new java.awt.Dimension(1060, 845));
        panelUtama.setOpaque(false);
        panelUtama.setPreferredSize(new java.awt.Dimension(1060, 845));
        panelUtama.setLayout(new java.awt.BorderLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(220, 220, 220)));
        jPanel1.setMaximumSize(new java.awt.Dimension(1028, 100));
        jPanel1.setMinimumSize(new java.awt.Dimension(1028, 100));
        jPanel1.setPreferredSize(new java.awt.Dimension(1028, 76));

        lblJudul.setFont(new java.awt.Font("Poppins SemiBold", 0, 28)); // NOI18N
        lblJudul.setText("Lihat Akun");

        jLabel1.setFont(new java.awt.Font("Poppins Medium", 0, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(112, 112, 112));
        jLabel1.setText("Informasi akun anda.");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(lblJudul, javax.swing.GroupLayout.PREFERRED_SIZE, 304, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(715, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblJudul, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jLabel1)
                .addContainerGap(35, Short.MAX_VALUE))
        );

        panelUtama.add(jPanel1, java.awt.BorderLayout.PAGE_START);

        jScrollPane1.setBackground(new java.awt.Color(255, 255, 255));
        jScrollPane1.setBorder(null);
        jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane1.setMaximumSize(null);
        jScrollPane1.setMinimumSize(null);
        jScrollPane1.setPreferredSize(new java.awt.Dimension(1054, 1012));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 40, 24, 40));
        jPanel3.setMaximumSize(new java.awt.Dimension(1054, 1012));
        jPanel3.setMinimumSize(new java.awt.Dimension(1054, 655));
        jPanel3.setPreferredSize(new java.awt.Dimension(1054, 830));

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setPreferredSize(new java.awt.Dimension(974, 260));

        pFoto.setPreferredSize(new java.awt.Dimension(189, 238));
        pFoto.setLayout(new java.awt.BorderLayout());

        lFoto.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lFotoMouseClicked(evt);
            }
        });
        pFoto.add(lFoto, java.awt.BorderLayout.CENTER);

        jLabel3.setFont(new java.awt.Font("Poppins SemiBold", 0, 24)); // NOI18N
        jLabel3.setText("Khabib Mustohang");
        jLabel3.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel3.setIconTextGap(8);
        jLabel3.setVerticalTextPosition(javax.swing.SwingConstants.TOP);

        jLabel4.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(112, 112, 112));
        jLabel4.setText("NIP/NIY : 199710012017081001");

        jLabel2.setBackground(new java.awt.Color(209, 250, 229));
        jLabel2.setForeground(new java.awt.Color(16, 185, 129));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("Aktif");
        jLabel2.setOpaque(true);
        jLabel2.setPreferredSize(new java.awt.Dimension(75, 28));

        jLabel6.setBackground(new java.awt.Color(219, 234, 254));
        jLabel6.setForeground(new java.awt.Color(37, 99, 235));
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setText("Guru");
        jLabel6.setOpaque(true);
        jLabel6.setPreferredSize(new java.awt.Dimension(75, 28));

        jLabel5.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel5.setText("Tanda Tangan");
        jLabel5.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel5.setIconTextGap(8);
        jLabel5.setVerticalTextPosition(javax.swing.SwingConstants.TOP);

        pTTD.setPreferredSize(new java.awt.Dimension(247, 152));
        pTTD.setLayout(new java.awt.BorderLayout());

        lTTD.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lTTDMouseClicked(evt);
            }
        });
        pTTD.add(lTTD, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(214, 214, 214)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(31, 31, 31)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(130, 130, 130)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pTTD, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(pFoto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(18, 18, 18)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel3))
                    .addContainerGap(1090, Short.MAX_VALUE)))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap(52, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(69, 69, 69))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pTTD, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(25, 25, 25))))
            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addContainerGap()
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(pFoto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(jPanel4Layout.createSequentialGroup()
                            .addComponent(jLabel3)
                            .addGap(0, 0, 0)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(85, 85, 85)))
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        jLabel8.setFont(new java.awt.Font("Poppins Medium", 0, 24)); // NOI18N
        jLabel8.setText("Data Guru");

        panelForm.setBackground(new java.awt.Color(255, 255, 255));
        panelForm.setPreferredSize(new java.awt.Dimension(974, 450));
        panelForm.setLayout(new java.awt.GridLayout(5, 1, 0, 14));

        baris1.setBackground(new java.awt.Color(255, 255, 255));
        baris1.setLayout(new java.awt.BorderLayout());

        pLabel1.setBackground(new java.awt.Color(255, 255, 255));
        pLabel1.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        jLabel7.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel7.setText("Nama Guru");
        pLabel1.add(jLabel7);

        jLabel9.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel9.setText("NIP/NIY");
        pLabel1.add(jLabel9);

        baris1.add(pLabel1, java.awt.BorderLayout.CENTER);

        pInput1.setBackground(new java.awt.Color(255, 255, 255));
        pInput1.setPreferredSize(new java.awt.Dimension(974, 48));
        pInput1.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        tNamaGuru.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        pInput1.add(tNamaGuru);

        tNIP.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        pInput1.add(tNIP);

        baris1.add(pInput1, java.awt.BorderLayout.SOUTH);

        panelForm.add(baris1);

        baris2.setBackground(new java.awt.Color(255, 255, 255));
        baris2.setLayout(new java.awt.BorderLayout());

        pLabel2.setBackground(new java.awt.Color(255, 255, 255));
        pLabel2.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        jLabel10.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel10.setText("Jenis Kelamin");
        pLabel2.add(jLabel10);

        jLabel11.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel11.setText("Status Guru");
        pLabel2.add(jLabel11);

        baris2.add(pLabel2, java.awt.BorderLayout.CENTER);

        pInput2.setBackground(new java.awt.Color(255, 255, 255));
        pInput2.setPreferredSize(new java.awt.Dimension(974, 48));
        pInput2.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        tJeniskelamin.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        pInput2.add(tJeniskelamin);

        tStatusGuru.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        pInput2.add(tStatusGuru);

        baris2.add(pInput2, java.awt.BorderLayout.SOUTH);

        panelForm.add(baris2);

        baris3.setBackground(new java.awt.Color(255, 255, 255));
        baris3.setLayout(new java.awt.BorderLayout());

        pLabel3.setBackground(new java.awt.Color(255, 255, 255));
        pLabel3.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        jLabel12.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel12.setText("Tempat Lahir");
        pLabel3.add(jLabel12);

        jLabel13.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel13.setText("Tanggal Lahir");
        pLabel3.add(jLabel13);

        baris3.add(pLabel3, java.awt.BorderLayout.CENTER);

        pInput3.setBackground(new java.awt.Color(255, 255, 255));
        pInput3.setPreferredSize(new java.awt.Dimension(974, 48));
        pInput3.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        tTempatLahir.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        pInput3.add(tTempatLahir);

        tTanggalLahir.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        pInput3.add(tTanggalLahir);

        baris3.add(pInput3, java.awt.BorderLayout.SOUTH);

        panelForm.add(baris3);

        baris4.setBackground(new java.awt.Color(255, 255, 255));
        baris4.setLayout(new java.awt.BorderLayout());

        pLabel4.setBackground(new java.awt.Color(255, 255, 255));
        pLabel4.setLayout(new java.awt.GridLayout(1, 1, 24, 0));

        jLabel14.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel14.setText("Alamat");
        pLabel4.add(jLabel14);

        baris4.add(pLabel4, java.awt.BorderLayout.CENTER);

        pInput4.setBackground(new java.awt.Color(255, 255, 255));
        pInput4.setPreferredSize(new java.awt.Dimension(974, 48));
        pInput4.setLayout(new java.awt.GridLayout(1, 1, 24, 0));

        tAlamat.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        pInput4.add(tAlamat);

        baris4.add(pInput4, java.awt.BorderLayout.SOUTH);

        panelForm.add(baris4);

        baris5.setBackground(new java.awt.Color(255, 255, 255));
        baris5.setLayout(new java.awt.BorderLayout());

        pLabel5.setBackground(new java.awt.Color(255, 255, 255));
        pLabel5.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        jLabel16.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel16.setText("Email");
        pLabel5.add(jLabel16);

        jLabel17.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel17.setText("No. HP");
        pLabel5.add(jLabel17);

        baris5.add(pLabel5, java.awt.BorderLayout.CENTER);

        pInput5.setBackground(new java.awt.Color(255, 255, 255));
        pInput5.setPreferredSize(new java.awt.Dimension(974, 48));
        pInput5.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        tEmail.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        pInput5.add(tEmail);

        tNoHP.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        pInput5.add(tNoHP);

        baris5.add(pInput5, java.awt.BorderLayout.SOUTH);

        panelForm.add(baris5);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(panelForm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelForm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jScrollPane1.setViewportView(jPanel3);

        panelUtama.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(220, 220, 220)));
        jPanel2.setMaximumSize(new java.awt.Dimension(1028, 90));
        jPanel2.setMinimumSize(new java.awt.Dimension(1028, 90));
        jPanel2.setPreferredSize(new java.awt.Dimension(1028, 66));

        panelBtn.setBackground(new java.awt.Color(255, 255, 255));
        panelBtn.setLayout(new javax.swing.BoxLayout(panelBtn, javax.swing.BoxLayout.LINE_AXIS));

        btnBatal.setBackground(new java.awt.Color(35, 128, 234));
        btnBatal.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnBatal.setForeground(new java.awt.Color(255, 255, 255));
        btnBatal.setText("Tutup");
        btnBatal.setMaximumSize(new java.awt.Dimension(138, 44));
        btnBatal.setMinimumSize(new java.awt.Dimension(138, 44));
        btnBatal.setPreferredSize(new java.awt.Dimension(138, 44));
        btnBatal.addActionListener(this::btnBatalActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(890, Short.MAX_VALUE)
                .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelBtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(panelBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(29, Short.MAX_VALUE))
        );

        panelUtama.add(jPanel2, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(panelUtama, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_btnBatalActionPerformed

    private void lFotoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lFotoMouseClicked
        // TODO add your handling code here:

    }//GEN-LAST:event_lFotoMouseClicked

    private void lTTDMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lTTDMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_lTTDMouseClicked

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            UIManager.put("Button.arc", 20);
            UIManager.put("Component.arc", 15);
            UIManager.put("TextComponent.arc", 15);
            UIManager.put("Component.borderwidth", 1);
            UIManager.put("Component.borderColor", new Color(0xA0A0A0));
            UIManager.put("PopupMenu.borderCornerRadius", 50);
            UIManager.put("PopupMenu.background", Color.WHITE);
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (UnsupportedLookAndFeelException e) {
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                popUpProfilSaya dialog = new popUpProfilSaya(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel baris1;
    private javax.swing.JPanel baris2;
    private javax.swing.JPanel baris3;
    private javax.swing.JPanel baris4;
    private javax.swing.JPanel baris5;
    private javax.swing.JButton btnBatal;
    private javax.swing.ButtonGroup gJenisKelamin;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lFoto;
    private javax.swing.JLabel lTTD;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JPanel pFoto;
    private javax.swing.JPanel pInput1;
    private javax.swing.JPanel pInput2;
    private javax.swing.JPanel pInput3;
    private javax.swing.JPanel pInput4;
    private javax.swing.JPanel pInput5;
    private javax.swing.JPanel pLabel1;
    private javax.swing.JPanel pLabel2;
    private javax.swing.JPanel pLabel3;
    private javax.swing.JPanel pLabel4;
    private javax.swing.JPanel pLabel5;
    private javax.swing.JPanel pTTD;
    private javax.swing.JPanel panelBtn;
    private javax.swing.JPanel panelForm;
    private javax.swing.JPanel panelUtama;
    private javax.swing.JTextField tAlamat;
    private javax.swing.JTextField tEmail;
    private javax.swing.JLabel tID;
    private javax.swing.JTextField tJeniskelamin;
    private javax.swing.JTextField tNIP;
    private javax.swing.JTextField tNamaGuru;
    private javax.swing.JTextField tNoHP;
    private javax.swing.JLabel tPathFoto;
    private javax.swing.JLabel tPathTTD;
    private javax.swing.JTextField tStatusGuru;
    private javax.swing.JLabel tTTDPath;
    private javax.swing.JTextField tTanggalLahir;
    private javax.swing.JTextField tTempatLahir;
    // End of variables declaration//GEN-END:variables
}
