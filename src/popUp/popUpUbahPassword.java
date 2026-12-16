/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package popUp;

import javax.swing.Box;
import javax.swing.JOptionPane;
import models.Session;
import models.modelPengguna;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Graphics;
import javax.swing.Icon;
import javax.swing.JPasswordField;
import javax.swing.JToggleButton;

/**
 *
 * @author ASUS
 */
public class popUpUbahPassword extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(popUpUbahPassword.class.getName());

    /**
     * Creates new form popUpKelas
     */
    public popUpUbahPassword(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        radiusPanel();
        pasangSemuaMata();

        panelBtn.add(Box.createHorizontalStrut(12), 1);
        panelBtn.add(Box.createHorizontalStrut(12), 3);

        setMinimumSize(null);
        setMaximumSize(null);
        setPreferredSize(null);

        jPanel3.setMinimumSize(null);
        jPanel3.setMaximumSize(null);
        jPanel3.setPreferredSize(new java.awt.Dimension(468, 305));

        jPanel2.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 30, 23));
        panelBtn.setLayout(new javax.swing.BoxLayout(panelBtn, javax.swing.BoxLayout.LINE_AXIS));

        btnBatal.addActionListener(e -> dispose());

        pack();
        setLocationRelativeTo(parent);
    }

    public void radiusPanel() {
        tPLama.putClientProperty("FlatLaf.style", "arc: 12");
        tPBaru.putClientProperty("FlatLaf.style", "arc: 12");
        tPKonfirmasi.putClientProperty("FlatLaf.style", "arc: 12");
        btnSimpan.putClientProperty("FlatLaf.style", "arc: 12");
        btnBatal.putClientProperty("FlatLaf.style", "arc: 12");
    }

    private boolean valid() {

        String passLama = new String(tPLama.getPassword()).trim();
        String passBaru = new String(tPBaru.getPassword()).trim();
        String konfirmasi = new String(tPKonfirmasi.getPassword()).trim();

        if (passLama.isEmpty() || passBaru.isEmpty() || konfirmasi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua kolom Sandi wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (passBaru.length() < 8) {
            JOptionPane.showMessageDialog(this, "Sandi baru minimal 8 karakter!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            tPBaru.requestFocus();
            return false;
        }

        if (!passBaru.equals(konfirmasi)) {
            JOptionPane.showMessageDialog(this, "Konfirmasi Sandi baru tidak cocok!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            tPKonfirmasi.requestFocus();
            return false;
        }

        if (passLama.equals(passBaru)) {
            JOptionPane.showMessageDialog(this, "Sandi baru tidak boleh sama dengan Sandi lama!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            tPBaru.requestFocus();
            return false;
        }

        return true;
    }

    private void pasangSemuaMata() {
        // Jika tPLama sudah diubah ke JPasswordField di Design, aktifkan baris di bawah ini:
        pasangMata(tPLama);
        pasangMata(tPBaru);
        pasangMata(tPKonfirmasi);
    }

    private void pasangMata(JPasswordField field) {
        JToggleButton bMata = new JToggleButton(
                berijarakkanan(new FlatSVGIcon("iconPanel/iconpw_tertutup.svg", 20, 20), 12));
        bMata.setSelectedIcon(berijarakkanan(new FlatSVGIcon("iconPanel/iconpw_terbuka.svg", 20, 20), 12));
        bMata.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        bMata.setFocusable(false);
        bMata.setContentAreaFilled(false);
        bMata.setBorderPainted(false);
        bMata.putClientProperty(FlatClientProperties.STYLE,
                "background: null; hoverBackground: null; pressedBackground: null; "
                + "selectedBackground: null; toolbar.hoverBackground: null; "
                + "toolbar.pressedBackground: null; toolbar.selectedBackground: null");
        bMata.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        char bawaan = field.getEchoChar();
        bMata.addActionListener(e
                -> field.setEchoChar(bMata.isSelected() ? (char) 0 : bawaan));

        field.putClientProperty(FlatClientProperties.TEXT_FIELD_TRAILING_COMPONENT, bMata);
    }

    private Icon berijarakkanan(Icon ikon, int kanan) {
        return new Icon() {
            @Override
            public int getIconWidth() {
                return ikon.getIconWidth() + kanan;
            }

            @Override
            public int getIconHeight() {
                return ikon.getIconHeight();
            }

            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                ikon.paintIcon(c, g, x, y);
            }
        };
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
        jLabel1 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        tPBaru = new javax.swing.JPasswordField();
        tPKonfirmasi = new javax.swing.JPasswordField();
        tPLama = new javax.swing.JPasswordField();
        jPanel2 = new javax.swing.JPanel();
        panelBtn = new javax.swing.JPanel();
        btnSimpan = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setModal(true);
        setPreferredSize(new java.awt.Dimension(485, 540));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(220, 220, 220)));
        jPanel1.setMaximumSize(new java.awt.Dimension(1028, 100));
        jPanel1.setPreferredSize(new java.awt.Dimension(425, 100));

        jLabel1.setFont(new java.awt.Font("Poppins SemiBold", 0, 28)); // NOI18N
        jLabel1.setText("Ubah Sandi");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 304, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(125, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(41, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel1, java.awt.BorderLayout.NORTH);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 40, 24, 40));
        jPanel3.setPreferredSize(new java.awt.Dimension(816, 305));

        jLabel12.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel12.setText("Sandi Lama");
        jLabel12.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel12.setIconTextGap(8);
        jLabel12.setVerticalTextPosition(javax.swing.SwingConstants.TOP);

        jLabel10.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel10.setText("Sandi Baru");
        jLabel10.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel10.setIconTextGap(8);
        jLabel10.setVerticalTextPosition(javax.swing.SwingConstants.TOP);

        jLabel11.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel11.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel11.setText("Konfirmasi Sandi Baru");
        jLabel11.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel11.setIconTextGap(8);
        jLabel11.setVerticalTextPosition(javax.swing.SwingConstants.TOP);

        tPBaru.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        tPBaru.setMinimumSize(new java.awt.Dimension(64, 31));
        tPBaru.setPreferredSize(new java.awt.Dimension(64, 31));

        tPKonfirmasi.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        tPKonfirmasi.setMinimumSize(new java.awt.Dimension(64, 31));
        tPKonfirmasi.setPreferredSize(new java.awt.Dimension(64, 31));

        tPLama.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        tPLama.setMinimumSize(new java.awt.Dimension(64, 31));
        tPLama.setPreferredSize(new java.awt.Dimension(64, 31));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(tPKonfirmasi, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel12, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 381, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel11, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 381, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel10, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 388, Short.MAX_VALUE)
                    .addComponent(tPBaru, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(tPLama, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(tPLama, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(tPBaru, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(tPKonfirmasi, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16))
        );

        getContentPane().add(jPanel3, java.awt.BorderLayout.CENTER);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(220, 220, 220)));
        jPanel2.setPreferredSize(new java.awt.Dimension(425, 100));

        panelBtn.setBackground(new java.awt.Color(255, 255, 255));
        panelBtn.setLayout(new javax.swing.BoxLayout(panelBtn, javax.swing.BoxLayout.LINE_AXIS));

        btnSimpan.setBackground(new java.awt.Color(35, 128, 234));
        btnSimpan.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setText("Simpan");
        btnSimpan.setMaximumSize(new java.awt.Dimension(138, 44));
        btnSimpan.setMinimumSize(new java.awt.Dimension(138, 44));
        btnSimpan.setPreferredSize(new java.awt.Dimension(138, 44));
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);
        panelBtn.add(btnSimpan);

        btnBatal.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnBatal.setText("Batal");
        btnBatal.setMaximumSize(new java.awt.Dimension(138, 44));
        btnBatal.setMinimumSize(new java.awt.Dimension(138, 44));
        btnBatal.setPreferredSize(new java.awt.Dimension(138, 44));
        panelBtn.add(btnBatal);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(90, 90, 90)
                .addComponent(panelBtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(102, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(panelBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(28, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel2, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        // TODO add your handling code here:
        if (!valid()) {
            return;
        }

        String passLama = new String(tPLama.getPassword()).trim();
        String passBaru = new String(tPBaru.getPassword()).trim();
        String konfirmasi = new String(tPKonfirmasi.getPassword()).trim();

        modelPengguna model = new modelPengguna();

        if (!model.cekPasswordLama(Session.idPengguna, passLama)) {
            JOptionPane.showMessageDialog(this, "Sandi lama yang Anda masukkan salah!", "Gagal", JOptionPane.ERROR_MESSAGE);
            tPLama.requestFocus();
            return;
        }

        if (model.ubahPassword(Session.idPengguna, passBaru)) {
            JOptionPane.showMessageDialog(this, "Sandi berhasil diubah!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengubah Sandi. Silakan coba lagi.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                popUpUbahPassword dialog = new popUpUbahPassword(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel panelBtn;
    private javax.swing.JPasswordField tPBaru;
    private javax.swing.JPasswordField tPKonfirmasi;
    private javax.swing.JPasswordField tPLama;
    // End of variables declaration//GEN-END:variables
}
