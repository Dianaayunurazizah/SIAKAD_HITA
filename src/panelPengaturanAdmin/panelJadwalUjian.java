/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package panelPengaturanAdmin;

import javax.swing.Box;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import helper.agendaUI;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import models.modelJadwalUjian;
import models.modelKegiatanAkademik;
import popUp.popUpJadwalUjian;
import renderer.aksiRenderer;
import renderer.headerRenderer;
import renderer.teksRenderer;

/**
 *
 * @author ASUS
 */
public class panelJadwalUjian extends javax.swing.JPanel {

    private static final Locale ID = new Locale("id", "ID");
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("EEE, d MMM", ID);
    private static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH.mm");
    private static final String SEMUA_TANGGAL = "Semua tanggal";
    private static final String SEMUA_KELAS = "Semua kelas";

    private modelKegiatanAkademik kegiatan;
    private Runnable kembali;

    private List<modelJadwalUjian> semua = new ArrayList<>();
    private List<modelJadwalUjian> tampilan = new ArrayList<>();     // sama urutan dengan baris tabel
    private boolean memuatFilter = false;
    private final aksiRenderer aksi = new aksiRenderer(java.awt.FlowLayout.LEFT,
            "iconPanel/icon_Pensil.svg", "iconPanel/icon_hapus.svg");

    /**
     * Creates new form panelJadwalUTS
     */
    public panelJadwalUjian(modelKegiatanAkademik kegiatan, Runnable kembali) {
        initComponents();

        this.kegiatan = kegiatan;
        this.kembali = kembali;
        siapkan();
        muat();

        pKelasWaliBox.add(Box.createHorizontalStrut(12), 1);
        pKelasWaliBox.add(Box.createHorizontalStrut(12), 3);
    }

    public void setKelasWali(String kelas) {
        lJudul.setText(kelas);
        pKelasWaliBox.revalidate();
        pKelasWaliBox.repaint();
    }

    private void siapkan() {
        panelUtama.putClientProperty("FlatLaf.style", "arc: 20");
        btnTambah.setIcon(new FlatSVGIcon("iconPanel/icon_tambah.svg", 20, 20));
        scrollTabel.setBorder(null);
        scrollTabel.getViewport().setBackground(Color.WHITE);

        // judul, badge ujian, periode
        lSekarang.setText(kegiatan.getJudul());
        lJudul.setText("Jadwal " + kegiatan.getJudul());
        lBadge.setBackground(agendaUI.latar("ujian"));
        lBadge.setForeground(agendaUI.teks("ujian"));
        lBadge.putClientProperty("FlatLaf.style", "arc: 999");
        String tahun = modelKegiatanAkademik.namaTahun(kegiatan.getIdTahun());
        lPeriode.setText(agendaUI.periode(kegiatan.getTanggalMulai(), kegiatan.getTanggalSelesai())
                + (tahun == null ? "" : "  \u00B7  " + tahun));

        // breadcrumb "Kalender Akademik" bisa diklik untuk kembali
        lKembali.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lKembali.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (kembali != null) {
                    kembali.run();
                }
            }
        });

        btnTambah.addActionListener(e -> tambah());
        cTanggal.addActionListener(e -> {
            if (!memuatFilter) {
                tampilkan();
            }
        });
        cKelas.addActionListener(e -> {
            if (!memuatFilter) {
                tampilkan();
            }
        });
        pasangKlikAksi();
    }

    // ------------------------------------------------------------------- data

    private void muat() {
        semua = modelJadwalUjian.tampil(kegiatan.getIdKegiatan());
        isiFilter();
        tampilkan();
    }

    private static String teksTanggal(modelJadwalUjian j) {
        return j.getTanggal().toLocalDate().format(FORMAT_TANGGAL);
    }

    // isi ulang pilihan filter dari data yang ada, pilihan lama dipertahankan bila masih ada
    private void isiFilter() {
        Object tglLama = cTanggal.getSelectedItem();
        Object kelasLama = cKelas.getSelectedItem();
        memuatFilter = true;
        Set<String> tanggal = new LinkedHashSet<>();
        Set<String> kelas = new LinkedHashSet<>();
        for (modelJadwalUjian j : semua) {
            tanggal.add(teksTanggal(j));
            kelas.add(j.getLabelKelas());
        }
        cTanggal.removeAllItems();
        cTanggal.addItem(SEMUA_TANGGAL);
        for (String t : tanggal) {
            cTanggal.addItem(t);
        }
        cKelas.removeAllItems();
        cKelas.addItem(SEMUA_KELAS);
        for (String k : kelas) {
            cKelas.addItem(k);
        }
        if (tglLama != null && tanggal.contains(tglLama.toString())) {
            cTanggal.setSelectedItem(tglLama);
        }
        if (kelasLama != null && kelas.contains(kelasLama.toString())) {
            cKelas.setSelectedItem(kelasLama);
        }
        memuatFilter = false;
    }

    private void tampilkan() {
        String pilihTanggal = (String) cTanggal.getSelectedItem();
        String pilihKelas = (String) cKelas.getSelectedItem();

        tampilan = new ArrayList<>();
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Tanggal", "Jam", "Kelas", "Mapel", "Pengawas", "Ruang", "Aksi"}, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
        for (modelJadwalUjian j : semua) {
            if (pilihTanggal != null && !SEMUA_TANGGAL.equals(pilihTanggal) && !pilihTanggal.equals(teksTanggal(j))) {
                continue;
            }
            if (pilihKelas != null && !SEMUA_KELAS.equals(pilihKelas) && !pilihKelas.equals(j.getLabelKelas())) {
                continue;
            }
            tampilan.add(j);
            model.addRow(new Object[]{
                teksTanggal(j),
                j.getJamMulai().toLocalTime().format(FORMAT_JAM) + " - " + j.getJamSelesai().toLocalTime().format(FORMAT_JAM),
                j.getLabelKelas(),
                j.getNamaMapel(),
                j.getNamaPengawas(),
                j.getRuang() == null ? "-" : j.getRuang(),
                ""
            });
        }
        tabel.setModel(model);
        aturTabel();
        if (semua.isEmpty()) {
            lInfo.setText("Belum ada jadwal ujian. Klik Tambah Jadwal untuk memulai.");
        } else if (tampilan.isEmpty()) {
            lInfo.setText("Tidak ada jadwal untuk filter ini.");
        } else {
            lInfo.setText(tampilan.size() + " jadwal");
        }
    }

    private void aturTabel() {
        tabel.setFont(new Font("Poppins", Font.PLAIN, 15));
        tabel.setRowHeight(52);
        tabel.setFillsViewportHeight(true);
        tabel.setFocusable(false);
        tabel.setGridColor(new Color(245, 247, 250));
        tabel.setIntercellSpacing(new Dimension(0, 1));
        tabel.setShowHorizontalLines(true);
        tabel.setSelectionBackground(new Color(234, 242, 254));

        TableColumnModel kolom = tabel.getColumnModel();
        int[] lebar = {120, 150, 90, 190, 210, 90, 100};
        for (int i = 0; i < lebar.length; i++) {
            kolom.getColumn(i).setPreferredWidth(lebar[i]);
            kolom.getColumn(i).setResizable(false);
        }
        kolom.getColumn(6).setMinWidth(lebar[6]);
        kolom.getColumn(6).setMaxWidth(lebar[6]);

        teksRenderer teks = new teksRenderer();
        for (int i = 0; i < 6; i++) {
            kolom.getColumn(i).setCellRenderer(teks);
        }
        kolom.getColumn(6).setCellRenderer(aksi);

        tabel.getTableHeader().setDefaultRenderer(new headerRenderer(-1));
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.getTableHeader().setResizingAllowed(false);
    }

    // ------------------------------------------------------------------- aksi

    private void pasangKlikAksi() {
        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int baris = tabel.rowAtPoint(e.getPoint());
                int kolom = tabel.columnAtPoint(e.getPoint());
                if (baris < 0 || baris >= tampilan.size() || kolom != 6) {
                    return;
                }
                int ikon = aksi.ikonDiKlik(tabel, baris, kolom, e.getPoint());
                if (ikon == 0) {
                    ubah(tampilan.get(baris));
                } else if (ikon == 1) {
                    hapus(tampilan.get(baris));
                }
            }
        });
    }

    private Frame jendela() {
        return (Frame) SwingUtilities.getWindowAncestor(this);
    }

    private void tambah() {
        popUpJadwalUjian dialog = new popUpJadwalUjian(jendela(), true, kegiatan, null);
        dialog.setVisible(true);
        if (dialog.isBerhasil()) {
            muat();
        }
    }

    private void ubah(modelJadwalUjian j) {
        popUpJadwalUjian dialog = new popUpJadwalUjian(jendela(), true, kegiatan, j);
        dialog.setVisible(true);
        muat();     // selalu muat ulang agar tabel kembali sama dengan database
    }

    private void hapus(modelJadwalUjian j) {
        int pilih = JOptionPane.showConfirmDialog(this,
                "Hapus jadwal " + j.getNamaMapel() + " untuk kelas " + j.getLabelKelas() + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (pilih == JOptionPane.YES_OPTION) {
            if (!j.hapus()) {
                JOptionPane.showMessageDialog(this, "Jadwal belum terhapus. Coba lagi.",
                        "Jadwal ujian", JOptionPane.WARNING_MESSAGE);
            }
            muat();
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

        panelUtama2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        panelUtama = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        cTanggal = new javax.swing.JComboBox<>();
        cKelas = new javax.swing.JComboBox<>();
        lInfo = new javax.swing.JLabel();
        scrollTabel = new javax.swing.JScrollPane();
        tabel = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        lKembali = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        lSekarang = new javax.swing.JLabel();
        pKelasWaliBox = new javax.swing.JPanel();
        lJudul = new javax.swing.JLabel();
        pStatus = new javax.swing.JPanel();
        lBadge = new javax.swing.JLabel();
        btnTambah = new javax.swing.JButton();
        lPeriode = new javax.swing.JLabel();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setLayout(new java.awt.BorderLayout());

        panelUtama2.setBackground(new java.awt.Color(255, 255, 255));
        panelUtama2.setOpaque(false);
        panelUtama2.setPreferredSize(new java.awt.Dimension(1035, 556));
        panelUtama2.setLayout(new java.awt.BorderLayout());

        jPanel3.setPreferredSize(new java.awt.Dimension(1035, 474));
        jPanel3.setLayout(new java.awt.BorderLayout());

        panelUtama.setBackground(new java.awt.Color(255, 255, 255));
        panelUtama.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panelUtama.setPreferredSize(new java.awt.Dimension(1035, 0));
        panelUtama.setLayout(new java.awt.BorderLayout());

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 8, 16));
        jPanel5.setPreferredSize(new java.awt.Dimension(1087, 65));

        cTanggal.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cTanggal.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cKelas.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        cKelas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lInfo.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        lInfo.setForeground(new java.awt.Color(102, 102, 102));
        lInfo.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lInfo.setText("jLabel1");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addComponent(cTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, 257, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(cKelas, javax.swing.GroupLayout.PREFERRED_SIZE, 257, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lInfo, javax.swing.GroupLayout.DEFAULT_SIZE, 497, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cKelas, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lInfo))
                .addGap(34, 34, 34))
        );

        panelUtama.add(jPanel5, java.awt.BorderLayout.NORTH);

        scrollTabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));

        tabel.setModel(new javax.swing.table.DefaultTableModel(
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
        tabel.setRowHeight(52);
        scrollTabel.setViewportView(tabel);

        panelUtama.add(scrollTabel, java.awt.BorderLayout.CENTER);

        jPanel3.add(panelUtama, java.awt.BorderLayout.CENTER);

        panelUtama2.add(jPanel3, java.awt.BorderLayout.CENTER);

        add(panelUtama2, java.awt.BorderLayout.CENTER);

        jPanel4.setPreferredSize(new java.awt.Dimension(1083, 124));

        lKembali.setFont(new java.awt.Font("Poppins Medium", 0, 18)); // NOI18N
        lKembali.setForeground(new java.awt.Color(141, 143, 155));
        lKembali.setText("KalenderAkademik");
        lKembali.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        lKembali.setPreferredSize(new java.awt.Dimension(37, 28));

        jLabel8.setFont(new java.awt.Font("Poppins Medium", 0, 18)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(141, 143, 155));
        jLabel8.setText("/");
        jLabel8.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        jLabel8.setPreferredSize(new java.awt.Dimension(37, 28));

        lSekarang.setFont(new java.awt.Font("Poppins Medium", 0, 18)); // NOI18N
        lSekarang.setForeground(new java.awt.Color(141, 143, 155));
        lSekarang.setText("UTS Ganjil");
        lSekarang.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        lSekarang.setPreferredSize(new java.awt.Dimension(37, 28));

        pKelasWaliBox.setLayout(new javax.swing.BoxLayout(pKelasWaliBox, javax.swing.BoxLayout.X_AXIS));

        lJudul.setFont(new java.awt.Font("Poppins SemiBold", 0, 28)); // NOI18N
        lJudul.setText("Jadwal UTS Ganjil");
        pKelasWaliBox.add(lJudul);

        pStatus.setBackground(new java.awt.Color(211, 247, 233));
        pStatus.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        pStatus.setMaximumSize(new java.awt.Dimension(120, 34));
        pStatus.setMinimumSize(new java.awt.Dimension(120, 34));
        pStatus.setPreferredSize(new java.awt.Dimension(120, 34));
        pStatus.setLayout(new java.awt.BorderLayout());

        lBadge.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
        lBadge.setForeground(new java.awt.Color(54, 133, 127));
        lBadge.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lBadge.setText("Ujian");
        pStatus.add(lBadge, java.awt.BorderLayout.CENTER);

        pKelasWaliBox.add(pStatus);

        btnTambah.setBackground(new java.awt.Color(35, 127, 234));
        btnTambah.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnTambah.setForeground(new java.awt.Color(255, 255, 255));
        btnTambah.setText("Tambah Jadwal");
        btnTambah.setIconTextGap(8);
        btnTambah.setMaximumSize(new java.awt.Dimension(216, 49));
        btnTambah.setMinimumSize(new java.awt.Dimension(216, 49));
        btnTambah.setPreferredSize(new java.awt.Dimension(216, 49));

        lPeriode.setFont(new java.awt.Font("Poppins Medium", 0, 18)); // NOI18N
        lPeriode.setForeground(new java.awt.Color(102, 102, 102));
        lPeriode.setText("9-13 Nov   2026/2027");
        lPeriode.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        lPeriode.setPreferredSize(new java.awt.Dimension(37, 28));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(pKelasWaliBox, javax.swing.GroupLayout.PREFERRED_SIZE, 613, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 221, Short.MAX_VALUE)
                .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 249, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(1, 1, 1)
                        .addComponent(lKembali, javax.swing.GroupLayout.PREFERRED_SIZE, 179, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lSekarang, javax.swing.GroupLayout.PREFERRED_SIZE, 292, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lPeriode, javax.swing.GroupLayout.PREFERRED_SIZE, 557, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lKembali, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lSekarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(17, 17, 17)
                        .addComponent(pKelasWaliBox, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lPeriode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(11, Short.MAX_VALUE))
        );

        add(jPanel4, java.awt.BorderLayout.PAGE_START);
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnTambah;
    private javax.swing.JComboBox<String> cKelas;
    private javax.swing.JComboBox<String> cTanggal;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JLabel lBadge;
    private javax.swing.JLabel lInfo;
    private javax.swing.JLabel lJudul;
    private javax.swing.JLabel lKembali;
    private javax.swing.JLabel lPeriode;
    private javax.swing.JLabel lSekarang;
    private javax.swing.JPanel pKelasWaliBox;
    private javax.swing.JPanel pStatus;
    private javax.swing.JPanel panelUtama;
    private javax.swing.JPanel panelUtama2;
    private javax.swing.JScrollPane scrollTabel;
    private javax.swing.JTable tabel;
    // End of variables declaration//GEN-END:variables
}
