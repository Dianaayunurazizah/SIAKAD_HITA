/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package panelMasterAdmin;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatLineBorder;
import custom.dialogGelap;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import models.modelPengguna;
import models.modelTahunAjaran;
import popUp.popUpPengguna;
import popUp.popUpTahun;
import renderer.aksiRenderer;
import renderer.headerRenderer;
import renderer.statusRenderer;
import renderer.teksRenderer;


/**
 *
 * @author ASUS
 */
public class panelTahun extends javax.swing.JPanel {

    private List<modelTahunAjaran> daftarTahun;

    /**
     * Creates new form panelTahun
     */
    public panelTahun() {
        initComponents();
        iconPanel();
        loadTabel();
        radiusPanel();
        pasangKlikAksi();
    }

    public void iconPanel() {
        iconCari.setIcon(new FlatSVGIcon("iconPanel/icon_cari.svg", 28, 28));

        tCari.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 10));
        tCari.setOpaque(false);
        tCari.putClientProperty("JTextField.placeholderText", "Cari");

        pCari.setBackground(Color.WHITE);
        pCari.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 20));

        btnTambah.setIcon(new FlatSVGIcon("iconPanel/icon_tambah.svg", 20, 20));

    }

    public void radiusPanel() {
        panelUtama.putClientProperty("FlatLaf.style", "arc: 20");
    }

    public void loadTabel() { //LETAK MANGGIL SQL DATA DAN NAMA HEADER TABLE
        DefaultTableModel tabel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabel.addColumn("No");
        tabel.addColumn("Tahun Ajaran");
        tabel.addColumn("Semester");
        tabel.addColumn("Status");
        tabel.addColumn("Aksi");

        daftarTahun = new modelTahunAjaran().tampilsemua(tCari.getText().trim());

        int no = 1;
        for (modelTahunAjaran p : daftarTahun) {
            tabel.addRow(new Object[]{
                no++,
                p.getNamaTahun(),
                "Ga".equals(p.getSemester()) ? "Ganjil" : "Genap",
                "A".equals(p.getStatus()) ? "Aktif" : "Nonaktif",
                "" // kolom Aksi
            });
        }

        tTahun.setModel(tabel);
        setupTabel();
    }

    private void setupTabel() { //LETAK ATUR LEBAR KOLMOM DAN MANGGIL RENDERER
        TableColumnModel kolom = tTahun.getColumnModel();

        // font isi baris disamakan dengan header
        tTahun.setFont(new Font("Poppins", Font.PLAIN, 16));

        // lebar kolom
        int[] lebar = {50, 250, 200, 150, 180};
        for (int i = 0; i < lebar.length; i++) {
            kolom.getColumn(i).setPreferredWidth(lebar[i]);
            kolom.getColumn(i).setResizable(false);
        }

        // mengunci kolom ukuran kecil
        for (int i : new int[]{0, 4}) {
            kolom.getColumn(i).setMinWidth(lebar[i]);
            kolom.getColumn(i).setMaxWidth(lebar[i]);
        }

        teksRenderer teks = new teksRenderer();
        for (int i : new int[]{0, 1, 2}) {
            kolom.getColumn(i).setCellRenderer(teks);
        }
        kolom.getColumn(3).setCellRenderer(new statusRenderer());
        aksiRenderer aksi = new aksiRenderer(FlowLayout.LEFT, "iconPanel/icon_Pensil.svg", "iconPanel/icon_hapus.svg");
        kolom.getColumn(4).setCellRenderer(aksi);

        tTahun.getTableHeader().setDefaultRenderer(new headerRenderer(-1));
        tTahun.getTableHeader().setReorderingAllowed(false); //ngunci kolom
        tTahun.getTableHeader().setResizingAllowed(false); //ngunci lebar kolom
    }

    private void pasangKlikAksi() {
        tTahun.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int baris = tTahun.rowAtPoint(e.getPoint());
                int kolom = tTahun.columnAtPoint(e.getPoint());
                if (baris < 0 || kolom != 4) {
                    return;
                }

                int x = e.getX() - tTahun.getCellRect(baris, kolom, false).x;
                String id = daftarTahun.get(baris).getIdTahun();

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
            modelTahunAjaran p = new modelTahunAjaran(id, null, null, null);
            if (p.hapus()) {
                JOptionPane.showMessageDialog(this, "Data Berhasil Dihapus");
                loadTabel();
            } else {
                JOptionPane.showMessageDialog(this, "Data Gagal Dihapus");
            }
        }
    }

    private void ubahData(String id) {
        for (modelTahunAjaran p : new modelTahunAjaran().tampilsemua()) {
            if (p.getIdTahun().equals(id)) {
                java.awt.Frame parent = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
                popUpTahun dialog = new popUpTahun(parent, true);
                dialog.setMode(popUpTahun.Mode.UBAH);
                dialog.setData(p);
                dialogGelap.tampilkanDialog(this, dialog);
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
        cKelas = new javax.swing.JComboBox<>();
        cStatus = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        tTahun = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                formComponentShown(evt);
            }
        });
        setLayout(new java.awt.BorderLayout());

        jPanel2.setPreferredSize(new java.awt.Dimension(1083, 89));

        lSelamatNama.setFont(new java.awt.Font("Poppins SemiBold", 0, 28)); // NOI18N
        lSelamatNama.setText("Data Tahun Ajaran");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(lSelamatNama)
                .addGap(0, 812, Short.MAX_VALUE))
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
        tCari.addActionListener(this::tCariActionPerformed);
        pCari.add(tCari, java.awt.BorderLayout.CENTER);

        pHeader.add(pCari, java.awt.BorderLayout.WEST);

        btnTambah.setBackground(new java.awt.Color(35, 127, 234));
        btnTambah.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnTambah.setForeground(new java.awt.Color(255, 255, 255));
        btnTambah.setText("Tambah Tahun Ajaran");
        btnTambah.setIconTextGap(8);
        btnTambah.setMaximumSize(new java.awt.Dimension(240, 56));
        btnTambah.setMinimumSize(new java.awt.Dimension(240, 56));
        btnTambah.setPreferredSize(new java.awt.Dimension(240, 56));
        btnTambah.addActionListener(this::btnTambahActionPerformed);
        pHeader.add(btnTambah, java.awt.BorderLayout.EAST);

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setPreferredSize(new java.awt.Dimension(370, 49));
        jPanel10.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 16, 0));

        cKelas.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cKelas.setForeground(new java.awt.Color(141, 143, 155));
        cKelas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Ganjil ", "Genap", " " }));
        cKelas.setPreferredSize(new java.awt.Dimension(180, 49));
        jPanel10.add(cKelas);

        cStatus.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cStatus.setForeground(new java.awt.Color(141, 143, 155));
        cStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Aktif", "Tidak Aktif", " " }));
        cStatus.setPreferredSize(new java.awt.Dimension(130, 49));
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

        tTahun.setModel(new javax.swing.table.DefaultTableModel(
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
        tTahun.setFillsViewportHeight(true);
        tTahun.setGridColor(new java.awt.Color(245, 247, 250));
        tTahun.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tTahun.setRowHeight(52);
        tTahun.setSelectionBackground(new java.awt.Color(234, 242, 254));
        tTahun.setShowHorizontalLines(true);
        jScrollPane1.setViewportView(tTahun);

        panelUtama.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        add(panelUtama, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        // TODO add your handling code here:
        java.awt.Frame parent = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
        popUpTahun dialog = new popUpTahun(parent, true);
        dialog.setMode(popUpTahun.Mode.TAMBAH);
        dialogGelap.tampilkanDialog(this, dialog);
        loadTabel();
    }//GEN-LAST:event_btnTambahActionPerformed

    private void tCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tCariActionPerformed
        // TODO add your handling code here:
        loadTabel();
    }//GEN-LAST:event_tCariActionPerformed

    private void formComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_formComponentShown
        // TODO add your handling code here:
        loadTabel();
    }//GEN-LAST:event_formComponentShown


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
    private javax.swing.JPanel pCari;
    private javax.swing.JPanel pHeader;
    private javax.swing.JPanel panelUtama;
    private javax.swing.JTextField tCari;
    private javax.swing.JTable tTahun;
    // End of variables declaration//GEN-END:variables
}
