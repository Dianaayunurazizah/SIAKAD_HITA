/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package popUp;

import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.ui.FlatLineBorder;
import helper.foto;
import java.awt.Color;
import java.awt.Insets;
import java.io.File;
import javax.swing.Box;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import models.modelGuru;

/**
 *
 * @author ASUS
 */
public class popUpGuru extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(popUpGuru.class.getName());

    private String pathFoto = null;
    private String pathTtd = null;
    private modelGuru guru;

    /**
     * Creates new form popUpGuru
     */
    public popUpGuru(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        radiusPanel();

        setShape(new java.awt.geom.RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 30, 30));

        panelBtn.add(Box.createHorizontalStrut(12), 1);
        panelBtn.add(Box.createHorizontalStrut(12), 3);
    }

    private void radiusPanel() {
        tNIP.putClientProperty("JTextField.placeholderText", "Masukkan NIP / NIY");
        tNamaGuru.putClientProperty("JTextField.placeholderText", "Masukkan Nama Guru");
        tTempatLahir.putClientProperty("JTextField.placeholderText", "Masukkan Tempat Lahir");
        tEmail.putClientProperty("JTextField.placeholderText", "Masukkan Email");
        tNoHP.putClientProperty("JTextField.placeholderText", "Masukkan No HP");

        pLK.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 15));
        pPerempuan.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 15));
        pFoto.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 25));
        pTTD.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 25));

        panelUtama.putClientProperty("FlatLaf.style", "arc: 30");
    }

    public enum Mode {
        TAMBAH, UBAH
    }

    public void setMode(Mode mode) {
        btnSimpan.setVisible(mode == Mode.TAMBAH);
        btnUbah.setVisible(mode == Mode.UBAH);
        lblJudul.setText(mode == Mode.TAMBAH ? "Tambah Data Guru" : "Ubah Data Guru");

        boolean tambah = (mode == mode.TAMBAH);
        cAkunPengguna.setVisible(tambah);
        jLabel20.setVisible(tambah);
    }

    private void unggahFoto() {
        String path = pilihGambar(2 * 1024 * 1024); // maks 2 MB
        if (path != null) {
            pathFoto = path;
            foto.preview(lFoto, pathFoto);
        }
    }

    private void unggahTtd() {
        String path = pilihGambar(1 * 1024 * 1024); // maks 1 MB
        if (path != null) {
            // tanda tangan harus PNG (latar transparan)
            if (!path.toLowerCase().endsWith(".png")) {
                JOptionPane.showMessageDialog(this, "Tanda tangan harus berformat PNG");
                return;
            }
            pathTtd = path;
            foto.preview(lTTD, pathTtd);
        }
    }

    // method bantu di form: buka file chooser, validasi ukuran
    private String pilihGambar(long maxBytes) {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Gambar (JPG, PNG)", "jpg", "jpeg", "png"));

        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        File file = fc.getSelectedFile();
        if (file.length() > maxBytes) {
            JOptionPane.showMessageDialog(this,
                    "Ukuran file maksimal " + (maxBytes / 1024 / 1024) + " MB");
            return null;
        }
        return file.getPath();
    }

    public void setData(modelGuru g) {
        guru = g;

        tID.setText(g.getIdGuru());
        pathFoto = g.getFotoGuru();
        foto.preview(lFoto, pathFoto);

        pathTtd = g.getTtdGuru();
        foto.preview(lTTD, pathTtd);

        tNIP.setText(g.getNipNiy());
        tNamaGuru.setText(g.getNamaGuru());

        if ("L".equals(g.getJenisKelamin())) {
            rbLaki.setSelected(true);
        } else {
            rbPerempuan.setSelected(true);
        }

        tTempatLahir.setText(g.getTmptLahir());
        tTanggalLahir.setDate(g.getTanggalLahir());
        tAlamat.setText(g.getAlamat());
        tNoHP.setText(g.getNoTelepon() == null || g.getNoTelepon().isBlank() ? "-" : g.getNoTelepon());
        tEmail.setText(g.getAlamat() == null || g.getAlamat().isBlank() ? "-" : g.getEmail());
        cStatusGuru.setSelectedItem("A".equals(g.getStatus()) ? "Aktif" : "N".equals(g.getStatus()) ? "Nonaktif" : "Cuti");
    }

    private boolean berhasil = false;

    public boolean isBerhasil() {
        return berhasil;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tPathFoto = new javax.swing.JLabel();
        tTTDPath = new javax.swing.JLabel();
        gJenisKelamin = new javax.swing.ButtonGroup();
        tPathTTD = new javax.swing.JLabel();
        tID = new javax.swing.JLabel();
        panelUtama = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jPanel3 = new javax.swing.JPanel();
        pFoto = new javax.swing.JPanel();
        lFoto = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        btnUnggahFoto = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        pTTD = new javax.swing.JPanel();
        lTTD = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        btnUnggahTTD = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jPanel11 = new javax.swing.JPanel();
        tNIP = new javax.swing.JTextField();
        tNamaGuru = new javax.swing.JTextField();
        jPanel12 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jPanel16 = new javax.swing.JPanel();
        jPanel17 = new javax.swing.JPanel();
        pLK = new javax.swing.JPanel();
        rbLaki = new javax.swing.JRadioButton();
        pPerempuan = new javax.swing.JPanel();
        rbPerempuan = new javax.swing.JRadioButton();
        jPanel18 = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        jPanel19 = new javax.swing.JPanel();
        jPanel20 = new javax.swing.JPanel();
        tTempatLahir = new javax.swing.JTextField();
        tTanggalLahir = new com.toedter.calendar.JDateChooser();
        jPanel21 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jPanel22 = new javax.swing.JPanel();
        jPanel23 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tAlamat = new javax.swing.JTextArea();
        jPanel24 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        jPanel13 = new javax.swing.JPanel();
        tEmail = new javax.swing.JTextField();
        tNoHP = new javax.swing.JTextField();
        jPanel14 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jPanel28 = new javax.swing.JPanel();
        jPanel29 = new javax.swing.JPanel();
        cStatusGuru = new javax.swing.JComboBox<>();
        cAkunPengguna = new javax.swing.JComboBox<>();
        jPanel30 = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        panelBtn = new javax.swing.JPanel();
        btnBatal = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();

        tPathFoto.setText("jLabel1");

        tTTDPath.setText("jLabel1");

        tPathTTD.setText("jLabel1");

        tID.setText("jLabel1");

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setMaximumSize(new java.awt.Dimension(1070, 884));
        setMinimumSize(new java.awt.Dimension(1070, 884));
        setUndecorated(true);
        setPreferredSize(new java.awt.Dimension(1070, 884));

        panelUtama.setBackground(new java.awt.Color(255, 255, 255));
        panelUtama.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 1, 24, 1));
        panelUtama.setMaximumSize(new java.awt.Dimension(1060, 845));
        panelUtama.setMinimumSize(new java.awt.Dimension(1060, 845));
        panelUtama.setPreferredSize(new java.awt.Dimension(1060, 845));
        panelUtama.setLayout(new java.awt.BorderLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(220, 220, 220)));
        jPanel1.setMaximumSize(new java.awt.Dimension(1028, 100));
        jPanel1.setMinimumSize(new java.awt.Dimension(1028, 100));
        jPanel1.setPreferredSize(new java.awt.Dimension(1028, 76));

        lblJudul.setFont(new java.awt.Font("Poppins SemiBold", 0, 28)); // NOI18N
        lblJudul.setText("Tambah Data Guru");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addComponent(lblJudul, javax.swing.GroupLayout.PREFERRED_SIZE, 304, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(715, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(lblJudul, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(41, Short.MAX_VALUE))
        );

        panelUtama.add(jPanel1, java.awt.BorderLayout.PAGE_START);

        jScrollPane1.setBackground(new java.awt.Color(255, 255, 255));
        jScrollPane1.setBorder(null);
        jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane1.setMaximumSize(null);
        jScrollPane1.setMinimumSize(null);
        jScrollPane1.setPreferredSize(new java.awt.Dimension(1054, 1012));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 40, 24, 40));
        jPanel3.setMaximumSize(new java.awt.Dimension(1054, 1012));
        jPanel3.setMinimumSize(new java.awt.Dimension(1054, 655));
        jPanel3.setPreferredSize(new java.awt.Dimension(1054, 1012));

        pFoto.setPreferredSize(new java.awt.Dimension(189, 238));
        pFoto.setLayout(new java.awt.BorderLayout());

        lFoto.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lFotoMouseClicked(evt);
            }
        });
        pFoto.add(lFoto, java.awt.BorderLayout.CENTER);

        jLabel2.setFont(new java.awt.Font("Poppins Medium", 0, 24)); // NOI18N
        jLabel2.setText("Foto & Tanda Tangan");

        btnUnggahFoto.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnUnggahFoto.setForeground(new java.awt.Color(35, 128, 234));
        btnUnggahFoto.setText("Unggah Foto");
        btnUnggahFoto.addActionListener(this::btnUnggahFotoActionPerformed);

        jLabel3.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel3.setText("Foto Guru");
        jLabel3.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel3.setIconTextGap(8);
        jLabel3.setVerticalTextPosition(javax.swing.SwingConstants.TOP);

        jLabel4.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(112, 112, 112));
        jLabel4.setText("JPG atau PNG, maks 2 MB");

        jLabel5.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel5.setText("Tanda Tangan");
        jLabel5.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel5.setIconTextGap(8);
        jLabel5.setVerticalTextPosition(javax.swing.SwingConstants.TOP);

        pTTD.setPreferredSize(new java.awt.Dimension(247, 152));
        pTTD.setLayout(new java.awt.BorderLayout());

        lTTD.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lTTDMouseClicked(evt);
            }
        });
        pTTD.add(lTTD, java.awt.BorderLayout.CENTER);

        jLabel6.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(112, 112, 112));
        jLabel6.setText("PNG latar Transparan, maks 1 MB,");

        btnUnggahTTD.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnUnggahTTD.setForeground(new java.awt.Color(35, 128, 234));
        btnUnggahTTD.setText("Unggah Foto");
        btnUnggahTTD.addActionListener(this::btnUnggahTTDActionPerformed);

        jLabel7.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(112, 112, 112));
        jLabel7.setText("Dipakai di dokumen resmi");

        jLabel8.setFont(new java.awt.Font("Poppins Medium", 0, 24)); // NOI18N
        jLabel8.setText("Data Guru");

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setPreferredSize(new java.awt.Dimension(946, 263));
        jPanel6.setLayout(new java.awt.GridLayout(3, 1, 0, 13));

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));
        jPanel8.setLayout(new java.awt.BorderLayout());

        jPanel11.setBackground(new java.awt.Color(255, 255, 255));
        jPanel11.setMaximumSize(new java.awt.Dimension(958, 51));
        jPanel11.setMinimumSize(new java.awt.Dimension(958, 51));
        jPanel11.setPreferredSize(new java.awt.Dimension(958, 51));
        jPanel11.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        tNIP.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jPanel11.add(tNIP);

        tNamaGuru.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jPanel11.add(tNamaGuru);

        jPanel8.add(jPanel11, java.awt.BorderLayout.SOUTH);

        jPanel12.setBackground(new java.awt.Color(255, 255, 255));
        jPanel12.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        jLabel11.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel11.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel11.setText("NIP / NIY");
        jLabel11.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel11.setIconTextGap(8);
        jLabel11.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel12.add(jLabel11);

        jLabel10.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel10.setText("Nama Guru");
        jLabel10.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel10.setIconTextGap(8);
        jLabel10.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel12.add(jLabel10);

        jPanel8.add(jPanel12, java.awt.BorderLayout.CENTER);

        jPanel6.add(jPanel8);

        jPanel16.setBackground(new java.awt.Color(255, 255, 255));
        jPanel16.setLayout(new java.awt.BorderLayout());

        jPanel17.setBackground(new java.awt.Color(255, 255, 255));
        jPanel17.setMaximumSize(new java.awt.Dimension(958, 51));
        jPanel17.setMinimumSize(new java.awt.Dimension(958, 51));
        jPanel17.setPreferredSize(new java.awt.Dimension(958, 51));
        jPanel17.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        pLK.setBackground(new java.awt.Color(255, 255, 255));
        pLK.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 8, 1, 1));
        pLK.setLayout(new java.awt.BorderLayout());

        gJenisKelamin.add(rbLaki);
        rbLaki.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        rbLaki.setText("Laki - Laki");
        rbLaki.setIconTextGap(8);
        pLK.add(rbLaki, java.awt.BorderLayout.CENTER);

        jPanel17.add(pLK);

        pPerempuan.setBackground(new java.awt.Color(255, 255, 255));
        pPerempuan.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 8, 1, 1));
        pPerempuan.setLayout(new java.awt.BorderLayout());

        gJenisKelamin.add(rbPerempuan);
        rbPerempuan.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        rbPerempuan.setText("Perempuan");
        rbPerempuan.setIconTextGap(8);
        pPerempuan.add(rbPerempuan, java.awt.BorderLayout.CENTER);

        jPanel17.add(pPerempuan);

        jPanel16.add(jPanel17, java.awt.BorderLayout.SOUTH);

        jPanel18.setBackground(new java.awt.Color(255, 255, 255));
        jPanel18.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        jLabel13.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel13.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel13.setText("Jenis Kelamin");
        jLabel13.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel13.setIconTextGap(8);
        jLabel13.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel18.add(jLabel13);

        jPanel16.add(jPanel18, java.awt.BorderLayout.CENTER);

        jPanel6.add(jPanel16);

        jPanel19.setBackground(new java.awt.Color(255, 255, 255));
        jPanel19.setLayout(new java.awt.BorderLayout());

        jPanel20.setBackground(new java.awt.Color(255, 255, 255));
        jPanel20.setMaximumSize(new java.awt.Dimension(958, 51));
        jPanel20.setMinimumSize(new java.awt.Dimension(958, 51));
        jPanel20.setPreferredSize(new java.awt.Dimension(958, 51));
        jPanel20.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        tTempatLahir.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jPanel20.add(tTempatLahir);

        tTanggalLahir.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jPanel20.add(tTanggalLahir);

        jPanel19.add(jPanel20, java.awt.BorderLayout.SOUTH);

        jPanel21.setBackground(new java.awt.Color(255, 255, 255));
        jPanel21.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        jLabel15.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel15.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel15.setText("Tempat Lahir");
        jLabel15.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel15.setIconTextGap(8);
        jLabel15.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel21.add(jLabel15);

        jLabel16.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel16.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel16.setText("Tanggal Lahir");
        jLabel16.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel16.setIconTextGap(8);
        jLabel16.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel21.add(jLabel16);

        jPanel19.add(jPanel21, java.awt.BorderLayout.CENTER);

        jPanel6.add(jPanel19);

        jPanel22.setBackground(new java.awt.Color(255, 255, 255));
        jPanel22.setLayout(new java.awt.BorderLayout());

        jPanel23.setBackground(new java.awt.Color(255, 255, 255));
        jPanel23.setMaximumSize(new java.awt.Dimension(958, 104));
        jPanel23.setMinimumSize(new java.awt.Dimension(958, 100));
        jPanel23.setPreferredSize(new java.awt.Dimension(958, 100));
        jPanel23.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        jScrollPane2.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane2.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N

        tAlamat.setColumns(20);
        tAlamat.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        tAlamat.setRows(5);
        jScrollPane2.setViewportView(tAlamat);

        jPanel23.add(jScrollPane2);

        jPanel22.add(jPanel23, java.awt.BorderLayout.SOUTH);

        jPanel24.setBackground(new java.awt.Color(255, 255, 255));
        jPanel24.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        jLabel17.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel17.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel17.setText("Alamat");
        jLabel17.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel17.setIconTextGap(8);
        jLabel17.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel24.add(jLabel17);

        jPanel22.add(jPanel24, java.awt.BorderLayout.CENTER);

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setMaximumSize(new java.awt.Dimension(946, 171));
        jPanel7.setMinimumSize(new java.awt.Dimension(946, 171));
        jPanel7.setPreferredSize(new java.awt.Dimension(946, 171));
        jPanel7.setLayout(new java.awt.GridLayout(2, 1, 0, 13));

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setLayout(new java.awt.BorderLayout());

        jPanel13.setBackground(new java.awt.Color(255, 255, 255));
        jPanel13.setMaximumSize(new java.awt.Dimension(958, 51));
        jPanel13.setMinimumSize(new java.awt.Dimension(958, 51));
        jPanel13.setPreferredSize(new java.awt.Dimension(958, 51));
        jPanel13.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        tEmail.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jPanel13.add(tEmail);

        tNoHP.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jPanel13.add(tNoHP);

        jPanel9.add(jPanel13, java.awt.BorderLayout.SOUTH);

        jPanel14.setBackground(new java.awt.Color(255, 255, 255));
        jPanel14.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        jLabel12.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel12.setText("Email");
        jLabel12.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel12.setIconTextGap(8);
        jLabel12.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel14.add(jLabel12);

        jLabel14.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel14.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel14.setText("No. HP");
        jLabel14.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel14.setIconTextGap(8);
        jLabel14.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel14.add(jLabel14);

        jPanel9.add(jPanel14, java.awt.BorderLayout.CENTER);

        jPanel7.add(jPanel9);

        jPanel28.setBackground(new java.awt.Color(255, 255, 255));
        jPanel28.setLayout(new java.awt.BorderLayout());

        jPanel29.setBackground(new java.awt.Color(255, 255, 255));
        jPanel29.setMaximumSize(new java.awt.Dimension(958, 51));
        jPanel29.setMinimumSize(new java.awt.Dimension(958, 51));
        jPanel29.setPreferredSize(new java.awt.Dimension(958, 51));
        jPanel29.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        cStatusGuru.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cStatusGuru.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Aktif", "Nonaktif", "Cuti" }));
        jPanel29.add(cStatusGuru);

        cAkunPengguna.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cAkunPengguna.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Aktif", "Nonaktif", "Tidak Dibuat" }));
        jPanel29.add(cAkunPengguna);

        jPanel28.add(jPanel29, java.awt.BorderLayout.SOUTH);

        jPanel30.setBackground(new java.awt.Color(255, 255, 255));
        jPanel30.setLayout(new java.awt.GridLayout(1, 2, 24, 0));

        jLabel19.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel19.setIcon(new javax.swing.ImageIcon(getClass().getResource("/iconPanel/bintang.png"))); // NOI18N
        jLabel19.setText("Status Guru");
        jLabel19.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel19.setIconTextGap(8);
        jLabel19.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel30.add(jLabel19);

        jLabel20.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        jLabel20.setText("Akun Pengguna");
        jLabel20.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        jLabel20.setIconTextGap(8);
        jLabel20.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel30.add(jLabel20);

        jPanel28.add(jPanel30, java.awt.BorderLayout.CENTER);

        jPanel7.add(jPanel28);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jLabel8)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(jPanel6, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel3Layout.createSequentialGroup()
                            .addComponent(pFoto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(btnUnggahFoto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGap(27, 27, 27)
                            .addComponent(pTTD, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(btnUnggahTTD, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel6)
                                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addComponent(jLabel7)))
                        .addComponent(jPanel7, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jPanel22, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 304, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(16, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(pFoto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnUnggahFoto, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                            .addGap(18, 18, 18)
                            .addComponent(jLabel5)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnUnggahTTD, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(pTTD, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(27, 27, 27)
                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, 263, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel22, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, 171, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jScrollPane1.setViewportView(jPanel3);

        panelUtama.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(220, 220, 220)));
        jPanel2.setMaximumSize(new java.awt.Dimension(1028, 90));
        jPanel2.setMinimumSize(new java.awt.Dimension(1028, 90));
        jPanel2.setPreferredSize(new java.awt.Dimension(1028, 66));

        panelBtn.setBackground(new java.awt.Color(255, 255, 255));
        panelBtn.setLayout(new javax.swing.BoxLayout(panelBtn, javax.swing.BoxLayout.LINE_AXIS));

        btnBatal.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnBatal.setText("Batal");
        btnBatal.setMaximumSize(new java.awt.Dimension(138, 44));
        btnBatal.setMinimumSize(new java.awt.Dimension(138, 44));
        btnBatal.setPreferredSize(new java.awt.Dimension(138, 44));
        btnBatal.addActionListener(this::btnBatalActionPerformed);
        panelBtn.add(btnBatal);

        btnSimpan.setBackground(new java.awt.Color(35, 128, 234));
        btnSimpan.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setText("Simpan");
        btnSimpan.setMaximumSize(new java.awt.Dimension(138, 44));
        btnSimpan.setMinimumSize(new java.awt.Dimension(138, 44));
        btnSimpan.setPreferredSize(new java.awt.Dimension(138, 44));
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);
        panelBtn.add(btnSimpan);

        btnUbah.setBackground(new java.awt.Color(35, 128, 234));
        btnUbah.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnUbah.setForeground(new java.awt.Color(255, 255, 255));
        btnUbah.setText("Ubah");
        btnUbah.setMaximumSize(new java.awt.Dimension(138, 44));
        btnUbah.setMinimumSize(new java.awt.Dimension(138, 44));
        btnUbah.setPreferredSize(new java.awt.Dimension(138, 44));
        btnUbah.addActionListener(this::btnUbahActionPerformed);
        panelBtn.add(btnUbah);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(586, Short.MAX_VALUE)
                .addComponent(panelBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 438, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(panelBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(29, Short.MAX_VALUE))
        );

        panelUtama.add(jPanel2, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(panelUtama, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_btnBatalActionPerformed

    private void lFotoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lFotoMouseClicked
        // TODO add your handling code here:
        unggahFoto();
    }//GEN-LAST:event_lFotoMouseClicked

    private void lTTDMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lTTDMouseClicked
        // TODO add your handling code here:
        unggahTtd();
    }//GEN-LAST:event_lTTDMouseClicked

    private void btnUnggahFotoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUnggahFotoActionPerformed
        // TODO add your handling code here:
        unggahFoto();
    }//GEN-LAST:event_btnUnggahFotoActionPerformed

    private void btnUnggahTTDActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUnggahTTDActionPerformed
        // TODO add your handling code here:
        unggahTtd();
    }//GEN-LAST:event_btnUnggahTTDActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        // TODO add your handling code here:  
        if (tNIP.getText().trim().isEmpty() || tNamaGuru.getText().trim().isEmpty()
                || tTanggalLahir.getDate() == null) {
            JOptionPane.showMessageDialog(this, "NIP/NIY, Nama, dan Tanggal Lahir wajib diisi");
            return;
        }

        //foto dan tanda tangan wajib diisi
        if (pathFoto == null || pathTtd == null) {
            JOptionPane.showMessageDialog(this, "Foto dam tanda tangan wajib diisi !");
            return;
        }

        String fotoTersimpan = null;
        String ttdTersimpan = null;

        try {
            fotoTersimpan = foto.salin(pathFoto, "foto/guru", "foto");
            ttdTersimpan = foto.salin(pathTtd, "foto/ttd", "ttd");

            modelGuru guru = new modelGuru();
            guru.setIdGuru();
            guru.setNipNiy(tNIP.getText().trim());
            guru.setNamaGuru(tNamaGuru.getText().trim());
            guru.setJenisKelamin(rbLaki.isSelected() ? "L" : "P");
            guru.setTmptLahir(tTempatLahir.getText().trim());
            guru.setTanggalLahir(tTanggalLahir.getDate());
            guru.setAlamat(tAlamat.getText().trim());
            guru.setNoTelepon(tNoHP.getText().trim());
            guru.setEmail(tEmail.getText().trim());
            guru.setFotoGuru(fotoTersimpan);
            guru.setTtdGuru(ttdTersimpan);

            //Status guru
            String statusGuru = cStatusGuru.getSelectedItem().toString();
            String st;
            switch (statusGuru) {
                case "Aktif":
                    st = "A";
                    break;
                case "Nonaktif":
                    st = "N";
                    break;
                case "Cuti":
                    st = "C";
                    break;
                default:
                    st = null;
                    break;
            }
            guru.setStatus(st);

            // akun pengguna: A, N atau null(tidak dibuat)
            String akun = cAkunPengguna.getSelectedItem().toString();
            String opsiAkun = null;
            if (akun.equals("Aktif")) {
                opsiAkun = "A";
            } else if (akun.equals("Nonaktif")) {
                opsiAkun = "N";
            }
            guru.setOpsiAkun(opsiAkun);

            boolean simpan = guru.tambahGuru();
            if (simpan == true) {
                JOptionPane.showMessageDialog(null, "Data Berhasil Disimpan");
                dispose();
            } else {
                JOptionPane.showMessageDialog(null, "Data Gagal Disimpan");
                foto.hapus(fotoTersimpan);
                foto.hapus(ttdTersimpan);
            }

        } catch (Exception e) {
            foto.hapus(fotoTersimpan);  //bersihkan path jika salah satu gagal
            foto.hapus(ttdTersimpan);
            JOptionPane.showMessageDialog(this, "Gagal upload file: " + e.getMessage());
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahActionPerformed
        // TODO add your handling code here:
        if (tNIP.getText().trim().isEmpty() || tNamaGuru.getText().trim().isEmpty()
                || tTanggalLahir.getDate() == null) {
            JOptionPane.showMessageDialog(this, "NIP/NIY, Nama, dan Tanggal Lahir wajib diisi");
            return;
        }

        String fotoLama = guru.getFotoGuru();
        String ttdLama = guru.getTtdGuru();

        boolean fotoBaru = pathFoto != null && !pathFoto.equals(fotoLama);
        boolean ttdBaru = pathTtd != null && !pathTtd.equals(ttdLama);

        String fotoSalinan = null;
        String ttdSalinan = null;

        try {
            if (fotoBaru) {
                fotoSalinan = foto.salin(pathFoto, "foto/guru", "foto");
            }
            if (ttdBaru) {
                ttdSalinan = foto.salin(pathTtd, "foto/ttd", "ttd");
            }

            tID.getText();
            guru.setNipNiy(tNIP.getText().trim());
            guru.setNamaGuru(tNamaGuru.getText().trim());
            guru.setJenisKelamin(rbLaki.isSelected() ? "L" : "P");
            guru.setTmptLahir(tTempatLahir.getText().trim());
            guru.setTanggalLahir(tTanggalLahir.getDate());
            guru.setAlamat(tAlamat.getText().trim());
            guru.setNoTelepon(tNoHP.getText().trim());
            guru.setEmail(tEmail.getText().trim());
            guru.setFotoGuru(fotoBaru ? fotoSalinan : fotoLama);
            guru.setTtdGuru(ttdBaru ? ttdSalinan : ttdLama);

            //Status guru
            String statusGuru = cStatusGuru.getSelectedItem().toString();
            String st;
            switch (statusGuru) {
                case "Aktif":
                    st = "A";
                    break;
                case "Nonaktif":
                    st = "N";
                    break;
                case "Cuti":
                    st = "C";
                    break;
                default:
                    st = null;
                    break;
            }
            guru.setStatus(st);

            boolean simpan = guru.ubahGuru();
            if (simpan == true) {
                if (fotoBaru && fotoLama != null && fotoLama.startsWith("foto")) {
                    foto.hapus(fotoLama);
                }
                if (ttdBaru && ttdLama != null && ttdLama.startsWith("foto")) {
                    foto.hapus(ttdLama);
                }
                JOptionPane.showMessageDialog(this, "Data berhasil diubah");
                berhasil = true;
                dispose();
            } else {
                // update gagal: buang salinan baru dan kembalikan path lama
                if (fotoSalinan != null) {
                    foto.hapus(fotoSalinan);
                }
                if (ttdSalinan != null) {
                    foto.hapus(ttdSalinan);
                }
                guru.setFotoGuru(fotoLama);
                guru.setTtdGuru(ttdLama);
                JOptionPane.showMessageDialog(this, "Data gagal diubah");
                dispose();
            }
        } catch (Exception e) {
            if (fotoSalinan != null) {
                foto.hapus(fotoSalinan);
            }
            if (ttdSalinan != null) {
                foto.hapus(ttdSalinan);
            }
            guru.setFotoGuru(fotoLama);
            guru.setTtdGuru(ttdLama);
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + e.getMessage());
            dispose();
        }
    }//GEN-LAST:event_btnUbahActionPerformed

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
        } catch (UnsupportedLookAndFeelException e) {
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                popUpGuru dialog = new popUpGuru(new javax.swing.JFrame(), true);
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
    private javax.swing.JButton btnUbah;
    private javax.swing.JButton btnUnggahFoto;
    private javax.swing.JButton btnUnggahTTD;
    private javax.swing.JComboBox<String> cAkunPengguna;
    private javax.swing.JComboBox<String> cStatusGuru;
    private javax.swing.ButtonGroup gJenisKelamin;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel21;
    private javax.swing.JPanel jPanel22;
    private javax.swing.JPanel jPanel23;
    private javax.swing.JPanel jPanel24;
    private javax.swing.JPanel jPanel28;
    private javax.swing.JPanel jPanel29;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel30;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lFoto;
    private javax.swing.JLabel lTTD;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JPanel pFoto;
    private javax.swing.JPanel pLK;
    private javax.swing.JPanel pPerempuan;
    private javax.swing.JPanel pTTD;
    private javax.swing.JPanel panelBtn;
    private javax.swing.JPanel panelUtama;
    private javax.swing.JRadioButton rbLaki;
    private javax.swing.JRadioButton rbPerempuan;
    private javax.swing.JTextArea tAlamat;
    private javax.swing.JTextField tEmail;
    private javax.swing.JLabel tID;
    private javax.swing.JTextField tNIP;
    private javax.swing.JTextField tNamaGuru;
    private javax.swing.JTextField tNoHP;
    private javax.swing.JLabel tPathFoto;
    private javax.swing.JLabel tPathTTD;
    private javax.swing.JLabel tTTDPath;
    private com.toedter.calendar.JDateChooser tTanggalLahir;
    private javax.swing.JTextField tTempatLahir;
    // End of variables declaration//GEN-END:variables
}
