/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package panelMasterAdmin;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatLineBorder;
import custom.dialogGelap;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import models.modelGuru;
import renderer.*;
import java.util.List;
import panelDetailAdmin.panelDetailGuru;
import popUp.popUpGuru;

/**
 *
 * @author ASUS
 */
public class panelGuru extends javax.swing.JPanel {

    private panelDetailGuru detail;
    private int rowAktif = -1;
    private Timer anim;
    private static final int LEBAR_PANEL = panelDetailGuru.LEBAR + 16; // 16 = jarak kiri
    private List<modelGuru> daftarGuru;

    /**
     * Creates new form panelGuru
     */
    public panelGuru() {
        initComponents();
        iconPanel();
        loadTabel();
        radiusPanel();
        bukaDetail();
    }

    public void iconPanel() {
        iconCari.setIcon(new FlatSVGIcon("iconPanel/icon_cari.svg", 28, 28));

        tCari.setOpaque(false);
        tCari.putClientProperty("JTextField.placeholderText", "Cari Nama Guru atau NIP");

        btnTambah.setIcon(new FlatSVGIcon("iconPanel/icon_tambah.svg", 20, 20));

    }

    public void radiusPanel() {
        pCari.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 15));
        panelUtama.putClientProperty("FlatLaf.style", "arc: 20");
        panelDetail.putClientProperty("FlatLaf.style", "arc: 20");
    }

    public void loadTabel() {
        DefaultTableModel tabel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabel.addColumn("No");
        tabel.addColumn("Foto");
        tabel.addColumn("NIP");
        tabel.addColumn("Nama Guru");
        tabel.addColumn("Jenis Kelamin");
        tabel.addColumn("No Telepon");
        tabel.addColumn("Status");

        String kata = tCari.getText().trim();

        String pilihStatus = cStatus.getSelectedItem() != null ? cStatus.getSelectedItem().toString().trim() : "";
        String statusFilter = null;
        if ("Aktif".equals(pilihStatus)) statusFilter = "A";
        else if ("Nonaktif".equals(pilihStatus)) statusFilter = "N";
        else if ("Cuti".equals(pilihStatus)) statusFilter = "C";
        else if ("Semua".equals(pilihStatus)) statusFilter = null;
        
        daftarGuru = new modelGuru().tampilFilter(kata, statusFilter);

        int no = 1;
        for (modelGuru g : daftarGuru) {
            tabel.addRow(new Object[]{
                no++,
                g.getFotoGuru(),
                g.getNipNiy(),
                g.getNamaGuru(),
                "L".equals(g.getJenisKelamin()) ? "Laki - Laki" : "perempuan",
                g.getNoTelepon(),
                "A".equals(g.getStatus()) ? "Aktif" :"C".equals(g.getStatus()) ? "Cuti" : "Nonaktif",
            });
        }

        tGuru.setModel(tabel);
        setupTabel();   // pasang lagi lebar kolom dan renderer, karena setModel menghapusnya
    }

    private void setupTabel() {
        TableColumnModel kolom = tGuru.getColumnModel();

        // font isi baris disamakan dengan header
        tGuru.setFont(new Font("Poppins", Font.PLAIN, 16));

        // lebar kolom
        int[] lebar = {50, 70, 180, 260, 140, 150, 100};
        for (int i = 0; i < lebar.length; i++) {
            kolom.getColumn(i).setPreferredWidth(lebar[i]);
            kolom.getColumn(i).setResizable(false);
        }

        // kolom kecil dikunci supaya tidak ikut melebar
        for (int i : new int[]{0, 1}) {
            kolom.getColumn(i).setMinWidth(lebar[i]);
            kolom.getColumn(i).setMaxWidth(lebar[i]);
        }

        teksRenderer teks = new teksRenderer();
        for (int i : new int[]{0, 2, 3, 4, 5}) {
            kolom.getColumn(i).setCellRenderer(teks);
        }
        kolom.getColumn(1).setCellRenderer(new fotoRenderer());
        kolom.getColumn(6).setCellRenderer(new statusRenderer());

        tGuru.getTableHeader().setDefaultRenderer(new headerRenderer(-1));
        tGuru.getTableHeader().setReorderingAllowed(false); //ngunci kolom
        tGuru.getTableHeader().setResizingAllowed(false); //ngunci lebar kolom
    }

    void bukaDetail() {
        // pembungkus: isi tetap selebar 360, terpotong saat pembungkus menyempit
        panelDetail.setOpaque(false);
        panelDetail.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 0));
        panelDetail.setPreferredSize(new Dimension(0, 0));
        panelDetail.setLayout(new LayoutManager() {
            @Override
            public void addLayoutComponent(String n, Component c) {
            }

            @Override
            public void removeLayoutComponent(Component c) {
            }

            @Override
            public Dimension preferredLayoutSize(Container p) {
                return p.getPreferredSize();
            }

            @Override
            public Dimension minimumLayoutSize(Container p) {
                return new Dimension(0, 0);
            }

            @Override
            public void layoutContainer(Container p) {
                Insets in = p.getInsets();
                for (Component c : p.getComponents()) {
                    c.setBounds(in.left, in.top, panelDetailGuru.LEBAR,
                            p.getHeight() - in.top - in.bottom);
                }
            }
        });

        // pasang form detail ke pembungkus
        detail = new panelDetailGuru();
        panelDetail.add(detail);
        detail.setOnTutup(this::tutupDetail);

        detail.setOnEdit(() -> {
            modelGuru g = detail.getGuruAktif();
            if (g == null) {
                return;
            }
            java.awt.Frame parent = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
            popUpGuru dialog = new popUpGuru(parent, true);
            dialog.setMode(popUpGuru.Mode.UBAH);   // tombol Ubah tampil, Simpan disembunyikan
            dialog.setData(g);                     // isi form dari data yang diklik
            dialogGelap.tampilkanDialog(this, dialog);

            // setelah dialog ditutup: muat ulang hanya kalau data benar-benar berubah
            if (dialog.isBerhasil()) {
                String id = g.getIdGuru();
                loadTabel();

                // cari guru yang sama di data baru (urutan bisa berubah karena diurutkan menurut nama)
                for (int i = 0; i < daftarGuru.size(); i++) {
                    if (daftarGuru.get(i).getIdGuru().equals(id)) {
                        rowAktif = i;
                        tGuru.setRowSelectionInterval(i, i);   // pilih lagi barisnya
                        detail.setData(daftarGuru.get(i));     // detail menampilkan data terbaru
                        break;
                    }
                }
            }
        });

        detail.setOnHapus(() -> {
            modelGuru g = detail.getGuruAktif();
            if (g == null) {
                return;
            }

            int p = JOptionPane.showConfirmDialog(this,
                    "Hapus data " + g.getNamaGuru() + " beserta akun penggunanya?\n"
                    + "Data yang dihapus tidak bisa dikembalikan.",
                    "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

            if (p != JOptionPane.YES_OPTION) {
                return;                                    // Tidak atau dialog ditutup
            }

            String fotoLama = g.getFotoGuru();
            String ttdLama = g.getTtdGuru();

            if (g.hapusGuru()) {
                // file dihapus hanya setelah database berhasil (bukan default.jpg)
                if (fotoLama != null && fotoLama.startsWith("foto")) {
                    helper.foto.hapus(fotoLama);
                }
                if (ttdLama != null && ttdLama.startsWith("foto")) {
                    helper.foto.hapus(ttdLama);
                }

                JOptionPane.showMessageDialog(this, "Data berhasil dihapus");

                loadTabel();               // muat ulang tabel
                tutupDetail();
            }
        });

    }

    private void geser(boolean buka) {
        if (anim != null) {
            anim.stop();
        }
        anim = new Timer(10, e -> {
            int w = panelDetail.getPreferredSize().width + (buka ? 40 : -40);
            if (buka && w >= LEBAR_PANEL) {
                w = LEBAR_PANEL;
                anim.stop();
            }
            if (!buka && w <= 0) {
                w = 0;
                anim.stop();
            }
            panelDetail.setPreferredSize(new Dimension(w, 0));
            panelDetail.revalidate();
            revalidate();
        });
        anim.start();
    }

    private void tutupDetail() {
        geser(false);
        rowAktif = -1;
        tGuru.clearSelection();
    }

    private void pilihBaris(int row) {
        rowAktif = row;
        tGuru.setRowSelectionInterval(row, row);
        detail.setData(daftarGuru.get(row));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mainPanel = new javax.swing.JPanel();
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
        cStatus = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        tGuru = new javax.swing.JTable();
        panelDetail = new javax.swing.JPanel();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setLayout(new java.awt.BorderLayout());

        mainPanel.setLayout(new java.awt.BorderLayout());

        jPanel2.setOpaque(false);
        jPanel2.setPreferredSize(new java.awt.Dimension(1083, 89));

        lSelamatNama.setFont(new java.awt.Font("Poppins SemiBold", 0, 28)); // NOI18N
        lSelamatNama.setText("Data Guru");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(lSelamatNama)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(lSelamatNama)
                .addGap(0, 46, Short.MAX_VALUE))
        );

        mainPanel.add(jPanel2, java.awt.BorderLayout.PAGE_START);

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

        btnTambah.setBackground(new java.awt.Color(35, 127, 234));
        btnTambah.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnTambah.setForeground(new java.awt.Color(255, 255, 255));
        btnTambah.setText("Tambah Data Guru");
        btnTambah.setIconTextGap(8);
        btnTambah.setMaximumSize(new java.awt.Dimension(216, 49));
        btnTambah.setMinimumSize(new java.awt.Dimension(216, 49));
        btnTambah.setPreferredSize(new java.awt.Dimension(216, 49));
        btnTambah.addActionListener(this::btnTambahActionPerformed);
        pHeader.add(btnTambah, java.awt.BorderLayout.EAST);

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setPreferredSize(new java.awt.Dimension(370, 49));

        cStatus.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cStatus.setForeground(new java.awt.Color(141, 143, 155));
        cStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Aktif", "Semua", "Nonaktif", "Cuti" }));
        cStatus.setPreferredSize(new java.awt.Dimension(72, 49));
        cStatus.addActionListener(this::cStatusActionPerformed);

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addComponent(cStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(cStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pHeader.add(jPanel10, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pHeader, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 987, Short.MAX_VALUE)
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

        tGuru.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "No", "Foto", "NIP", "Nama Guru", "Jenis Kelamin", "No Telepon", "Status", ""
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tGuru.setFillsViewportHeight(true);
        tGuru.setFocusable(false);
        tGuru.setGridColor(new java.awt.Color(245, 247, 250));
        tGuru.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tGuru.setRowHeight(52);
        tGuru.setSelectionBackground(new java.awt.Color(234, 242, 254));
        tGuru.setShowHorizontalLines(true);
        tGuru.getTableHeader().setReorderingAllowed(false);
        tGuru.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tGuruMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tGuru);
        tGuru.getColumnModel().getSelectionModel().setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        if (tGuru.getColumnModel().getColumnCount() > 0) {
            tGuru.getColumnModel().getColumn(0).setResizable(false);
            tGuru.getColumnModel().getColumn(0).setPreferredWidth(50);
            tGuru.getColumnModel().getColumn(1).setResizable(false);
            tGuru.getColumnModel().getColumn(1).setPreferredWidth(70);
            tGuru.getColumnModel().getColumn(2).setResizable(false);
            tGuru.getColumnModel().getColumn(2).setPreferredWidth(180);
            tGuru.getColumnModel().getColumn(3).setResizable(false);
            tGuru.getColumnModel().getColumn(3).setPreferredWidth(260);
            tGuru.getColumnModel().getColumn(4).setResizable(false);
            tGuru.getColumnModel().getColumn(4).setPreferredWidth(140);
            tGuru.getColumnModel().getColumn(5).setResizable(false);
            tGuru.getColumnModel().getColumn(5).setPreferredWidth(150);
            tGuru.getColumnModel().getColumn(6).setResizable(false);
            tGuru.getColumnModel().getColumn(6).setPreferredWidth(140);
            tGuru.getColumnModel().getColumn(7).setResizable(false);
            tGuru.getColumnModel().getColumn(7).setPreferredWidth(40);
        }

        panelUtama.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        mainPanel.add(panelUtama, java.awt.BorderLayout.CENTER);

        add(mainPanel, java.awt.BorderLayout.CENTER);

        panelDetail.setPreferredSize(new java.awt.Dimension(0, 0));

        javax.swing.GroupLayout panelDetailLayout = new javax.swing.GroupLayout(panelDetail);
        panelDetail.setLayout(panelDetailLayout);
        panelDetailLayout.setHorizontalGroup(
            panelDetailLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        panelDetailLayout.setVerticalGroup(
            panelDetailLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 673, Short.MAX_VALUE)
        );

        add(panelDetail, java.awt.BorderLayout.EAST);
    }// </editor-fold>//GEN-END:initComponents

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        // TODO add your handling code here:
        java.awt.Frame parent = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
        popUpGuru dialog = new popUpGuru(parent, true);
        dialog.setMode(popUpGuru.Mode.TAMBAH);
        dialogGelap.tampilkanDialog(this, dialog);
        loadTabel();
    }//GEN-LAST:event_btnTambahActionPerformed

    private void tGuruMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tGuruMouseClicked
        // TODO add your handling code here:
        int row = tGuru.rowAtPoint(evt.getPoint());
        if (row < 0) {
            return;
        }

        if (row == rowAktif && panelDetail.getPreferredSize().width > 0) {
            tutupDetail();
        } else {
            geser(true);
            pilihBaris(row);
        }
    }//GEN-LAST:event_tGuruMouseClicked

    private void cStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cStatusActionPerformed
        // TODO add your handling code here:
        loadTabel();
        tutupDetail();
    }//GEN-LAST:event_cStatusActionPerformed

    private void tCariKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tCariKeyReleased
        // TODO add your handling code here:
        loadTabel();
        tutupDetail();
    }//GEN-LAST:event_tCariKeyReleased


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnTambah;
    private javax.swing.JComboBox<String> cStatus;
    private javax.swing.JLabel iconCari;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lSelamatNama;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JPanel pCari;
    private javax.swing.JPanel pHeader;
    private javax.swing.JPanel panelDetail;
    private javax.swing.JPanel panelUtama;
    private javax.swing.JTextField tCari;
    private javax.swing.JTable tGuru;
    // End of variables declaration//GEN-END:variables
}
