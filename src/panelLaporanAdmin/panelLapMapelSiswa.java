/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package panelLaporanAdmin;

import card.cardMapel;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatButtonBorder;
import com.formdev.flatlaf.ui.FlatLineBorder;
import custom.WrapLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.ScrollPaneConstants;
import models.modelAbsJam;

/**
 *
 * @author acer
 */
public class panelLapMapelSiswa extends javax.swing.JPanel {

    private final Map<String, String> mapTahun = new HashMap<>();
    private boolean sedangIsiCombo = false;

    /**
     * Creates new form panelLapMapelSiswa
     */
    public panelLapMapelSiswa() {
        initComponents();
        radiusPanel();
        iconPanel();
        aturGrid();
        isiCombo();
        loadLaporan();

        isiCombo();
        tambahTombolEkspor();
    }

    public void iconPanel() {
        btnTampilkan.setIcon(new FlatSVGIcon("iconPanel/icon_tampil.svg", 24, 24));
        btnReset.setIcon(new FlatSVGIcon("iconPanel/icon_reset.svg", 20, 20));
    }

    public void radiusPanel() {
        btnReset.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 15));
        btnTampilkan.setBorder(new FlatButtonBorder());
        btnTampilkan.putClientProperty("FlatLaf.style", "arc: 15; borderWidth: 0; focusWidth: 0");
        panelAtas.putClientProperty("FlatLaf.style", "arc: 20");
        panelKonten.putClientProperty("FlatLaf.style", "arc: 20");
    }

    private void aturGrid() {
        panelKonten.setLayout(new WrapLayout(FlowLayout.LEFT, 20, 20));
        panelKonten.setBackground(Color.WHITE);

        jScrollPane1.setViewportView(panelKonten);
        jScrollPane1.getViewport().setBackground(Color.WHITE);
        jScrollPane1.setBorder(null);
        jScrollPane1.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        jScrollPane1.getVerticalScrollBar().setUnitIncrement(16);
    }

    private void isiCombo() {
        sedangIsiCombo = true;
        try {
            modelAbsJam model = new modelAbsJam();

            cMapel.removeAllItems();
            cMapel.addItem("Semua Mata Pelajaran");
            for (String m : model.tampilNamaMapel()) {
                cMapel.addItem(m);
            }

            cKelas.removeAllItems();
            cKelas.addItem("Semua Kelas");
            for (String k : model.tampilNamaKelas()) {
                cKelas.addItem(k);
            }

            cSemester.removeAllItems();
            cSemester.addItem("Semua Semester");
            mapTahun.clear();
            for (String[] t : model.tampilTahunAjaran()) {
                cSemester.addItem(t[1]);
                mapTahun.put(t[1], t[0]);
            }
        } finally {
            sedangIsiCombo = false;
        }
    }

    // ===== Ekspor PDF / Excel (tombol dibuat lewat kode, tanpa mengubah Form Editor) =====
    private javax.swing.JButton btnPdf;
    private javax.swing.JButton btnExcel;

    private void tambahTombolEkspor() {
        btnPdf = new javax.swing.JButton("Ekspor PDF");
        btnPdf.setFont(new java.awt.Font("Poppins Medium", 0, 14));
        btnPdf.setForeground(new Color(35, 127, 234));
        btnPdf.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 15));
        btnPdf.setPreferredSize(new Dimension(150, 44));
        btnPdf.addActionListener(e -> ekspor(false));

        btnExcel = new javax.swing.JButton("Ekspor Excel");
        btnExcel.setFont(new java.awt.Font("Poppins Medium", 0, 14));
        btnExcel.setBackground(new Color(35, 127, 234));
        btnExcel.setForeground(Color.WHITE);
        btnExcel.setBorder(new FlatButtonBorder());
        btnExcel.putClientProperty("FlatLaf.style", "arc: 15; borderWidth: 0; focusWidth: 0");
        btnExcel.setPreferredSize(new Dimension(150, 44));
        btnExcel.addActionListener(e -> ekspor(true));

        jPanel10.add(btnPdf);
        jPanel10.add(btnExcel);
        jPanel10.setPreferredSize(new Dimension(650, 64));   // muat 4 tombol
    }

    // Memakai pilihan filter yang sama dengan card yang sedang tampil
    private void ekspor(boolean excel) {
        String mapel = (String) cMapel.getSelectedItem();
        String kelas = (String) cKelas.getSelectedItem();
        String semester = (String) cSemester.getSelectedItem();

        if (mapel == null || mapel.equals("Semua Mata Pelajaran")) {
            mapel = null;
        }
        if (kelas == null || kelas.equals("Semua Kelas")) {
            kelas = null;
        }
        String idTahun = (semester == null || semester.equals("Semua Semester")) ? null : mapTahun.get(semester);

        String tahunInfo = "Tahun Ajaran : " + (idTahun == null ? "Semua Tahun Ajaran" : semester);
        String filter = "Kelas: " + (kelas == null ? "Semua Kelas" : kelas)
                + "  |  Mata Pelajaran: " + (mapel == null ? "Semua Mata Pelajaran" : mapel);

        if (excel) {
            helper.ExportLaporan.exportMapelExcel(this, idTahun, kelas, mapel, tahunInfo, filter);
        } else {
            helper.ExportLaporan.exportMapelPdf(this, idTahun, kelas, mapel, tahunInfo, filter);
        }
    }

    private void loadLaporan() {
        panelKonten.removeAll();

        String mapel = (String) cMapel.getSelectedItem();
        String kelas = (String) cKelas.getSelectedItem();
        String semester = (String) cSemester.getSelectedItem();

        if (mapel == null || mapel.equals("Semua Mata Pelajaran")) {
            mapel = null;
        }
        if (kelas == null || kelas.equals("Semua Kelas")) {
            kelas = null;
        }
        String idTahun = (semester == null || semester.equals("Semua Semester")) ? null : mapTahun.get(semester);

        modelAbsJam model = new modelAbsJam();
        List<modelAbsJam> daftar = model.tampilRekapFilter(mapel, kelas, idTahun);

        if (daftar.isEmpty()) {
            JLabel kosong = new JLabel("Belum ada data absensi sesuai filter.");
            kosong.setFont(new java.awt.Font("Poppins", 0, 16));
            kosong.setForeground(new Color(107, 107, 107));
            panelKonten.add(kosong);
        } else {
            for (modelAbsJam item : daftar) {
                cardMapel card = new cardMapel(item, true, () -> loadLaporan());
                panelKonten.add(card);
            }
        }
        panelKonten.revalidate();
        panelKonten.repaint();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelUtama = new javax.swing.JPanel();
        panelAtas = new javax.swing.JPanel();
        jPanel12 = new javax.swing.JPanel();
        cMapel = new javax.swing.JComboBox<>();
        cKelas = new javax.swing.JComboBox<>();
        cSemester = new javax.swing.JComboBox<>();
        jPanel10 = new javax.swing.JPanel();
        btnTampilkan = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        panelKonten = new javax.swing.JPanel();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                formComponentShown(evt);
            }
        });
        setLayout(new java.awt.BorderLayout());

        panelUtama.setBackground(new java.awt.Color(255, 255, 255));
        panelUtama.setOpaque(false);
        panelUtama.setPreferredSize(new java.awt.Dimension(1083, 556));
        panelUtama.setLayout(new java.awt.BorderLayout(0, 24));

        panelAtas.setBackground(new java.awt.Color(255, 255, 255));
        panelAtas.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 8, 0, 8));
        panelAtas.setPreferredSize(new java.awt.Dimension(1083, 80));
        panelAtas.setLayout(new java.awt.BorderLayout());

        jPanel12.setBackground(new java.awt.Color(255, 255, 255));
        jPanel12.setPreferredSize(new java.awt.Dimension(800, 44));
        jPanel12.setRequestFocusEnabled(false);
        jPanel12.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 0));

        cMapel.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pilih Mata Pelajaran", " ", " " }));
        cMapel.setPreferredSize(new java.awt.Dimension(230, 44));
        cMapel.addActionListener(this::cMapelActionPerformed);
        jPanel12.add(cMapel);

        cKelas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Kelas", " ", " " }));
        cKelas.setPreferredSize(new java.awt.Dimension(230, 44));
        cKelas.addActionListener(this::cKelasActionPerformed);
        jPanel12.add(cKelas);

        cSemester.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pilih Semester", " ", " " }));
        cSemester.setPreferredSize(new java.awt.Dimension(230, 44));
        cSemester.addActionListener(this::cSemesterActionPerformed);
        jPanel12.add(cSemester);

        panelAtas.add(jPanel12, java.awt.BorderLayout.CENTER);

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setPreferredSize(new java.awt.Dimension(330, 64));
        jPanel10.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 5));

        btnTampilkan.setBackground(new java.awt.Color(35, 127, 234));
        btnTampilkan.setFont(new java.awt.Font("Poppins Medium", 0, 14)); // NOI18N
        btnTampilkan.setForeground(new java.awt.Color(255, 255, 255));
        btnTampilkan.setText("Tampilkan");
        btnTampilkan.setBorder(null);
        btnTampilkan.setIconTextGap(8);
        btnTampilkan.setPreferredSize(new java.awt.Dimension(150, 44));
        btnTampilkan.addActionListener(this::btnTampilkanActionPerformed);
        jPanel10.add(btnTampilkan);

        btnReset.setFont(new java.awt.Font("Poppins Medium", 0, 14)); // NOI18N
        btnReset.setForeground(new java.awt.Color(35, 127, 234));
        btnReset.setText("Reset");
        btnReset.setBorder(null);
        btnReset.setIconTextGap(8);
        btnReset.setPreferredSize(new java.awt.Dimension(150, 44));
        btnReset.addActionListener(this::btnResetActionPerformed);
        jPanel10.add(btnReset);

        panelAtas.add(jPanel10, java.awt.BorderLayout.EAST);

        panelUtama.add(panelAtas, java.awt.BorderLayout.NORTH);

        jScrollPane1.setBorder(null);

        panelKonten.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout panelKontenLayout = new javax.swing.GroupLayout(panelKonten);
        panelKonten.setLayout(panelKontenLayout);
        panelKontenLayout.setHorizontalGroup(
            panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1888, Short.MAX_VALUE)
        );
        panelKontenLayout.setVerticalGroup(
            panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 679, Short.MAX_VALUE)
        );

        jScrollPane1.setViewportView(panelKonten);

        panelUtama.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        add(panelUtama, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void cMapelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cMapelActionPerformed
        // TODO add your handling code here:
        if (!sedangIsiCombo) {
            loadLaporan();
        }
    }//GEN-LAST:event_cMapelActionPerformed

    private void btnTampilkanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTampilkanActionPerformed
        // TODO add your handling code here:
        loadLaporan();
    }//GEN-LAST:event_btnTampilkanActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        // TODO add your handling code here:
        sedangIsiCombo = true;
        try {
            if (cMapel.getItemCount() > 0) {
                cMapel.setSelectedIndex(0);
            }
            if (cKelas.getItemCount() > 0) {
                cKelas.setSelectedIndex(0);
            }
            if (cSemester.getItemCount() > 0) {
                cSemester.setSelectedIndex(0);
            }
        } finally {
            sedangIsiCombo = false;
        }
        loadLaporan();
    }//GEN-LAST:event_btnResetActionPerformed

    private void formComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_formComponentShown
        // TODO add your handling code here:
        isiCombo();
        loadLaporan();
    }//GEN-LAST:event_formComponentShown

    private void cKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cKelasActionPerformed
        // TODO add your handling code here:
        if (!sedangIsiCombo) {
            loadLaporan();
        }
    }//GEN-LAST:event_cKelasActionPerformed

    private void cSemesterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cSemesterActionPerformed
        // TODO add your handling code here:
        if (!sedangIsiCombo) {
            loadLaporan();
        }
    }//GEN-LAST:event_cSemesterActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnTampilkan;
    private javax.swing.JComboBox<String> cKelas;
    private javax.swing.JComboBox<String> cMapel;
    private javax.swing.JComboBox<String> cSemester;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel panelAtas;
    private javax.swing.JPanel panelKonten;
    private javax.swing.JPanel panelUtama;
    // End of variables declaration//GEN-END:variables
}
