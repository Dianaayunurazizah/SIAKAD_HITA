/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package popUp;

import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatLineBorder;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.UUID;
import javax.swing.Box;
import javax.swing.DefaultCellEditor;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import models.modelAbsJam;
import models.modelJadwal;
import renderer.statusAbsensiCell;
import renderer.statusAbsensi;
import renderer.statusAbsensiMapel;

/**
 *
 * @author ASUS
 */
public class popUpAbsensiMapel extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(popUpAbsensiMapel.class.getName());
    private List<modelJadwal> listJadwal;
    private List<modelAbsJam> listSiswa;
    private Mode modeAktif = Mode.TAMBAH;
    private boolean berhasil = false;

    /**
     * Creates new form popUpAbsensiMapel
     */
    public popUpAbsensiMapel(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        iconPanel();
        aturTanggal();
        setupTabel();
        loadJadwal();
        setMode(Mode.TAMBAH);
        panelBtn.add(Box.createHorizontalStrut(12), 1);
        panelBtn.add(Box.createHorizontalStrut(12), 3);
    }

    public void iconPanel() {
        tTanggal.setIcon(new FlatSVGIcon("iconPanel/icon_Tanggal.svg", 18, 18));
        lblIcon.setIcon(new FlatSVGIcon("iconPanel/icon_Informasi.svg", 20, 20));
    }

    private void aturTanggal() {
        tTanggal.setBorder(new FlatLineBorder(
                new java.awt.Insets(0, 12, 0, 8),
                new java.awt.Color(0xA0A0A0), 1, 20));
        javax.swing.JComponent editor = (javax.swing.JComponent) tTanggal.getDateEditor().getUiComponent();
        editor.setOpaque(false);
        editor.setBorder(null);
        tTanggal.getCalendarButton().setBorder(null);
        tTanggal.getCalendarButton().setContentAreaFilled(false);
        tTanggal.getCalendarButton().setOpaque(false);
    }

    public void setupTabel() {
        DefaultTableModel model = new DefaultTableModel(new Object[]{"Nama Siswa", "Status", "Keterangan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                if (column == 1) {
                    return true;
                }
                if (column == 2) {
                    return perluKeterangan(getValueAt(row, 1));
                }
                return false;
            }

            @Override
            public void setValueAt(Object nilai, int row, int column) {
                super.setValueAt(nilai, row, column);
                // status diganti ke Hadir/Alpa: keterangan dikosongkan
                if (column == 1 && !perluKeterangan(nilai)) {
                    super.setValueAt("", row, 2);
                }
                if (column == 1) {
                    tableAbsMapel.repaint(); //untuk berikan tulisan berikan keterangan disini
                }
            }
        };
        tableAbsMapel.setModel(model);

        tableAbsMapel.setRowHeight(52);
        tableAbsMapel.setFont(new java.awt.Font("Poppins", java.awt.Font.PLAIN, 16));
        tableAbsMapel.setFillsViewportHeight(true);
        tableAbsMapel.setGridColor(new java.awt.Color(245, 247, 250));
        tableAbsMapel.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tableAbsMapel.setShowHorizontalLines(true);
        tableAbsMapel.setSelectionBackground(java.awt.Color.WHITE);

        javax.swing.table.TableColumnModel kolom = tableAbsMapel.getColumnModel();
        kolom.getColumn(0).setPreferredWidth(300);
        kolom.getColumn(2).setPreferredWidth(400);
        kolom.getColumn(1).setMinWidth(360);
        kolom.getColumn(1).setMaxWidth(360);
        for (int i = 0; i < 3; i++) {
            kolom.getColumn(i).setResizable(false);
        }

        renderer.teksRenderer teks = new renderer.teksRenderer();
        kolom.getColumn(0).setCellRenderer(teks);
        kolom.getColumn(2).setCellRenderer(teks);
        kolom.getColumn(1).setCellRenderer(new renderer.statusAbsensiMapel());
        kolom.getColumn(1).setCellEditor(new renderer.statusAbsensiMapel());
        kolom.getColumn(2).setCellRenderer(new renderer.KeteranganRenderer(1));
        kolom.getColumn(2).setCellEditor(new renderer.KeteranganEditor());

        tableAbsMapel.getTableHeader().setDefaultRenderer(new renderer.headerRenderer(-1));
        tableAbsMapel.getTableHeader().setReorderingAllowed(false);
        tableAbsMapel.getTableHeader().setResizingAllowed(false);
    }

    // keterangan hanya untuk Izin dan Sakit
    private boolean perluKeterangan(Object status) {
        return status == statusAbsensi.IZIN || status == statusAbsensi.SAKIT;
    }

    private void loadJadwal() {
        cJadwal.removeAllItems();
        listJadwal = new modelJadwal().tampilSemua();
        for (modelJadwal j : listJadwal) {
            cJadwal.addItem(j.getHari() + " | jam " + j.getNamaKelas() + " - " + j.getNamaMapel());
        }
    }

    private statusAbsensi keEnumStatus(String kode) {
        if (kode == null) {
            return statusAbsensi.HADIR;
        }
        switch (kode.toUpperCase()) {
            case "I":
                return statusAbsensi.IZIN;
            case "S":
                return statusAbsensi.SAKIT;
            case "A":
                return statusAbsensi.ALPA;
            default:
                return statusAbsensi.HADIR;
        }
    }

    private String keKodeStatus(Object nilaiTabel) {
        if (nilaiTabel instanceof statusAbsensi) {
            switch ((statusAbsensi) nilaiTabel) {
                case IZIN:
                    return "I";
                case SAKIT:
                    return "S";
                case ALPA:
                    return "A";
                default:
                    return "H";
            }
        }
        return "H";
    }

    private String keteranganBaris(int baris) {
        Object v = tableAbsMapel.getValueAt(baris, 2);
        return v == null ? "" : v.toString().trim();
    }

    private void isiTabelSiswa() {
        DefaultTableModel model = (DefaultTableModel) tableAbsMapel.getModel();
        model.setRowCount(0);
        if (listSiswa == null) {
            return;
        }

        for (modelAbsJam s : listSiswa) {
            model.addRow(new Object[]{
                s.getNamaSiswa(),
                keEnumStatus(s.getStatus()),
                s.getKeterangan() == null ? "" : s.getKeterangan()
            });
        }
    }

    public enum Mode {
        TAMBAH, UBAH
    }

    public boolean isBerhasil() {
        return berhasil;
    }

    public void setMode(Mode mode) {
        this.modeAktif = mode;
        btnSimpan.setVisible(mode == Mode.TAMBAH);
        btnUbah.setVisible(mode == Mode.UBAH);
        jLabel1.setText(mode == Mode.TAMBAH ? "Tambah Absensi Mapel" : "Detail & Ubah Absensi Mapel");
    }

    public void setData(modelAbsJam data, boolean sudahDiabsen) {
        try {
            tTanggal.setDate(new SimpleDateFormat("yyyy-MM-dd").parse(data.getTanggal()));
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (data.isUjian()) {
            tTanggal.setEnabled(false);
            cJadwal.setEnabled(true);
            setMode(Mode.TAMBAH);
            jLabel1.setText("Absensi Ujian - " + data.getNamaMapel());
            listSiswa = new modelAbsJam().tampilSiswaByKelas(data.getIdKelas());
            isiTabelSiswa();
            return;
        }

        if (listJadwal != null) {
            for (int i = 0; i < listJadwal.size(); i++) {
                if (listJadwal.get(i).getIdJadwal().equals(data.getIdJadwal())) {
                    cJadwal.setSelectedIndex(i);
                    break;
                }
            }
        }

        tTanggal.setEnabled(false);
        cJadwal.setEnabled(false);

        if (sudahDiabsen) {
            setMode(Mode.UBAH);
            listSiswa = new modelAbsJam().tampilDetailSesi(data.getIdJadwal(), data.getTanggal());
        } else {
            setMode(Mode.TAMBAH);
            listSiswa = new modelAbsJam().tampilSiswaByJadwal(data.getIdJadwal());
        }
        isiTabelSiswa();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        lblIcon = new javax.swing.JLabel();
        lblInformasi = new javax.swing.JLabel();
        lblInformasi1 = new javax.swing.JLabel();
        panelBtn = new javax.swing.JPanel();
        btnBatal = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tableAbsMapel = new javax.swing.JTable();
        jPanel9 = new javax.swing.JPanel();
        jPanel13 = new javax.swing.JPanel();
        jPanel34 = new javax.swing.JPanel();
        tTanggal = new com.toedter.calendar.JDateChooser();
        cJadwal = new javax.swing.JComboBox<>();
        jPanel14 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(220, 220, 220)));
        jPanel1.setMaximumSize(new java.awt.Dimension(1028, 100));
        jPanel1.setMinimumSize(new java.awt.Dimension(1028, 100));

        jLabel1.setFont(new java.awt.Font("Poppins SemiBold", 0, 28)); // NOI18N
        jLabel1.setText("Tambah Absensi Mapel");

        jLabel2.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(112, 112, 112));
        jLabel2.setText("Isi kehadiran siswa untuk mata pelajaran yang dipilih");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 687, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(328, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jLabel2)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel1, java.awt.BorderLayout.NORTH);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(220, 220, 220)));
        jPanel2.setMaximumSize(new java.awt.Dimension(1028, 90));
        jPanel2.setMinimumSize(new java.awt.Dimension(1028, 90));
        jPanel2.setLayout(new java.awt.GridLayout(1, 0));

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setPreferredSize(new java.awt.Dimension(361, 40));

        lblIcon.setPreferredSize(new java.awt.Dimension(40, 40));

        lblInformasi.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        lblInformasi.setForeground(new java.awt.Color(112, 112, 112));
        lblInformasi.setText("Semua siswa diberi status awal hadir. Ubah");
        lblInformasi.setPreferredSize(new java.awt.Dimension(321, 20));

        lblInformasi1.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        lblInformasi1.setForeground(new java.awt.Color(112, 112, 112));
        lblInformasi1.setText("hanya pada siswa yang tidak hadir");
        lblInformasi1.setPreferredSize(new java.awt.Dimension(321, 20));

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(lblIcon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(lblInformasi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(40, 40, 40)
                        .addComponent(lblInformasi1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblIcon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addComponent(lblInformasi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(lblInformasi1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(132, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap(37, Short.MAX_VALUE)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30))
        );

        jPanel2.add(jPanel4);

        panelBtn.setBackground(new java.awt.Color(255, 255, 255));
        panelBtn.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 40, 0, 0));
        panelBtn.setLayout(new javax.swing.BoxLayout(panelBtn, javax.swing.BoxLayout.X_AXIS));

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

        jPanel2.add(panelBtn);

        getContentPane().add(jPanel2, java.awt.BorderLayout.SOUTH);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        jPanel3.setLayout(new java.awt.BorderLayout(0, 24));

        tableAbsMapel.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "Nama Siswa", "Status"
            }
        ));
        tableAbsMapel.setFillsViewportHeight(true);
        tableAbsMapel.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tableAbsMapel.setRowHeight(52);
        tableAbsMapel.setSelectionBackground(new java.awt.Color(255, 255, 255));
        tableAbsMapel.setShowHorizontalLines(true);
        jScrollPane1.setViewportView(tableAbsMapel);

        jPanel3.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setLayout(new java.awt.BorderLayout());

        jPanel13.setBackground(new java.awt.Color(255, 255, 255));
        jPanel13.setMaximumSize(new java.awt.Dimension(958, 51));
        jPanel13.setMinimumSize(new java.awt.Dimension(958, 51));
        jPanel13.setPreferredSize(new java.awt.Dimension(958, 51));
        jPanel13.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        jPanel34.setPreferredSize(new java.awt.Dimension(145, 49));

        tTanggal.setBackground(new java.awt.Color(255, 255, 255));
        tTanggal.setForeground(new java.awt.Color(141, 143, 155));
        tTanggal.setDateFormatString("dd/MM/yyyy");
        tTanggal.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        tTanggal.setOpaque(false);
        tTanggal.setPreferredSize(new java.awt.Dimension(230, 49));

        javax.swing.GroupLayout jPanel34Layout = new javax.swing.GroupLayout(jPanel34);
        jPanel34.setLayout(jPanel34Layout);
        jPanel34Layout.setHorizontalGroup(
            jPanel34Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tTanggal, javax.swing.GroupLayout.DEFAULT_SIZE, 491, Short.MAX_VALUE)
        );
        jPanel34Layout.setVerticalGroup(
            jPanel34Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tTanggal, javax.swing.GroupLayout.DEFAULT_SIZE, 51, Short.MAX_VALUE)
        );

        jPanel13.add(jPanel34);

        cJadwal.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cJadwal.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pilih Jadwal", "Admin", "Guru", "Siswa" }));
        cJadwal.addActionListener(this::cJadwalActionPerformed);
        jPanel13.add(cJadwal);

        jPanel9.add(jPanel13, java.awt.BorderLayout.SOUTH);

        jPanel14.setBackground(new java.awt.Color(255, 255, 255));
        jPanel14.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        jLabel12.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel12.setText("Tanggal");
        jLabel12.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel12.setIconTextGap(8);
        jLabel12.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel14.add(jLabel12);

        jLabel14.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel14.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel14.setText("Jadwal");
        jLabel14.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel14.setIconTextGap(8);
        jLabel14.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel14.add(jLabel14);

        jPanel9.add(jPanel14, java.awt.BorderLayout.CENTER);

        jPanel3.add(jPanel9, java.awt.BorderLayout.PAGE_START);

        getContentPane().add(jPanel3, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_btnBatalActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        // TODO add your handling code here:
        if (tTanggal.getDate() == null || listSiswa == null || listSiswa.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tanggal dan daftar siswa wajib diisi!");
            return;
        }
        if (tableAbsMapel.isEditing()) {
            tableAbsMapel.getCellEditor().stopCellEditing();
        }

        String tgl = new SimpleDateFormat("yyyy-MM-dd").format(tTanggal.getDate());
        String alasanLibur = models.modelHariLibur.alasan(java.time.LocalDate.parse(tgl), null);
        if (alasanLibur != null) {
            JOptionPane.showMessageDialog(this, "Tanggal tersebut adalah hari libur (" + alasanLibur + "). Absensi tidak bisa disimpan.");
            return;
        }

        String idJadwal = listJadwal.get(cJadwal.getSelectedIndex()).getIdJadwal();
        boolean simpan = true;

        for (int i = 0; i < listSiswa.size(); i++) {
            modelAbsJam aj = new modelAbsJam();
            aj.setIdAbsensiJam();
            aj.setTanggal(tgl);
            aj.setStatus(keKodeStatus(tableAbsMapel.getValueAt(i, 1)));
            aj.setKeterangan(keteranganBaris(i));
            aj.setIdSiswa(listSiswa.get(i).getIdSiswa());
            aj.setIdJadwal(idJadwal);

            if (!aj.tambah()) {
                simpan = false;
            }
        }

        if (simpan) {
            JOptionPane.showMessageDialog(this, "Data Berhasil Disimpan");
            berhasil = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Data Gagal Disimpan");
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahActionPerformed
        // TODO add your handling code here:
        if (listSiswa == null || listSiswa.isEmpty()) {
            return;
        }
        if (tableAbsMapel.isEditing()) {
            tableAbsMapel.getCellEditor().stopCellEditing();
        }

        String tgl = new SimpleDateFormat("yyyy-MM-dd").format(tTanggal.getDate());
        boolean simpan = true;

        for (int i = 0; i < listSiswa.size(); i++) {
            modelAbsJam aj = listSiswa.get(i);
            aj.setTanggal(tgl);
            aj.setStatus(keKodeStatus(tableAbsMapel.getValueAt(i, 1)));
            aj.setKeterangan(keteranganBaris(i));

            if (!aj.ubah()) {
                simpan = false;
            }
        }

        if (simpan) {
            JOptionPane.showMessageDialog(this, "Data Berhasil Diubah");
            berhasil = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Data Gagal Diubah");
        }
    }//GEN-LAST:event_btnUbahActionPerformed

    private void cJadwalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cJadwalActionPerformed
        // TODO add your handling code here:
        if (modeAktif == Mode.TAMBAH && cJadwal.getSelectedIndex() >= 0 && listJadwal != null) {
            String idJadwal = listJadwal.get(cJadwal.getSelectedIndex()).getIdJadwal();
            listSiswa = new modelAbsJam().tampilSiswaByJadwal(idJadwal);
            isiTabelSiswa();
        }
    }//GEN-LAST:event_cJadwalActionPerformed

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
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                popUpAbsensiMapel dialog = new popUpAbsensiMapel(new javax.swing.JFrame(), true);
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
    private javax.swing.JComboBox<String> cJadwal;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel34;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblIcon;
    private javax.swing.JLabel lblInformasi;
    private javax.swing.JLabel lblInformasi1;
    private javax.swing.JPanel panelBtn;
    private com.toedter.calendar.JDateChooser tTanggal;
    private javax.swing.JTable tableAbsMapel;
    // End of variables declaration//GEN-END:variables
}
