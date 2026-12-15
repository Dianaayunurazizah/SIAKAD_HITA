/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package card;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatLineBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.Time;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalTime;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import models.modelJamPelajaran;
/**
 *
 * @author acer
 */
public class cardJamPelajaran extends javax.swing.JPanel {

    private modelJamPelajaran data;
    private int nomorUrut;
    private boolean modeUbah;
    private Runnable onRefresh;
    private Runnable onBatal;

    private static final SimpleDateFormat FMT_JAM = new SimpleDateFormat("HH.mm");
    /**
     * Creates new form cardJamPelajaran
     */
    public cardJamPelajaran() {
        initComponents();
        iconPanel();
        aturTampilan();
    }
    
    public cardJamPelajaran(int nomorUrut, modelJamPelajaran data, Runnable onRefresh, Runnable onBatal) {
        this();
        this.nomorUrut = nomorUrut;
        this.data = data;
        this.onRefresh = onRefresh;
        this.onBatal = onBatal;
        this.modeUbah = (data == null);

        if (data != null) {
            tampilData();
        }
        aturModeTampilan();
    }

    private void aturTampilan() {
        Font fontRegular = new Font("Poppins", Font.PLAIN, 15);
        Font fontMedium = new Font("Poppins Medium", Font.PLAIN, 15);

        lblNo.setFont(fontRegular);
        lblNo.setForeground(new Color(55, 65, 81));

        lblJamKe.setFont(new Font("Poppins Medium", Font.PLAIN, 14));
        lblJamKe.setForeground(new Color(35, 127, 234));
        lblJamKe.setBackground(new Color(235, 243, 254));
        lblJamKe.setOpaque(true);
        lblJamKe.setHorizontalAlignment(SwingConstants.CENTER);
        lblJamKe.setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));
        lblJamKe.putClientProperty("FlatLaf.style", "arc: 16");

        lblMulai.setFont(fontRegular);
        lblMulai.setForeground(new Color(31, 41, 55));

        jLabel1.setFont(fontRegular);
        jLabel1.setForeground(new Color(31, 41, 55));

        lblDurasi.setFont(fontRegular);
        lblDurasi.setForeground(new Color(75, 85, 99));

        txtJamKe.setFont(fontMedium);
        txtJamKe.putClientProperty("JTextField.placeholderText", "Ke-");

        txtMulai.setFont(fontRegular);
        txtMulai.putClientProperty("JTextField.placeholderText", "07.00");

        txtSelesai.setFont(fontRegular);
        txtSelesai.putClientProperty("JTextField.placeholderText", "07.40");
        txtSelesai.addActionListener(e -> simpanBaris());

        KeyAdapter keyDurasi = new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                hitungDurasiLive();
            }
        };
        txtMulai.addKeyListener(keyDurasi);
        txtSelesai.addKeyListener(keyDurasi);

        btnSimpan.setFont(new Font("Poppins Medium", Font.PLAIN, 13));
        btnSimpan.setBackground(new Color(34, 160, 107));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSimpan.putClientProperty("FlatLaf.style", "arc: 10");
    }

    public void iconPanel() {
        btnUbah.setIcon(new FlatSVGIcon("iconPanel/icon_Pensil.svg", 18, 18));
        btnUbah.setToolTipText("Ubah jam pelajaran");
        btnUbah.setFocusPainted(false);
        btnUbah.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btnHapus.setIcon(new FlatSVGIcon("iconPanel/icon_hapus.svg", 18, 18));
        btnHapus.setToolTipText("Hapus jam pelajaran");
        btnHapus.setFocusPainted(false);
        btnHapus.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public void setDataAwal(int jamKeOtomatis, String jamMulaiOtomatis) {
        lblNo.setText(String.valueOf(nomorUrut));
        txtJamKe.setText(String.valueOf(jamKeOtomatis));
        txtMulai.setText(jamMulaiOtomatis != null ? jamMulaiOtomatis : "");
        txtSelesai.setText("");
        hitungDurasiLive();
    }

    private void tampilData() {
        if (data == null) return;

        String mulaiStr = data.getJamMulai() != null ? FMT_JAM.format(data.getJamMulai()) : "";
        String selesaiStr = data.getJamSelesai() != null ? FMT_JAM.format(data.getJamSelesai()) : "";

        lblNo.setText(String.valueOf(nomorUrut));
        lblJamKe.setText("Jam ke-" + data.getJamKe());
        lblMulai.setText(mulaiStr);
        jLabel1.setText(selesaiStr);

        txtJamKe.setText(String.valueOf(data.getJamKe()));
        txtMulai.setText(mulaiStr);
        txtSelesai.setText(selesaiStr);

        hitungDurasiLive();
    }

    private void aturModeTampilan() {
        if (modeUbah) {
            setBackground(new Color(244, 248, 254));
            setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(35, 127, 234), 1.5f, 14));

            lblJamKe.setVisible(false);
            txtJamKe.setVisible(true);

            lblMulai.setVisible(false);
            txtMulai.setVisible(true);

            jLabel1.setVisible(false);
            txtSelesai.setVisible(true);

            btnSimpan.setVisible(true);
            btnUbah.setVisible(false);
            btnHapus.setVisible(true);
        } else {
            setBackground(Color.WHITE);
            setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(226, 232, 240), 1, 14));

            lblJamKe.setVisible(true);
            txtJamKe.setVisible(false);

            lblMulai.setVisible(true);
            txtMulai.setVisible(false);

            jLabel1.setVisible(true);
            txtSelesai.setVisible(false);

            btnSimpan.setVisible(false);
            btnUbah.setVisible(true);
            btnHapus.setVisible(true);
        }

        revalidate();
        repaint();
    }

    private void hitungDurasiLive() {
        try {
            LocalTime t1 = parseLocalTime(txtMulai.getText());
            LocalTime t2 = parseLocalTime(txtSelesai.getText());
            if (t1 != null && t2 != null && t2.isAfter(t1)) {
                long menit = Duration.between(t1, t2).toMinutes();
                lblDurasi.setText(menit + " Menit");
                return;
            }
        } catch (Exception ignored) {
        }
        lblDurasi.setText("-");
    }

    private LocalTime parseLocalTime(String teks) {
        if (teks == null) return null;
        String bersih = teks.trim().replace('.', ':');
        if (!bersih.matches("^([01]?\\d|2[0-3]):[0-5]\\d(:[0-5]\\d)?$")) {
            return null;
        }
        String[] bagian = bersih.split(":");
        return LocalTime.of(Integer.parseInt(bagian[0]), Integer.parseInt(bagian[1]));
    }

    private void simpanBaris() {
        String jamKeStr = txtJamKe.getText().trim();
        if (!jamKeStr.matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Kolom 'Jam Ke' pada baris " + nomorUrut + " harus berupa angka!");
            txtJamKe.requestFocusInWindow();
            return;
        }
        int jamKe = Integer.parseInt(jamKeStr);

        LocalTime mulai = parseLocalTime(txtMulai.getText());
        LocalTime selesai = parseLocalTime(txtSelesai.getText());
        if (mulai == null || selesai == null) {
            JOptionPane.showMessageDialog(this,
                    "Format jam pada baris " + nomorUrut + " tidak valid! Gunakan format HH.mm (contoh: 07.00)");
            return;
        }
        if (!selesai.isAfter(mulai)) {
            JOptionPane.showMessageDialog(this,
                    "Jam Selesai pada baris " + nomorUrut + " harus lebih akhir dari Jam Mulai!");
            txtSelesai.requestFocusInWindow();
            return;
        }

        Time sqlMulai = Time.valueOf(mulai.withSecond(0));
        Time sqlSelesai = Time.valueOf(selesai.withSecond(0));

        boolean isBaru = (data == null);
        modelJamPelajaran model = isBaru ? new modelJamPelajaran() : data;
        if (isBaru) {
            model.setIdJam();
        }
        model.setJamKe(jamKe);
        model.setJamMulai(sqlMulai);
        model.setJamSelesai(sqlSelesai);

        if (model.jamKeSudahAda()) {
            JOptionPane.showMessageDialog(this, "Jam ke-" + jamKe + " sudah terdaftar! Gunakan nomor jam ke yang lain.");
            txtJamKe.requestFocusInWindow();
            return;
        }

        boolean simpan = isBaru ? model.tambah() : model.ubah();
        if (simpan == true) {
            this.data = model;
            this.modeUbah = false;
            tampilData();
            aturModeTampilan();
            JOptionPane.showMessageDialog(null, isBaru ? "Data Berhasil Disimpan" : "Data Berhasil Diubah");
            if (onRefresh != null) {
                onRefresh.run();
            }
        } else {
            JOptionPane.showMessageDialog(null, isBaru ? "Data Gagal Disimpan" : "Data Gagal Diubah");
        }
    }

    public void setNomorUrut(int nomor) {
        this.nomorUrut = nomor;
        lblNo.setText(String.valueOf(nomor));
    }

    public int getJamKeInput() {
        try {
            return Integer.parseInt(txtJamKe.getText().trim());
        } catch (NumberFormatException e) {
            return data != null ? data.getJamKe() : nomorUrut;
        }
    }

    public String getJamSelesaiInput() {
        String teks = txtSelesai.getText().trim();
        if (!teks.isEmpty()) {
            return teks.replace(':', '.');
        }
        return (data != null && data.getJamSelesai() != null) ? FMT_JAM.format(data.getJamSelesai()) : "07.00";
    }

    public void fokusJamSelesai() {
        txtSelesai.requestFocusInWindow();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pNo = new javax.swing.JPanel();
        lblNo = new javax.swing.JLabel();
        pTengah = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        lblJamKe = new javax.swing.JLabel();
        txtJamKe = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        lblMulai = new javax.swing.JLabel();
        txtMulai = new javax.swing.JTextField();
        jPanel4 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtSelesai = new javax.swing.JTextField();
        jPanel5 = new javax.swing.JPanel();
        lblDurasi = new javax.swing.JLabel();
        pAksi = new javax.swing.JPanel();
        btnSimpan = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();

        setBackground(new java.awt.Color(255, 255, 255));
        setMaximumSize(new java.awt.Dimension(32767, 64));
        setPreferredSize(new java.awt.Dimension(950, 64));
        setLayout(new java.awt.BorderLayout());

        pNo.setOpaque(false);
        pNo.setPreferredSize(new java.awt.Dimension(64, 64));

        lblNo.setFont(new java.awt.Font("Poppins", 0, 15)); // NOI18N
        lblNo.setText("1");

        javax.swing.GroupLayout pNoLayout = new javax.swing.GroupLayout(pNo);
        pNo.setLayout(pNoLayout);
        pNoLayout.setHorizontalGroup(
            pNoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 64, Short.MAX_VALUE)
            .addGroup(pNoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pNoLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(lblNo)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        pNoLayout.setVerticalGroup(
            pNoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(pNoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pNoLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(lblNo)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        add(pNo, java.awt.BorderLayout.WEST);

        pTengah.setOpaque(false);
        pTengah.setLayout(new java.awt.GridLayout(1, 4, 16, 0));

        jPanel1.setOpaque(false);
        jPanel1.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 12));

        lblJamKe.setText("Jam Ke-1");
        jPanel1.add(lblJamKe);

        txtJamKe.setText("jTextField1");
        txtJamKe.setPreferredSize(new java.awt.Dimension(95, 38));
        jPanel1.add(txtJamKe);

        pTengah.add(jPanel1);

        jPanel2.setOpaque(false);
        jPanel2.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 12));

        lblMulai.setText("07:00");
        jPanel2.add(lblMulai);

        txtMulai.setText("jTextField1");
        txtMulai.setPreferredSize(new java.awt.Dimension(145, 38));
        jPanel2.add(txtMulai);

        pTengah.add(jPanel2);

        jPanel4.setOpaque(false);
        jPanel4.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 12));

        jLabel1.setText("07:40");
        jPanel4.add(jLabel1);

        txtSelesai.setText("jTextField1");
        txtSelesai.setPreferredSize(new java.awt.Dimension(145, 38));
        jPanel4.add(txtSelesai);

        pTengah.add(jPanel4);

        jPanel5.setOpaque(false);
        jPanel5.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 12));

        lblDurasi.setForeground(new java.awt.Color(107, 114, 128));
        lblDurasi.setText("40 Menit");
        jPanel5.add(lblDurasi);

        pTengah.add(jPanel5);

        add(pTengah, java.awt.BorderLayout.CENTER);

        pAksi.setOpaque(false);
        pAksi.setPreferredSize(new java.awt.Dimension(175, 64));
        pAksi.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 8, 14));

        btnSimpan.setText("Simpan");
        btnSimpan.setPreferredSize(new java.awt.Dimension(92, 34));
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);
        pAksi.add(btnSimpan);

        btnUbah.setBorderPainted(false);
        btnUbah.setContentAreaFilled(false);
        btnUbah.setPreferredSize(new java.awt.Dimension(32, 32));
        btnUbah.addActionListener(this::btnUbahActionPerformed);
        pAksi.add(btnUbah);

        btnHapus.setBorderPainted(false);
        btnHapus.setContentAreaFilled(false);
        btnHapus.setPreferredSize(new java.awt.Dimension(32, 32));
        btnHapus.addActionListener(this::btnHapusActionPerformed);
        pAksi.add(btnHapus);

        add(pAksi, java.awt.BorderLayout.EAST);
    }// </editor-fold>//GEN-END:initComponents

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        // TODO add your handling code here:
        simpanBaris();
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahActionPerformed
        // TODO add your handling code here:
        modeUbah = true;
        aturModeTampilan();
        txtSelesai.requestFocusInWindow();
    }//GEN-LAST:event_btnUbahActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        // TODO add your handling code here:
        if (data == null) {
            if (onBatal != null) {
                onBatal.run();
            }
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin menghapus Jam ke-" + data.getJamKe() + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            boolean hapus = data.hapus();
            if (hapus == true) {
                JOptionPane.showMessageDialog(null, "Data Berhasil Dihapus");
                if (onRefresh != null) {
                    onRefresh.run();
                }
            } else {
                JOptionPane.showMessageDialog(null,
                        "Data Gagal Dihapus (pastikan jam ini tidak sedang dipakai pada Data Jadwal)");
            }
        }
    }//GEN-LAST:event_btnHapusActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnUbah;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JLabel lblDurasi;
    private javax.swing.JLabel lblJamKe;
    private javax.swing.JLabel lblMulai;
    private javax.swing.JLabel lblNo;
    private javax.swing.JPanel pAksi;
    private javax.swing.JPanel pNo;
    private javax.swing.JPanel pTengah;
    private javax.swing.JTextField txtJamKe;
    private javax.swing.JTextField txtMulai;
    private javax.swing.JTextField txtSelesai;
    // End of variables declaration//GEN-END:variables
}
