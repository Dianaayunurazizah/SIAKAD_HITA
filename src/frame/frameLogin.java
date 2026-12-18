/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package frame;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.ui.FlatLineBorder;
import java.awt.*;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import javax.swing.UIManager;
import com.formdev.flatlaf.ui.FlatDropShadowBorder;
import javax.swing.BorderFactory;
import renderer.panelRound;
import javax.swing.Icon;
import javax.swing.JOptionPane;
import models.modelPengguna;

/**
 *
 * @author ASUS
 */
public class frameLogin extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(frameLogin.class.getName());

    /**
     * Creates new form frameLogin
     */
    public frameLogin() {
        initComponents();
        gayaLogin();
    }

    private void gayaLogin() {
        // FlatLaf styling (wajib di kode, tidak ada di Properties)
        tUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Username / NIP");
        tUsername.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON,
                berijarak(new FlatSVGIcon("iconPanel/icon_orang.svg", 18, 18), 10));
        tUsername.putClientProperty(FlatClientProperties.STYLE,
                "arc: 12; iconTextGap: 8; focusedBorderColor: #2C5ED7; focusWidth: 2; focusColor: #DFEAF9");

        tPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Kata Sandi");
        tPassword.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON,
                berijarak(new FlatSVGIcon("iconPanel/icon_kunci.svg", 18, 18), 10));
        tPassword.putClientProperty(FlatClientProperties.STYLE,
                "arc: 12; iconTextGap: 8; focusedBorderColor: #2C5ED7; focusWidth: 2; focusColor: #DFEAF9");
        pasangMata();

        bLogin.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 0; focusWidth: 0");

        // Transparan
        jPanel1.setOpaque(false);
        jPanel2.setOpaque(false);
        jPanel2.setBorder(null);

        // Bungkus kartu + latar
        renderer.PanelKartuLogin kartu = new renderer.PanelKartuLogin();
        kartu.add(jPanel1, BorderLayout.CENTER);

        renderer.PanelLatarLogin latar = new renderer.PanelLatarLogin();
        latar.add(kartu);

        setContentPane(latar);
//        setSize(1280, 720);
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }

    private void pasangMata() {
        javax.swing.JToggleButton bMata = new javax.swing.JToggleButton(
                "Tampilkan", new FlatSVGIcon("iconPanel/mata_tertutup.svg", 17, 17));
        bMata.setSelectedIcon(new FlatSVGIcon("iconPanel/mata_terbuka.svg", 17, 17));
        bMata.setIconTextGap(6);
        bMata.setFont(tPassword.getFont().deriveFont(12f));
        bMata.setForeground(new Color(0x64748B));
        bMata.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        bMata.setFocusable(false);
        bMata.setContentAreaFilled(false);
        bMata.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        char bawaan = tPassword.getEchoChar();
        bMata.addActionListener(e -> {
            tPassword.setEchoChar(bMata.isSelected() ? (char) 0 : bawaan);
            bMata.setText(bMata.isSelected() ? "Sembunyikan" : "Tampilkan");
        });

        // Pembungkus untuk jarak kanan, supaya border tombol tetap bawaan FlatLaf
        javax.swing.JPanel pembungkus = new javax.swing.JPanel(new BorderLayout());
        pembungkus.setOpaque(false);
        pembungkus.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        pembungkus.add(bMata, BorderLayout.CENTER);

        tPassword.putClientProperty(FlatClientProperties.TEXT_FIELD_TRAILING_COMPONENT, pembungkus);
    }

    private Icon berijarak(Icon ikon, int kiri) {
        return new Icon() {
            @Override
            public int getIconWidth() {
                return ikon.getIconWidth() + kiri;
            }

            @Override
            public int getIconHeight() {
                return ikon.getIconHeight();
            }

            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                ikon.paintIcon(c, g, x + kiri, y);
            }
        };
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
        java.awt.GridBagConstraints gridBagConstraints;

        pUtama = new javax.swing.JPanel();
        pnlKiri = new javax.swing.JPanel();
        pTengahKiri = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        tUsername = new javax.swing.JTextField();
        tPassword = new javax.swing.JPasswordField();
        lblLupa = new javax.swing.JLabel();
        bLogin = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(1347, 765));

        pUtama.setLayout(new java.awt.BorderLayout());

        pnlKiri.setLayout(new java.awt.BorderLayout());

        pTengahKiri.setBackground(new java.awt.Color(255, 255, 255));
        pTengahKiri.setLayout(new java.awt.GridBagLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setOpaque(false);
        jPanel1.setPreferredSize(new java.awt.Dimension(460, 440));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setMinimumSize(new java.awt.Dimension(300, 180));
        jPanel2.setOpaque(false);
        jPanel2.setPreferredSize(new java.awt.Dimension(300, 180));

        tUsername.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        tUsername.setPreferredSize(new java.awt.Dimension(48, 31));
        tUsername.addActionListener(this::tUsernameActionPerformed);

        tPassword.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        tPassword.setDragEnabled(true);
        tPassword.setPreferredSize(new java.awt.Dimension(48, 31));
        tPassword.addActionListener(this::tPasswordActionPerformed);

        lblLupa.setFont(new java.awt.Font("Poppins", 0, 12)); // NOI18N
        lblLupa.setForeground(new java.awt.Color(44, 94, 215));
        lblLupa.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblLupa.setText("Lupa Sandi?");
        lblLupa.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        lblLupa.setPreferredSize(new java.awt.Dimension(48, 22));
        lblLupa.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblLupaMouseClicked(evt);
            }
        });

        bLogin.setBackground(new java.awt.Color(44, 94, 215));
        bLogin.setFont(new java.awt.Font("Poppins", 1, 14)); // NOI18N
        bLogin.setForeground(new java.awt.Color(255, 255, 255));
        bLogin.setText("Login");
        bLogin.addActionListener(this::bLoginActionPerformed);

        jLabel5.setFont(new java.awt.Font("Poppins", 0, 12)); // NOI18N
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("Butuh Bantuan Hubungi Admin");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 427, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(bLogin, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 413, Short.MAX_VALUE)
                        .addComponent(lblLupa, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(tPassword, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(tUsername, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(0, 0, 0))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(tUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(tPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblLupa, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(bLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 44, Short.MAX_VALUE)
                .addComponent(jLabel5)
                .addGap(14, 14, 14))
        );

        jLabel2.setFont(new java.awt.Font("Georgia", 0, 29)); // NOI18N
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("Selamat Datang Kembali");
        jLabel2.setPreferredSize(new java.awt.Dimension(420, 45));

        jLabel3.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(100, 116, 139));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Sistem Informasi Akademik Terpadu");

        jLabel4.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(100, 116, 139));
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("SMPI Hidayatut Tholibin");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                            .addContainerGap()
                            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 438, Short.MAX_VALUE)
                        .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 443, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, 0))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addGap(0, 0, 0)
                .addComponent(jLabel4)
                .addGap(24, 24, 24)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 289, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.insets = new java.awt.Insets(137, 400, 219, 400);
        pTengahKiri.add(jPanel1, gridBagConstraints);

        pnlKiri.add(pTengahKiri, java.awt.BorderLayout.CENTER);

        pUtama.add(pnlKiri, java.awt.BorderLayout.CENTER);

        getContentPane().add(pUtama, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void bLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bLoginActionPerformed
        // TODO add your handling code here:
        String user = tUsername.getText().trim();
        String pass = new String(tPassword.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Username dan kata sandi wajib diisi!",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        modelPengguna pengguna = new modelPengguna();
        pengguna.setUsername(user);
        pengguna.setPassword(pass);

        if (pengguna.login()) {
            // Cek status_aktif: jika 'N', tolak masuk & bersihkan Session
            if (!"A".equalsIgnoreCase(models.Session.statusAktif)) {
                pengguna.logout();
                JOptionPane.showMessageDialog(this,
                        "Akun Anda berstatus Nonaktif.\nSilakan hubungi Admin untuk mengaktifkan akun.",
                        "Akses Ditolak",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Arahkan hanya ke frame sesuai role masing-masing
            String role = models.Session.role;
            if ("A".equalsIgnoreCase(role)) {
                new frameAdmin().setVisible(true);
                dispose();
            } else if ("G".equalsIgnoreCase(role)) {
                new frameGuru().setVisible(true);
                dispose();
            } else if ("S".equalsIgnoreCase(role)) {
                new frameSiswa().setVisible(true);
                dispose();
            } else {
                pengguna.logout();
                JOptionPane.showMessageDialog(this,
                        "Role akun tidak dikenali!",
                        "Login Gagal",
                        JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Maaf username atau password salah",
                    "Login Gagal",
                    JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_bLoginActionPerformed

    private void tPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tPasswordActionPerformed
        // TODO add your handling code here:
        bLogin.doClick();
    }//GEN-LAST:event_tPasswordActionPerformed

    private void tUsernameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tUsernameActionPerformed
        // TODO add your handling code here:
        tPassword.requestFocus();
    }//GEN-LAST:event_tUsernameActionPerformed

    private void lblLupaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblLupaMouseClicked
        // TODO add your handling code here:
        String userInput = tUsername.getText().trim();
        if (userInput.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Masukkan Username  terlebih dahulu sebelum klik Lupa Sandi!",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            tUsername.requestFocus();
            return;
        }
        popUp.LupaPassword dialog = new popUp.LupaPassword(this, true, userInput);
        custom.dialogGelap.tampilkanDialog(this, dialog);
    }//GEN-LAST:event_lblLupaMouseClicked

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
            UIManager.put("Button.arc", 20);
            UIManager.put("Component.arc", 15);
            UIManager.put("TextComponent.arc", 15);
            UIManager.put("Component.borderwidth", 1);
            UIManager.put("Component.borderColor", new Color(0xA0A0A0));
            UIManager.put("PopupMenu.borderCornerRadius", 50);
            UIManager.put("PopupMenu.background", Color.WHITE);
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new frameLogin().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton bLogin;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel lblLupa;
    private javax.swing.JPanel pTengahKiri;
    private javax.swing.JPanel pUtama;
    private javax.swing.JPanel pnlKiri;
    private javax.swing.JPasswordField tPassword;
    private javax.swing.JTextField tUsername;
    // End of variables declaration//GEN-END:variables
}
