/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package panelAkademikAdmin;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatLineBorder;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import models.modelPenugasanGuru;
import popUp.popUpPenugasan;
import renderer.aksiRenderer;
import renderer.headerRenderer;
import renderer.teksRenderer;
import java.util.List;
import javax.swing.JOptionPane;
import java.util.ArrayList;
import models.modelKelas;

/**
 *
 * @author ASUS
 */
public class panelPenugasan extends javax.swing.JPanel {

    /**
     * Creates new form panelPenugasan
     */
    private List<modelPenugasanGuru> tampilSemua;
    private List<String> listIdTahun = new ArrayList<>();
    private List<String> listIdKelas = new ArrayList<>();
    
    public panelPenugasan() {
        initComponents();
        iconPanel();
        isiComboFilter();
        loadTabel();
        radiusPanel();
        pasangKlikAksi();
    }
    
    public void iconPanel() {
        iconCari.setIcon(new FlatSVGIcon("iconPanel/icon_cari.svg", 28, 28));

        tCari.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 10));
        tCari.setOpaque(false);
        tCari.putClientProperty("JTextField.placeholderText", "Cari Nama Guru");

        pCari.setBackground(Color.WHITE);
        pCari.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 20));

        btnTambah.setIcon(new FlatSVGIcon("iconPanel/icon_tambah.svg", 20, 20));

    }

    public void radiusPanel() {
        panelUtama.putClientProperty("FlatLaf.style", "arc: 20");
    }
    
    private void isiComboFilter() {
        // 1. Isi ComboBox Tahun Ajaran (cStatus)
        cTahunajaran.removeAllItems();
        listIdTahun.clear();
        cTahunajaran.addItem("Semua Tahun Ajaran");
        listIdTahun.add(null);

        for (String[] ta : new modelPenugasanGuru().getDaftarTahunAjaran()) {
            listIdTahun.add(ta[0]);
            cTahunajaran.addItem(ta[1]);
        }
        
        cKelas.removeAllItems();
        listIdKelas.clear();
        cKelas.addItem("Semua Kelas");
        listIdKelas.add(null);

        for (modelKelas k : new modelKelas().tampilSemua()) {
            listIdKelas.add(k.getIdKelas());
            cKelas.addItem(modelKelas.toRomawi(k.getTingkat()) + " " + k.getNamaKelas());
        }
    }    

    public void loadTabel() { //LETAK MANGGIL SQL DATA DAN NAMA HEADER TABLE
        DefaultTableModel tabel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabel.addColumn("No");
        tabel.addColumn("Guru");
        tabel.addColumn("Mata Pelajaran");
        tabel.addColumn("Kelas");
        tabel.addColumn("Tahun Ajaran");
        tabel.addColumn("Aksi");
        
        String kata = tCari.getText().trim();

        int idxTahun = cTahunajaran.getSelectedIndex();
        String idTahun = (idxTahun > 0 && idxTahun < listIdTahun.size()) ? listIdTahun.get(idxTahun) : null;

        int idxKelas = cKelas.getSelectedIndex();
        String idKelas = (idxKelas > 0 && idxKelas < listIdKelas.size()) ? listIdKelas.get(idxKelas) : null;

        tampilSemua = new modelPenugasanGuru().tampilFilter(kata, idTahun, idKelas);

            int no = 1;
            for (modelPenugasanGuru p : tampilSemua) {
                tabel.addRow(new Object[]{
                    no++,
                    p.getNamaGuru(),
                    p.getNamaMapel(),
                    p.getNamaKelas(),
                    p.getTahunAjaran(),
                    "" // kolom Aksi
                });
            }
        tPenugasan.setModel(tabel);
        setupTabel();
    }        

    private void setupTabel() { //LETAK ATUR LEBAR KOLMOM DAN MANGGIL RENDERER
        TableColumnModel kolom = tPenugasan.getColumnModel();

        // font isi baris disamakan dengan header
        tPenugasan.setFont(new Font("Poppins", Font.PLAIN, 16));

        // lebar kolom
        int[] lebar = {50,260,180,100,160,110};
        for (int i = 0; i < lebar.length; i++) {
            kolom.getColumn(i).setPreferredWidth(lebar[i]);
            kolom.getColumn(i).setResizable(false);
        }

        // mengunci kolom ukuran kecil
        for (int i : new int[]{0,3,5}) {
            kolom.getColumn(i).setMinWidth(lebar[i]);
            kolom.getColumn(i).setMaxWidth(lebar[i]);
        }

        teksRenderer teks = new teksRenderer();
        for (int i : new int[]{0, 1, 2, 3,4}) {
            kolom.getColumn(i).setCellRenderer(teks);
        }
        aksiRenderer aksi = new aksiRenderer(FlowLayout.LEFT, "iconPanel/icon_Pensil.svg", "iconPanel/icon_hapus.svg");
        kolom.getColumn(5).setCellRenderer(aksi);

        tPenugasan.getTableHeader().setDefaultRenderer(new headerRenderer(-1));
        tPenugasan.getTableHeader().setReorderingAllowed(false); //ngunci kolom
        tPenugasan.getTableHeader().setResizingAllowed(false); //ngunci lebar kolom
    }
    
    private void pasangKlikAksi() {
        tPenugasan.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int baris = tPenugasan.rowAtPoint(e.getPoint());
                int kolom = tPenugasan.columnAtPoint(e.getPoint());
                if (baris < 0 || kolom != 5) return;

                int x = e.getX() - tPenugasan.getCellRect(baris, kolom, false).x;
                String id = tampilSemua.get(baris).getIdPenugasan();

                if (x < 40) {
                    ubahData(id);
                } else if (x < 80) {
                    hapusData(id);
                }
            }
        });
    }
    
    private void hapusData(String id) {
        int pilih = JOptionPane.showConfirmDialog(this, "Apakah Anda yakin ingin menghapus data ini?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (pilih == JOptionPane.YES_OPTION) {
            modelPenugasanGuru p = new modelPenugasanGuru(id, null, null, null, null);
            if (p.hapus()) {
                JOptionPane.showMessageDialog(this, "Data Berhasil Dihapus");
                loadTabel();
            } else {
                JOptionPane.showMessageDialog(this, "Data Gagal Dihapus");
            }
        }
    }

    private void ubahData(String id) {
        for (modelPenugasanGuru p : tampilSemua) {
            if (p.getIdPenugasan().equals(id)) {
                java.awt.Frame parent = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
                popUpPenugasan dialog = new popUpPenugasan(parent, true, p);
                dialog.setLocationRelativeTo(parent);
                custom.dialogGelap.tampilkanDialog(this, dialog);
                loadTabel();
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

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        lSelamatNama = new javax.swing.JLabel();
        panelUtama = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        pHeader = new javax.swing.JPanel();
        pCari = new javax.swing.JPanel();
        iconCari = new javax.swing.JLabel();
        tCari = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        jPanel10 = new javax.swing.JPanel();
        cTahunajaran = new javax.swing.JComboBox<>();
        cKelas = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        tPenugasan = new javax.swing.JTable();

        setLayout(new java.awt.BorderLayout());

        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel2.setPreferredSize(new java.awt.Dimension(1083, 89));

        lSelamatNama.setFont(new java.awt.Font("Poppins SemiBold", 0, 28)); // NOI18N
        lSelamatNama.setText("Penugasan Guru");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(lSelamatNama, javax.swing.GroupLayout.PREFERRED_SIZE, 267, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 816, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(lSelamatNama)
                .addGap(0, 46, Short.MAX_VALUE))
        );

        jPanel1.add(jPanel2, java.awt.BorderLayout.PAGE_START);

        panelUtama.setBackground(new java.awt.Color(255, 255, 255));
        panelUtama.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        panelUtama.setLayout(new java.awt.BorderLayout());

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 24, 1, 24));
        jPanel3.setPreferredSize(new java.awt.Dimension(1035, 98));

        pHeader.setBackground(new java.awt.Color(255, 255, 255));
        pHeader.setLayout(new java.awt.BorderLayout());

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
        tCari.setPreferredSize(new java.awt.Dimension(385, 49));
        tCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tCariKeyReleased(evt);
            }
        });
        pCari.add(tCari, java.awt.BorderLayout.CENTER);

        pHeader.add(pCari, java.awt.BorderLayout.WEST);

        btnTambah.setBackground(new java.awt.Color(35, 127, 234));
        btnTambah.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnTambah.setForeground(new java.awt.Color(255, 255, 255));
        btnTambah.setText("Tambah  Penugasan");
        btnTambah.setIconTextGap(8);
        btnTambah.setMaximumSize(new java.awt.Dimension(216, 49));
        btnTambah.setMinimumSize(new java.awt.Dimension(216, 49));
        btnTambah.setPreferredSize(new java.awt.Dimension(230, 49));
        btnTambah.addActionListener(this::btnTambahActionPerformed);
        pHeader.add(btnTambah, java.awt.BorderLayout.EAST);

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setPreferredSize(new java.awt.Dimension(370, 49));
        jPanel10.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 16, 0));

        cTahunajaran.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cTahunajaran.setForeground(new java.awt.Color(141, 143, 155));
        cTahunajaran.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "2026/2027.Ganjil", " " }));
        cTahunajaran.setPreferredSize(new java.awt.Dimension(230, 49));
        cTahunajaran.addActionListener(this::cTahunajaranActionPerformed);
        jPanel10.add(cTahunajaran);

        cKelas.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cKelas.setForeground(new java.awt.Color(141, 143, 155));
        cKelas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua kelas" }));
        cKelas.setPreferredSize(new java.awt.Dimension(160, 49));
        cKelas.addActionListener(this::cKelasActionPerformed);
        jPanel10.add(cKelas);

        pHeader.add(jPanel10, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pHeader, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 987, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(21, Short.MAX_VALUE)
                .addComponent(pHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26))
        );

        panelUtama.add(jPanel3, java.awt.BorderLayout.NORTH);

        jScrollPane1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));

        tPenugasan.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        tPenugasan.setModel(new javax.swing.table.DefaultTableModel(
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
        tPenugasan.setFillsViewportHeight(true);
        tPenugasan.setFocusable(false);
        tPenugasan.setGridColor(new java.awt.Color(245, 247, 250));
        tPenugasan.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tPenugasan.setRowHeight(52);
        tPenugasan.setSelectionBackground(new java.awt.Color(234, 242, 254));
        tPenugasan.setShowHorizontalLines(true);
        jScrollPane1.setViewportView(tPenugasan);

        panelUtama.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel1.add(panelUtama, java.awt.BorderLayout.CENTER);

        add(jPanel1, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        // TODO add your handling code here:
        java.awt.Frame parent = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
        popUpPenugasan dialog = new popUpPenugasan(parent, true);
        dialog.setLocationRelativeTo(parent);
        custom.dialogGelap.tampilkanDialog(this, dialog);
        loadTabel();
    }//GEN-LAST:event_btnTambahActionPerformed

    private void tCariKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tCariKeyReleased
        // TODO add your handling code here:
        loadTabel();
    }//GEN-LAST:event_tCariKeyReleased

    private void cTahunajaranActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cTahunajaranActionPerformed
        // TODO add your handling code here:
        loadTabel();
    }//GEN-LAST:event_cTahunajaranActionPerformed

    private void cKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cKelasActionPerformed
        // TODO add your handling code here:
        loadTabel();
    }//GEN-LAST:event_cKelasActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnTambah;
    private javax.swing.JComboBox<String> cKelas;
    private javax.swing.JComboBox<String> cTahunajaran;
    private javax.swing.JLabel iconCari;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lSelamatNama;
    private javax.swing.JPanel pCari;
    private javax.swing.JPanel pHeader;
    private javax.swing.JPanel panelUtama;
    private javax.swing.JTextField tCari;
    private javax.swing.JTable tPenugasan;
    // End of variables declaration//GEN-END:variables
}
