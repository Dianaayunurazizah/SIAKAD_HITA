/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package panelAkademikAdmin;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatLineBorder;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import models.modelJadwal;
import popUp.popUpJadwal;
import renderer.aksiRenderer;
import renderer.headerRenderer;
import renderer.teksRenderer;

/**
 *
 * @author ASUS
 */
public class panelJadwal extends javax.swing.JPanel {

    private List<modelJadwal> daftarJadwal;
    private List<String[]> daftarTahun = new ArrayList<>();
    private boolean sedangMuatFilter = false;

    /**
     * Creates new form panelJadwal
     */
    public panelJadwal() {
        initComponents();
        iconPanel();
        radiusPanel();
        isiFilter();
        loadTabel();
        pasangKlikAksi();
    }

    public void iconPanel() {
        iconCari.setIcon(new FlatSVGIcon("iconPanel/icon_cari.svg", 28, 28));

        tCari.setOpaque(false);
        tCari.putClientProperty("JTextField.placeholderText", "Cari");

        btnTambah.setIcon(new FlatSVGIcon("iconPanel/icon_tambah.svg", 20, 20));
    }

    public void radiusPanel() {
        pCari.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 20));
        btnCopy.setBackground(new Color(234, 242, 254));
        btnCopy.setForeground(new Color(35, 127, 234));
        btnCopy.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(35, 127, 234), 1, 12));
    }

    private void isiFilter() {
        sedangMuatFilter = true;
        modelJadwal model = new modelJadwal();

        cTahunAjaran.removeAllItems();
        cTahunAjaran.addItem("Semua Tahun");
        daftarTahun = model.daftarTahunAjaran();
        int indexAktif = 0;
        for (int i = 0; i < daftarTahun.size(); i++) {
            String teks = daftarTahun.get(i)[1];
            cTahunAjaran.addItem(teks);
            if (teks.contains("(Aktif)") && indexAktif == 0) {
                indexAktif = i + 1;
            }
        }
        cTahunAjaran.setSelectedIndex(indexAktif);

        cKelas.removeAllItems();
        cKelas.addItem("Semua kelas");
        for (String k : model.daftarNamaKelas()) {
            cKelas.addItem(k);
        }

        sedangMuatFilter = false;
    }

    public void loadTabel() {
        DefaultTableModel tabel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        tabel.addColumn("No");
        tabel.addColumn("Hari");
        tabel.addColumn("Jam");
        tabel.addColumn("Kelas");
        tabel.addColumn("Mata Pelajaran");
        tabel.addColumn("Guru");
        tabel.addColumn("Aksi");

        String kata = tCari.getText().trim();
        String idTahunFilter = "Semua Tahun";
        if (cTahunAjaran.getSelectedIndex() > 0 && (cTahunAjaran.getSelectedIndex() - 1) < daftarTahun.size()) {
            idTahunFilter = daftarTahun.get(cTahunAjaran.getSelectedIndex() - 1)[0];
        }
        String kelasFilter = cKelas.getSelectedItem() != null
                ? cKelas.getSelectedItem().toString() : "Semua kelas";

        modelJadwal jadwal = new modelJadwal();
        daftarJadwal = jadwal.tampilFilter(kata, idTahunFilter, kelasFilter);

        for (int i = 0; i < daftarJadwal.size(); i++) {
            tabel.addRow(new Object[]{
                i + 1,
                daftarJadwal.get(i).getHari(),
                daftarJadwal.get(i).getJam(),
                daftarJadwal.get(i).getNamaKelas(),
                daftarJadwal.get(i).getNamaMapel(),
                daftarJadwal.get(i).getNamaGuru(),
                ""
            });
        }

        tJadwal.setModel(tabel);
        setupTabel();
    }

    private void setupTabel() {
        TableColumnModel kolom = tJadwal.getColumnModel();
        tJadwal.setFont(new Font("Poppins", Font.PLAIN, 16));

        int[] lebar = {50, 150, 180, 90, 180, 260, 120};
        for (int i = 0; i < lebar.length; i++) {
            kolom.getColumn(i).setPreferredWidth(lebar[i]);
            kolom.getColumn(i).setResizable(false);
        }

        for (int i : new int[]{0, 3, 4, 6}) {
            kolom.getColumn(i).setMinWidth(lebar[i]);
            kolom.getColumn(i).setMaxWidth(lebar[i]);
        }

        teksRenderer teks = new teksRenderer();
        for (int i : new int[]{0, 1, 2, 3, 4, 5}) {
            kolom.getColumn(i).setCellRenderer(teks);
        }
        aksiRenderer aksi = new aksiRenderer(FlowLayout.LEFT, "iconPanel/icon_Pensil.svg", "iconPanel/icon_hapus.svg");
        kolom.getColumn(6).setCellRenderer(aksi);

        tJadwal.getTableHeader().setDefaultRenderer(new headerRenderer(-1));
        tJadwal.getTableHeader().setReorderingAllowed(false);
        tJadwal.getTableHeader().setResizingAllowed(false);
    }

    private void pasangKlikAksi() {
        tJadwal.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int baris = tJadwal.rowAtPoint(e.getPoint());
                int kolom = tJadwal.columnAtPoint(e.getPoint());

                if (baris < 0 || kolom != 6) {
                    return;
                }

                int x = e.getX() - tJadwal.getCellRect(baris, kolom, false).x;
                int barisModel = tJadwal.convertRowIndexToModel(baris);
                String id = daftarJadwal.get(barisModel).getIdJadwal();

                if (x < 40) {
                    ubahData(id);
                } else if (x < 80) {
                    hapusData(id);
                }
            }
        });
    }

    private void ubahData(String id) {
        for (modelJadwal j : daftarJadwal) {
            if (j.getIdJadwal().equals(id)) {
                java.awt.Frame parent = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
                popUpJadwal dialog = new popUpJadwal(parent, true, j);
                dialog.setLocationRelativeTo(parent);
                custom.dialogGelap.tampilkanDialog(this, dialog);
                loadTabel();
                break;
            }
        }
    }

    private void hapusData(String id) {
        int pilih = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin menghapus data ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (pilih == JOptionPane.YES_OPTION) {
            modelJadwal jadwal = new modelJadwal();
            jadwal.setIdJadwal(id);
            boolean hapus = jadwal.hapus();
            if (hapus == true) {
                JOptionPane.showMessageDialog(null, "Data Berhasil Dihapus");
                loadTabel();
            } else {
                JOptionPane.showMessageDialog(null, "Data Gagal Dihapus");
            }
        }
    }

    private void bukaDialogCopyJadwal() {
        modelJadwal model = new modelJadwal();
        List<String[]> listTahun = model.daftarTahunAjaran();

        if (listTahun.size() < 2) {
            JOptionPane.showMessageDialog(this,
                    "Minimal harus terdapat 2 data Tahun Ajaran untuk menyalin jadwal!",
                    "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JComboBox<String> cSumber = new JComboBox<>();
        JComboBox<String> cTujuan = new JComboBox<>();
        JComboBox<String> cKelasCopy = new JComboBox<>();

        for (String[] t : listTahun) {
            cSumber.addItem(t[1]);
            cTujuan.addItem(t[1]);
        }
        cSumber.setSelectedIndex(1);
        cTujuan.setSelectedIndex(0);

        cKelasCopy.addItem("Semua kelas");
        for (String k : model.daftarNamaKelas()) {
            cKelasCopy.addItem(k);
        }

        JPanel panelForm = new JPanel(new GridLayout(0, 1, 6, 6));
        panelForm.setPreferredSize(new Dimension(360, 175));
        panelForm.add(new JLabel("Salin Dari Tahun Ajaran (Sumber):"));
        panelForm.add(cSumber);
        panelForm.add(new JLabel("Tempel Ke Tahun Ajaran (Tujuan):"));
        panelForm.add(cTujuan);
        panelForm.add(new JLabel("Target Kelas:"));
        panelForm.add(cKelasCopy);

        int hasil = JOptionPane.showConfirmDialog(
                this, panelForm, "Copy Jadwal Pelajaran",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (hasil == JOptionPane.OK_OPTION) {
            String idSumber = listTahun.get(cSumber.getSelectedIndex())[0];
            String idTujuan = listTahun.get(cTujuan.getSelectedIndex())[0];
            String targetKelas = cKelasCopy.getSelectedItem().toString();

            if (idSumber.equals(idTujuan)) {
                JOptionPane.showMessageDialog(this,
                        "Tahun ajaran sumber dan tujuan tidak boleh sama!",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int jumlahTersalin = model.copyJadwalDariTahun(idSumber, idTujuan, targetKelas);
            if (jumlahTersalin > 0) {
                JOptionPane.showMessageDialog(null,
                        "Berhasil menyalin " + jumlahTersalin + " data jadwal ke periode tujuan!");
                isiFilter();
                loadTabel();
            } else if (jumlahTersalin == 0) {
                JOptionPane.showMessageDialog(this,
                        "Tidak ada jadwal baru yang tersalin.\n"
                        + "Pastikan Penugasan Guru (kelas, mapel, guru yang sama) sudah dibuat pada Tahun Ajaran tujuan\n"
                        + "atau jadwal tujuan belum pernah terisi sebelumnya.",
                        "Informasi", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null, "Data Gagal Disalin");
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
        panelUtama = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        pHeader = new javax.swing.JPanel();
        pCari = new javax.swing.JPanel();
        iconCari = new javax.swing.JLabel();
        tCari = new javax.swing.JTextField();
        jPanel10 = new javax.swing.JPanel();
        cTahunAjaran = new javax.swing.JComboBox<>();
        cKelas = new javax.swing.JComboBox<>();
        pAksiKanan = new javax.swing.JPanel();
        btnCopy = new javax.swing.JButton();
        btnTambah = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tJadwal = new javax.swing.JTable();

        setLayout(new java.awt.BorderLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new java.awt.BorderLayout());

        panelUtama.setBackground(new java.awt.Color(255, 255, 255));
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

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setPreferredSize(new java.awt.Dimension(370, 49));
        jPanel10.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 16, 0));

        cTahunAjaran.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cTahunAjaran.setForeground(new java.awt.Color(141, 143, 155));
        cTahunAjaran.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Aktif", "Tidak Aktif", "Cuti", " " }));
        cTahunAjaran.setPreferredSize(new java.awt.Dimension(245, 49));
        cTahunAjaran.addActionListener(this::cTahunAjaranActionPerformed);
        jPanel10.add(cTahunAjaran);

        cKelas.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cKelas.setForeground(new java.awt.Color(141, 143, 155));
        cKelas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua kelas" }));
        cKelas.setPreferredSize(new java.awt.Dimension(145, 49));
        cKelas.addActionListener(this::cKelasActionPerformed);
        jPanel10.add(cKelas);

        pHeader.add(jPanel10, java.awt.BorderLayout.CENTER);

        pAksiKanan.setBackground(new java.awt.Color(255, 255, 255));
        pAksiKanan.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 12, 0));

        btnCopy.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnCopy.setText("Copy Jadwal");
        btnCopy.setPreferredSize(new java.awt.Dimension(165, 49));
        btnCopy.addActionListener(this::btnCopyActionPerformed);
        pAksiKanan.add(btnCopy);

        btnTambah.setBackground(new java.awt.Color(35, 127, 234));
        btnTambah.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnTambah.setForeground(new java.awt.Color(255, 255, 255));
        btnTambah.setText("Tambah  Jadwal");
        btnTambah.setIconTextGap(8);
        btnTambah.setMaximumSize(new java.awt.Dimension(216, 49));
        btnTambah.setMinimumSize(new java.awt.Dimension(216, 49));
        btnTambah.setPreferredSize(new java.awt.Dimension(216, 49));
        btnTambah.addActionListener(this::btnTambahActionPerformed);
        pAksiKanan.add(btnTambah);

        pHeader.add(pAksiKanan, java.awt.BorderLayout.EAST);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pHeader, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 1083, Short.MAX_VALUE)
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

        tJadwal.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        tJadwal.setModel(new javax.swing.table.DefaultTableModel(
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
        tJadwal.setFillsViewportHeight(true);
        tJadwal.setFocusable(false);
        tJadwal.setGridColor(new java.awt.Color(245, 247, 250));
        tJadwal.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tJadwal.setRowHeight(52);
        tJadwal.setSelectionBackground(new java.awt.Color(234, 242, 254));
        tJadwal.setShowHorizontalLines(true);
        jScrollPane1.setViewportView(tJadwal);

        panelUtama.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel1.add(panelUtama, java.awt.BorderLayout.CENTER);

        add(jPanel1, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        // TODO add your handling code here:
        java.awt.Frame parent
                = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);

        popUpJadwal dialog = new popUpJadwal(parent, true);

        dialog.setLocationRelativeTo(parent);
        custom.dialogGelap.tampilkanDialog(this, dialog);
        loadTabel();
    }//GEN-LAST:event_btnTambahActionPerformed

    private void tCariKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tCariKeyReleased
        // TODO add your handling code here:
        loadTabel();
    }//GEN-LAST:event_tCariKeyReleased

    private void cTahunAjaranActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cTahunAjaranActionPerformed
        // TODO add your handling code here:
        if (!sedangMuatFilter)
            loadTabel();
    }//GEN-LAST:event_cTahunAjaranActionPerformed

    private void cKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cKelasActionPerformed
        // TODO add your handling code here:
        if (!sedangMuatFilter)
            loadTabel();
    }//GEN-LAST:event_cKelasActionPerformed

    private void btnCopyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCopyActionPerformed
        // TODO add your handling code here:
        bukaDialogCopyJadwal();
    }//GEN-LAST:event_btnCopyActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCopy;
    private javax.swing.JButton btnTambah;
    private javax.swing.JComboBox<String> cKelas;
    private javax.swing.JComboBox<String> cTahunAjaran;
    private javax.swing.JLabel iconCari;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel pAksiKanan;
    private javax.swing.JPanel pCari;
    private javax.swing.JPanel pHeader;
    private javax.swing.JPanel panelUtama;
    private javax.swing.JTextField tCari;
    private javax.swing.JTable tJadwal;
    // End of variables declaration//GEN-END:variables
}
