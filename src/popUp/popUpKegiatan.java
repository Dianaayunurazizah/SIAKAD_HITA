/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package popUp;

import com.formdev.flatlaf.ui.FlatLineBorder;
import helper.agendaUI;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Frame;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import models.modelKegiatanAkademik;
import models.modelKelas;

/**
 *
 * @author ASUS
 */
public class popUpKegiatan extends javax.swing.JDialog {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(popUpKegiatan.class.getName());

    /**
     * Creates new form popUpKegiatan
     */
    public popUpKegiatan(java.awt.Frame parent, boolean modal, String idTahun,
            modelKegiatanAkademik data, LocalDate tanggalAwal) {
        super(parent, modal);
        initComponents();
        
        this.idTahun = idTahun;
        this.data = data;
        siapkan(tanggalAwal);
        isiComboKelas();

        setShape(new java.awt.geom.RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 30, 30));
    }
    
    private static final String[] EFEK = {"libur_total", "ujian", "normal"};

    private String idTahun;
    private modelKegiatanAkademik data;          // null = tambah baru
    private boolean berhasil = false;
    private boolean memuat = true;
    private Runnable bukaJadwal;
    private JRadioButton[] rEfek;
    private JPanel[] kartuEfek;
    private List<modelKelas> daftarKelas;

    public boolean isBerhasil() {
        return berhasil;
    }

    // dipanggil saat "Atur jadwal" diklik (hanya muncul untuk agenda ujian yang sudah tersimpan)
    public void setBukaJadwal(Runnable bukaJadwal) {
        this.bukaJadwal = bukaJadwal;
    }

    private void siapkan(LocalDate tanggalAwal) {
        setTitle(data == null ? "Tambah Agenda" : "Ubah Agenda");
        lJudulForm.setText(data == null ? "Tambah Agenda" : "Ubah Agenda");
        tJenis.setModel(new DefaultComboBoxModel<>(agendaUI.LABEL_JENIS));
        cKelas.setModel(new DefaultComboBoxModel<>(new String[]{"Semua kelas", "Kelas 7", "Kelas 8", "Kelas 9"}));
        tMulai.setDateFormatString("dd/MM/yyyy");
        tSelesai.setDateFormatString("dd/MM/yyyy");
        tJudul.putClientProperty("JTextField.placeholderText", "Contoh: UTS Ganjil");       

        // tiga kartu pilihan efek: klik di mana saja pada kartu memilih radio-nya
        rEfek = new JRadioButton[]{rLibur, rUjian, rNormal};
        kartuEfek = new JPanel[]{kLibur, kUjian, kNormal};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            rEfek[i].setOpaque(false);
            rEfek[i].addActionListener(e -> pilihEfek(idx));
            kartuEfek[i].setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            kartuEfek[i].addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    rEfek[idx].doClick();
                }
            });
        }

        // pilih jenis otomatis mengisi efek bawaan (masih bisa diubah)
        tJenis.addActionListener(e -> {
            if (!memuat) {
                pilihEfek(indeksEfek(modelKegiatanAkademik.efekBawaan(agendaUI.JENIS[tJenis.getSelectedIndex()])));
                segarkanBar();
            }
        });

        if (data != null) {
            isiForm();
        } else {
            pilihEfek(0);
            if (tanggalAwal != null) {
                java.util.Date d = java.sql.Date.valueOf(tanggalAwal);
                tMulai.setDate(d);
                tSelesai.setDate(d);
            }
        }
        memuat = false;
        segarkanBar();
        setResizable(false);
        setLocationRelativeTo(getParent());
    }

    private void isiComboKelas() {
        daftarKelas = new modelKelas().getDaftarKelasLengkap();
        cKelas.removeAllItems();
        cKelas.addItem("Semua Kelas");
        for (modelKelas k : daftarKelas) {
            cKelas.addItem(k.getLabel());   // tanpa "Semua"
        }
    }

    private static int indeksEfek(String efek) {
        for (int i = 0; i < EFEK.length; i++) {
            if (EFEK[i].equals(efek)) {
                return i;
            }
        }
        return 2;
    }

    private void pilihEfek(int idx) {
        rEfek[idx].setSelected(true);
        for (int i = 0; i < 3; i++) {
            boolean aktif = (i == idx);
            kartuEfek[i].setBackground(aktif ? new Color(239, 246, 255) : Color.WHITE);
            kartuEfek[i].setBorder(new FlatLineBorder(new Insets(8, 10, 8, 10),
                    aktif ? new Color(35, 127, 234) : new Color(0xD9D9D9), 1, 12));
        }
    }

    private int efekTerpilih() {
        for (int i = 0; i < 3; i++) {
            if (rEfek[i].isSelected()) {
                return i;
            }
        }
        return 2;
    }

    // bar "Jadwal ujian: N mapel terjadwal" hanya saat mengubah agenda berjenis ujian
    private void segarkanBar() {
        boolean tampil = data != null && tJenis.getSelectedIndex() == 2;
        panelBarUjian.setVisible(tampil);
        if (tampil) {
            lJumlah.setText("Jadwal ujian: "
                    + modelKegiatanAkademik.jumlahJadwalUjian(data.getIdKegiatan()) + " mapel terjadwal");
        }
    }

    private void isiForm() {
        tJudul.setText(data.getJudul());
        for (int i = 0; i < agendaUI.JENIS.length; i++) {
            if (agendaUI.JENIS[i].equals(data.getJenis())) {
                tJenis.setSelectedIndex(i);
            }
        }
        tMulai.setDate(data.getTanggalMulai());
        tSelesai.setDate(data.getTanggalSelesai());
        pilihEfek(indeksEfek(data.getEfek()));
        cKelas.setSelectedIndex(data.getTingkat() == null ? 0 : data.getTingkat() - 6);
    }

    private void pesan(String isi) {
        JOptionPane.showMessageDialog(this, isi, "Agenda akademik", JOptionPane.WARNING_MESSAGE);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        jPanel4 = new javax.swing.JPanel();
        lJudulForm = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jPanel5 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        tMulai = new com.toedter.calendar.JDateChooser();
        jPanel12 = new javax.swing.JPanel();
        jLabel16 = new javax.swing.JLabel();
        tSelesai = new com.toedter.calendar.JDateChooser();
        jPanel13 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        kLibur = new javax.swing.JPanel();
        rLibur = new javax.swing.JRadioButton();
        jLabel1 = new javax.swing.JLabel();
        kUjian = new javax.swing.JPanel();
        rUjian = new javax.swing.JRadioButton();
        jLabel2 = new javax.swing.JLabel();
        kNormal = new javax.swing.JPanel();
        rNormal = new javax.swing.JRadioButton();
        jLabel3 = new javax.swing.JLabel();
        jPanel14 = new javax.swing.JPanel();
        jLabel18 = new javax.swing.JLabel();
        cKelas = new javax.swing.JComboBox<>();
        jPanel6 = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        tJudul = new javax.swing.JTextField();
        jPanel15 = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        tJenis = new javax.swing.JComboBox<>();
        panelBarUjian = new javax.swing.JPanel();
        lJumlah = new javax.swing.JLabel();
        lAturJadwal = new javax.swing.JLabel();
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
        lJudulForm.setText("Tambah Agenda");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addComponent(lJudulForm, javax.swing.GroupLayout.PREFERRED_SIZE, 522, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(lJudulForm, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(41, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel4, java.awt.BorderLayout.NORTH);

        jScrollPane1.setBorder(null);
        jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane1.setMaximumSize(null);
        jScrollPane1.setMinimumSize(null);

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 40, 24, 40));
        jPanel5.setMaximumSize(new java.awt.Dimension(816, 720));
        jPanel5.setPreferredSize(new java.awt.Dimension(816, 720));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new java.awt.GridLayout(1, 2, 12, 0));

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setLayout(new java.awt.BorderLayout());

        jLabel14.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel14.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel14.setText("Tanggal mulai");
        jLabel14.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel14.setIconTextGap(8);
        jLabel14.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel10.add(jLabel14, java.awt.BorderLayout.PAGE_START);

        tMulai.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        tMulai.setPreferredSize(new java.awt.Dimension(85, 51));
        jPanel10.add(tMulai, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel10);

        jPanel12.setBackground(new java.awt.Color(255, 255, 255));
        jPanel12.setLayout(new java.awt.BorderLayout());

        jLabel16.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel16.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel16.setText("Tanggal Selesai");
        jLabel16.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel16.setIconTextGap(8);
        jLabel16.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel12.add(jLabel16, java.awt.BorderLayout.PAGE_START);

        tSelesai.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        tSelesai.setPreferredSize(new java.awt.Dimension(85, 51));
        jPanel12.add(tSelesai, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel12);

        jPanel13.setBackground(new java.awt.Color(255, 255, 255));
        jPanel13.setLayout(new java.awt.BorderLayout());

        jLabel17.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel17.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel17.setText("Efek ke absensi");
        jLabel17.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel17.setIconTextGap(8);
        jLabel17.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel13.add(jLabel17, java.awt.BorderLayout.PAGE_START);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setLayout(new java.awt.GridLayout(3, 1, 0, 12));

        kLibur.setBackground(new java.awt.Color(255, 255, 255));

        buttonGroup1.add(rLibur);
        rLibur.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        rLibur.setText("Libur total");
        rLibur.setIconTextGap(12);

        jLabel1.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(102, 102, 102));
        jLabel1.setText("Absensi siswa dan guru dinonaktifkan");

        javax.swing.GroupLayout kLiburLayout = new javax.swing.GroupLayout(kLibur);
        kLibur.setLayout(kLiburLayout);
        kLiburLayout.setHorizontalGroup(
            kLiburLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kLiburLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(kLiburLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(kLiburLayout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 695, Short.MAX_VALUE))
                    .addGroup(kLiburLayout.createSequentialGroup()
                        .addComponent(rLibur)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        kLiburLayout.setVerticalGroup(
            kLiburLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kLiburLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(rLibur)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 35, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel3.add(kLibur);

        kUjian.setBackground(new java.awt.Color(255, 255, 255));

        buttonGroup1.add(rUjian);
        rUjian.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        rUjian.setText("Ujian");
        rUjian.setIconTextGap(12);

        jLabel2.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(102, 102, 102));
        jLabel2.setText("Absensi mapel mengikuti jadwal ujian, guru tetap absen");

        javax.swing.GroupLayout kUjianLayout = new javax.swing.GroupLayout(kUjian);
        kUjian.setLayout(kUjianLayout);
        kUjianLayout.setHorizontalGroup(
            kUjianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kUjianLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(kUjianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(kUjianLayout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(kUjianLayout.createSequentialGroup()
                        .addComponent(rUjian)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        kUjianLayout.setVerticalGroup(
            kUjianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kUjianLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(rUjian)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, 35, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel3.add(kUjian);

        kNormal.setBackground(new java.awt.Color(255, 255, 255));

        buttonGroup1.add(rNormal);
        rNormal.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        rNormal.setText("Nomal");
        rNormal.setIconTextGap(12);

        jLabel3.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(102, 102, 102));
        jLabel3.setText("Hanya penanda di kalender");

        javax.swing.GroupLayout kNormalLayout = new javax.swing.GroupLayout(kNormal);
        kNormal.setLayout(kNormalLayout);
        kNormalLayout.setHorizontalGroup(
            kNormalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kNormalLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(kNormalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(kNormalLayout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(kNormalLayout.createSequentialGroup()
                        .addComponent(rNormal)
                        .addContainerGap(647, Short.MAX_VALUE))))
        );
        kNormalLayout.setVerticalGroup(
            kNormalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kNormalLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(rNormal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, 35, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel3.add(kNormal);

        jPanel13.add(jPanel3, java.awt.BorderLayout.CENTER);

        jPanel14.setBackground(new java.awt.Color(255, 255, 255));
        jPanel14.setLayout(new java.awt.BorderLayout());

        jLabel18.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel18.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel18.setText("Berlaku untuk");
        jLabel18.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel18.setIconTextGap(8);
        jLabel18.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel14.add(jLabel18, java.awt.BorderLayout.PAGE_START);

        cKelas.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cKelas.setPreferredSize(new java.awt.Dimension(72, 51));
        jPanel14.add(cKelas, java.awt.BorderLayout.CENTER);

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setLayout(new java.awt.GridLayout(1, 2, 12, 0));

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setLayout(new java.awt.BorderLayout());

        jLabel12.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel12.setText("Judul");
        jLabel12.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel12.setIconTextGap(8);
        jLabel12.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel9.add(jLabel12, java.awt.BorderLayout.PAGE_START);

        tJudul.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        tJudul.setPreferredSize(new java.awt.Dimension(71, 51));
        jPanel9.add(tJudul, java.awt.BorderLayout.CENTER);

        jPanel6.add(jPanel9);

        jPanel15.setBackground(new java.awt.Color(255, 255, 255));
        jPanel15.setLayout(new java.awt.BorderLayout());

        jLabel19.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel19.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel19.setText("Jenis");
        jLabel19.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel19.setIconTextGap(8);
        jLabel19.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel15.add(jLabel19, java.awt.BorderLayout.PAGE_START);

        tJenis.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        tJenis.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Libur Nasional", "Libur Sekolah", "Ujian (UTS/UAS)", "Acara Sekolah" }));
        tJenis.setPreferredSize(new java.awt.Dimension(72, 51));
        jPanel15.add(tJenis, java.awt.BorderLayout.CENTER);

        jPanel6.add(jPanel15);

        panelBarUjian.setBackground(new java.awt.Color(246, 238, 255));

        lJumlah.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        lJumlah.setForeground(new java.awt.Color(102, 0, 102));
        lJumlah.setText("jLabel5");

        lAturJadwal.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        lAturJadwal.setForeground(new java.awt.Color(102, 0, 102));
        lAturJadwal.setText("Atur Jadwal");
        lAturJadwal.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lAturJadwalMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout panelBarUjianLayout = new javax.swing.GroupLayout(panelBarUjian);
        panelBarUjian.setLayout(panelBarUjianLayout);
        panelBarUjianLayout.setHorizontalGroup(
            panelBarUjianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBarUjianLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, 346, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel14, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(panelBarUjian, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, 298, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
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
                .addContainerGap(213, Short.MAX_VALUE)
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

    private void lAturJadwalMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lAturJadwalMouseClicked
        // TODO add your handling code here:
        if (bukaJadwal != null) {
            dispose();
            bukaJadwal.run();
        }
    }//GEN-LAST:event_lAturJadwalMouseClicked

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_btnBatalActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        // TODO add your handling code here:
        String judul = tJudul.getText().trim();
        if (judul.isEmpty()) {
            pesan("Isi judul agenda.");
            return;
        }
        if (tMulai.getDate() == null || tSelesai.getDate() == null) {
            pesan("Isi tanggal mulai dan tanggal selesai.");
            return;
        }
        if (tSelesai.getDate().before(tMulai.getDate())) {
            pesan("Tanggal selesai tidak boleh sebelum tanggal mulai.");
            return;
        }

        modelKegiatanAkademik k = (data == null) ? new modelKegiatanAkademik() : data;
        if (data == null) {
            k.setIdKegiatan();
            k.setIdTahun(idTahun);
        }
        k.setJudul(judul);
        k.setJenis(agendaUI.JENIS[tJenis.getSelectedIndex()]);
        k.setEfek(EFEK[efekTerpilih()]);
        k.setTanggalMulai(new java.sql.Date(tMulai.getDate().getTime()));
        k.setTanggalSelesai(new java.sql.Date(tSelesai.getDate().getTime()));
        int kelas = cKelas.getSelectedIndex();
        k.setTingkat(kelas == 0 ? null : Integer.valueOf(kelas + 6));
        k.setPerluDicek(false);     // sudah diperiksa pengguna

        boolean ok = (data == null) ? k.tambah() : k.ubah();
        if (ok) {
            berhasil = true;
            dispose();
        } else {
            pesan("Agenda belum tersimpan. Coba lagi.");
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnSimpan;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JComboBox<String> cKelas;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel kLibur;
    private javax.swing.JPanel kNormal;
    private javax.swing.JPanel kUjian;
    private javax.swing.JLabel lAturJadwal;
    private javax.swing.JLabel lJudulForm;
    private javax.swing.JLabel lJumlah;
    private javax.swing.JPanel panelBarUjian;
    private javax.swing.JPanel panelBtn;
    private javax.swing.JRadioButton rLibur;
    private javax.swing.JRadioButton rNormal;
    private javax.swing.JRadioButton rUjian;
    private javax.swing.JComboBox<String> tJenis;
    private javax.swing.JTextField tJudul;
    private com.toedter.calendar.JDateChooser tMulai;
    private com.toedter.calendar.JDateChooser tSelesai;
    // End of variables declaration//GEN-END:variables
}
