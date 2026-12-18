/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package panelMasterAdmin;

import models.modelKelas;
import popUp.popUpKelas;
import javax.swing.*;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatLineBorder;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import renderer.aksiRenderer;
import renderer.headerRenderer;
import renderer.teksRenderer;

/**
 *
 * @author ASUS
 */
public class panelKelas extends javax.swing.JPanel {

    private List<modelKelas> daftarKelas;

    /**
     * Creates new form panelKelas
     */
    public panelKelas() {
        initComponents();

        iconPanel();
        radiusPanel();
        loadTabel();
        pasangKlikAksi();
    }

    public void iconPanel() {
        iconCari.setIcon(new FlatSVGIcon("iconPanel/icon_cari.svg", 28, 28));

        tCari.setOpaque(false);
        tCari.putClientProperty("JTextField.placeholderText", "Cari Nama Kelas");
        btnTambah.setIcon(new FlatSVGIcon("iconPanel/icon_tambah.svg", 20, 20));
    }

    public void radiusPanel() {
        pCari.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 15));
        panelUtama.putClientProperty("FlatLaf.style", "arc: 15");
    }

    public void loadTabel() {
        DefaultTableModel tabel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabel.addColumn("No");
        tabel.addColumn("Tingkat");
        tabel.addColumn("Nama Kelas");
        tabel.addColumn("Aksi");

        String kata = tCari.getText().trim();
        
        daftarKelas = new modelKelas().tampilFilter(kata);

        int no = 1;

        for (modelKelas k : daftarKelas) {
            tabel.addRow(new Object[]{
                no++,
                modelKelas.toRomawi(k.getTingkat()),
                k.getNamaKelas(),
                ""
            });
        }
        tKelas.setModel(tabel);
        setupTabel();
    }

    private void setupTabel() { //LETAK ATUR LEBAR KOLMOM DAN MANGGIL RENDERER
        TableColumnModel kolom = tKelas.getColumnModel();

        // font isi baris disamakan dengan header
        tKelas.setFont(new Font("Poppins", Font.PLAIN, 16));

        // lebar kolom
        int[] lebar = {50, 250, 230, 160};
        for (int i = 0; i < lebar.length; i++) {
            kolom.getColumn(i).setPreferredWidth(lebar[i]);
            kolom.getColumn(i).setResizable(false);
        }

        // mengunci kolom ukuran kecil
        for (int i : new int[]{0, 3}) {
            kolom.getColumn(i).setMinWidth(lebar[i]);
            kolom.getColumn(i).setMaxWidth(lebar[i]);
        }

        teksRenderer teks = new teksRenderer();
        for (int i : new int[]{0, 1, 2}) {
            kolom.getColumn(i).setCellRenderer(teks);
        }
        aksiRenderer aksi = new aksiRenderer(FlowLayout.LEFT, "iconPanel/icon_Pensil.svg", "iconPanel/icon_hapus.svg");
        kolom.getColumn(3).setCellRenderer(aksi);

        tKelas.getTableHeader().setDefaultRenderer(new headerRenderer(-1));
        tKelas.getTableHeader().setReorderingAllowed(false); //ngunci kolom
        tKelas.getTableHeader().setResizingAllowed(false); //ngunci lebar kolom
    }

    private void pasangKlikAksi() {
        tKelas.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {

                int baris = tKelas.rowAtPoint(e.getPoint());
                int kolom = tKelas.columnAtPoint(e.getPoint());

                if (baris < 0 || kolom != 3) {
                    return;
                }

                int x = e.getX() - tKelas.getCellRect(
                        baris, kolom, false
                ).x;

                String id = daftarKelas.get(baris).getIdKelas();

                if (x < 40) {
                    ubahData(id);
                } else if (x < 80) {
                    hapusData(id);
                }
            }
        });
    }

    private void ubahData(String id) {
        for (modelKelas k : daftarKelas) {
            if (k.getIdKelas().equals(id)) {

                java.awt.Frame parent = (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this);

                popUpKelas pop = new popUpKelas(parent, true, k);
                custom.dialogGelap.tampilkanDialog(this, pop);

                loadTabel();
                break;
            }
        }
    }

    private void hapusData(String id) {
        int jawab = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin menghapus data kelas ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (jawab == JOptionPane.YES_OPTION) {

            modelKelas kelas = new modelKelas(id, 0, null);

            if (kelas.hapus()) {
                JOptionPane.showMessageDialog(
                        this, "Data Berhasil Dihapus"
                );
                loadTabel();
            } else {
                JOptionPane.showMessageDialog(
                        this, "Data Gagal Dihapus"
                );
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

        jPanel2 = new javax.swing.JPanel();
        lSelamatNama = new javax.swing.JLabel();
        panelUtama = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        pHeader = new javax.swing.JPanel();
        pCari = new javax.swing.JPanel();
        iconCari = new javax.swing.JLabel();
        tCari = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        jPanel10 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tKelas = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setLayout(new java.awt.BorderLayout());

        jPanel2.setPreferredSize(new java.awt.Dimension(1083, 89));

        lSelamatNama.setFont(new java.awt.Font("Poppins SemiBold", 0, 28)); // NOI18N
        lSelamatNama.setText("Data Kelas");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(lSelamatNama)
                .addGap(0, 929, Short.MAX_VALUE))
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
        btnTambah.setText("Tambah Data Kelas");
        btnTambah.setIconTextGap(8);
        btnTambah.setMaximumSize(new java.awt.Dimension(232, 56));
        btnTambah.setMinimumSize(new java.awt.Dimension(232, 56));
        btnTambah.setPreferredSize(new java.awt.Dimension(232, 56));
        btnTambah.addActionListener(this::btnTambahActionPerformed);
        pHeader.add(btnTambah, java.awt.BorderLayout.EAST);

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setPreferredSize(new java.awt.Dimension(370, 49));

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 49, Short.MAX_VALUE)
        );

        pHeader.add(jPanel10, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pHeader, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(21, Short.MAX_VALUE)
                .addComponent(pHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26))
        );

        panelUtama.add(jPanel1, java.awt.BorderLayout.NORTH);

        jScrollPane1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));

        tKelas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "No", "ID Kelas", "Tingkat", "Nama Kelas", "Aksi"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tKelas.setFillsViewportHeight(true);
        tKelas.setGridColor(new java.awt.Color(245, 247, 250));
        tKelas.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tKelas.setRowHeight(52);
        tKelas.setSelectionBackground(new java.awt.Color(234, 242, 254));
        tKelas.setShowHorizontalLines(true);
        tKelas.getTableHeader().setReorderingAllowed(false);
        tKelas.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tKelasMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tKelas);
        tKelas.getColumnModel().getSelectionModel().setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        if (tKelas.getColumnModel().getColumnCount() > 0) {
            tKelas.getColumnModel().getColumn(0).setResizable(false);
            tKelas.getColumnModel().getColumn(0).setPreferredWidth(50);
            tKelas.getColumnModel().getColumn(1).setResizable(false);
            tKelas.getColumnModel().getColumn(1).setPreferredWidth(250);
            tKelas.getColumnModel().getColumn(2).setResizable(false);
            tKelas.getColumnModel().getColumn(2).setPreferredWidth(150);
            tKelas.getColumnModel().getColumn(3).setResizable(false);
            tKelas.getColumnModel().getColumn(3).setPreferredWidth(250);
            tKelas.getColumnModel().getColumn(4).setResizable(false);
            tKelas.getColumnModel().getColumn(4).setPreferredWidth(60);
        }

        panelUtama.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        add(panelUtama, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        // TODO add your handling code here:
        java.awt.Frame parent = (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this);
        popUpKelas popUp = new popUpKelas(parent, true);
        custom.dialogGelap.tampilkanDialog(this, popUp);
        loadTabel();
    }//GEN-LAST:event_btnTambahActionPerformed

    private void tKelasMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tKelasMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_tKelasMouseClicked

    private void tCariKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tCariKeyReleased
        // TODO add your handling code here:
        loadTabel();
    }//GEN-LAST:event_tCariKeyReleased


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnTambah;
    private javax.swing.JLabel iconCari;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lSelamatNama;
    private javax.swing.JPanel pCari;
    private javax.swing.JPanel pHeader;
    private javax.swing.JPanel panelUtama;
    private javax.swing.JTextField tCari;
    private javax.swing.JTable tKelas;
    // End of variables declaration//GEN-END:variables
}
