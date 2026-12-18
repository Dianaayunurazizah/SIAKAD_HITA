/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package panelAkademikAdmin;

import javax.swing.Box;
import custom.dialogGelap;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import models.modelKelas;
import models.modelWaliKelas;
import popUp.popUpWaliKelas;
import renderer.headerRenderer;
import renderer.teksRenderer;

/**
 *
 * @author ASUS
 */
public class panelWaliKedua extends javax.swing.JPanel {

    private modelWaliKelas wali;      // kelas dan wali yang sedang ditampilkan
    private String namaTahun;         // contoh "2026/2027"
    private String labelTahun;        // contoh "2026/2027 (Ganjil)"
    private Runnable onKembali;
    private Runnable onBerubah;
    private List<modelWaliKelas> daftarGuru;

    /**
     * Creates new form panelWaliKedua
     */
    public panelWaliKedua() {
        initComponents();

        pKelasWaliBox.add(Box.createHorizontalStrut(12), 1);
    }

    public void setOnKembali(Runnable r) {
        onKembali = r;
    }

    public void setOnBerubah(Runnable r) {
        onBerubah = r;
    }

    // Dipanggil setiap kali tombol Detail di card diklik
    public void setData(modelWaliKelas w, String namaTahun, String labelTahun) {
        this.wali = w;
        this.namaTahun = namaTahun;
        this.labelTahun = labelTahun;
        tampilHeader();
        loadTabel();
    }

    private void tampilHeader() {
        String kelas = "Kelas " + modelKelas.toRomawi(wali.getTingkat()) + " " + wali.getNamaKelas();
        lBreadKelas.setText(kelas);
        lJudulKelas.setText(kelas);
        lTahunAjaran.setText(namaTahun);
        tampilNamaWali();
        tampilJumlahSiswa();
    }

    // Nama wali dan badge, diambil dari function fn_nama_wali
    private void tampilNamaWali() {
        String nama = new modelWaliKelas().cariNamaWali(wali.getIdKelas(), wali.getIdTahun());
        boolean adaWali = (nama != null);

        lNamaWali.setText(adaWali ? nama : "Belum ada wali");
        lStatus.setText(adaWali ? "Sudah ada wali" : "Belum ada wali");
        lStatus.setForeground(adaWali ? new Color(54, 133, 127) : new Color(185, 56, 56));
        pStatus.setBackground(adaWali ? new Color(211, 247, 233) : new Color(253, 232, 232));
    }

    // Jumlah siswa, diambil dari function fn_jumlah_siswa
    private void tampilJumlahSiswa() {
        int jumlah = new modelWaliKelas().hitungSiswa(wali.getIdKelas(), wali.getIdTahun());
        lJumlahSiswa.setText(jumlah + " Siswa");
    }

    public void loadTabel() {
        DefaultTableModel tabel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabel.addColumn("No");
        tabel.addColumn("NISN");
        tabel.addColumn("Nama Siswa");
        tabel.addColumn("Jenis Kelamin");

        int no = 1;
        for (String[] s : new modelWaliKelas().daftarSiswa(wali.getIdKelas(), wali.getIdTahun())) {
            tabel.addRow(new Object[]{no++, s[0], s[1], s[2]});
        }

        tSiswa.setModel(tabel);
        setupTabel();   // pasang lagi lebar kolom dan renderer, karena setModel menghapusnya
    }

    private void setupTabel() {
        TableColumnModel kolom = tSiswa.getColumnModel();

        tSiswa.setFont(new Font("Poppins", Font.PLAIN, 16));

        int[] lebar = {60, 160, 380, 180};
        for (int i = 0; i < lebar.length; i++) {
            kolom.getColumn(i).setPreferredWidth(lebar[i]);
            kolom.getColumn(i).setResizable(false);
        }

        // kolom No, NISN, dan Jenis Kelamin dikunci; Nama Siswa menyesuaikan sisa lebar
        for (int i : new int[]{0, 1, 3}) {
            kolom.getColumn(i).setMinWidth(lebar[i]);
            kolom.getColumn(i).setMaxWidth(lebar[i]);
        }

        teksRenderer teks = new teksRenderer();
        for (int i = 0; i < lebar.length; i++) {
            kolom.getColumn(i).setCellRenderer(teks);
        }

        tSiswa.getTableHeader().setDefaultRenderer(new headerRenderer(-1));
        tSiswa.getTableHeader().setReorderingAllowed(false);
        tSiswa.getTableHeader().setResizingAllowed(false);
    }

    // Belum ada wali: mode tambah. Sudah ada: mode ubah.
    private void bukaPopup() {
        java.awt.Frame parent = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
        popUpWaliKelas dialog = new popUpWaliKelas(parent, true);
        dialog.setMode(wali.getIdWali() != null
                ? popUpWaliKelas.Mode.UBAH
                : popUpWaliKelas.Mode.TAMBAH);
        dialog.setData(wali, labelTahun);
        dialogGelap.tampilkanDialog(this, dialog);

        if (dialog.isBerhasil()) {
            // ambil data terbaru kelas ini (id wali dan guru ikut berubah untuk popup berikutnya)
            for (modelWaliKelas w : new modelWaliKelas().tampilPerKelas(wali.getIdTahun())) {
                if (w.getIdKelas().equals(wali.getIdKelas())) {
                    wali = w;
                    break;
                }
            }
            tampilNamaWali();
            if (onBerubah != null) {
                onBerubah.run();           // daftar card di halaman sebelumnya ikut disegarkan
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

        panelUtama2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        panelBox = new javax.swing.JPanel();
        boxHadir = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        lNamaWali = new javax.swing.JLabel();
        boxSakit = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        lJumlahSiswa = new javax.swing.JLabel();
        boxIzin = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        lTahunAjaran = new javax.swing.JLabel();
        panelTabel = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tSiswa = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        lKembali = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        lBreadKelas = new javax.swing.JLabel();
        pKelasWaliBox = new javax.swing.JPanel();
        lJudulKelas = new javax.swing.JLabel();
        pStatus = new javax.swing.JPanel();
        lStatus = new javax.swing.JLabel();
        btnEditWali = new javax.swing.JButton();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setLayout(new java.awt.BorderLayout());

        panelUtama2.setBackground(new java.awt.Color(255, 255, 255));
        panelUtama2.setOpaque(false);
        panelUtama2.setPreferredSize(new java.awt.Dimension(1035, 556));
        panelUtama2.setLayout(new java.awt.BorderLayout());

        jPanel3.setPreferredSize(new java.awt.Dimension(1035, 474));
        jPanel3.setLayout(new java.awt.BorderLayout());

        panelBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        panelBox.setPreferredSize(new java.awt.Dimension(1035, 114));

        boxHadir.setBackground(new java.awt.Color(255, 255, 255));
        boxHadir.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24));
        boxHadir.setPreferredSize(new java.awt.Dimension(228, 106));
        boxHadir.setLayout(new java.awt.BorderLayout());

        jLabel4.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(141, 143, 155));
        jLabel4.setText("Wali Kelas");
        jLabel4.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        jLabel4.setPreferredSize(new java.awt.Dimension(37, 28));
        boxHadir.add(jLabel4, java.awt.BorderLayout.PAGE_START);

        lNamaWali.setFont(new java.awt.Font("Poppins Medium", 0, 24)); // NOI18N
        lNamaWali.setText("M. Abdul Rohman Hamit");
        lNamaWali.setPreferredSize(new java.awt.Dimension(31, 50));
        boxHadir.add(lNamaWali, java.awt.BorderLayout.CENTER);

        boxSakit.setBackground(new java.awt.Color(255, 255, 255));
        boxSakit.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24));
        boxSakit.setPreferredSize(new java.awt.Dimension(228, 106));
        boxSakit.setLayout(new java.awt.BorderLayout());

        jLabel5.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(141, 143, 155));
        jLabel5.setText("Jumlah Siswa");
        jLabel5.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        jLabel5.setPreferredSize(new java.awt.Dimension(37, 28));
        boxSakit.add(jLabel5, java.awt.BorderLayout.PAGE_START);

        lJumlahSiswa.setFont(new java.awt.Font("Poppins Medium", 0, 24)); // NOI18N
        lJumlahSiswa.setText("32 Siswa");
        lJumlahSiswa.setPreferredSize(new java.awt.Dimension(31, 50));
        boxSakit.add(lJumlahSiswa, java.awt.BorderLayout.CENTER);

        boxIzin.setBackground(new java.awt.Color(255, 255, 255));
        boxIzin.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24));
        boxIzin.setPreferredSize(new java.awt.Dimension(228, 106));
        boxIzin.setLayout(new java.awt.BorderLayout());

        jLabel6.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(141, 143, 155));
        jLabel6.setText("Tahun Ajaran");
        jLabel6.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        jLabel6.setPreferredSize(new java.awt.Dimension(37, 28));
        boxIzin.add(jLabel6, java.awt.BorderLayout.PAGE_START);

        lTahunAjaran.setFont(new java.awt.Font("Poppins Medium", 0, 24)); // NOI18N
        lTahunAjaran.setText("2026/2027");
        lTahunAjaran.setPreferredSize(new java.awt.Dimension(31, 50));
        boxIzin.add(lTahunAjaran, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout panelBoxLayout = new javax.swing.GroupLayout(panelBox);
        panelBox.setLayout(panelBoxLayout);
        panelBoxLayout.setHorizontalGroup(
            panelBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBoxLayout.createSequentialGroup()
                .addComponent(boxHadir, javax.swing.GroupLayout.PREFERRED_SIZE, 471, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(boxSakit, javax.swing.GroupLayout.PREFERRED_SIZE, 276, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(boxIzin, javax.swing.GroupLayout.PREFERRED_SIZE, 277, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        panelBoxLayout.setVerticalGroup(
            panelBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(boxSakit, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
            .addComponent(boxIzin, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
            .addGroup(panelBoxLayout.createSequentialGroup()
                .addComponent(boxHadir, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jPanel3.add(panelBox, java.awt.BorderLayout.NORTH);

        panelTabel.setBackground(new java.awt.Color(255, 255, 255));
        panelTabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panelTabel.setPreferredSize(new java.awt.Dimension(1035, 0));
        panelTabel.setLayout(new java.awt.BorderLayout());

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 8, 16));
        jPanel5.setPreferredSize(new java.awt.Dimension(1087, 65));
        jPanel5.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 5));
        panelTabel.add(jPanel5, java.awt.BorderLayout.NORTH);

        jScrollPane2.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));

        tSiswa.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        tSiswa.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tSiswa.setRowHeight(52);
        jScrollPane2.setViewportView(tSiswa);

        panelTabel.add(jScrollPane2, java.awt.BorderLayout.CENTER);

        jPanel3.add(panelTabel, java.awt.BorderLayout.CENTER);

        panelUtama2.add(jPanel3, java.awt.BorderLayout.CENTER);

        add(panelUtama2, java.awt.BorderLayout.CENTER);

        jPanel4.setPreferredSize(new java.awt.Dimension(1083, 89));

        lKembali.setFont(new java.awt.Font("Poppins Medium", 0, 18)); // NOI18N
        lKembali.setForeground(new java.awt.Color(141, 143, 155));
        lKembali.setText("Wali Kelas");
        lKembali.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        lKembali.setPreferredSize(new java.awt.Dimension(37, 28));
        lKembali.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lKembaliMouseClicked(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Poppins Medium", 0, 18)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(141, 143, 155));
        jLabel8.setText("/");
        jLabel8.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        jLabel8.setPreferredSize(new java.awt.Dimension(37, 28));

        lBreadKelas.setFont(new java.awt.Font("Poppins Medium", 0, 18)); // NOI18N
        lBreadKelas.setForeground(new java.awt.Color(141, 143, 155));
        lBreadKelas.setText("Kelas VII A");
        lBreadKelas.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        lBreadKelas.setPreferredSize(new java.awt.Dimension(37, 28));

        pKelasWaliBox.setLayout(new javax.swing.BoxLayout(pKelasWaliBox, javax.swing.BoxLayout.X_AXIS));

        lJudulKelas.setFont(new java.awt.Font("Poppins SemiBold", 0, 28)); // NOI18N
        lJudulKelas.setText("Kelas VII A");
        pKelasWaliBox.add(lJudulKelas);

        pStatus.setBackground(new java.awt.Color(211, 247, 233));
        pStatus.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        pStatus.setMaximumSize(new java.awt.Dimension(180, 34));
        pStatus.setMinimumSize(new java.awt.Dimension(180, 34));
        pStatus.setPreferredSize(new java.awt.Dimension(180, 34));
        pStatus.setLayout(new java.awt.BorderLayout());

        lStatus.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        lStatus.setForeground(new java.awt.Color(54, 133, 127));
        lStatus.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lStatus.setText("Sudah ada wali");
        pStatus.add(lStatus, java.awt.BorderLayout.CENTER);

        pKelasWaliBox.add(pStatus);

        btnEditWali.setBackground(new java.awt.Color(35, 127, 234));
        btnEditWali.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnEditWali.setForeground(new java.awt.Color(255, 255, 255));
        btnEditWali.setText("Edit Wali Kelas");
        btnEditWali.setIconTextGap(8);
        btnEditWali.setMaximumSize(new java.awt.Dimension(216, 49));
        btnEditWali.setMinimumSize(new java.awt.Dimension(216, 49));
        btnEditWali.setPreferredSize(new java.awt.Dimension(216, 49));
        btnEditWali.addActionListener(this::btnEditWaliActionPerformed);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(1, 1, 1)
                .addComponent(lKembali, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lBreadKelas, javax.swing.GroupLayout.PREFERRED_SIZE, 292, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(pKelasWaliBox, javax.swing.GroupLayout.PREFERRED_SIZE, 613, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 221, Short.MAX_VALUE)
                .addComponent(btnEditWali, javax.swing.GroupLayout.PREFERRED_SIZE, 249, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnEditWali, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lKembali, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lBreadKelas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(17, 17, 17)
                        .addComponent(pKelasWaliBox, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        add(jPanel4, java.awt.BorderLayout.PAGE_START);
    }// </editor-fold>//GEN-END:initComponents

    private void btnEditWaliActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditWaliActionPerformed
        // TODO add your handling code here:
        bukaPopup();
    }//GEN-LAST:event_btnEditWaliActionPerformed

    private void lKembaliMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lKembaliMouseClicked
        // TODO add your handling code here:
        if (onKembali != null) {
            onKembali.run();
        }
    }//GEN-LAST:event_lKembaliMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel boxHadir;
    private javax.swing.JPanel boxIzin;
    private javax.swing.JPanel boxSakit;
    private javax.swing.JButton btnEditWali;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lBreadKelas;
    private javax.swing.JLabel lJudulKelas;
    private javax.swing.JLabel lJumlahSiswa;
    private javax.swing.JLabel lKembali;
    private javax.swing.JLabel lNamaWali;
    private javax.swing.JLabel lStatus;
    private javax.swing.JLabel lTahunAjaran;
    private javax.swing.JPanel pKelasWaliBox;
    private javax.swing.JPanel pStatus;
    private javax.swing.JPanel panelBox;
    private javax.swing.JPanel panelTabel;
    private javax.swing.JPanel panelUtama2;
    private javax.swing.JTable tSiswa;
    // End of variables declaration//GEN-END:variables
}
