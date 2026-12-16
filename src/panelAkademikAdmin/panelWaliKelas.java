/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package panelAkademikAdmin;

import card.cardWali;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatLineBorder;
import custom.WrapLayout;
import custom.dialogGelap;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import models.modelTahunAjaran;
import models.modelWaliKelas;
import popUp.popUpWaliKelas;

/**
 *
 * @author ASUS
 */
public class panelWaliKelas extends javax.swing.JPanel {

    private List<modelTahunAjaran> listTahun;
    private boolean hanyaBelumAdaWali = false;
    private panelWaliKedua detail;      // halaman detail, dibuat saat pertama kali dibutuhkan

    /**
     * Creates new form panelWaliKelas
     */
    public panelWaliKelas() {
        initComponents();
        iconPanel();
        radiusPanel();

        siapkanGrid();
        isiComboTahun();
        muatData();
    }

    public void iconPanel() {
        iconCari.setIcon(new FlatSVGIcon("iconPanel/icon_cari.svg", 28, 28));

        tCari.setOpaque(false);
        tCari.putClientProperty("JTextField.placeholderText", "Cari");

    }

    public void radiusPanel() {
        pCari.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 15));
        panelUtama.putClientProperty("FlatLaf.style", "arc: 20");
    }

    private void siapkanGrid() {
        containerQR.removeAll();
        containerQR.setLayout(new WrapLayout(FlowLayout.LEFT, 24, 24));
        jScrollPane2.setHorizontalScrollBarPolicy(
                javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane2.setVerticalScrollBarPolicy(
                javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        jScrollPane2.getVerticalScrollBar().setUnitIncrement(16);
    }

    private String labelTahun(modelTahunAjaran t) {
        String semester = "Ga".equals(t.getSemester()) ? "Ganjil" : "Genap";
        return t.getNamaTahun() + " (" + semester + ")";
    }

    private void isiComboTahun() {
        cTahun.removeAllItems();
        listTahun = new modelTahunAjaran().tampilsemua();
        int aktif = 0;
        for (int i = 0; i < listTahun.size(); i++) {
            cTahun.addItem(labelTahun(listTahun.get(i)));
            if ("A".equals(listTahun.get(i).getStatus())) {
                aktif = i;                                // tahun aktif jadi pilihan awal
            }
        }
        if (!listTahun.isEmpty()) {
            cTahun.setSelectedIndex(aktif);
        }
        cTahun.addActionListener(e -> muatData());        // dipasang setelah combobox terisi
    }

    // Tampilkan satu card untuk setiap kelas pada tahun ajaran yang dipilih
    void muatData() {
        containerQR.removeAll();

        int idx = cTahun.getSelectedIndex();
        if (idx >= 0) {
            modelTahunAjaran t = listTahun.get(idx);
            String kunci = tCari.getText().trim().toLowerCase();

            for (modelWaliKelas w : new modelWaliKelas().tampilPerKelas(t.getIdTahun())) {
                boolean adaWali = (w.getIdWali() != null);
                if (hanyaBelumAdaWali && adaWali) {
                    continue;
                }

                String kelas = (w.getTingkat() + w.getNamaKelas()).toLowerCase();   // contoh "7a"
                String guru = adaWali ? w.getNamaGuru().toLowerCase() : "";
                if (!kunci.isEmpty() && !kelas.contains(kunci) && !guru.contains(kunci)) {
                    continue;
                }

                cardWali card = new cardWali();
                card.setData(w, t.getNamaTahun());
                card.setAksiEdit(() -> bukaPopup(w, t));
                card.setAksiDetail(() -> bukaDetail(w, t));
                containerQR.add(card);
            }
        }

        containerQR.revalidate();
        containerQR.repaint();
        jScrollPane2.getVerticalScrollBar().setValue(0);
    }

    // Belum ada wali: mode tambah. Sudah ada: mode ubah.
    private void bukaPopup(modelWaliKelas w, modelTahunAjaran t) {
        java.awt.Frame parent = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
        popUpWaliKelas dialog = new popUpWaliKelas(parent, true);
        dialog.setMode(w.getIdWali() != null
                ? popUpWaliKelas.Mode.UBAH
                : popUpWaliKelas.Mode.TAMBAH);
        dialog.setData(w, labelTahun(t));
        dialogGelap.tampilkanDialog(this, dialog);

        // dialog modal: baris ini jalan setelah dialog ditutup; muat ulang hanya kalau ada perubahan
        if (dialog.isBerhasil()) {
            muatData();
        }
    }

    // Tampilkan halaman detail kelas yang diklik, lewat CardLayout milik frameAdmin
    private void bukaDetail(modelWaliKelas w, modelTahunAjaran t) {
        java.awt.Container induk = getParent();               // panelContainer di frameAdmin
        if (induk == null || !(induk.getLayout() instanceof java.awt.CardLayout)) {
            return;
        }
        java.awt.CardLayout kartu = (java.awt.CardLayout) induk.getLayout();

        if (detail == null) {
            detail = new panelWaliKedua();
            induk.add(detail, "wali kelas detail");
            detail.setOnKembali(() -> kartu.show(induk, "wali kelas"));   // breadcrumb "Wali Kelas"
            detail.setOnBerubah(this::muatData);                           // wali diubah dari halaman detail
        }
        detail.setData(w, t.getNamaTahun(), labelTahun(t));
        kartu.show(induk, "wali kelas detail");
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        lSelamatNama = new javax.swing.JLabel();
        panelUtama = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        pHeader = new javax.swing.JPanel();
        pCari = new javax.swing.JPanel();
        iconCari = new javax.swing.JLabel();
        tCari = new javax.swing.JTextField();
        jPanel10 = new javax.swing.JPanel();
        cTahun = new javax.swing.JComboBox<>();
        btnBelumAdaWali = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        containerQR = new javax.swing.JPanel();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setLayout(new java.awt.BorderLayout());

        jPanel2.setPreferredSize(new java.awt.Dimension(1083, 89));

        lSelamatNama.setFont(new java.awt.Font("Poppins SemiBold", 0, 28)); // NOI18N
        lSelamatNama.setText("Wali Kelas");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(lSelamatNama)
                .addGap(0, 1036, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(lSelamatNama)
                .addGap(0, 46, Short.MAX_VALUE))
        );

        add(jPanel2, java.awt.BorderLayout.PAGE_START);

        panelUtama.setBackground(new java.awt.Color(255, 255, 255));
        panelUtama.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        panelUtama.setLayout(new java.awt.BorderLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 24, 1, 24));
        jPanel1.setPreferredSize(new java.awt.Dimension(1035, 98));

        pHeader.setBackground(new java.awt.Color(255, 255, 255));
        pHeader.setLayout(new java.awt.BorderLayout(16, 0));

        pCari.setBackground(new java.awt.Color(255, 255, 255));
        pCari.setMaximumSize(new java.awt.Dimension(353, 100));
        pCari.setMinimumSize(new java.awt.Dimension(353, 100));
        pCari.setPreferredSize(new java.awt.Dimension(353, 100));
        pCari.setLayout(new java.awt.BorderLayout());

        iconCari.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        iconCari.setMaximumSize(new java.awt.Dimension(44, 37));
        iconCari.setMinimumSize(new java.awt.Dimension(37, 37));
        iconCari.setPreferredSize(new java.awt.Dimension(44, 37));
        pCari.add(iconCari, java.awt.BorderLayout.LINE_START);

        tCari.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        tCari.setBorder(null);
        tCari.setOpaque(true);
        tCari.setPreferredSize(new java.awt.Dimension(385, 49));
        tCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tCariKeyReleased(evt);
            }
        });
        pCari.add(tCari, java.awt.BorderLayout.CENTER);

        pHeader.add(pCari, java.awt.BorderLayout.WEST);

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setPreferredSize(new java.awt.Dimension(370, 49));

        cTahun.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cTahun.setForeground(new java.awt.Color(141, 143, 155));
        cTahun.setPreferredSize(new java.awt.Dimension(72, 49));
        cTahun.addActionListener(this::cTahunActionPerformed);

        btnBelumAdaWali.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnBelumAdaWali.setForeground(new java.awt.Color(141, 143, 155));
        btnBelumAdaWali.setText("Belum ada wali");
        btnBelumAdaWali.addActionListener(this::btnBelumAdaWaliActionPerformed);

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addComponent(cTahun, javax.swing.GroupLayout.PREFERRED_SIZE, 266, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnBelumAdaWali, javax.swing.GroupLayout.PREFERRED_SIZE, 171, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 265, Short.MAX_VALUE))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(cTahun, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(btnBelumAdaWali, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pHeader.add(jPanel10, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pHeader, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 1089, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(21, Short.MAX_VALUE)
                .addComponent(pHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26))
        );

        panelUtama.add(jPanel1, java.awt.BorderLayout.NORTH);

        jScrollPane2.setBorder(null);
        jScrollPane2.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        containerQR.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout containerQRLayout = new javax.swing.GroupLayout(containerQR);
        containerQR.setLayout(containerQRLayout);
        containerQRLayout.setHorizontalGroup(
            containerQRLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1183, Short.MAX_VALUE)
        );
        containerQRLayout.setVerticalGroup(
            containerQRLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 456, Short.MAX_VALUE)
        );

        jScrollPane2.setViewportView(containerQR);

        panelUtama.add(jScrollPane2, java.awt.BorderLayout.CENTER);

        add(panelUtama, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void tCariKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tCariKeyReleased
        // TODO add your handling code here:
        muatData();
    }//GEN-LAST:event_tCariKeyReleased

    private void btnBelumAdaWaliActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBelumAdaWaliActionPerformed
        // TODO add your handling code here:
        hanyaBelumAdaWali = !hanyaBelumAdaWali;
        btnBelumAdaWali.setForeground(hanyaBelumAdaWali
                ? new java.awt.Color(35, 128, 234)
                : new java.awt.Color(141, 143, 155));
        muatData();
    }//GEN-LAST:event_btnBelumAdaWaliActionPerformed

    private void cTahunActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cTahunActionPerformed
        // TODO add your handling code here:
        muatData();
    }//GEN-LAST:event_cTahunActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBelumAdaWali;
    private javax.swing.JComboBox<String> cTahun;
    private javax.swing.JPanel containerQR;
    private javax.swing.JLabel iconCari;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lSelamatNama;
    private javax.swing.JPanel pCari;
    private javax.swing.JPanel pHeader;
    private javax.swing.JPanel panelUtama;
    private javax.swing.JTextField tCari;
    // End of variables declaration//GEN-END:variables
}
