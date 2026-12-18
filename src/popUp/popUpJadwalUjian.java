/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package popUp;

import helper.agendaUI;
import java.awt.Frame;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import models.modelGuru;
import models.modelHariLibur;
import models.modelJadwalUjian;
import models.modelKegiatanAkademik;
import models.modelKelas;
import models.modelMapel;

/**
 *
 * @author ASUS
 */
public class popUpJadwalUjian extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(popUpJadwalUjian.class.getName());

    private final java.util.Set<java.time.LocalDate> hariLibur = new java.util.HashSet<>();

    /**
     * Creates new form popUpJadwalUjian
     */
    public popUpJadwalUjian(java.awt.Frame parent, boolean modal, modelKegiatanAkademik kegiatan, modelJadwalUjian data) {
        super(parent, modal);
        initComponents();

        this.kegiatan = kegiatan;
        this.data = data;
        siapkan();

        setShape(new java.awt.geom.RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 30, 30));
    }

    private final List<modelKelas> daftarKelas = new ArrayList<>();
    private final List<modelMapel> daftarMapel = new ArrayList<>();
    private final List<modelGuru> daftarGuru = new ArrayList<>();

    private modelKegiatanAkademik kegiatan;
    private modelJadwalUjian data;      // null = tambah baru
    private boolean berhasil = false;

    public boolean isBerhasil() {
        return berhasil;
    }

    private void siapkan() {
        setTitle(data == null ? "Tambah Jadwal Ujian" : "Ubah Jadwal Ujian");
        lJudulForm.setText((data == null ? "Tambah Jadwal" : "Ubah Jadwal") + " " + kegiatan.getJudul());
        lPeriode.setText("Berlaku " + agendaUI.periode(kegiatan.getTanggalMulai(), kegiatan.getTanggalSelesai()));

        tTanggal.setDateFormatString("dd/MM/yyyy");
        tTanggal.setSelectableDateRange(kegiatan.getTanggalMulai(), kegiatan.getTanggalSelesai());
        pasangSpinnerJam(sMulai, 7, 30);
        pasangSpinnerJam(sSelesai, 9, 30);
        tRuang.putClientProperty("JTextField.placeholderText", "Contoh: Ruang 7A (boleh kosong)");

        muatPilihan();

        if (data != null) {
            isiForm();
        } else {
            tTanggal.setDate(kegiatan.getTanggalMulai());
        }
        setResizable(false);
        setLocationRelativeTo(getParent());
    }

    private void siapkanHariLibur() {
        java.time.LocalDate d = kegiatan.getTanggalMulai().toLocalDate();
        java.time.LocalDate akhir = kegiatan.getTanggalSelesai().toLocalDate();
        for (; !d.isAfter(akhir); d = d.plusDays(1)) {
            if (modelHariLibur.libur(d, kegiatan.getTingkat())) {
                hariLibur.add(d);
            }
        }
        tTanggal.getJCalendar().getDayChooser().addDateEvaluator(new com.toedter.calendar.IDateEvaluator() {
            private boolean libur(java.util.Date x) {
                return hariLibur.contains(new java.sql.Date(x.getTime()).toLocalDate());
            }

            @Override
            public boolean isSpecial(java.util.Date x) {
                return false;
            }

            @Override
            public java.awt.Color getSpecialForegroundColor() {
                return null;
            }

            @Override
            public java.awt.Color getSpecialBackroundColor() {
                return null;
            }

            @Override
            public String getSpecialTooltip() {
                return null;
            }

            @Override
            public boolean isInvalid(java.util.Date x) {
                return libur(x);
            }

            @Override
            public java.awt.Color getInvalidForegroundColor() {
                return new java.awt.Color(0xD64545);
            }

            @Override
            public java.awt.Color getInvalidBackroundColor() {
                return new java.awt.Color(0xFDF1F1);
            }

            @Override
            public String getInvalidTooltip() {
                return "Hari libur";
            }
        });
    }

    private java.sql.Date hariMasukPertama() {
        java.time.LocalDate d = kegiatan.getTanggalMulai().toLocalDate();
        java.time.LocalDate akhir = kegiatan.getTanggalSelesai().toLocalDate();
        while (hariLibur.contains(d) && d.isBefore(akhir)) {
            d = d.plusDays(1);
        }
        return java.sql.Date.valueOf(d);
    }

    private void muatPilihan() {
        DefaultComboBoxModel<String> kelas = new DefaultComboBoxModel<>();
        for (modelKelas k : new modelKelas().tampilSemua()) {
            // hanya tingkat yang berlaku untuk agenda ini
            if (kegiatan.getTingkat() == null || kegiatan.getTingkat() == k.getTingkat()) {
                daftarKelas.add(k);
                kelas.addElement(modelKelas.toRomawi(k.getTingkat()) + " " + k.getNamaKelas());
            }
        }
        cKelas.setModel(kelas);

        DefaultComboBoxModel<String> mapel = new DefaultComboBoxModel<>();
        for (modelMapel m : new modelMapel().tampilSemua()) {
            if ("A".equals(m.getStatusMapel())) {
                daftarMapel.add(m);
                mapel.addElement(m.getNamaMapel());
            }
        }
        cMapel.setModel(mapel);

        DefaultComboBoxModel<String> guru = new DefaultComboBoxModel<>();
        for (modelGuru g : new modelGuru().tampil()) {
            daftarGuru.add(g);
            guru.addElement(g.getNamaGuru());
        }
        cPengawas.setModel(guru);
    }

    private static void pasangSpinnerJam(JSpinner s, int jam, int menit) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, jam);
        c.set(Calendar.MINUTE, menit);
        c.set(Calendar.SECOND, 0);
        s.setModel(new SpinnerDateModel(c.getTime(), null, null, Calendar.MINUTE));
        s.setEditor(new JSpinner.DateEditor(s, "HH:mm"));
    }

    private static void setJam(JSpinner s, Time t) {
        LocalTime lt = t.toLocalTime();
        s.setValue(Date.from(LocalDate.now().atTime(lt).atZone(ZoneId.systemDefault()).toInstant()));
    }

    private static Time ambilJam(JSpinner s) {
        LocalTime lt = ((Date) s.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
        return Time.valueOf(lt.withSecond(0).withNano(0));
    }

    private void isiForm() {
        tTanggal.setDate(data.getTanggal());
        setJam(sMulai, data.getJamMulai());
        setJam(sSelesai, data.getJamSelesai());
        for (int i = 0; i < daftarKelas.size(); i++) {
            if (daftarKelas.get(i).getIdKelas().equals(data.getIdKelas())) {
                cMapel.setSelectedIndex(i);
            }
        }
        for (int i = 0; i < daftarMapel.size(); i++) {
            if (daftarMapel.get(i).getIdMapel().equals(data.getIdMapel())) {
                cMapel.setSelectedIndex(i);
            }
        }
        for (int i = 0; i < daftarGuru.size(); i++) {
            if (daftarGuru.get(i).getIdGuru().equals(data.getIdPengawas())) {
                cPengawas.setSelectedIndex(i);
            }
        }
        tRuang.setText(data.getRuang() == null ? "" : data.getRuang());
    }

    private void pesan(String isi) {
        JOptionPane.showMessageDialog(this, isi, "Jadwal ujian", JOptionPane.WARNING_MESSAGE);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel4 = new javax.swing.JPanel();
        lJudulForm = new javax.swing.JLabel();
        lPeriode = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jPanel5 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        sMulai = new javax.swing.JSpinner();
        jPanel12 = new javax.swing.JPanel();
        jLabel16 = new javax.swing.JLabel();
        sSelesai = new javax.swing.JSpinner();
        jPanel14 = new javax.swing.JPanel();
        jLabel18 = new javax.swing.JLabel();
        cMapel = new javax.swing.JComboBox<>();
        jPanel6 = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        tTanggal = new com.toedter.calendar.JDateChooser();
        jPanel15 = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        cKelas = new javax.swing.JComboBox<>();
        panelBarUjian = new javax.swing.JPanel();
        lJumlah = new javax.swing.JLabel();
        lAturJadwal = new javax.swing.JLabel();
        jPanel16 = new javax.swing.JPanel();
        jLabel20 = new javax.swing.JLabel();
        cPengawas = new javax.swing.JComboBox<>();
        jPanel17 = new javax.swing.JPanel();
        jLabel21 = new javax.swing.JLabel();
        tRuang = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        panelBtn = new javax.swing.JPanel();
        btnBatal = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(220, 220, 220)));
        jPanel4.setMaximumSize(new java.awt.Dimension(1028, 100));
        jPanel4.setPreferredSize(new java.awt.Dimension(425, 100));

        lJudulForm.setFont(new java.awt.Font("Poppins SemiBold", 0, 28)); // NOI18N
        lJudulForm.setText("Tambah Jadwal UTS Ganjil");

        lPeriode.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        lPeriode.setForeground(new java.awt.Color(102, 102, 102));
        lPeriode.setText("Berlaku 9-13 Nov");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lPeriode, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(lJudulForm, javax.swing.GroupLayout.PREFERRED_SIZE, 756, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 3, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(lJudulForm, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lPeriode, javax.swing.GroupLayout.DEFAULT_SIZE, 29, Short.MAX_VALUE)
                .addContainerGap())
        );

        getContentPane().add(jPanel4, java.awt.BorderLayout.NORTH);

        jScrollPane1.setBorder(null);
        jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane1.setMaximumSize(null);
        jScrollPane1.setMinimumSize(null);

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 40, 24, 40));
        jPanel5.setMaximumSize(new java.awt.Dimension(820, 500));
        jPanel5.setPreferredSize(new java.awt.Dimension(820, 500));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new java.awt.GridLayout(1, 2, 12, 0));

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setLayout(new java.awt.BorderLayout());

        jLabel14.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel14.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel14.setText("Jam mulai");
        jLabel14.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel14.setIconTextGap(8);
        jLabel14.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel10.add(jLabel14, java.awt.BorderLayout.PAGE_START);

        sMulai.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        sMulai.setPreferredSize(new java.awt.Dimension(64, 51));
        jPanel10.add(sMulai, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel10);

        jPanel12.setBackground(new java.awt.Color(255, 255, 255));
        jPanel12.setLayout(new java.awt.BorderLayout());

        jLabel16.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel16.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel16.setText("Jam selesai");
        jLabel16.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel16.setIconTextGap(8);
        jLabel16.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel12.add(jLabel16, java.awt.BorderLayout.PAGE_START);

        sSelesai.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        sSelesai.setPreferredSize(new java.awt.Dimension(64, 51));
        jPanel12.add(sSelesai, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel12);

        jPanel14.setBackground(new java.awt.Color(255, 255, 255));
        jPanel14.setLayout(new java.awt.BorderLayout());

        jLabel18.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel18.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel18.setText("Mapel");
        jLabel18.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel18.setIconTextGap(8);
        jLabel18.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel14.add(jLabel18, java.awt.BorderLayout.PAGE_START);

        cMapel.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cMapel.setPreferredSize(new java.awt.Dimension(72, 51));
        jPanel14.add(cMapel, java.awt.BorderLayout.CENTER);

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setLayout(new java.awt.GridLayout(1, 2, 12, 0));

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setLayout(new java.awt.BorderLayout());

        jLabel12.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel12.setText("Tanggal");
        jLabel12.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel12.setIconTextGap(8);
        jLabel12.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel9.add(jLabel12, java.awt.BorderLayout.PAGE_START);

        tTanggal.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        tTanggal.setPreferredSize(new java.awt.Dimension(85, 51));
        jPanel9.add(tTanggal, java.awt.BorderLayout.CENTER);

        jPanel6.add(jPanel9);

        jPanel15.setBackground(new java.awt.Color(255, 255, 255));
        jPanel15.setLayout(new java.awt.BorderLayout());

        jLabel19.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel19.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel19.setText("Kelas");
        jLabel19.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel19.setIconTextGap(8);
        jLabel19.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel15.add(jLabel19, java.awt.BorderLayout.PAGE_START);

        cKelas.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cKelas.setPreferredSize(new java.awt.Dimension(72, 51));
        jPanel15.add(cKelas, java.awt.BorderLayout.CENTER);

        jPanel6.add(jPanel15);

        panelBarUjian.setBackground(new java.awt.Color(246, 238, 255));

        lJumlah.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        lJumlah.setForeground(new java.awt.Color(102, 0, 102));
        lJumlah.setText("jLabel5");

        lAturJadwal.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        lAturJadwal.setForeground(new java.awt.Color(102, 0, 102));
        lAturJadwal.setText("jLabel4");

        javax.swing.GroupLayout panelBarUjianLayout = new javax.swing.GroupLayout(panelBarUjian);
        panelBarUjian.setLayout(panelBarUjianLayout);
        panelBarUjianLayout.setHorizontalGroup(
            panelBarUjianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBarUjianLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, 346, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 16, Short.MAX_VALUE)
                .addComponent(lAturJadwal, javax.swing.GroupLayout.PREFERRED_SIZE, 345, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(17, 17, 17))
        );
        panelBarUjianLayout.setVerticalGroup(
            panelBarUjianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBarUjianLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelBarUjianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lAturJadwal, javax.swing.GroupLayout.DEFAULT_SIZE, 47, Short.MAX_VALUE)
                    .addComponent(lJumlah, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        jPanel16.setBackground(new java.awt.Color(255, 255, 255));
        jPanel16.setLayout(new java.awt.BorderLayout());

        jLabel20.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel20.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel20.setText("Pengawas");
        jLabel20.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel20.setIconTextGap(8);
        jLabel20.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel16.add(jLabel20, java.awt.BorderLayout.PAGE_START);

        cPengawas.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cPengawas.setPreferredSize(new java.awt.Dimension(72, 51));
        jPanel16.add(cPengawas, java.awt.BorderLayout.CENTER);

        jPanel17.setBackground(new java.awt.Color(255, 255, 255));
        jPanel17.setLayout(new java.awt.BorderLayout());

        jLabel21.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel21.setText("Ruang (boleh kosong)");
        jLabel21.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel21.setIconTextGap(8);
        jLabel21.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel17.add(jLabel21, java.awt.BorderLayout.PAGE_START);

        tRuang.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        tRuang.setPreferredSize(new java.awt.Dimension(64, 51));
        jPanel17.add(tRuang, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel14, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(panelBarUjian, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel16, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel17, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel16, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(264, 264, 264)
                .addComponent(panelBarUjian, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jScrollPane1.setViewportView(jPanel5);

        getContentPane().add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(220, 220, 220)));
        jPanel2.setPreferredSize(new java.awt.Dimension(425, 100));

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

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(450, Short.MAX_VALUE)
                .addComponent(panelBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 316, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(38, 38, 38))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(31, Short.MAX_VALUE)
                .addComponent(panelBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24))
        );

        getContentPane().add(jPanel2, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_btnBatalActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        // TODO add your handling code here:
        if (cMapel.getSelectedIndex() < 0 || cMapel.getSelectedIndex() < 0 || cPengawas.getSelectedIndex() < 0) {
            pesan("Data kelas, mapel, atau guru belum ada. Lengkapi dulu di menu Master Data.");
            return;
        }
        if (tTanggal.getDate() == null) {
            pesan("Isi tanggal ujian.");
            return;
        }
        java.sql.Date tgl = new java.sql.Date(tTanggal.getDate().getTime());
        if (tgl.before(kegiatan.getTanggalMulai()) || tgl.after(kegiatan.getTanggalSelesai())) {
            pesan("Tanggal harus berada di antara "
                    + agendaUI.periode(kegiatan.getTanggalMulai(), kegiatan.getTanggalSelesai()) + ".");
            return;
        }
        Time mulai = ambilJam(sMulai);
        Time selesai = ambilJam(sSelesai);
        if (!mulai.before(selesai)) {
            pesan("Jam selesai harus lebih besar dari jam mulai.");
            return;
        }

        modelJadwalUjian j = (data == null) ? new modelJadwalUjian() : data;
        if (data == null) {
            j.setIdJdwlUjian();
        }
        j.setIdKegiatan(kegiatan.getIdKegiatan());
        j.setTanggal(tgl);
        j.setJamMulai(mulai);
        j.setJamSelesai(selesai);
        j.setIdKelas(daftarKelas.get(cMapel.getSelectedIndex()).getIdKelas());
        j.setIdMapel(daftarMapel.get(cMapel.getSelectedIndex()).getIdMapel());
        j.setIdPengawas(daftarGuru.get(cPengawas.getSelectedIndex()).getIdGuru());
        String ruang = tRuang.getText().trim();
        j.setRuang(ruang.isEmpty() ? null : ruang);     // kosong disimpan NULL, bukan teks kosong

        boolean ok = (data == null) ? j.tambah() : j.ubah();
        if (ok) {
            berhasil = true;
            dispose();
        } else {
            pesan(j.getPesanError() != null ? j.getPesanError() : "Jadwal belum tersimpan. Coba lagi.");
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JComboBox<String> cKelas;
    private javax.swing.JComboBox<String> cMapel;
    private javax.swing.JComboBox<String> cPengawas;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lAturJadwal;
    private javax.swing.JLabel lJudulForm;
    private javax.swing.JLabel lJumlah;
    private javax.swing.JLabel lPeriode;
    private javax.swing.JPanel panelBarUjian;
    private javax.swing.JPanel panelBtn;
    private javax.swing.JSpinner sMulai;
    private javax.swing.JSpinner sSelesai;
    private javax.swing.JTextField tRuang;
    private com.toedter.calendar.JDateChooser tTanggal;
    // End of variables declaration//GEN-END:variables
}
