/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package panelPengaturanAdmin;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatLineBorder;
import config.koneksi;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import popUp.popUpPengguna;
import renderer.*;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import models.modelPengguna;
/**
 *
 * @author ASUS
 */
public class panelPengguna extends javax.swing.JPanel {
private List<modelPengguna> daftarPengguna;
    /**
     * Creates new form panelPengguna
     */
    public panelPengguna() {
        initComponents();
        iconPanel();
        radiusPanel();
        loadTabel();
        pasangKlikAksi();
        
    }
    public void iconPanel() {
        iconCari.setIcon(new FlatSVGIcon("iconPanel/icon_cari.svg", 28,28));
        
        tCari.setOpaque(false);
        tCari.putClientProperty("JTextField.placeholderText", "Cari Nama Pengguna");
        
        btnTambah.setIcon(new FlatSVGIcon("iconPanel/icon_tambah.svg", 20, 20));
        
    }
    
    public void radiusPanel(){
        pCari.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 15));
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
        tabel.addColumn("Nama Pengguna");
        tabel.addColumn("Username");
        tabel.addColumn("Email");
        tabel.addColumn("Role");
        tabel.addColumn("Status");
        tabel.addColumn("Aksi");

        String kata = tCari.getText().trim();
        String pilihRole = cRole.getSelectedItem() != null ? cRole.getSelectedItem().toString().trim() : "";
        String roleFilter = null;
        if ("Admin".equals(pilihRole)) roleFilter = "A";
        else if ("Guru".equals(pilihRole)) roleFilter = "G";
        else if ("Siswa".equals(pilihRole)) roleFilter = "S";

        String pilihStatus = cStatus.getSelectedItem() != null ? cStatus.getSelectedItem().toString().trim() : "";
        String statusFilter = null;
        if ("Aktif".equals(pilihStatus)) statusFilter = "A";
        else if ("Tidak Aktif".equals(pilihStatus)) statusFilter = "N";
        
        daftarPengguna = new modelPengguna().tampilFilter(kata, roleFilter, statusFilter);

            int no = 1;
            for (modelPengguna p : daftarPengguna) {
                tabel.addRow(new Object[]{
                    no++,
                    p.getNamaPengguna(),
                    p.getUsername(),
                    p.getEmail(),
                    "A".equals(p.getRole()) ? "Admin" : "G".equals(p.getRole()) ? "Guru" : "Siswa",
                    "A".equals(p.getStatusAktif()) ? "Aktif" : "Nonaktif",
                    "" // kolom Aksi
                });
            }

        tPengguna.setModel(tabel);
        setupTabel();   
    
    }    
        private void setupTabel(){ //LETAK ATUR LEBAR KOLMOM DAN MANGGIL RENDERER
        TableColumnModel kolom = tPengguna.getColumnModel();
        
        // font isi baris disamakan dengan header
        tPengguna.setFont(new Font("Poppins", Font.PLAIN, 16));

        // lebar kolom
        int[] lebar = {50, 200, 200, 200, 100, 100, 100};
        for (int i = 0; i < lebar.length; i++) {
            kolom.getColumn(i).setPreferredWidth(lebar[i]);
            kolom.getColumn(i).setResizable(false);
        }

        // mengunci kolom ukuran kecil
        for (int i : new int[]{0, 6}) {
            kolom.getColumn(i).setMinWidth(lebar[i]);
            kolom.getColumn(i).setMaxWidth(lebar[i]);
        }
        
        teksRenderer teks = new teksRenderer();
        for (int i : new int[]{0,1,2,3,4})
            kolom.getColumn(i).setCellRenderer(teks);
        kolom.getColumn(5).setCellRenderer(new statusRenderer());
        aksiRenderer aksi = new aksiRenderer(FlowLayout.LEFT,"iconPanel/icon_Pensil.svg","iconPanel/icon_hapus.svg");
        kolom.getColumn(6).setCellRenderer(aksi);
        
        tPengguna.getTableHeader().setDefaultRenderer(new headerRenderer(-1));
        tPengguna.getTableHeader().setReorderingAllowed(false); //ngunci kolom
        tPengguna.getTableHeader().setResizingAllowed(false); //ngunci lebar kolom
    }

    private void pasangKlikAksi(){
        tPengguna.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int baris = tPengguna.rowAtPoint(e.getPoint());
                int kolom = tPengguna.columnAtPoint(e.getPoint());
                if(baris < 0 || kolom != 6 ) return;
                
                int x = e.getX() - tPengguna.getCellRect(baris, kolom, false).x;
            String id = daftarPengguna.get(baris).getIdPengguna();

            if (x < 40) {
                ubahData(id);
            } else if (x < 80) {
                hapusData(id);
            }
            }
        });
        }
        
        private void hapusData(String id){
            int pilih = JOptionPane.showConfirmDialog(this, "Apakah Anda Yakin Ingin menghapus data ini?", "Konfirmasi Hapus",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (pilih == JOptionPane.YES_OPTION) {
                modelPengguna p = new modelPengguna(id,  null, null, null, null, null, null);
                if (p.hapus()) {
                    JOptionPane.showMessageDialog(this, "Data Berhasil Dihapus");
                    loadTabel();
                }else {
                    JOptionPane.showMessageDialog(this, "Data Gagal Dihapus");
                }
            }
        }
        
        private void ubahData(String id){
            for (modelPengguna p : new modelPengguna().tampilSemua()) {
                if(p.getIdPengguna().equals(id)) {
                    java.awt.Frame parent = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
                    popUpPengguna dialog = new popUpPengguna(parent, true,p);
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

        jPanel2 = new javax.swing.JPanel();
        lblNamaPanel = new javax.swing.JLabel();
        panelUtama = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        pHeader = new javax.swing.JPanel();
        pCari = new javax.swing.JPanel();
        iconCari = new javax.swing.JLabel();
        tCari = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        jPanel10 = new javax.swing.JPanel();
        cRole = new javax.swing.JComboBox<>();
        cStatus = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        tPengguna = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setLayout(new java.awt.BorderLayout());

        jPanel2.setPreferredSize(new java.awt.Dimension(1083, 89));

        lblNamaPanel.setFont(new java.awt.Font("Poppins SemiBold", 0, 28)); // NOI18N
        lblNamaPanel.setText("Data Pengguna");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(lblNamaPanel)
                .addGap(0, 859, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(lblNamaPanel)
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
        btnTambah.setText("Tambah Pengguna");
        btnTambah.setIconTextGap(8);
        btnTambah.setMaximumSize(new java.awt.Dimension(240, 56));
        btnTambah.setMinimumSize(new java.awt.Dimension(240, 56));
        btnTambah.setPreferredSize(new java.awt.Dimension(240, 56));
        btnTambah.addActionListener(this::btnTambahActionPerformed);
        pHeader.add(btnTambah, java.awt.BorderLayout.EAST);

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setPreferredSize(new java.awt.Dimension(370, 49));
        jPanel10.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 16, 0));

        cRole.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cRole.setForeground(new java.awt.Color(141, 143, 155));
        cRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua role", "Admin", "Guru", "Siswa", " " }));
        cRole.setPreferredSize(new java.awt.Dimension(180, 49));
        cRole.addActionListener(this::cRoleActionPerformed);
        jPanel10.add(cRole);

        cStatus.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cStatus.setForeground(new java.awt.Color(141, 143, 155));
        cStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Status", "Aktif", "Tidak Aktif", " " }));
        cStatus.setPreferredSize(new java.awt.Dimension(180, 49));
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

        tPengguna.setModel(new javax.swing.table.DefaultTableModel(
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
        tPengguna.setFillsViewportHeight(true);
        tPengguna.setGridColor(new java.awt.Color(245, 247, 250));
        tPengguna.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tPengguna.setRowHeight(52);
        tPengguna.setSelectionBackground(new java.awt.Color(234, 242, 254));
        tPengguna.setShowHorizontalLines(true);
        jScrollPane1.setViewportView(tPengguna);

        panelUtama.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        add(panelUtama, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        // TODO add your handling code here:
        java.awt.Frame parent = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
        popUpPengguna dialog = new popUpPengguna(parent, true);
        dialog.setLocationRelativeTo(parent);
        custom.dialogGelap.tampilkanDialog(this, dialog);
        loadTabel();
    }//GEN-LAST:event_btnTambahActionPerformed

    private void tCariKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tCariKeyReleased
        // TODO add your handling code here:
        loadTabel();
    }//GEN-LAST:event_tCariKeyReleased

    private void cRoleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cRoleActionPerformed
        // TODO add your handling code here:
        loadTabel();
    }//GEN-LAST:event_cRoleActionPerformed

    private void cStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cStatusActionPerformed
        // TODO add your handling code here:
        loadTabel();
    }//GEN-LAST:event_cStatusActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnTambah;
    private javax.swing.JComboBox<String> cRole;
    private javax.swing.JComboBox<String> cStatus;
    private javax.swing.JLabel iconCari;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblNamaPanel;
    private javax.swing.JPanel pCari;
    private javax.swing.JPanel pHeader;
    private javax.swing.JPanel panelUtama;
    private javax.swing.JTextField tCari;
    private javax.swing.JTable tPengguna;
    // End of variables declaration//GEN-END:variables
}
