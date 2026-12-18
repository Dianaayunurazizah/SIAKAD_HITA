/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package panelAbsensi;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatLineBorder;
import custom.dialogGelap;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import models.modelAbsPagi;
import popUp.popUpAbsensiManual;
import renderer.aksiRenderer;
import renderer.headerRenderer;
import renderer.statusAbsensiRenderer;
import renderer.teksRenderer;
import java.time.LocalDate;
import models.modelHariLibur;

/**
 *
 * @author ASUS
 */
public class panelAbsensiQR extends javax.swing.JPanel {

    private List<modelAbsPagi> daftarAbsensi = new ArrayList<>();
    private final StringBuilder bufferScan = new StringBuilder();
    private long waktuKetikTerakhir = 0;
    private Timer timerNotif;
    /**
     * Creates new form panelKenaikan
     */
    public panelAbsensiQR() {
        initComponents();
        panelNotif.setVisible(false);

        iconPanel();
        radiusPanel();
        aturTanggal();
        loadKelas();
        pasangListenerFilter();
        loadTabel();
        pasangKlikAksi();
        pasangListenerScanner();
    }

    public void iconPanel() {
        tTanggal.setIcon(new FlatSVGIcon("iconPanel/icon_Tanggal.svg", 18, 18));
        lblIconKamera.setIcon(new FlatSVGIcon("iconPanel/icon_bullet.svg", 20, 20));
        lblCentang.setIcon(new FlatSVGIcon("iconPanel/icon_centang.svg", 35, 35));
        iconCari.setIcon(new FlatSVGIcon("iconPanel/icon_cari.svg", 28, 28));
        lblIcon.setIcon(new FlatSVGIcon("iconPanel/icon_informasi.svg", 30, 30));

        tCari.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 10));
        tCari.setOpaque(false);
        tCari.putClientProperty("JTextField.placeholderText", "Cari nama");

        pCari.setBackground(Color.WHITE);
        pCari.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 20));
    }

    public void radiusPanel() {
        panelHeaderQR.putClientProperty("FlatLaf.style", "arc: 20");
        pCari.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 15));
        panelUtama.putClientProperty("FlatLaf.style", "arc: 20");
        panelNotif.putClientProperty("FlatLaf.style", "arc: 20");
        panelSiap.putClientProperty("FlatLaf.style", "arc: 20");
    }

    private void aturTanggal() {
        tTanggal.setBorder(new FlatLineBorder(
                new java.awt.Insets(0, 12, 0, 8),
                new java.awt.Color(0xA0A0A0), 1, 20));
        javax.swing.JComponent editor = (javax.swing.JComponent) tTanggal.getDateEditor().getUiComponent();
        editor.setOpaque(false);
        editor.setBorder(null);
        tTanggal.getCalendarButton().setBorder(null);
        tTanggal.getCalendarButton().setContentAreaFilled(false);
        tTanggal.getCalendarButton().setOpaque(false);
    }

    private void loadKelas() {
        cStatus1.removeAllItems();
        cStatus1.addItem("Semua kelas");
        for (String namaKelas : new modelAbsPagi().daftarNamaKelas()) {
            cStatus1.addItem(namaKelas);
        }
    }

    private void pasangListenerFilter() {
        tCari.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                loadTabel();
            }
        });

        tTanggal.addPropertyChangeListener("date", evt -> loadTabel());
        cStatus1.addActionListener(e -> loadTabel());
    }

    private void pasangListenerScanner() {
        KeyEventDispatcher dispatcher = e -> {
            // Hanya proses jika panelAbsensiQR sedang tampil dan tidak ada popup modal terbuka
            if (!isShowing() || e.getID() != KeyEvent.KEY_TYPED) {
                return false;
            }
            java.awt.Window activeWindow = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
            if (activeWindow instanceof javax.swing.JDialog) {
                return false;
            }
            // Abaikan jika user sedang mengetik di kotak pencarian
            if (tCari.hasFocus()) {
                return false;
            }

            char ch = e.getKeyChar();
            long sekarang = System.currentTimeMillis();

            // Jika jeda antar karakter > 150ms, reset buffer (menghindari ketikan keyboard acak)
            if (sekarang - waktuKetikTerakhir > 150) {
                bufferScan.setLength(0);
            }
            waktuKetikTerakhir = sekarang;

            if (ch == '\n' || ch == '\r') {
                String hasilScan = bufferScan.toString().trim();
                bufferScan.setLength(0);
                if (!hasilScan.isEmpty()) {
                    prosesScanQR(hasilScan);
                }
                return true;
            } else if (!Character.isISOControl(ch)) {
                bufferScan.append(ch);
            }
            return false;
        };

        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(dispatcher);
    }
    
    private void prosesScanQR(String idSiswaScan) {
        modelAbsPagi dao = new modelAbsPagi();
        modelAbsPagi siswa = dao.cariSiswaById(idSiswaScan);

        if (siswa == null) {
            tampilkanNotif(
                    new Color(0xFEE2E2),
                    new Color(0xDC2626),
                    "QR tidak valid",
                    "Data siswa dengan ID \"" + idSiswaScan + "\" tidak ditemukan"
            );
            return;
        }
        Date sekarang = new Date();
        String tglSql = new SimpleDateFormat("yyyy-MM-dd").format(sekarang);
        String jamSql = new SimpleDateFormat("HH:mm:ss").format(sekarang);
        String jamTampil = new SimpleDateFormat("HH:mm").format(sekarang);
        String kelasTampil = siswa.getNamaKelas() != null ? siswa.getNamaKelas() : "-";

        // Cek hari libur sebelum menyimpan
        String alasanLibur = modelHariLibur.alasan(LocalDate.parse(tglSql), siswa.getTingkat());
        if (alasanLibur != null) {
            tampilkanNotif(
                    new Color(0xFEE2E2),
                    new Color(0xDC2626),
                    "Hari libur: " + alasanLibur,
                    "Absensi tidak dapat dicatat untuk " + siswa.getNamaSiswa() + " / " + kelasTampil
            );
            return;
        }

        modelAbsPagi abs = new modelAbsPagi();
        abs.setIdAbsensiPagi();
        abs.setIdSiswa(siswa.getIdSiswa());
        abs.setTanggal(tglSql);
        abs.setJamAbsensi(jamSql);
        abs.setStatus("H");
        abs.setMetode("QR");
        abs.setKeterangan(null);

        if (abs.sudahAbsenHariIni()) {
            tampilkanNotif(
                    new Color(0xFEF3C7),
                    new Color(0xB45309),
                    "Sudah absen",
                    siswa.getNamaSiswa() + " / " + kelasTampil + " sudah melakukan absensi hari ini"
            );
            return;
        }

        if (abs.tambah()) {
            tampilkanNotif(
                    new Color(0xE9F7EF),
                    new Color(0x247443),
                    "Berhasil dicatat",
                    siswa.getNamaSiswa() + " / " + kelasTampil + " / " + jamTampil + " / Hadir"
            );
            loadTabel();
        } else {
            String pesan = abs.getPesanError() != null
                    ? abs.getPesanError()
                    : "Terjadi kesalahan saat menyimpan absensi " + siswa.getNamaSiswa();
            tampilkanNotif(
                    new Color(0xFEE2E2),
                    new Color(0xDC2626),
                    "Gagal mencatat",
                    pesan
            );
        }
    }
    
    private void tampilkanNotif(Color latar, Color warnaTeks, String judul, String detail) {
        panelNotif.setBackground(latar);
        jLabel2.setForeground(warnaTeks);
        jLabel3.setForeground(warnaTeks);
        jLabel2.setText(judul);
        jLabel3.setText(detail);
        panelNotif.setVisible(true);

        if (timerNotif != null && timerNotif.isRunning()) {
            timerNotif.stop();
        }
        timerNotif = new Timer(4000, e -> panelNotif.setVisible(false));
        timerNotif.setRepeats(false);
        timerNotif.start();
    }
    
    public void loadTabel() {
        DefaultTableModel tabel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabel.addColumn("No");
        tabel.addColumn("Tanggal");
        tabel.addColumn("Nama Siswa");
        tabel.addColumn("Kelas");
        tabel.addColumn("Jam Absen");
        tabel.addColumn("Status");
        tabel.addColumn("Aksi");

        String kata = tCari.getText().trim();
        Date tglFilter = tTanggal.getDate();
        String kelasFilter = cStatus1.getSelectedItem() != null
                ? cStatus1.getSelectedItem().toString().trim()
                : "Semua kelas";

        daftarAbsensi = new modelAbsPagi().tampilFilter(kata, tglFilter, kelasFilter);

        int no = 1;
        for (modelAbsPagi m : daftarAbsensi) {
            tabel.addRow(new Object[]{
                no++,
                m.getTanggal(),
                m.getNamaSiswa(),
                m.getNamaKelas() != null ? m.getNamaKelas() : "-",
                m.getJamAbsensi(),
                konversiStatus(m.getStatus()),
                ""
            });
        }

        tQR.setModel(tabel);
        setupTabel();
    }

    private String konversiStatus(String kode) {
        if (kode == null) {
            return "-";
        }
        switch (kode.toUpperCase()) {
            case "H":
                return "Hadir";
            case "S":
                return "Sakit";
            case "I":
                return "Izin";
            case "A":
                return "Alpa";
            default:
                return kode;
        }
    }

    private void setupTabel() {
        TableColumnModel kolom = tQR.getColumnModel();
        tQR.setSelectionBackground(new java.awt.Color(234, 242, 254));
        tQR.setFont(new Font("Poppins", Font.PLAIN, 16));

        int[] lebar = {55, 130, 280, 110, 130, 120, 100};
        for (int i = 0; i < lebar.length; i++) {
            kolom.getColumn(i).setPreferredWidth(lebar[i]);
            kolom.getColumn(i).setResizable(false);
        }

        for (int i : new int[]{0, 5, 6}) {
            kolom.getColumn(i).setMinWidth(lebar[i]);
            kolom.getColumn(i).setMaxWidth(lebar[i]);
        }

        teksRenderer teks = new teksRenderer();
        for (int i : new int[]{0, 1, 2, 3, 4}) {
            kolom.getColumn(i).setCellRenderer(teks);
        }
        kolom.getColumn(5).setCellRenderer(new statusAbsensiRenderer());

        aksiRenderer aksi = new aksiRenderer(
                FlowLayout.LEFT, "iconPanel/icon_Pensil.svg", "iconPanel/icon_hapus.svg");
        kolom.getColumn(6).setCellRenderer(aksi);

        tQR.getTableHeader().setDefaultRenderer(new headerRenderer(-1));
        tQR.getTableHeader().setReorderingAllowed(false);
        tQR.getTableHeader().setResizingAllowed(false);
    }

    private void pasangKlikAksi() {
        tQR.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int baris = tQR.rowAtPoint(e.getPoint());
                int kolom = tQR.columnAtPoint(e.getPoint());
                if (baris < 0 || baris >= daftarAbsensi.size() || kolom != 6) {
                    return;
                }

                int x = e.getX() - tQR.getCellRect(baris, kolom, false).x;
                String id = daftarAbsensi.get(baris).getIdAbsensiPagi();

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
            modelAbsPagi m = new modelAbsPagi(id, null, null, null, null, null, null, null, null, null);
            if (m.hapus()) {
                JOptionPane.showMessageDialog(this, "Data Berhasil Dihapus");
                loadTabel();
            } else {
                JOptionPane.showMessageDialog(this, "Data Gagal Dihapus");
            }
        }
    }

    private void ubahData(String id) {
        for (modelAbsPagi m : new modelAbsPagi().tampilSemua()) {
            if (m.getIdAbsensiPagi().equals(id)) {
                java.awt.Frame parent = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
                popUpAbsensiManual dialog = new popUpAbsensiManual(parent, true);
                dialog.setMode(popUpAbsensiManual.Mode.UBAH);
                dialog.setData(m);
                dialogGelap.tampilkanDialog(this, dialog);
                if (dialog.isBerhasil()) {
                    loadTabel();
                }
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

        jPanel3 = new javax.swing.JPanel();
        panelHeaderQR = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        panelNotif = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        lblCentang = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        panelSiap = new javax.swing.JPanel();
        lblIconKamera = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        lblIcon = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        panelUtama = new javax.swing.JPanel();
        panel = new javax.swing.JPanel();
        jPanel33 = new javax.swing.JPanel();
        pHeader = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        pCari = new javax.swing.JPanel();
        iconCari = new javax.swing.JLabel();
        tCari = new javax.swing.JTextField();
        jPanel11 = new javax.swing.JPanel();
        tTanggal = new com.toedter.calendar.JDateChooser();
        cStatus1 = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        tQR = new javax.swing.JTable();

        setLayout(new java.awt.BorderLayout());

        panelHeaderQR.setBackground(new java.awt.Color(255, 255, 255));
        panelHeaderQR.setPreferredSize(new java.awt.Dimension(1035, 180));
        panelHeaderQR.setLayout(new java.awt.BorderLayout());

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setPreferredSize(new java.awt.Dimension(1065, 50));
        jPanel5.setLayout(new java.awt.BorderLayout(10, 0));

        panelNotif.setBackground(new java.awt.Color(233, 247, 239));
        panelNotif.setMaximumSize(new java.awt.Dimension(0, 0));
        panelNotif.setPreferredSize(new java.awt.Dimension(775, 50));

        jLabel2.setFont(new java.awt.Font("Poppins SemiBold", 0, 24)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(36, 116, 67));
        jLabel2.setText("Berhasil dicatat");
        jLabel2.setPreferredSize(new java.awt.Dimension(192, 36));

        jLabel3.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(36, 116, 67));
        jLabel3.setText("M. Abdul Rohman H / VII E / 07:12 /Hadir");

        lblCentang.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCentang.setPreferredSize(new java.awt.Dimension(40, 40));

        javax.swing.GroupLayout panelNotifLayout = new javax.swing.GroupLayout(panelNotif);
        panelNotif.setLayout(panelNotifLayout);
        panelNotifLayout.setHorizontalGroup(
            panelNotifLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelNotifLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblCentang, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelNotifLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, 695, Short.MAX_VALUE))
                .addContainerGap(20, Short.MAX_VALUE))
        );
        panelNotifLayout.setVerticalGroup(
            panelNotifLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelNotifLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelNotifLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblCentang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panelNotifLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel3)))
                .addGap(11, 11, 11))
        );

        jPanel5.add(panelNotif, java.awt.BorderLayout.CENTER);

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setMaximumSize(new java.awt.Dimension(0, 0));
        jPanel9.setPreferredSize(new java.awt.Dimension(290, 50));

        panelSiap.setBackground(new java.awt.Color(233, 247, 239));
        panelSiap.setPreferredSize(new java.awt.Dimension(265, 50));

        lblIconKamera.setPreferredSize(new java.awt.Dimension(30, 30));

        jLabel6.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(36, 116, 67));
        jLabel6.setText("Scanner Siap");

        javax.swing.GroupLayout panelSiapLayout = new javax.swing.GroupLayout(panelSiap);
        panelSiap.setLayout(panelSiapLayout);
        panelSiapLayout.setHorizontalGroup(
            panelSiapLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 265, Short.MAX_VALUE)
            .addGroup(panelSiapLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(panelSiapLayout.createSequentialGroup()
                    .addGap(11, 11, 11)
                    .addComponent(lblIconKamera, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(jLabel6)
                    .addContainerGap(127, Short.MAX_VALUE)))
        );
        panelSiapLayout.setVerticalGroup(
            panelSiapLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 50, Short.MAX_VALUE)
            .addGroup(panelSiapLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(panelSiapLayout.createSequentialGroup()
                    .addGap(10, 10, 10)
                    .addGroup(panelSiapLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(lblIconKamera, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addContainerGap(10, Short.MAX_VALUE)))
        );

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(panelSiap, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel9Layout.createSequentialGroup()
                .addContainerGap(11, Short.MAX_VALUE)
                .addComponent(panelSiap, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jPanel5.add(jPanel9, java.awt.BorderLayout.EAST);

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setPreferredSize(new java.awt.Dimension(1089, 35));

        lblIcon.setPreferredSize(new java.awt.Dimension(35, 35));

        jLabel1.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel1.setText("Hasil Scan akan diproses otomatis");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addComponent(lblIcon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jLabel1)
                .addContainerGap(816, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblIcon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jPanel5.add(jPanel6, java.awt.BorderLayout.SOUTH);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, 1087, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0))
        );

        panelHeaderQR.add(jPanel4, java.awt.BorderLayout.CENTER);

        panelUtama.setBackground(new java.awt.Color(255, 255, 255));
        panelUtama.setLayout(new java.awt.BorderLayout());

        panel.setBackground(new java.awt.Color(255, 255, 255));
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        panel.setOpaque(false);
        panel.setLayout(new java.awt.BorderLayout());

        jPanel33.setBackground(new java.awt.Color(255, 255, 255));
        jPanel33.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 20, 0));
        jPanel33.setPreferredSize(new java.awt.Dimension(434, 75));
        jPanel33.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        pHeader.setBackground(new java.awt.Color(255, 255, 255));

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setPreferredSize(new java.awt.Dimension(1065, 65));
        jPanel10.setLayout(new javax.swing.BoxLayout(jPanel10, javax.swing.BoxLayout.LINE_AXIS));

        pCari.setBackground(new java.awt.Color(255, 255, 255));
        pCari.setPreferredSize(new java.awt.Dimension(356, 49));

        iconCari.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        iconCari.setMaximumSize(new java.awt.Dimension(44, 37));
        iconCari.setMinimumSize(new java.awt.Dimension(37, 37));
        iconCari.setPreferredSize(new java.awt.Dimension(44, 49));

        tCari.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        tCari.setBorder(null);
        tCari.setMaximumSize(new java.awt.Dimension(0, 0));
        tCari.setMinimumSize(new java.awt.Dimension(0, 0));
        tCari.setPreferredSize(new java.awt.Dimension(300, 49));
        tCari.addActionListener(this::tCariActionPerformed);

        javax.swing.GroupLayout pCariLayout = new javax.swing.GroupLayout(pCari);
        pCari.setLayout(pCariLayout);
        pCariLayout.setHorizontalGroup(
            pCariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pCariLayout.createSequentialGroup()
                .addComponent(iconCari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(tCari, javax.swing.GroupLayout.DEFAULT_SIZE, 483, Short.MAX_VALUE)
                .addGap(0, 0, 0))
        );
        pCariLayout.setVerticalGroup(
            pCariLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tCari, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(iconCari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        jPanel10.add(pCari);

        jPanel11.setBackground(new java.awt.Color(255, 255, 255));
        jPanel11.setPreferredSize(new java.awt.Dimension(365, 49));

        tTanggal.setBackground(new java.awt.Color(255, 255, 255));
        tTanggal.setForeground(new java.awt.Color(141, 143, 155));
        tTanggal.setDateFormatString("dd/MM/yyyy");
        tTanggal.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        tTanggal.setOpaque(false);
        tTanggal.setPreferredSize(new java.awt.Dimension(160, 49));

        cStatus1.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cStatus1.setForeground(new java.awt.Color(141, 143, 155));
        cStatus1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua kelas" }));
        cStatus1.setPreferredSize(new java.awt.Dimension(160, 49));

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(tTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(cStatus1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(197, Short.MAX_VALUE))
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(cStatus1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(tTanggal, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        jPanel10.add(jPanel11);

        javax.swing.GroupLayout pHeaderLayout = new javax.swing.GroupLayout(pHeader);
        pHeader.setLayout(pHeaderLayout);
        pHeaderLayout.setHorizontalGroup(
            pHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pHeaderLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        pHeaderLayout.setVerticalGroup(
            pHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pHeaderLayout.createSequentialGroup()
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 12, Short.MAX_VALUE))
        );

        jPanel33.add(pHeader);

        panel.add(jPanel33, java.awt.BorderLayout.NORTH);

        jScrollPane1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));

        tQR.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 7, 1, 7));
        tQR.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "No", "Tanggal", "Nama Siswa", "Kelas", "Jam Absen", "Status", "Aksi"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tQR.setFillsViewportHeight(true);
        tQR.setGridColor(new java.awt.Color(245, 247, 250));
        tQR.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tQR.setRowHeight(52);
        tQR.setShowHorizontalLines(true);
        tQR.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(tQR);

        panel.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        panelUtama.add(panel, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelHeaderQR, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(panelUtama, javax.swing.GroupLayout.DEFAULT_SIZE, 1135, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(panelHeaderQR, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(panelUtama, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        add(jPanel3, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void tCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tCariActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tCariActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> cStatus1;
    private javax.swing.JLabel iconCari;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel33;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCentang;
    private javax.swing.JLabel lblIcon;
    private javax.swing.JLabel lblIconKamera;
    private javax.swing.JPanel pCari;
    private javax.swing.JPanel pHeader;
    private javax.swing.JPanel panel;
    private javax.swing.JPanel panelHeaderQR;
    private javax.swing.JPanel panelNotif;
    private javax.swing.JPanel panelSiap;
    private javax.swing.JPanel panelUtama;
    private javax.swing.JTextField tCari;
    private javax.swing.JTable tQR;
    private com.toedter.calendar.JDateChooser tTanggal;
    // End of variables declaration//GEN-END:variables
}
