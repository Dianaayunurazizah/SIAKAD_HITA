/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package popUp;

import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatLineBorder;
import java.awt.Font;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import javax.swing.Box;
import javax.swing.JOptionPane;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import models.modelAbsGuru;
import models.modelGuru;
import renderer.KeteranganEditor;
import renderer.KeteranganRenderer;
import renderer.jamEditor;
import renderer.absensiGuruRenderer;
import renderer.headerRenderer;
import renderer.teksRenderer;
import renderer.statusAbsensiCell;
import renderer.statusAbsensi;

/**
 *
 * @author ASUS
 */
public class popUpAbsensiGuru extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(popUpAbsensiGuru.class.getName());

    private final SimpleDateFormat fDb = new SimpleDateFormat("yyyy-MM-dd");
    private boolean modeUbah = false;
    private modelAbsGuru dataUbah;
    private final List<String> idGuruBaris = new ArrayList<>();

    /**
     * Creates new form popUpAbsensiGuru
     */
    public popUpAbsensiGuru(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        iconPanel();
        aturTanggal();
        setShape(new java.awt.geom.RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 30, 30));

        btnUbah.setVisible(false);
        tTanggal.setDate(new Date());
        panelBtn.add(Box.createHorizontalStrut(12), 1);
        panelBtn.add(Box.createHorizontalStrut(12), 3);
    }

    public void iconPanel() {
        tTanggal.setIcon(new FlatSVGIcon("iconPanel/icon_Tanggal.svg", 18, 18));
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

    public void loadTabel() {
        DefaultTableModel tabel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) {
                // yang bisa isi jam masuk dan jam pulang cuma yang statusnya hadir well
                if (c == 2 || c == 3) {
                    return labelStatus(getValueAt(r, 1)).equals("Hadir");
                }
                return c >= 1;   // status dan keterangan selalu di isi
            }

            @Override
            public void setValueAt(Object nilai, int r, int c) {
                super.setValueAt(nilai, r, c);
                // ngatur agar saat statusnya bukan "Hadir" jam masuk dan jam pulang gk bisa diisi well
                if (c == 1 && !labelStatus(nilai).equals("Hadir")) {
                    super.setValueAt("", r, 2);
                    super.setValueAt("", r, 3);
                }
                if (c == 1) {
                    tGuru.repaint(); // Supaya tulisan "Isi Keterangan" langsung muncul
                }
            }
        };
        tabel.addColumn("Nama Guru");
        tabel.addColumn("Status");
        tabel.addColumn("Jam Masuk");
        tabel.addColumn("Jam Pulang");
        tabel.addColumn("Keterangan");
        idGuruBaris.clear();
        if (modeUbah) {
            // mode ubah: satu baris dari data yang dipilih di panel
            tabel.addRow(new Object[]{
                dataUbah.getNamaGuru(),
                keStatus(modelAbsGuru.labelStatus(dataUbah.getStatus())),
                tampilJam(dataUbah.getJamMasuk()),
                tampilJam(dataUbah.getJamPulang()),
                dataUbah.getKeterangan() == null ? "" : dataUbah.getKeterangan()
            });
        } else if (tTanggal.getDate() != null) {
            // mode tambah: semua guru aktif yang belum diabsen pada tanggal itu
            Set<String> sudah = new modelAbsGuru().idGuruSudahAbsen(fDb.format(tTanggal.getDate()));

            for (modelGuru g : new modelGuru().tampil()) {
                if (sudah.contains(g.getIdGuru())) {
                    continue;
                }
                idGuruBaris.add(g.getIdGuru());
                tabel.addRow(new Object[]{g.getNamaGuru(), statusAbsensi.HADIR, "", "", ""});
            }
        }

        tGuru.setModel(tabel);
        setupTabel();   // pasang lagi lebar kolom dan renderer, karena setModel menghapusnya
    }

    private void setupTabel() {
        TableColumnModel kolom = tGuru.getColumnModel();

        // font isi baris disamakan dengan header
        tGuru.setFont(new Font("Poppins", Font.PLAIN, 16));

        // lebar kolom
        int[] lebar = {300, 363, 150, 150, 180};
        for (int i = 0; i < lebar.length; i++) {
            kolom.getColumn(i).setPreferredWidth(lebar[i]);
            kolom.getColumn(i).setResizable(false);
        }

        //kolom kecil dikunci supaya tidak ikut melebar
        for (int i : new int[]{2, 3}) {
            kolom.getColumn(i).setMinWidth(lebar[i]);
            kolom.getColumn(i).setMaxWidth(lebar[i]);
        }

        kolom.getColumn(0).setCellRenderer(new teksRenderer());
        kolom.getColumn(1).setCellEditor(new statusAbsensiCell());
        kolom.getColumn(1).setCellRenderer(new statusAbsensiCell());
        kolom.getColumn(4).setCellRenderer(new KeteranganRenderer(1));
        kolom.getColumn(4).setCellEditor(new KeteranganEditor());
        for (int i : new int[]{2, 3}) {
            kolom.getColumn(i).setCellRenderer(new absensiGuruRenderer());
            kolom.getColumn(i).setCellEditor(new jamEditor());
        }
        tGuru.getTableHeader().setDefaultRenderer(new headerRenderer(-1));
        tGuru.getTableHeader().setReorderingAllowed(false); //ngunci kolom
        tGuru.getTableHeader().setResizingAllowed(false); //ngunci lebar kolom
    }

    private void hentikanEdit() {
        if (tGuru.isEditing()) {
            tGuru.getCellEditor().stopCellEditing();
        }
    }

    // Membaca satu baris tabel menjadi objek modelAbsGuru; null jika data tidak valid
    private modelAbsGuru bacaBaris(int baris, String idGuru, String idAbsensi, String tanggal) {
        DefaultTableModel tabel = (DefaultTableModel) tGuru.getModel();
        String nama = String.valueOf(tabel.getValueAt(baris, 0));
        String status = labelStatus(tabel.getValueAt(baris, 1));
        String ket = nilaiTeks(tabel.getValueAt(baris, 4));

        String masuk = null, pulang = null;
        if (status.equals("Hadir")) {   // izin, sakit, alpa: jam dikosongkan
            try {
                masuk = normalisasiJam(nilaiTeks(tabel.getValueAt(baris, 2)));
                pulang = normalisasiJam(nilaiTeks(tabel.getValueAt(baris, 3)));
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this,
                        "Format jam untuk " + nama + " tidak valid. Gunakan format 07.30");
                return null;
            }
            if (masuk != null && pulang != null && pulang.compareTo(masuk) < 0) {
                JOptionPane.showMessageDialog(this,
                        "Jam pulang " + nama + " lebih awal dari jam masuk.");
                return null;
            }
        }

        // id absensi baru dibuat oleh tambahBanyak(); untuk mode ubah id lama dipakai
        return new modelAbsGuru(idAbsensi, idGuru, tanggal, masuk, pulang, modelAbsGuru.kodeStatus(status),
                ket.isEmpty() ? null : ket);
    }

    private String nilaiTeks(Object o) {
        return o == null ? "" : String.valueOf(o).trim();
    }

    // "7.30", "07:30", atau "07.30" menjadi "07:30:00"; kosong menjadi null
    private String normalisasiJam(String s) {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        String t = s.trim().replace('.', ':');
        if (!t.matches("^([01]?\\d|2[0-3]):[0-5]\\d$")) {
            throw new IllegalArgumentException("jam tidak valid");
        }
        String[] p = t.split(":");
        return String.format("%02d:%02d:00", Integer.parseInt(p[0]), Integer.parseInt(p[1]));
    }

    // "07:02:00" menjadi "07.02"
    private String tampilJam(String j) {
        if (j == null || j.length() < 5) {
            return "";
        }
        return j.substring(0, 5).replace(':', '.');
    }

    // nilai di sel status (enum statusAbsensi atau teks) menjadi "Hadir", "Izin", "Sakit", "Alpa"
    private String labelStatus(Object o) {
        String n = (o instanceof statusAbsensi) ? ((statusAbsensi) o).name() : String.valueOf(o);
        n = n.trim();
        if (n.isEmpty() || n.equals("null")) {
            return "Hadir";
        }
        return n.substring(0, 1).toUpperCase() + n.substring(1).toLowerCase();
    }

    private statusAbsensi keStatus(String label) {
        try {
            return statusAbsensi.valueOf(label.trim().toUpperCase());
        } catch (Exception e) {
            return statusAbsensi.HADIR;
        }
    }

    public void siapkanUbah(modelAbsGuru data) {
        modeUbah = true;
        dataUbah = data;

        jLabel1.setText("Ubah Absensi Guru");
        btnSimpan.setVisible(false);
        btnUbah.setVisible(true);

        try {
            tTanggal.setDate(fDb.parse(data.getTanggal()));
        } catch (Exception e) {
            tTanggal.setDate(null);
        }
        loadTabel();
    }

    @Override
    public void setVisible(boolean b) {
        boolean libur = false;
        if (b && !modeUbah && tTanggal.getDate() != null) {
            String tgl = fDb.format(tTanggal.getDate());
            if (modelAbsGuru.isTanggalLibur(tgl)) {
                tTanggal.setDate(null);
                libur = true;
            }
        }
        super.setVisible(b);
        if (libur) {
            JOptionPane.showMessageDialog(this,
                    "Hari ini adalah hari libur. Pilih tanggal lain.");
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

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        panelBtn = new javax.swing.JPanel();
        btnBatal = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tGuru = new javax.swing.JTable();
        jPanel9 = new javax.swing.JPanel();
        jPanel13 = new javax.swing.JPanel();
        jPanel34 = new javax.swing.JPanel();
        tTanggal = new com.toedter.calendar.JDateChooser();
        jLabel3 = new javax.swing.JLabel();
        jPanel14 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setPreferredSize(new java.awt.Dimension(1054, 758));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(220, 220, 220)));
        jPanel1.setMaximumSize(new java.awt.Dimension(1028, 100));
        jPanel1.setMinimumSize(new java.awt.Dimension(1028, 100));

        jLabel1.setFont(new java.awt.Font("Poppins SemiBold", 0, 28)); // NOI18N
        jLabel1.setText("Tambah Absensi Guru");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 361, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(647, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(41, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel1, java.awt.BorderLayout.NORTH);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(220, 220, 220)));
        jPanel2.setMaximumSize(new java.awt.Dimension(1028, 90));
        jPanel2.setMinimumSize(new java.awt.Dimension(1028, 90));
        jPanel2.setLayout(new java.awt.GridLayout(1, 0));

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 523, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 107, Short.MAX_VALUE)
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

        tGuru.setModel(new javax.swing.table.DefaultTableModel(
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
        tGuru.setFillsViewportHeight(true);
        tGuru.setGridColor(new java.awt.Color(245, 247, 250));
        tGuru.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tGuru.setRowHeight(52);
        tGuru.setSelectionBackground(new java.awt.Color(255, 255, 255));
        tGuru.setShowHorizontalLines(true);
        jScrollPane1.setViewportView(tGuru);

        jPanel3.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setLayout(new java.awt.BorderLayout());

        jPanel13.setBackground(new java.awt.Color(255, 255, 255));
        jPanel13.setMaximumSize(new java.awt.Dimension(958, 51));
        jPanel13.setMinimumSize(new java.awt.Dimension(958, 51));
        jPanel13.setPreferredSize(new java.awt.Dimension(958, 51));
        jPanel13.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        jPanel34.setBackground(new java.awt.Color(255, 255, 255));
        jPanel34.setPreferredSize(new java.awt.Dimension(145, 49));

        tTanggal.setBackground(new java.awt.Color(255, 255, 255));
        tTanggal.setForeground(new java.awt.Color(141, 143, 155));
        tTanggal.setDateFormatString("dd/MM/yyyy");
        tTanggal.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        tTanggal.setOpaque(false);
        tTanggal.setPreferredSize(new java.awt.Dimension(230, 49));
        tTanggal.addPropertyChangeListener(this::tTanggalPropertyChange);

        jLabel3.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(112, 112, 112));
        jLabel3.setText("Semua guru diberi status awal hadir . Ubah hanya pada guru yang tidak hadir.");

        javax.swing.GroupLayout jPanel34Layout = new javax.swing.GroupLayout(jPanel34);
        jPanel34.setLayout(jPanel34Layout);
        jPanel34Layout.setHorizontalGroup(
            jPanel34Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel34Layout.createSequentialGroup()
                .addComponent(tTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, 364, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(44, 44, 44)
                .addComponent(jLabel3)
                .addGap(0, 54, Short.MAX_VALUE))
        );
        jPanel34Layout.setVerticalGroup(
            jPanel34Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tTanggal, javax.swing.GroupLayout.DEFAULT_SIZE, 51, Short.MAX_VALUE)
            .addGroup(jPanel34Layout.createSequentialGroup()
                .addComponent(jLabel3)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jPanel13.add(jPanel34);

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
        hentikanEdit();

        if (tTanggal.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Tanggal wajib di isi.");
            return;
        }

        DefaultTableModel tabel = (DefaultTableModel) tGuru.getModel();
        if (tabel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Tidak ada guru yang bisa diabsen pada tanggal ini.");
            return;
        }

        String tanggal = fDb.format(tTanggal.getDate());
        if (modelAbsGuru.isTanggalLibur(tanggal)) {
            JOptionPane.showMessageDialog(this, "Tanggal tersebut hari libur. Absensi tidak bisa disimpan.");
            return;
        }

        List<modelAbsGuru> daftar = new ArrayList<>();

        for (int i = 0; i < tabel.getRowCount(); i++) {
            modelAbsGuru a = bacaBaris(i, idGuruBaris.get(i), null, tanggal);
            if (a == null) {
                return;
            }
            daftar.add(a);
        }

        if (modelAbsGuru.tambahBanyak(daftar)) {
            JOptionPane.showMessageDialog(this, "Absensi guru berhasil disimpan.");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Absensi guru gagal disimpan.");
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahActionPerformed
        // TODO add your handling code here:
        hentikanEdit();

        if (tTanggal.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Tanggal wajib diisi.");
            return;
        }
        String tanggal = fDb.format(tTanggal.getDate());

        if (modelAbsGuru.isTanggalLibur(tanggal)) {
            JOptionPane.showMessageDialog(this, "Tanggal tersebut hari libur. Absensi tidak bisa diubah.");
            return;
        }
        modelAbsGuru a = bacaBaris(0, dataUbah.getIdGuru(), dataUbah.getIdAbsensiGuru(), tanggal);
        if (a == null) {
            return;
        }

        if (a.absensiSudahAda()) {
            JOptionPane.showMessageDialog(this,
                    "Guru ini sudah punya absensi pada tanggal tersebut.");
            return;
        }

        if (a.ubah()) {
            JOptionPane.showMessageDialog(this, "Absensi guru berhasil diubah.");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Absensi guru gagal diubah.");
        }
    }//GEN-LAST:event_btnUbahActionPerformed

    private void tTanggalPropertyChange(java.beans.PropertyChangeEvent evt) {//GEN-FIRST:event_tTanggalPropertyChange
        // TODO add your handling code here:
        if (evt.getPropertyName().equals("date") && !modeUbah) {
            if (tTanggal.getDate() != null && isShowing()) {
                String tgl = fDb.format(tTanggal.getDate());
                if (modelAbsGuru.isTanggalLibur(tgl)) {
                    JOptionPane.showMessageDialog(this,
                            "Tanggal tersebut adalah hari libur. Absensi tidak bisa ditambahkan.");
                    tTanggal.setDate(null);
                    return;
                }
            }
            loadTabel();
        }
    }//GEN-LAST:event_tTanggalPropertyChange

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
                popUpAbsensiGuru dialog = new popUpAbsensiGuru(new javax.swing.JFrame(), true);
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
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel34;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel panelBtn;
    private javax.swing.JTable tGuru;
    private com.toedter.calendar.JDateChooser tTanggal;
    // End of variables declaration//GEN-END:variables

}
