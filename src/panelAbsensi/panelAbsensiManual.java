/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package panelAbsensi;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatLineBorder;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import custom.dialogGelap;
import javax.swing.SwingUtilities;
import popUp.popUpAbsensiManual;
import renderer.aksiRenderer;
import renderer.hadirRenderer;
import renderer.headerRenderer;
import renderer.teksRenderer;
import renderer.statusAbsensiRenderer;
import models.modelAbsPagi;
import java.time.LocalDate;
import models.modelHariLibur;
import java.text.SimpleDateFormat;

/**
 *
 * @author ASUS
 */
public class panelAbsensiManual extends javax.swing.JPanel {

    private List<modelAbsPagi> daftarAbsensi = new ArrayList<>();

    /**
     * Creates new form panelKenaikan
     */
    public panelAbsensiManual() {
        initComponents();
        iconPanel();
        radiusPanel();
        aturTanggal();
        loadKelas();
        pasangListenerFilter();
        loadTabel();
        pasangKlikAksi();
    }

    public void iconPanel() {
        tTanggal.setIcon(new FlatSVGIcon("iconPanel/icon_Tanggal.svg", 18, 18));
        iconCari.setIcon(new FlatSVGIcon("iconPanel/icon_cari.svg", 28, 28));
        lblIcon.setIcon(new FlatSVGIcon("iconPanel/icon_informasi.svg", 30, 30));
        btnTambah.setIcon(new FlatSVGIcon("iconPanel/icon_tambah.svg", 20, 20));

        tCari.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 10));
        tCari.setOpaque(false);
        tCari.putClientProperty("JTextField.placeholderText", "Cari nama atau NISN");

        pCari.setBackground(Color.WHITE);
        pCari.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 20));
    }

    public void radiusPanel() {
        panelHeaderManual.putClientProperty("FlatLaf.style", "arc: 20");
        pCari.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 15));
        panelUtama.putClientProperty("FlatLaf.style", "arc: 20");
        btnTambah.putClientProperty("FlatLaf.style", "arc: 15");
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

    private void loadKelas() {
        cStatus1.removeAllItems();
        cStatus1.addItem("Semua kelas");
        for (String namaKelas : new modelAbsPagi().daftarNamaKelas()) {
            cStatus1.addItem(namaKelas);
        }
    }

    private void pasangListenerFilter() {
        tCari.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                loadTabel();
            }
        });

        tTanggal.addPropertyChangeListener("date", evt -> {
            loadTabel();
            if (tTanggal.getDate() != null) {
                String tglCek = new SimpleDateFormat("yyyy-MM-dd").format(tTanggal.getDate());
                String alasan = modelHariLibur.alasan(LocalDate.parse(tglCek), null);
                if (alasan != null) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Hari libur: " + alasan,
                            "Informasi",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                }
            }
        });
        cStatus1.addActionListener(e -> loadTabel());
    }

    public void loadTabel() {
        DefaultTableModel tabel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabel.addColumn("No");
        tabel.addColumn("Tanggal");
        tabel.addColumn("Nama Siswa");
        tabel.addColumn("Kelas");
        tabel.addColumn("Jam Absen");
        tabel.addColumn("Status");
        tabel.addColumn("Aksi");

        String kata = tCari.getText().trim();
        Date tglFilter = tTanggal.getDate();
        String kelasFilter = cStatus1.getSelectedItem() != null
                ? cStatus1.getSelectedItem().toString().trim()
                : "Semua kelas";

        daftarAbsensi = new modelAbsPagi().tampilFilter(kata, tglFilter, kelasFilter);

        int no = 1;
        for (modelAbsPagi m : daftarAbsensi) {
            tabel.addRow(new Object[]{
                no++,
                m.getTanggal(),
                m.getNamaSiswa(),
                m.getNamaKelas() != null ? m.getNamaKelas() : "-",
                m.getJamAbsensi(),
                konversiStatus(m.getStatus()),
                ""
            });
        }

        tQR.setModel(tabel);
        setupTabel();
    }

    private String konversiStatus(String kode) {
        if (kode == null) {
            return "-";
        }
        switch (kode.toUpperCase()) {
            case "H":
                return "Hadir";
            case "S":
                return "Sakit";
            case "I":
                return "Izin";
            case "A":
                return "Alpa";
            default:
                return kode;
        }
    }

    private void setupTabel() {
        TableColumnModel kolom = tQR.getColumnModel();
        tQR.setSelectionBackground(new java.awt.Color(234, 242, 254));
        tQR.setFont(new Font("Poppins", Font.PLAIN, 16));

        int[] lebar = {55, 130, 280, 110, 130, 120, 100};
        for (int i = 0; i < lebar.length; i++) {
            kolom.getColumn(i).setPreferredWidth(lebar[i]);
            kolom.getColumn(i).setResizable(false);
        }

        for (int i : new int[]{0, 5, 6}) {
            kolom.getColumn(i).setMinWidth(lebar[i]);
            kolom.getColumn(i).setMaxWidth(lebar[i]);
        }

        teksRenderer teks = new teksRenderer();
        for (int i : new int[]{0, 1, 2, 3, 4}) {
            kolom.getColumn(i).setCellRenderer(teks);
        }
        kolom.getColumn(5).setCellRenderer(new statusAbsensiRenderer());

        aksiRenderer aksi = new aksiRenderer(
                FlowLayout.LEFT, "iconPanel/icon_Pensil.svg", "iconPanel/icon_hapus.svg");
        kolom.getColumn(6).setCellRenderer(aksi);

        tQR.getTableHeader().setDefaultRenderer(new headerRenderer(-1));
        tQR.getTableHeader().setReorderingAllowed(false);
        tQR.getTableHeader().setResizingAllowed(false);
    }

    private void pasangKlikAksi() {
        tQR.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int baris = tQR.rowAtPoint(e.getPoint());
                int kolom = tQR.columnAtPoint(e.getPoint());
                if (baris < 0 || baris >= daftarAbsensi.size() || kolom != 6) {
                    return;
                }

                int x = e.getX() - tQR.getCellRect(baris, kolom, false).x;
                String id = daftarAbsensi.get(baris).getIdAbsensiPagi();

                if (x < 40) {
                    ubahData(id);
                } else if (x < 80) {
                    hapusData(id);
                }
            }
        });
    }

    private void hapusData(String id) {
        int pilih = JOptionPane.showConfirmDialog(this, "Apakah Anda Yakin Ingin menghapus data ini?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (pilih == JOptionPane.YES_OPTION) {
            modelAbsPagi m = new modelAbsPagi(id, null, null, null, null, null, null, null, null, null);
            if (m.hapus()) {
                JOptionPane.showMessageDialog(this, "Data Berhasil Dihapus");
                loadTabel();
            } else {
                JOptionPane.showMessageDialog(this, "Data Gagal Dihapus");
            }
        }
    }

    private void ubahData(String id) {
        for (modelAbsPagi m : new modelAbsPagi().tampilSemua()) {
            if (m.getIdAbsensiPagi().equals(id)) {
                java.awt.Frame parent = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
                popUpAbsensiManual dialog = new popUpAbsensiManual(parent, true);
                dialog.setMode(popUpAbsensiManual.Mode.UBAH);
                dialog.setData(m);
                dialogGelap.tampilkanDialog(this, dialog);
                if (dialog.isBerhasil()) {
                    loadTabel();
                }
                break;
            }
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

        jPanel3 = new javax.swing.JPanel();
        panelHeaderManual = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        pHeader1 = new javax.swing.JPanel();
        btnTambah = new javax.swing.JButton();
        jPanel6 = new javax.swing.JPanel();
        lblIcon = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        panelUtama = new javax.swing.JPanel();
        panel = new javax.swing.JPanel();
        jPanel33 = new javax.swing.JPanel();
        pHeader = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        pCari = new javax.swing.JPanel();
        iconCari = new javax.swing.JLabel();
        tCari = new javax.swing.JTextField();
        jPanel11 = new javax.swing.JPanel();
        tTanggal = new com.toedter.calendar.JDateChooser();
        cStatus1 = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        tQR = new javax.swing.JTable();

        setLayout(new java.awt.BorderLayout());

        panelHeaderManual.setBackground(new java.awt.Color(255, 255, 255));
        panelHeaderManual.setPreferredSize(new java.awt.Dimension(1035, 180));
        panelHeaderManual.setLayout(new java.awt.BorderLayout());

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));

        pHeader1.setBackground(new java.awt.Color(255, 255, 255));
        pHeader1.setLayout(new java.awt.BorderLayout());

        btnTambah.setBackground(new java.awt.Color(35, 127, 234));
        btnTambah.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnTambah.setForeground(new java.awt.Color(255, 255, 255));
        btnTambah.setText("Tambah Absensi");
        btnTambah.setIconTextGap(8);
        btnTambah.setMaximumSize(new java.awt.Dimension(232, 56));
        btnTambah.setMinimumSize(new java.awt.Dimension(232, 56));
        btnTambah.setPreferredSize(new java.awt.Dimension(232, 56));
        btnTambah.addActionListener(this::btnTambahActionPerformed);
        pHeader1.add(btnTambah, java.awt.BorderLayout.EAST);

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setPreferredSize(new java.awt.Dimension(1089, 30));

        lblIcon.setPreferredSize(new java.awt.Dimension(35, 35));

        jLabel1.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        jLabel1.setText("Pencatatan kehadiran siswa dilakukan secara manual");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addComponent(lblIcon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jLabel1)
                .addContainerGap(179, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 49, Short.MAX_VALUE)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblIcon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pHeader1.add(jPanel6, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(49, 49, 49)
                .addComponent(pHeader1, javax.swing.GroupLayout.DEFAULT_SIZE, 936, Short.MAX_VALUE)
                .addGap(50, 50, 50))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(pHeader1, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(27, Short.MAX_VALUE))
        );

        panelHeaderManual.add(jPanel4, java.awt.BorderLayout.CENTER);

        panelUtama.setBackground(new java.awt.Color(255, 255, 255));
        panelUtama.setLayout(new java.awt.BorderLayout());

        panel.setBackground(new java.awt.Color(255, 255, 255));
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        panel.setOpaque(false);
        panel.setLayout(new java.awt.BorderLayout());

        jPanel33.setBackground(new java.awt.Color(255, 255, 255));
        jPanel33.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 20, 0));
        jPanel33.setPreferredSize(new java.awt.Dimension(434, 75));
        jPanel33.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        pHeader.setBackground(new java.awt.Color(255, 255, 255));

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setPreferredSize(new java.awt.Dimension(1065, 65));
        jPanel10.setLayout(new javax.swing.BoxLayout(jPanel10, javax.swing.BoxLayout.LINE_AXIS));

        pCari.setBackground(new java.awt.Color(255, 255, 255));
        pCari.setPreferredSize(new java.awt.Dimension(356, 49));

        iconCari.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        iconCari.setMaximumSize(new java.awt.Dimension(44, 37));
        iconCari.setMinimumSize(new java.awt.Dimension(37, 37));
        iconCari.setPreferredSize(new java.awt.Dimension(44, 49));

        tCari.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        tCari.setBorder(null);
        tCari.setMaximumSize(new java.awt.Dimension(0, 0));
        tCari.setMinimumSize(new java.awt.Dimension(0, 0));
        tCari.setPreferredSize(new java.awt.Dimension(300, 49));
        tCari.addActionListener(this::tCariActionPerformed);

        javax.swing.GroupLayout pCariLayout = new javax.swing.GroupLayout(pCari);
        pCari.setLayout(pCariLayout);
        pCariLayout.setHorizontalGroup(
            pCariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pCariLayout.createSequentialGroup()
                .addComponent(iconCari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(tCari, javax.swing.GroupLayout.DEFAULT_SIZE, 483, Short.MAX_VALUE)
                .addGap(0, 0, 0))
        );
        pCariLayout.setVerticalGroup(
            pCariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tCari, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(iconCari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        jPanel10.add(pCari);

        jPanel11.setBackground(new java.awt.Color(255, 255, 255));
        jPanel11.setPreferredSize(new java.awt.Dimension(365, 49));

        tTanggal.setBackground(new java.awt.Color(255, 255, 255));
        tTanggal.setForeground(new java.awt.Color(141, 143, 155));
        tTanggal.setDateFormatString("dd/MM/yyyy");
        tTanggal.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        tTanggal.setOpaque(false);
        tTanggal.setPreferredSize(new java.awt.Dimension(160, 49));

        cStatus1.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cStatus1.setForeground(new java.awt.Color(141, 143, 155));
        cStatus1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua kelas" }));
        cStatus1.setPreferredSize(new java.awt.Dimension(160, 49));

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(tTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(cStatus1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(197, Short.MAX_VALUE))
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(cStatus1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(tTanggal, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        jPanel10.add(jPanel11);

        javax.swing.GroupLayout pHeaderLayout = new javax.swing.GroupLayout(pHeader);
        pHeader.setLayout(pHeaderLayout);
        pHeaderLayout.setHorizontalGroup(
            pHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pHeaderLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        pHeaderLayout.setVerticalGroup(
            pHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pHeaderLayout.createSequentialGroup()
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 12, Short.MAX_VALUE))
        );

        jPanel33.add(pHeader);

        panel.add(jPanel33, java.awt.BorderLayout.NORTH);

        jScrollPane1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));

        tQR.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 7, 1, 7));
        tQR.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "No", "Tanggal", "Nama Siswa", "Kelas", "Jam Absen", "Status", "Aksi"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tQR.setFillsViewportHeight(true);
        tQR.setGridColor(new java.awt.Color(245, 247, 250));
        tQR.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tQR.setRowHeight(52);
        tQR.setShowHorizontalLines(true);
        tQR.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(tQR);

        panel.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        panelUtama.add(panel, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelHeaderManual, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(panelUtama, javax.swing.GroupLayout.PREFERRED_SIZE, 1083, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(panelHeaderManual, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(panelUtama, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        add(jPanel3, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void tCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tCariActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tCariActionPerformed

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        // TODO add your handling code here:
        java.awt.Frame parent = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
        popUpAbsensiManual dialog = new popUpAbsensiManual(parent, true);
        dialog.setMode(popUpAbsensiManual.Mode.TAMBAH);
        dialogGelap.tampilkanDialog(this, dialog);
        if (dialog.isBerhasil()) {
            loadTabel();
        }
    }//GEN-LAST:event_btnTambahActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnTambah;
    private javax.swing.JComboBox<String> cStatus1;
    private javax.swing.JLabel iconCari;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel33;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblIcon;
    private javax.swing.JPanel pCari;
    private javax.swing.JPanel pHeader;
    private javax.swing.JPanel pHeader1;
    private javax.swing.JPanel panel;
    private javax.swing.JPanel panelHeaderManual;
    private javax.swing.JPanel panelUtama;
    private javax.swing.JTextField tCari;
    private javax.swing.JTable tQR;
    private com.toedter.calendar.JDateChooser tTanggal;
    // End of variables declaration//GEN-END:variables
}
