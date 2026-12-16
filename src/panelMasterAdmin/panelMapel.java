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
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import models.modelMapel;
import popUp.popUpMapel;
import renderer.aksiRenderer;
import renderer.headerRenderer;
import renderer.statusRenderer;
import renderer.teksRenderer;
import java.util.List;
import java.util.ArrayList;
/**
 *
 * @author Eka Melawan Error
 */
public class panelMapel extends javax.swing.JPanel {
private List<modelMapel> daftarMapel = new ArrayList<>();
    /**
     * Creates new form panelMapel
     */
    public panelMapel() {
        initComponents();
        iconPanel();
        loadTabel();
        radiusPanel();
        pasangKlikAksi();
        
    }
    
    public void iconPanel() {
        iconCari.setIcon(new FlatSVGIcon("iconPanel/icon_cari.svg", 28, 28));

        tCari.setOpaque(false);
        tCari.putClientProperty("JTextField.placeholderText", "CariNama Mapel");

        btnTambah.setIcon(new FlatSVGIcon("iconPanel/icon_tambah.svg", 20, 20));
    }
    
    public void radiusPanel(){
        pCari.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 20));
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
        tabel.addColumn("Nama Mata Pelajaran");
        tabel.addColumn("Status");
        tabel.addColumn("Aksi");
        
        String kata = tCari.getText().trim();
        
        String pilihStatus = cStatus.getSelectedItem() != null ? cStatus.getSelectedItem().toString().trim() : "";
        String statusFilter = null;
        if ("Aktif".equals(pilihStatus)) statusFilter = "A";
        else if ("Nonaktif".equals(pilihStatus)) statusFilter = "N";
        
        daftarMapel= new modelMapel().tampilFilter(kata, statusFilter);
   // simpan agar bisa dipakai saat klik
    int no = 1;
    for (modelMapel m : daftarMapel) {
    String status = "A".equals(m.getStatusMapel()) ? "Aktif" : "Nonaktif";
    tabel.addRow(new Object[]{no++, m.getNamaMapel(), status, ""});
    }

    tMapel.setModel(tabel);
    setupTabel();
}
    private void setupTabel() { //LETAK ATUR LEBAR KOLMOM DAN MANGGIL RENDERER
        TableColumnModel kolom = tMapel.getColumnModel();

        // font isi baris disamakan dengan header
        tMapel.setFont(new Font("Poppins", Font.PLAIN, 16));

        // lebar kolom
        int[] lebar = {50, 250, 230, 180};
        for (int i = 0; i < lebar.length; i++) {
            kolom.getColumn(i).setPreferredWidth(lebar[i]);
            kolom.getColumn(i).setResizable(false);
        }

        // mengunci kolom ukuran kecil
        for (int i : new int[]{0,3}) {
            kolom.getColumn(i).setMinWidth(lebar[i]);
            kolom.getColumn(i).setMaxWidth(lebar[i]);
        }

        teksRenderer teks = new teksRenderer();
        for (int i : new int[]{0, 1}) {
            kolom.getColumn(i).setCellRenderer(teks);
        }
        kolom.getColumn(2).setCellRenderer(new statusRenderer());
        aksiRenderer aksi = new aksiRenderer(FlowLayout.LEFT, "iconPanel/icon_Pensil.svg", "iconPanel/icon_hapus.svg");
        kolom.getColumn(3).setCellRenderer(aksi);

        tMapel.getTableHeader().setDefaultRenderer(new headerRenderer(-1));
        tMapel.getTableHeader().setReorderingAllowed(false); //ngunci kolom
        tMapel.getTableHeader().setResizingAllowed(false); //ngunci lebar kolom
    }
    
    
     private void pasangKlikAksi() {
        tMapel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int baris = tMapel.rowAtPoint(e.getPoint());
                int kolom = tMapel.columnAtPoint(e.getPoint());
                 if (baris < 0 || baris >= daftarMapel.size() || kolom != 3) {
                return;
            }

                int x = e.getX() - tMapel.getCellRect(baris, kolom, false).x;
                String id = daftarMapel.get(baris).getIdMapel();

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
            modelMapel m = new modelMapel(id, null, null);
            if (m.hapus()) {
                JOptionPane.showMessageDialog(this, "Data Berhasil Dihapus");
                loadTabel();
            } else {
                JOptionPane.showMessageDialog(this, "Data Gagal Dihapus");
            }
        }
    }

    private void ubahData(String id) {
        for (modelMapel m : new modelMapel().tampilSemua()) {
            if (m.getIdMapel().equals(id)) {
                java.awt.Frame parent = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
                popUpMapel dialog = new popUpMapel(parent, true);
                dialog.setMode(popUpMapel.Mode.UBAH);
                dialog.setData(m);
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

        jLabel2 = new javax.swing.JLabel();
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
        tMapel = new javax.swing.JTable();

        jLabel2.setText("jLabel2");

        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setLayout(new java.awt.BorderLayout());

        jPanel2.setPreferredSize(new java.awt.Dimension(1083, 89));

        lSelamatNama.setFont(new java.awt.Font("Poppins SemiBold", 0, 28)); // NOI18N
        lSelamatNama.setText("Data Mata Pelajaran");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(lSelamatNama)
                .addGap(0, 789, Short.MAX_VALUE))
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
        btnTambah.setText("Tambah  Mapel");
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
        cStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Aktif", "Nonaktif" }));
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

        tMapel.setModel(new javax.swing.table.DefaultTableModel(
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
        tMapel.setFillsViewportHeight(true);
        tMapel.setFocusable(false);
        tMapel.setGridColor(new java.awt.Color(245, 247, 250));
        tMapel.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tMapel.setRowHeight(52);
        tMapel.setSelectionBackground(new java.awt.Color(234, 242, 254));
        tMapel.setShowHorizontalLines(true);
        jScrollPane1.setViewportView(tMapel);

        panelUtama.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        add(panelUtama, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        // TODO add your handling code here:
    java.awt.Frame parent = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
    popUpMapel dialog = new popUpMapel(parent, true);
    dialog.setMode(popUpMapel.Mode.TAMBAH);
    dialogGelap.tampilkanDialog(this, dialog);
    loadTabel();    
    }//GEN-LAST:event_btnTambahActionPerformed

    private void tCariKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tCariKeyReleased
        // TODO add your handling code here:
        loadTabel();
    }//GEN-LAST:event_tCariKeyReleased

    private void cStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cStatusActionPerformed
        // TODO add your handling code here:
        loadTabel();
    }//GEN-LAST:event_cStatusActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnTambah;
    private javax.swing.JComboBox<String> cStatus;
    private javax.swing.JLabel iconCari;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lSelamatNama;
    private javax.swing.JPanel pCari;
    private javax.swing.JPanel pHeader;
    private javax.swing.JPanel panelUtama;
    private javax.swing.JTextField tCari;
    private javax.swing.JTable tMapel;
    // End of variables declaration//GEN-END:variables
}
