/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package card;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import models.modelAbsJam;
import popUp.popUpAbsensiMapel;

/**
 *
 * @author acer
 */
public class cardMapel extends javax.swing.JPanel {

    /**
     * Creates new form cardMapel
     */
    private modelAbsJam data;
    private boolean sudahDiabsen;
    private Runnable onRefresh;

    public cardMapel() {
        initComponents();
        iconPanel();
        aturTampilan();
    }

    private void aturTampilan() {
        setBackground(Color.WHITE);
        setBorder(new com.formdev.flatlaf.ui.FlatLineBorder(
                new Insets(16, 16, 16, 16), new Color(0xE5E7EB), 1, 16));
        setPreferredSize(new Dimension(310, 250));

        // style badge pill memakai pAkreditasi + jLabel5 dari Design
        jLabel5.setOpaque(true);
        jLabel5.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        jLabel5.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel5.putClientProperty("FlatLaf.style", "arc: 12");

        pAkreditasi.setOpaque(false);
        pAkreditasi.setBorder(null);
        pAkreditasi.setLayout(new BorderLayout());
        pAkreditasi.removeAll();
        pAkreditasi.add(jLabel5, BorderLayout.CENTER);

        // header: nama mapel (kiri) + badge (kanan)
        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);
        header.add(namaMapel, BorderLayout.CENTER);
        header.add(pAkreditasi, BorderLayout.EAST);

        // info: kelas, total siswa, tanggal
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        namaKelas.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(namaKelas);

        JPanel rowSiswa = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        rowSiswa.setOpaque(false);
        rowSiswa.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowSiswa.add(lblSiswa);
        rowSiswa.add(totaLSiswa);
        info.add(rowSiswa);

        JPanel rowTanggal = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        rowTanggal.setOpaque(false);
        rowTanggal.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowTanggal.add(lblTanggal);
        rowTanggal.add(tanggal);
        info.add(rowTanggal);

        JPanel atas = new JPanel(new BorderLayout(0, 6));
        atas.setOpaque(false);
        atas.add(header, BorderLayout.NORTH);
        atas.add(info, BorderLayout.CENTER);

        // 4 kotak rekap
        jPanel3.removeAll();
        jPanel3.setOpaque(false);
        jPanel3.setLayout(new GridLayout(1, 4, 8, 0));
        jPanel3.add(jPanel4);
        jPanel3.add(jPanel9);
        jPanel3.add(jPanel10);
        jPanel3.add(jPanel11);

        // tombol
        btnDetail.putClientProperty("FlatLaf.style", "arc: 10; borderWidth: 0; focusWidth: 0");
        btnDetail.setPreferredSize(new Dimension(100, 38));

        // susun ulang jPanel18 (menggantikan GroupLayout hasil Design yang ada gap 276)
        jPanel18.removeAll();
        jPanel18.setOpaque(false);
        jPanel18.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        jPanel18.setLayout(new BorderLayout(0, 10));
        jPanel18.add(atas, BorderLayout.NORTH);
        jPanel18.add(jPanel3, BorderLayout.CENTER);
        jPanel18.add(btnDetail, BorderLayout.SOUTH);

        // susun ulang panel utama
        removeAll();
        setLayout(new BorderLayout());
        add(jPanel18, BorderLayout.CENTER);
    }

    public void iconPanel() {
        lblSiswa.setIcon(new FlatSVGIcon("iconPanel/icon_TotalSiswa.svg", 20, 20));
        lblTanggal.setIcon(new FlatSVGIcon("iconPanel/icon_Tanggal.svg", 20, 20));
    }

    public cardMapel(modelAbsJam data, boolean sudahDiabsen, Runnable onRefresh) {
        this();
        this.data = data;
        this.sudahDiabsen = sudahDiabsen;
        this.onRefresh = onRefresh;
        tampilData();
    }

    private void tampilData() {
        if (data == null) return;

        namaMapel.setText(data.getNamaMapel());
        namaKelas.setText(data.getNamaKelas());
        totaLSiswa.setText(data.getTotalSiswa() + " Siswa");
        tanggal.setText(data.getTanggal());

        totalHadir.setText(String.valueOf(data.getTotalHadir()));
        totalIzin.setText(String.valueOf(data.getTotalIzin()));
        totalSakit.setText(String.valueOf(data.getTotalSakit()));
        totalAlfa.setText(String.valueOf(data.getTotalAlpa()));

        btnDetail.setBackground(new Color(35, 128, 234));

        btnDetail.setBackground(new Color(35, 128, 234));
        btnDetail.setEnabled(true);

        if (data.isUjian()) {
            jLabel5.setBackground(new Color(219, 234, 254));
            jLabel5.setForeground(new Color(29, 78, 216));
            jLabel5.setText("Ujian");
            btnDetail.setText("Jadwal Ujian");
            btnDetail.setBackground(new Color(148, 163, 184));
            btnDetail.setEnabled(false);
        } else if (sudahDiabsen) {
            jLabel5.setBackground(new Color(211, 247, 233));
            jLabel5.setForeground(new Color(54, 133, 127));
            jLabel5.setText("Selesai");
            btnDetail.setText("Lihat Detail");
        } else {
            jLabel5.setBackground(new Color(255, 237, 213));
            jLabel5.setForeground(new Color(194, 65, 12));
            jLabel5.setText("Belum diabsen");
            btnDetail.setText("Isi Absensi");
        }
        
        if (sudahDiabsen) {
            jLabel5.setBackground(new Color(211, 247, 233));
            jLabel5.setForeground(new Color(54, 133, 127));
            jLabel5.setText("Selesai");
            btnDetail.setText("Lihat Detail");
        } else {
            jLabel5.setBackground(new Color(255, 237, 213));
            jLabel5.setForeground(new Color(194, 65, 12));
            jLabel5.setText("Belum diabsen");
            btnDetail.setText("Isi Absensi");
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

        jPanel18 = new javax.swing.JPanel();
        lblSiswa = new javax.swing.JLabel();
        btnDetail = new javax.swing.JButton();
        namaMapel = new javax.swing.JLabel();
        namaKelas = new javax.swing.JLabel();
        lblTanggal = new javax.swing.JLabel();
        totaLSiswa = new javax.swing.JLabel();
        tanggal = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        totalHadir = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        totalIzin = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        totalSakit = new javax.swing.JLabel();
        jPanel11 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        totalAlfa = new javax.swing.JLabel();
        pAkreditasi = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();

        setPreferredSize(new java.awt.Dimension(335, 300));

        jPanel18.setBackground(new java.awt.Color(255, 255, 255));
        jPanel18.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));

        lblSiswa.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        lblSiswa.setForeground(new java.awt.Color(107, 107, 107));
        lblSiswa.setText("Total Siswa :");

        btnDetail.setBackground(new java.awt.Color(35, 128, 234));
        btnDetail.setFont(new java.awt.Font("Poppins SemiBold", 0, 18)); // NOI18N
        btnDetail.setForeground(new java.awt.Color(255, 255, 255));
        btnDetail.setText("Lihat Detail");
        btnDetail.addActionListener(this::btnDetailActionPerformed);

        namaMapel.setFont(new java.awt.Font("Poppins Medium", 0, 20)); // NOI18N
        namaMapel.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        namaMapel.setText("Matematika");

        namaKelas.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        namaKelas.setForeground(new java.awt.Color(107, 107, 107));
        namaKelas.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        namaKelas.setText("VII A");

        lblTanggal.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        lblTanggal.setForeground(new java.awt.Color(107, 107, 107));
        lblTanggal.setText("Tanggal     :");

        totaLSiswa.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        totaLSiswa.setForeground(new java.awt.Color(107, 107, 107));
        totaLSiswa.setText("32 Siswa");

        tanggal.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        tanggal.setForeground(new java.awt.Color(107, 107, 107));
        tanggal.setText("32 Siswa");

        jPanel3.setPreferredSize(new java.awt.Dimension(240, 67));
        jPanel3.setLayout(new java.awt.GridLayout(1, 4, 1, 0));

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setPreferredSize(new java.awt.Dimension(70, 67));
        jPanel4.setLayout(new java.awt.BorderLayout());

        jLabel8.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel8.setText("Hadir");
        jLabel8.setPreferredSize(new java.awt.Dimension(37, 20));
        jPanel4.add(jLabel8, java.awt.BorderLayout.PAGE_START);

        totalHadir.setFont(new java.awt.Font("Poppins Medium", 0, 24)); // NOI18N
        totalHadir.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        totalHadir.setText("28");
        totalHadir.setPreferredSize(new java.awt.Dimension(37, 50));
        jPanel4.add(totalHadir, java.awt.BorderLayout.CENTER);

        jPanel3.add(jPanel4);

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setPreferredSize(new java.awt.Dimension(70, 67));
        jPanel9.setLayout(new java.awt.BorderLayout());

        jLabel9.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel9.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel9.setText("Izin");
        jLabel9.setPreferredSize(new java.awt.Dimension(37, 20));
        jPanel9.add(jLabel9, java.awt.BorderLayout.PAGE_START);

        totalIzin.setFont(new java.awt.Font("Poppins Medium", 0, 24)); // NOI18N
        totalIzin.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        totalIzin.setText("2");
        totalIzin.setPreferredSize(new java.awt.Dimension(37, 50));
        jPanel9.add(totalIzin, java.awt.BorderLayout.CENTER);

        jPanel3.add(jPanel9);

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setPreferredSize(new java.awt.Dimension(70, 67));
        jPanel10.setLayout(new java.awt.BorderLayout());

        jLabel12.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel12.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel12.setText("Sakit");
        jLabel12.setPreferredSize(new java.awt.Dimension(37, 20));
        jPanel10.add(jLabel12, java.awt.BorderLayout.PAGE_START);

        totalSakit.setFont(new java.awt.Font("Poppins Medium", 0, 24)); // NOI18N
        totalSakit.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        totalSakit.setText("1");
        totalSakit.setPreferredSize(new java.awt.Dimension(37, 50));
        jPanel10.add(totalSakit, java.awt.BorderLayout.CENTER);

        jPanel3.add(jPanel10);

        jPanel11.setBackground(new java.awt.Color(255, 255, 255));
        jPanel11.setPreferredSize(new java.awt.Dimension(70, 67));
        jPanel11.setLayout(new java.awt.BorderLayout());

        jLabel15.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel15.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel15.setText("Alpa");
        jLabel15.setPreferredSize(new java.awt.Dimension(37, 20));
        jPanel11.add(jLabel15, java.awt.BorderLayout.PAGE_START);

        totalAlfa.setFont(new java.awt.Font("Poppins Medium", 0, 24)); // NOI18N
        totalAlfa.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        totalAlfa.setText("0");
        totalAlfa.setPreferredSize(new java.awt.Dimension(37, 50));
        jPanel11.add(totalAlfa, java.awt.BorderLayout.CENTER);

        jPanel3.add(jPanel11);

        pAkreditasi.setBackground(new java.awt.Color(211, 247, 233));
        pAkreditasi.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        pAkreditasi.setLayout(new java.awt.BorderLayout());

        jLabel5.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(54, 133, 127));
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("Selesai");
        pAkreditasi.add(jLabel5, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout jPanel18Layout = new javax.swing.GroupLayout(jPanel18);
        jPanel18.setLayout(jPanel18Layout);
        jPanel18Layout.setHorizontalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel18Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel18Layout.createSequentialGroup()
                        .addComponent(namaKelas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel18Layout.createSequentialGroup()
                        .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel18Layout.createSequentialGroup()
                                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(lblTanggal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(lblSiswa, javax.swing.GroupLayout.DEFAULT_SIZE, 119, Short.MAX_VALUE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(totaLSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(tanggal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel18Layout.createSequentialGroup()
                                .addComponent(namaMapel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGap(93, 93, 93)
                                .addComponent(pAkreditasi, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(276, 276, 276))))
            .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                .addComponent(btnDetail, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, 354, Short.MAX_VALUE))
        );
        jPanel18Layout.setVerticalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel18Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pAkreditasi, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(namaMapel, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(namaKelas, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSiswa)
                    .addComponent(totaLSiswa))
                .addGap(4, 4, 4)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTanggal)
                    .addComponent(tanggal))
                .addGap(18, 18, 18)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(btnDetail, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 402, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(jPanel18, javax.swing.GroupLayout.PREFERRED_SIZE, 402, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 313, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(jPanel18, javax.swing.GroupLayout.PREFERRED_SIZE, 313, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnDetailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDetailActionPerformed
        // TODO add your handling code here:
        
        if (data == null || data.isUjian()) {
            return;
        }

        java.awt.Frame parent = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
        popUpAbsensiMapel dialog = new popUpAbsensiMapel(parent, true);
        dialog.setData(data, sudahDiabsen);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        if (dialog.isBerhasil() && onRefresh != null) {
            onRefresh.run();
        }
    }//GEN-LAST:event_btnDetailActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDetail;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JLabel lblSiswa;
    private javax.swing.JLabel lblTanggal;
    private javax.swing.JLabel namaKelas;
    private javax.swing.JLabel namaMapel;
    private javax.swing.JPanel pAkreditasi;
    private javax.swing.JLabel tanggal;
    private javax.swing.JLabel totaLSiswa;
    private javax.swing.JLabel totalAlfa;
    private javax.swing.JLabel totalHadir;
    private javax.swing.JLabel totalIzin;
    private javax.swing.JLabel totalSakit;
    // End of variables declaration//GEN-END:variables
}
