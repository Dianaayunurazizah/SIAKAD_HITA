/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package panelMasterAdmin;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatLineBorder;
import custom.dialogGelap;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import models.modelKelas;
import models.modelSiswa;
import panelDetailAdmin.panelDetailSiswa;
import popUp.popUpSiswa;
import renderer.fotoRenderer;
import renderer.headerRenderer;
import renderer.statusRenderer;
import renderer.teksRenderer;

/**
 *
 * @author ASUS
 */
public class panelSiswa extends javax.swing.JPanel {

    private panelDetailSiswa detail;
    private int rowAktif = -1;
    private Timer anim;
    private static final int LEBAR_PANEL = panelDetailSiswa.LEBAR + 16; // 16 = jarak kiri
    private List<modelSiswa> daftarSiswa;
    private List<modelKelas> daftarKelas;
    private Timer debounceCari;

    /**
     * Creates new form panelSiswa
     */
    public panelSiswa() {
        initComponents();

        iconPanel();
        radiusPanel();
        bukaDetail();
        isiComboKelas();
        initCari();
        loadTabel();

        // refresh pas panel dibuka lagi dari menu lain
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                loadTabel();
            }
        });
    }

    public void iconPanel() {
        iconCari.setIcon(new FlatSVGIcon("iconPanel/icon_cari.svg", 28, 28));

        tCari.setOpaque(false);
        tCari.putClientProperty("JTextField.placeholderText", "Cari");

        btnTambah.setIcon(new FlatSVGIcon("iconPanel/icon_tambah.svg", 20, 20));

    }

    public void radiusPanel() {
        pCari.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 20));
        panelUtama.putClientProperty("FlatLaf.style", "arc: 20");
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
        tabel.addColumn("NISN");
        tabel.addColumn("Nama Siswa");
        tabel.addColumn("Jenis Kelamin");
        tabel.addColumn("No Telepon");
        tabel.addColumn("Kelas");
        tabel.addColumn("Status");

        daftarSiswa = new modelSiswa().tampil(
                (String) cKelas.getSelectedItem(),
                (String) cStatus.getSelectedItem(),
                tCari.getText().trim());

        int no = 1;
        for (modelSiswa g : daftarSiswa) {
            tabel.addRow(new Object[]{
                no++,
                g.getFotoSiswa(),
                g.getNisn(),
                g.getNamaSiswa(),
                "L".equals(g.getJenisKelamin()) ? "Laki - Laki" : "perempuan",
                g.getNoTelepon(),
                g.getKelas(),
                teksStatus(g.getStatusSiswa()),});
        }
        tSiswa.setModel(tabel);
        setupTabel();   // pasang lagi lebar kolom dan renderer, karena setModel menghapusnya
    }

    private String teksStatus(String kode) {
        if (kode == null) {
            return "-";
        }
        switch (kode) {
            case "A":
                return "Aktif";
            case "L":
                return "Lulus";
            case "P":
                return "Pindah";
            case "K":
                return "Keluar";
            default:
                return kode;
        }
    }

    private void setupTabel() {
        TableColumnModel kolom = tSiswa.getColumnModel();
        tSiswa.setSelectionBackground(new java.awt.Color(234, 242, 254));
        // font isi baris disamakan dengan header
        tSiswa.setFont(new Font("Poppins", Font.PLAIN, 16));

        // lebar kolom
        int[] lebar = {50, 70, 130, 260, 140, 150, 100, 100};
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
        for (int i : new int[]{0, 2, 3, 4, 5, 6}) {
            kolom.getColumn(i).setCellRenderer(teks);
        }
        kolom.getColumn(1).setCellRenderer(new fotoRenderer());
        kolom.getColumn(7).setCellRenderer(new statusRenderer());

        tSiswa.getTableHeader().setDefaultRenderer(new headerRenderer(-1));
        tSiswa.getTableHeader().setReorderingAllowed(false); //ngunci kolom
        tSiswa.getTableHeader().setResizingAllowed(false); //ngunci lebar kolom
    }

    private void isiComboKelas() {
        daftarKelas = new modelKelas().getDaftarKelasLengkap();
        cKelas.removeAllItems();
        cKelas.addItem("Semua Kelas");  
        for (modelKelas k : daftarKelas) {
            cKelas.addItem(k.getLabel());   // tanpa "Semua"
        }
    }

    private String kodeKelas(String kelas) {
        if (kelas == null || kelas.trim().isEmpty() || kelas.trim().equalsIgnoreCase("Semua")) {
            return null;
        }
        return kelas.trim();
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
                    c.setBounds(in.left, in.top, panelDetailSiswa.LEBAR,
                            p.getHeight() - in.top - in.bottom);
                }
            }
        });

        // pasang form detail ke pembungkus
        detail = new panelDetailSiswa();
        panelDetail.add(detail);
        detail.setOnTutup(this::tutupDetail);

        detail.setOnEdit(() -> {
            modelSiswa s = detail.getSiswaAktif();
            if (s == null) {
                return;
            }
            java.awt.Frame parent = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
            popUpSiswa dialog = new popUpSiswa(parent, true);
            dialog.setMode(popUpSiswa.Mode.UBAH);   // tombol Ubah tampil, Simpan disembunyikan
            dialog.setData(s);                     // isi form dari data yang diklik
            dialogGelap.tampilkanDialog(this, dialog);

            // setelah dialog ditutup: muat ulang hanya kalau data benar-benar berubah
            if (dialog.isBerhasil()) {
                String id = s.getIdSiswa();
                loadTabel();

                // cari guru yang sama di data baru (urutan bisa berubah karena diurutkan menurut nama)
                for (int i = 0; i < daftarSiswa.size(); i++) {
                    if (daftarSiswa.get(i).getIdSiswa().equals(id)) {
                        rowAktif = i;
                        tSiswa.setRowSelectionInterval(i, i);   // pilih lagi barisnya
                        detail.setData(daftarSiswa.get(i));     // detail menampilkan data terbaru
                        break;
                    }
                }
            }
        });

        detail.setOnHapus(() -> {
            modelSiswa s = detail.getSiswaAktif();
            if (s == null) {
                return;
            }

            int p = JOptionPane.showConfirmDialog(this,
                    "Hapus data " + s.getNamaSiswa() + " beserta akun penggunanya?\n"
                    + "Data yang dihapus tidak bisa dikembalikan.",
                    "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

            if (p != JOptionPane.YES_OPTION) {
                return;                                    // Tidak atau dialog ditutup
            }

            if (s.hapusSiswa()) {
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
        tSiswa.clearSelection();
    }

    private void pilihBaris(int row) {
        rowAktif = row;
        tSiswa.setRowSelectionInterval(row, row);
        detail.setData(daftarSiswa.get(row));
    }

    private void initCari() {
        debounceCari = new Timer(300, e -> loadTabel());
        debounceCari.setRepeats(false);

        tCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                debounceCari.restart();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                debounceCari.restart();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                debounceCari.restart();
            }
        });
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
        panelUtama = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        pHeader = new javax.swing.JPanel();
        pCari = new javax.swing.JPanel();
        iconCari = new javax.swing.JLabel();
        tCari = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        jPanel10 = new javax.swing.JPanel();
        cKelas = new javax.swing.JComboBox<>();
        cStatus = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        tSiswa = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        lSelamatNama = new javax.swing.JLabel();
        panelDetail = new javax.swing.JPanel();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setLayout(new java.awt.BorderLayout());

        mainPanel.setLayout(new java.awt.BorderLayout());

        panelUtama.setBackground(new java.awt.Color(255, 255, 255));
        panelUtama.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        panelUtama.setLayout(new java.awt.BorderLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 24, 1, 24));
        jPanel1.setPreferredSize(new java.awt.Dimension(1035, 98));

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
        pCari.add(tCari, java.awt.BorderLayout.CENTER);

        pHeader.add(pCari, java.awt.BorderLayout.WEST);

        btnTambah.setBackground(new java.awt.Color(35, 127, 234));
        btnTambah.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnTambah.setForeground(new java.awt.Color(255, 255, 255));
        btnTambah.setText("Tambah Data Siswa");
        btnTambah.setIconTextGap(8);
        btnTambah.setMaximumSize(new java.awt.Dimension(232, 56));
        btnTambah.setMinimumSize(new java.awt.Dimension(232, 56));
        btnTambah.setPreferredSize(new java.awt.Dimension(232, 56));
        btnTambah.addActionListener(this::btnTambahActionPerformed);
        pHeader.add(btnTambah, java.awt.BorderLayout.EAST);

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setPreferredSize(new java.awt.Dimension(370, 49));
        jPanel10.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 16, 0));

        cKelas.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cKelas.setForeground(new java.awt.Color(141, 143, 155));
        cKelas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Kelas", " " }));
        cKelas.setPreferredSize(new java.awt.Dimension(180, 49));
        cKelas.addActionListener(this::cKelasActionPerformed);
        jPanel10.add(cKelas);

        cStatus.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cStatus.setForeground(new java.awt.Color(141, 143, 155));
        cStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Aktif", "Lulus", "Pindah", "Keluar" }));
        cStatus.setPreferredSize(new java.awt.Dimension(130, 49));
        cStatus.addActionListener(this::cStatusActionPerformed);
        jPanel10.add(cStatus);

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

        tSiswa.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "No", "Foto", "NISN", "Nama", "Gender", "No telepon", "Status"
            }
        ));
        tSiswa.setFillsViewportHeight(true);
        tSiswa.setGridColor(new java.awt.Color(245, 247, 250));
        tSiswa.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tSiswa.setRowHeight(52);
        tSiswa.setShowHorizontalLines(true);
        tSiswa.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tSiswaMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tSiswa);

        panelUtama.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        mainPanel.add(panelUtama, java.awt.BorderLayout.CENTER);

        jPanel2.setPreferredSize(new java.awt.Dimension(1083, 89));

        lSelamatNama.setFont(new java.awt.Font("Poppins SemiBold", 0, 28)); // NOI18N
        lSelamatNama.setText("Data Siswa");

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

    private void cStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cStatusActionPerformed
        // TODO add your handling code here:
        loadTabel();
    }//GEN-LAST:event_cStatusActionPerformed

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        // TODO add your handling code here:
        java.awt.Frame parent = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
        popUpSiswa dialog = new popUpSiswa(parent, true);
        dialog.setMode(popUpSiswa.Mode.TAMBAH);
        dialogGelap.tampilkanDialog(this, dialog);
        loadTabel();
    }//GEN-LAST:event_btnTambahActionPerformed

    private void tSiswaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tSiswaMouseClicked
        // TODO add your handling code here:
        int row = tSiswa.rowAtPoint(evt.getPoint());
        if (row < 0) {
            return;
        }

        if (row == rowAktif && panelDetail.getPreferredSize().width > 0) {
            tutupDetail();
        } else {
            geser(true);
            pilihBaris(row);
        }
    }//GEN-LAST:event_tSiswaMouseClicked

    private void cKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cKelasActionPerformed
        // TODO add your handling code here:
        loadTabel();
    }//GEN-LAST:event_cKelasActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnTambah;
    private javax.swing.JComboBox<String> cKelas;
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
    private javax.swing.JTable tSiswa;
    // End of variables declaration//GEN-END:variables
}
