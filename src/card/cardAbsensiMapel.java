/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package card;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import models.modelAbsJam;
import popUp.popUpAbsensiMapel;
import java.awt.Dimension;
/**
 *
 * @author ASUS
 */
public class cardAbsensiMapel extends javax.swing.JPanel {

    private modelAbsJam data;
    private boolean sudahDiabsen;
    private Runnable onRefresh;
    private JLabel lblNote;

    /**
     * Creates new form cardAbsensiManual
     */
    public cardAbsensiMapel() {
        initComponents();
        aturTampilan();
    }

    public cardAbsensiMapel(modelAbsJam data, boolean sudahDiabsen, Runnable onRefresh) {
        this();
        this.data = data;
        this.sudahDiabsen = sudahDiabsen;
        this.onRefresh = onRefresh;
        tampilData();
    }

    private void aturTampilan() {
        setBackground(Color.WHITE);
        setBorder(new com.formdev.flatlaf.ui.FlatLineBorder(
                new Insets(18, 18, 18, 18), new Color(0xE5E7EB), 1, 15));

        // badge pill kanan atas
        jLabel5.setOpaque(true);
        jLabel5.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        jLabel5.setFont(new java.awt.Font("Poppins Medium", 0, 13));
        jLabel5.putClientProperty("FlatLaf.style", "arc: 12");

        pAkreditasi.setOpaque(false);
        pAkreditasi.setBorder(null);
        pAkreditasi.setLayout(new BorderLayout());
        pAkreditasi.add(jLabel5, BorderLayout.CENTER);

        // baris atas: jam + badge
        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        jLabel1.setFont(new java.awt.Font("Poppins", 0, 14));
        jLabel1.setForeground(new Color(0x6B7280));
        atas.add(jLabel1, BorderLayout.WEST);
        atas.add(pAkreditasi, BorderLayout.EAST);

        // isi tengah
        JPanel tengah = new JPanel();
        tengah.setOpaque(false);
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));
        tengah.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));

        jLabel2.setFont(new java.awt.Font("Poppins SemiBold", 0, 20));
        jLabel2.setForeground(new Color(0x111827));
        jLabel2.setAlignmentX(Component.LEFT_ALIGNMENT);

        jLabel3.setFont(new java.awt.Font("Poppins", 0, 14));
        jLabel3.setForeground(new Color(0x6B7280));
        jLabel3.setAlignmentX(Component.LEFT_ALIGNMENT);

        jLabel4.setFont(new java.awt.Font("Poppins", 0, 14));
        jLabel4.setForeground(new Color(0x6B7280));
        jLabel4.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblNote = new JLabel("Sedang berjalan, absensi belum diisi");
        lblNote.setFont(new java.awt.Font("Poppins", 0, 13));
        lblNote.setForeground(new Color(0x6B7280));
        lblNote.setAlignmentX(Component.LEFT_ALIGNMENT);

        tengah.add(jLabel2);
        tengah.add(Box.createVerticalStrut(6));
        tengah.add(jLabel3);
        tengah.add(Box.createVerticalStrut(3));
        tengah.add(jLabel4);
        tengah.add(Box.createVerticalStrut(8));
        tengah.add(lblNote);
        tengah.add(Box.createVerticalGlue());

        // tombol bawah
        btnAbsensi.setBackground(new Color(35, 128, 234));
        btnAbsensi.setForeground(Color.WHITE);
        btnAbsensi.setFont(new java.awt.Font("Poppins SemiBold", 0, 15));
        btnAbsensi.setPreferredSize(new Dimension(100, 40));
        btnAbsensi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnAbsensi.putClientProperty("FlatLaf.style", "arc: 10; borderWidth: 0; focusWidth: 0");

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        bawah.add(btnAbsensi, BorderLayout.CENTER);
        setPreferredSize(new Dimension(335, 240));

        removeAll();
        setLayout(new BorderLayout());
        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
    }

    private void tampilData() {
        if (data == null) {
            return;
        }

        String jam = "-";
        if (data.getJamMulai() != null && data.getJamSelesai() != null) {
            jam = data.getJamMulai() + " - " + data.getJamSelesai();
        } else if (data.getTanggal() != null) {
            jam = data.getTanggal();
        }
        jLabel1.setText(jam);

        jLabel2.setText(data.getNamaMapel() != null ? data.getNamaMapel() : "Mata Pelajaran");
        jLabel3.setText("Kelas " + data.getNamaKelas() + " - " + data.getTotalSiswa() + " Siswa");
        jLabel4.setText(data.getNamaGuru() != null ? data.getNamaGuru() : "-");

        btnAbsensi.setBackground(new Color(35, 128, 234));
        btnAbsensi.setEnabled(true);
        
        if (data.isUjian()) {
            jLabel5.setBackground(new Color(219, 234, 254));
            jLabel5.setForeground(new Color(29, 78, 216));
            jLabel5.setText("Ujian");
            btnAbsensi.setText("Isi Absensi");
            btnAbsensi.setBackground(new Color(35, 128, 234));
            btnAbsensi.setEnabled(true);
            lblNote.setText("Jadwal ujian hari ini");
        }
        if (sudahDiabsen) {
            jLabel5.setBackground(new Color(211, 247, 233));
            jLabel5.setForeground(new Color(54, 133, 127));
            jLabel5.setText("Selesai");
            btnAbsensi.setText("Lihat Detail");
            lblNote.setText("Absensi sudah selesai diisi");
        } else {
            jLabel5.setBackground(new Color(255, 237, 213));
            jLabel5.setForeground(new Color(194, 65, 12));
            jLabel5.setText("Belum diabsen");
            btnAbsensi.setText("Isi Absensi");
            lblNote.setText("Sedang berjalan, absensi belum diisi");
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

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        pAkreditasi = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        btnAbsensi = new javax.swing.JButton();

        setBackground(new java.awt.Color(255, 255, 255));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));

        jLabel1.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(107, 107, 107));
        jLabel1.setText("08:30 - 09:15");

        jLabel2.setFont(new java.awt.Font("Poppins SemiBold", 0, 20)); // NOI18N
        jLabel2.setText("Mata Pelajaran");

        jLabel3.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(107, 107, 107));
        jLabel3.setText("Kelas VIII A - 32 Siswa");

        jLabel4.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(107, 107, 107));
        jLabel4.setText("Nama Guru yang mengajar");

        pAkreditasi.setBackground(new java.awt.Color(211, 247, 233));
        pAkreditasi.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        pAkreditasi.setLayout(new java.awt.BorderLayout());

        jLabel5.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(54, 133, 127));
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("Selesai");
        pAkreditasi.add(jLabel5, java.awt.BorderLayout.CENTER);

        btnAbsensi.setBackground(new java.awt.Color(35, 128, 234));
        btnAbsensi.setFont(new java.awt.Font("Poppins SemiBold", 0, 18)); // NOI18N
        btnAbsensi.setForeground(new java.awt.Color(255, 255, 255));
        btnAbsensi.setText("Isi Absensi");
        btnAbsensi.addActionListener(this::btnAbsensiActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 366, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(113, 113, 113))
            .addGroup(layout.createSequentialGroup()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(pAkreditasi, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addComponent(btnAbsensi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(pAkreditasi, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 22, Short.MAX_VALUE)
                .addComponent(btnAbsensi, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnAbsensiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAbsensiActionPerformed
        // TODO add your handling code here:
        if (data == null) {
            return;
        }

        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        popUpAbsensiMapel dialog = new popUpAbsensiMapel(parent, true);
        dialog.setData(data, sudahDiabsen);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        if (dialog.isBerhasil() && onRefresh != null) {
            onRefresh.run();
        }
    }//GEN-LAST:event_btnAbsensiActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAbsensi;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel pAkreditasi;
    // End of variables declaration//GEN-END:variables
}
