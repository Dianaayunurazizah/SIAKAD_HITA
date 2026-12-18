/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package popUp;

import com.formdev.flatlaf.ui.FlatLineBorder;
import java.awt.Color;
import java.awt.Insets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.ButtonGroup;
import javax.swing.JOptionPane;
import javax.swing.Box;
import models.modelSiswa;
import models.modelAbsPagi;
import java.time.LocalDate;
import models.modelHariLibur;

/**
 *
 * @author ASUS
 */
public class popUpAbsensiManual extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(popUpAbsensiManual.class.getName());

    private modelAbsPagi absensi;
    private List<modelSiswa> daftarSiswaKelas = new ArrayList<>();
    private final ButtonGroup gStatus = new ButtonGroup();
    private boolean berhasil = false;

    /**
     * Creates new form popUpAbsensiManual
     */
    public popUpAbsensiManual(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        radiusPanel();
        loadKelas();
        tKelas.addActionListener(e -> loadSiswaBerdasarkanKelas());
        tTanggal.addPropertyChangeListener("date", evt -> {
            if (tTanggal.getDate() != null) {
                String tglCek = new SimpleDateFormat("yyyy-MM-dd").format(tTanggal.getDate());
                String alasan = modelHariLibur.alasan(LocalDate.parse(tglCek), null);
                if (alasan != null) {
                    JOptionPane.showMessageDialog(this, "Hari libur: " + alasan, "Peringatan", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        if (isUndecorated()) {
            setShape(new java.awt.geom.RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 30, 30));
        }

        panelBtn.add(Box.createHorizontalStrut(12), 1);
        panelBtn.add(Box.createHorizontalStrut(12), 3);
    }

    private void radiusPanel() {
        tJamAbsensi.setEditable(false);
        tJamAbsensi.putClientProperty("JTextField.placeholderText", "Otomatis saat disimpan");
        tKeterangan.putClientProperty("JTextArea.placeholderText", "Masukkan Keterangan");
        tKeterangan.setLineWrap(true);
        tKeterangan.setWrapStyleWord(true);

        tTanggal.setDateFormatString("dd/MM/yyyy");
        tTanggal.setDate(new Date());

        gStatus.add(rbHadir);
        gStatus.add(rbIzin);
        gStatus.add(rbSakit);
        gStatus.add(rbAlpa);
        rbHadir.setSelected(true);

        rbHadir.setBorder(new FlatLineBorder(new Insets(1, 8, 1, 1), new Color(0xA0A0A0), 1, 15));
        rbIzin.setBorder(new FlatLineBorder(new Insets(1, 8, 1, 1), new Color(0xA0A0A0), 1, 15));
        rbSakit.setBorder(new FlatLineBorder(new Insets(1, 8, 1, 1), new Color(0xA0A0A0), 1, 15));
        rbAlpa.setBorder(new FlatLineBorder(new Insets(1, 8, 1, 1), new Color(0xA0A0A0), 1, 15));
    }

    private void loadKelas() {
        tKelas.removeAllItems();
        tKelas.addItem("Pilih Kelas");
        for (String namaKelas : new modelAbsPagi().daftarNamaKelas()) {
            tKelas.addItem(namaKelas);
        }
        tNamaSiswa.removeAllItems();
        tNamaSiswa.addItem("Pilih nama siswa");
    }

    private void loadSiswaBerdasarkanKelas() {
        tNamaSiswa.removeAllItems();
        tNamaSiswa.addItem("Pilih nama siswa");
        daftarSiswaKelas.clear();

        if (tKelas.getSelectedIndex() <= 0 || tKelas.getSelectedItem() == null) {
            return;
        }

        String kelasDipilih = tKelas.getSelectedItem().toString();
        String exprTingkatRomawi
                = "CASE k.tingkat "
                + "WHEN 1 THEN 'I' WHEN 2 THEN 'II' WHEN 3 THEN 'III' "
                + "WHEN 4 THEN 'IV' WHEN 5 THEN 'V' WHEN 6 THEN 'VI' "
                + "WHEN 7 THEN 'VII' WHEN 8 THEN 'VIII' WHEN 9 THEN 'IX' "
                + "WHEN 10 THEN 'X' WHEN 11 THEN 'XI' WHEN 12 THEN 'XII' "
                + "ELSE CAST(k.tingkat AS CHAR) END";

        String exprKelasLengkap
                = "CASE WHEN k.nama_kelas LIKE CONCAT(" + exprTingkatRomawi + ", ' %') "
                + "THEN k.nama_kelas "
                + "ELSE CONCAT(" + exprTingkatRomawi + ", ' ', k.nama_kelas) END";

        String sql = "SELECT s.id_siswa, s.nisn, s.nama_siswa "
                + "FROM siswa s JOIN kelas k ON s.id_kelas = k.id_kelas "
                + "WHERE (" + exprKelasLengkap + ") = ? AND s.status_siswa = 'A' "
                + "ORDER BY s.nama_siswa ASC";

        try (java.sql.Connection conn = config.koneksi.getConnection(); java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kelasDipilih);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelSiswa s = new modelSiswa(
                            rs.getString("id_siswa"),
                            rs.getString("nisn"),
                            rs.getString("nama_siswa"),
                            null, null, null, null, null, null, null, null, null, null
                    );
                    daftarSiswaKelas.add(s);
                    tNamaSiswa.addItem(s.getNamaSiswa() + " (" + s.getNisn() + ")");
                }
            }
        } catch (java.sql.SQLException e) {
            System.out.println("Gagal memuat siswa: " + e.getMessage());
        }
    }

    public enum Mode {
        TAMBAH, UBAH
    }

    public void setMode(Mode mode) {
        btnSimpan.setVisible(mode == Mode.TAMBAH);
        btnUbah.setVisible(mode == Mode.UBAH);
        jLabel6.setText(mode == Mode.TAMBAH ? "Tambah Absensi Pagi Manual" : "Ubah Absensi Pagi Manual");

        if (mode == Mode.TAMBAH) {
            tJamAbsensi.setText(new SimpleDateFormat("HH:mm").format(new Date()));
        }
    }

    public void setData(modelAbsPagi m) {
        absensi = m;

        tJamAbsensi.setText(m.getJamAbsensi() != null ? m.getJamAbsensi().replace(".", ":") : "");

        if (m.getTanggal() != null) {
            try {
                tTanggal.setDate(new SimpleDateFormat("dd/MM/yyyy").parse(m.getTanggal()));
            } catch (ParseException e) {
                tTanggal.setDate(new Date());
            }
        }

        if (m.getNamaKelas() != null) {
            tKelas.setSelectedItem(m.getNamaKelas());
            loadSiswaBerdasarkanKelas();
            for (int i = 0; i < daftarSiswaKelas.size(); i++) {
                if (daftarSiswaKelas.get(i).getIdSiswa().equals(m.getIdSiswa())) {
                    tNamaSiswa.setSelectedIndex(i + 1);
                    break;
                }
            }
        }

        String st = m.getStatus() != null ? m.getStatus().toUpperCase() : "H";
        if ("I".equals(st)) {
            rbIzin.setSelected(true);
        } else if ("S".equals(st)) {
            rbSakit.setSelected(true);
        } else if ("A".equals(st)) {
            rbAlpa.setSelected(true);
        } else {
            rbHadir.setSelected(true);
        }

        tKeterangan.setText(m.getKeterangan() != null ? m.getKeterangan() : "");
    }

    public boolean isBerhasil() {
        return berhasil;
    }

    private String getStatusTerpilih() {
        if (rbIzin.isSelected()) {
            return "I";
        }
        if (rbSakit.isSelected()) {
            return "S";
        }
        if (rbAlpa.isSelected()) {
            return "A";
        }
        return "H";
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel10 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jPanel12 = new javax.swing.JPanel();
        panelBtn = new javax.swing.JPanel();
        btnBatal = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jPanel13 = new javax.swing.JPanel();
        jLabel21 = new javax.swing.JLabel();
        tJamAbsensi = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        tTanggal = new com.toedter.calendar.JDateChooser();
        tKelas = new javax.swing.JComboBox<>();
        jLabel18 = new javax.swing.JLabel();
        tNamaSiswa = new javax.swing.JComboBox<>();
        jLabel14 = new javax.swing.JLabel();
        rbHadir = new javax.swing.JRadioButton();
        rbIzin = new javax.swing.JRadioButton();
        rbSakit = new javax.swing.JRadioButton();
        rbAlpa = new javax.swing.JRadioButton();
        jLabel17 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tKeterangan = new javax.swing.JTextArea();
        jLabel22 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setPreferredSize(new java.awt.Dimension(1054, 884));

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(220, 220, 220)));
        jPanel10.setMaximumSize(new java.awt.Dimension(1028, 100));
        jPanel10.setMinimumSize(new java.awt.Dimension(1028, 100));

        jLabel6.setFont(new java.awt.Font("Poppins SemiBold", 0, 28)); // NOI18N
        jLabel6.setText("Tambah Absensi Pagi Manual");

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 437, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(578, Short.MAX_VALUE))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(41, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel10, java.awt.BorderLayout.PAGE_START);

        jPanel12.setBackground(new java.awt.Color(255, 255, 255));
        jPanel12.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(220, 220, 220)));
        jPanel12.setMaximumSize(new java.awt.Dimension(1028, 90));
        jPanel12.setMinimumSize(new java.awt.Dimension(1028, 90));

        panelBtn.setBackground(new java.awt.Color(255, 255, 255));
        panelBtn.setLayout(new javax.swing.BoxLayout(panelBtn, javax.swing.BoxLayout.LINE_AXIS));

        btnBatal.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnBatal.setText("Batal");
        btnBatal.setMaximumSize(new java.awt.Dimension(138, 44));
        btnBatal.setMinimumSize(new java.awt.Dimension(138, 44));
        btnBatal.setPreferredSize(new java.awt.Dimension(138, 44));
        btnBatal.addActionListener(this::btnBatalActionPerformed);
        panelBtn.add(btnBatal);

        btnSimpan.setBackground(new java.awt.Color(35, 128, 234));
        btnSimpan.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setText("Simpan");
        btnSimpan.setMaximumSize(new java.awt.Dimension(138, 44));
        btnSimpan.setMinimumSize(new java.awt.Dimension(138, 44));
        btnSimpan.setPreferredSize(new java.awt.Dimension(138, 44));
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);
        panelBtn.add(btnSimpan);

        btnUbah.setBackground(new java.awt.Color(35, 128, 234));
        btnUbah.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnUbah.setForeground(new java.awt.Color(255, 255, 255));
        btnUbah.setText("Ubah");
        btnUbah.setMaximumSize(new java.awt.Dimension(138, 44));
        btnUbah.setMinimumSize(new java.awt.Dimension(138, 44));
        btnUbah.setPreferredSize(new java.awt.Dimension(138, 44));
        btnUbah.addActionListener(this::btnUbahActionPerformed);
        panelBtn.add(btnUbah);

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12);
        jPanel12.setLayout(jPanel12Layout);
        jPanel12Layout.setHorizontalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel12Layout.createSequentialGroup()
                .addContainerGap(579, Short.MAX_VALUE)
                .addComponent(panelBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 438, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(37, 37, 37))
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel12Layout.createSequentialGroup()
                .addContainerGap(24, Short.MAX_VALUE)
                .addComponent(panelBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(21, 21, 21))
        );

        getContentPane().add(jPanel12, java.awt.BorderLayout.PAGE_END);

        jScrollPane1.setBackground(new java.awt.Color(255, 255, 255));
        jScrollPane1.setBorder(null);
        jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane1.setMaximumSize(null);
        jScrollPane1.setMinimumSize(null);

        jPanel13.setBackground(new java.awt.Color(255, 255, 255));
        jPanel13.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 40, 24, 40));
        jPanel13.setMaximumSize(new java.awt.Dimension(1054, 1012));
        jPanel13.setMinimumSize(new java.awt.Dimension(1054, 655));
        jPanel13.setPreferredSize(new java.awt.Dimension(1054, 789));

        jLabel21.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel21.setText("Jam Absensi");
        jLabel21.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel21.setIconTextGap(8);
        jLabel21.setVerticalTextPosition(javax.swing.SwingConstants.TOP);

        tJamAbsensi.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        tJamAbsensi.addActionListener(this::tJamAbsensiActionPerformed);

        jLabel16.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel16.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel16.setText("Tanggal ");
        jLabel16.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel16.setIconTextGap(8);
        jLabel16.setVerticalTextPosition(javax.swing.SwingConstants.TOP);

        tTanggal.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N

        tKelas.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        tKelas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Kelas 9A" }));

        jLabel18.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel18.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel18.setText("Nama Siswa");
        jLabel18.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel18.setIconTextGap(8);
        jLabel18.setVerticalTextPosition(javax.swing.SwingConstants.TOP);

        tNamaSiswa.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        tNamaSiswa.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Abdul Wachid" }));
        tNamaSiswa.addActionListener(this::tNamaSiswaActionPerformed);

        jLabel14.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel14.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel14.setText("Status");
        jLabel14.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel14.setIconTextGap(8);
        jLabel14.setVerticalTextPosition(javax.swing.SwingConstants.TOP);

        rbHadir.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        rbHadir.setText("Hadir");
        rbHadir.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        rbHadir.setIconTextGap(8);
        rbHadir.addActionListener(this::rbHadirActionPerformed);

        rbIzin.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        rbIzin.setText("Izin");
        rbIzin.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        rbIzin.setIconTextGap(8);
        rbIzin.addActionListener(this::rbIzinActionPerformed);

        rbSakit.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        rbSakit.setText("Sakit");
        rbSakit.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        rbSakit.setIconTextGap(8);
        rbSakit.addActionListener(this::rbSakitActionPerformed);

        rbAlpa.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        rbAlpa.setText("Alpa");
        rbAlpa.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        rbAlpa.setIconTextGap(8);
        rbAlpa.addActionListener(this::rbAlpaActionPerformed);

        jLabel17.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel17.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel17.setText("Keterangan");
        jLabel17.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel17.setIconTextGap(8);
        jLabel17.setVerticalTextPosition(javax.swing.SwingConstants.TOP);

        jScrollPane2.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane2.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N

        tKeterangan.setColumns(20);
        tKeterangan.setRows(5);
        jScrollPane2.setViewportView(tKeterangan);

        jLabel22.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(112, 112, 112));
        jLabel22.setText("Wajib diisi jika status Izin atau Sakit");
        jLabel22.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel22.setIconTextGap(8);
        jLabel22.setVerticalTextPosition(javax.swing.SwingConstants.TOP);

        jLabel19.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel19.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel19.setText("Kelas");
        jLabel19.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel19.setIconTextGap(8);
        jLabel19.setVerticalTextPosition(javax.swing.SwingConstants.TOP);

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel21, javax.swing.GroupLayout.PREFERRED_SIZE, 303, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(jPanel13Layout.createSequentialGroup()
                            .addContainerGap()
                            .addComponent(rbHadir, javax.swing.GroupLayout.PREFERRED_SIZE, 232, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(rbIzin, javax.swing.GroupLayout.PREFERRED_SIZE, 232, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(rbSakit, javax.swing.GroupLayout.PREFERRED_SIZE, 232, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(rbAlpa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addComponent(tNamaSiswa, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel13Layout.createSequentialGroup()
                            .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(tTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, 467, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(tJamAbsensi, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel16, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 467, Short.MAX_VALUE))
                                .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 467, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGap(18, 18, 18)
                            .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(tKelas, javax.swing.GroupLayout.PREFERRED_SIZE, 467, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel19, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 757, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jScrollPane2))
                    .addComponent(jLabel22)
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 737, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(22, 22, 22))
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addComponent(jLabel21, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(tJamAbsensi, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(tTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tKelas, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(tNamaSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rbHadir, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(rbIzin, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(rbSakit, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(rbAlpa, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel22)
                .addGap(0, 0, 0))
        );

        jScrollPane1.setViewportView(jPanel13);

        getContentPane().add(jScrollPane1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void tJamAbsensiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tJamAbsensiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tJamAbsensiActionPerformed

    private void tNamaSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tNamaSiswaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tNamaSiswaActionPerformed

    private void rbHadirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbHadirActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbHadirActionPerformed

    private void rbIzinActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbIzinActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbIzinActionPerformed

    private void rbSakitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbSakitActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbSakitActionPerformed

    private void rbAlpaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbAlpaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbAlpaActionPerformed

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahActionPerformed
        // TODO add your handling code here:
        if (tTanggal.getDate() == null || tKelas.getSelectedIndex() <= 0 || tNamaSiswa.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this, "Tanggal, Kelas, dan Nama Siswa wajib diisi");
            return;
        }

        String status = getStatusTerpilih();
        String ket = tKeterangan.getText().trim();
        if ((status.equals("I") || status.equals("S")) && ket.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keterangan wajib diisi jika status Izin atau Sakit");
            return;
        }

        modelSiswa siswaDipilih = daftarSiswaKelas.get(tNamaSiswa.getSelectedIndex() - 1);
        String tglSql = new SimpleDateFormat("yyyy-MM-dd").format(tTanggal.getDate());
        String jamSql = tJamAbsensi.getText().trim().replace(".", ":");
        if (jamSql.length() == 5) {
            jamSql += ":00";
        }

        absensi.setIdSiswa(siswaDipilih.getIdSiswa());
        absensi.setTanggal(tglSql);
        absensi.setJamAbsensi(jamSql);
        absensi.setStatus(status);
        absensi.setMetode("M");
        absensi.setKeterangan(ket.isEmpty() ? null : ket);

        if (absensi.sudahAbsenHariIni()) {
            JOptionPane.showMessageDialog(this, "Siswa tersebut sudah memiliki data absensi lain pada tanggal ini!");
            return;
        }

        boolean simpan = absensi.ubah();
        if (simpan == true) {
            JOptionPane.showMessageDialog(this, "Data berhasil diubah");
            berhasil = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Data gagal diubah");
            dispose();
        }
    }//GEN-LAST:event_btnUbahActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        // TODO add your handling code here:
        if (tTanggal.getDate() == null || tKelas.getSelectedIndex() <= 0 || tNamaSiswa.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this, "Tanggal, Kelas, dan Nama Siswa wajib diisi");
            return;
        }

        String status = getStatusTerpilih();
        String ket = tKeterangan.getText().trim();
        if ((status.equals("I") || status.equals("S")) && ket.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keterangan wajib diisi jika status Izin atau Sakit");
            return;
        }

        modelSiswa siswaDipilih = daftarSiswaKelas.get(tNamaSiswa.getSelectedIndex() - 1);
        String tglSql = new SimpleDateFormat("yyyy-MM-dd").format(tTanggal.getDate());
        String jamSql = new SimpleDateFormat("HH:mm:ss").format(new Date());

        modelAbsPagi m = new modelAbsPagi();
        m.setIdAbsensiPagi();
        m.setIdSiswa(siswaDipilih.getIdSiswa());
        m.setTanggal(tglSql);
        m.setJamAbsensi(jamSql);
        m.setStatus(status);
        m.setMetode("M");
        m.setKeterangan(ket.isEmpty() ? null : ket);

        if (m.sudahAbsenHariIni()) {
            JOptionPane.showMessageDialog(this, "Siswa tersebut sudah memiliki data absensi pada tanggal ini!");
            return;
        }

       boolean simpan = m.tambah();
        if (simpan == true) {
            JOptionPane.showMessageDialog(null, "Data Berhasil Disimpan");
            berhasil = true;
            dispose();
        } else {
            String pesan = m.getPesanError() != null ? m.getPesanError() : "Data Gagal Disimpan";
            JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_btnBatalActionPerformed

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
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                popUpAbsensiManual dialog = new popUpAbsensiManual(new javax.swing.JFrame(), true);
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
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnUbah;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JPanel panelBtn;
    private javax.swing.JRadioButton rbAlpa;
    private javax.swing.JRadioButton rbHadir;
    private javax.swing.JRadioButton rbIzin;
    private javax.swing.JRadioButton rbSakit;
    private javax.swing.JTextField tJamAbsensi;
    private javax.swing.JComboBox<String> tKelas;
    private javax.swing.JTextArea tKeterangan;
    private javax.swing.JComboBox<String> tNamaSiswa;
    private com.toedter.calendar.JDateChooser tTanggal;
    // End of variables declaration//GEN-END:variables
}
