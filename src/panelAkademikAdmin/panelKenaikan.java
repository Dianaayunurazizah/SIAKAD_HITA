/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package panelAkademikAdmin;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatLineBorder;
import java.awt.Color;
import java.awt.Insets;
import java.awt.Font;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;
import renderer.KeputusanCell;
import renderer.headerRenderer;
import renderer.rekomendasiRenderer;
import renderer.backgroudPink;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import models.modelKenaikanKelas;
import models.modelKenaikanKelas.DataSiswa;
import models.modelKenaikanKelas.Pilihan;

/**
 *
 * @author ASUS
 */
public class panelKenaikan extends javax.swing.JPanel {

    private final modelKenaikanKelas model = new modelKenaikanKelas();
    private String idTahunTujuanTerpilih = null;
    private final List<String> listIdSiswaTabel = new ArrayList<>();
    private TableRowSorter<DefaultTableModel> sorter;

    /**
     * Creates new form panelKenaikan
     */
    public panelKenaikan() {
        initComponents();
        iconPanel();
        radiusPanel();
        loadTabel();
        initDataKenaikan();

        // sorter buat fitur cari
        sorter = new TableRowSorter<>((DefaultTableModel) tKenaikan.getModel());
        tKenaikan.setRowSorter(sorter);
        
        jPanel5.setBackground(new Color(0xEFF6FF));
        jPanel5.setBorder(new com.formdev.flatlaf.ui.FlatLineBorder(
                new Insets(0, 0, 0, 0), new Color(0xBFDBFE), 1, 12));
        jLabel1.setForeground(new Color(0x1E3A8A));
        jLabel2.setForeground(new Color(0x1E3A8A));
    }

    private void filterTabel() {
        String keyword = tCari.getText().trim();
        if (keyword.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(keyword), 1, 2));
        }
    }

    public void iconPanel() {
        panah1.setIcon(new FlatSVGIcon("iconPanel/iconPanahKecil.svg", 25, 25));
        panah2.setIcon(new FlatSVGIcon("iconPanel/iconPanahKecil.svg", 25, 25));
        iconCari.setIcon(new FlatSVGIcon("iconPanel/icon_cari.svg", 28, 28));

        tCari.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 10));
        tCari.setOpaque(false);
        tCari.putClientProperty("JTextField.placeholderText", "Cari");

        pCari.setBackground(Color.WHITE);
        pCari.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 20));

    }

    public void radiusPanel() {
        panelHeader.putClientProperty("FlatLaf.style", "arc: 20");
        panelUtama.putClientProperty("FlatLaf.style", "arc: 20");
    }

    public void loadTabel() {
        DefaultTableModel tabel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) {
                return c == 5;
            }
        };
        tabel.addColumn("No");
        tabel.addColumn("NISN");
        tabel.addColumn("Nama Siswa");
        tabel.addColumn("Kehadiran");
        tabel.addColumn("Rekomendasi");
        tabel.addColumn("Keputusan");

        tKenaikan.setModel(tabel);
        setupTabel();   // pasang lagi lebar kolom dan renderer, karena setModel menghapusnya
    }

    private void setupTabel() {
        TableColumnModel kolom = tKenaikan.getColumnModel();

        tKenaikan.setFont(new Font("Poppins", Font.PLAIN, 16));

        // kolom ke-3 (Kehadiran) dilebarin dikit dari 100 -> 130
        int[] lebar = {50, 150, 260, 130, 200, 200};
        for (int i = 0; i < lebar.length; i++) {
            kolom.getColumn(i).setPreferredWidth(lebar[i]);
            kolom.getColumn(i).setResizable(false);
        }

        for (int i : new int[]{0, 1}) {
            kolom.getColumn(i).setMinWidth(lebar[i]);
            kolom.getColumn(i).setMaxWidth(lebar[i]);
        }

        backgroudPink teks = new backgroudPink();
        for (int i : new int[]{0, 1, 2, 3}) {
            kolom.getColumn(i).setCellRenderer(teks);
        }
        kolom.getColumn(4).setCellRenderer(new rekomendasiRenderer());
        KeputusanCell keputusan = new KeputusanCell();
        kolom.getColumn(5).setCellRenderer(keputusan);
        kolom.getColumn(5).setCellEditor(keputusan);

        tKenaikan.getTableHeader().setDefaultRenderer(new headerRenderer(6));
    }

    private void initDataKenaikan() {
        // reset model combo biar item "Item 1..4" dari generated code ilang
        cTahunAsal.setModel(new javax.swing.DefaultComboBoxModel<>());
        cTahunTujuan.setModel(new javax.swing.DefaultComboBoxModel<>());
        cKelasAsal.setModel(new javax.swing.DefaultComboBoxModel<>());
        cKelasTujuan.setModel(new javax.swing.DefaultComboBoxModel<>());
        idTahunTujuanTerpilih = null;

        for (Pilihan p : model.getTahunAsal()) {
            cTahunAsal.addItem(p);
        }
    }

    private void muatSiswaKeTabel() {
        DefaultTableModel tm = (DefaultTableModel) tKenaikan.getModel();
        tm.setRowCount(0);
        listIdSiswaTabel.clear();

        Pilihan tahunAsal = (Pilihan) cTahunAsal.getSelectedItem();
        Pilihan kelasAsal = (Pilihan) cKelasAsal.getSelectedItem();
        if (tahunAsal == null || kelasAsal == null || idTahunTujuanTerpilih == null) {
            return;
        }

        List<DataSiswa> daftarSiswa = model.getSiswaByKelas(
                kelasAsal.getId(), tahunAsal.getId(), idTahunTujuanTerpilih);

        int no = 1;
        for (DataSiswa s : daftarSiswa) {
            listIdSiswaTabel.add(s.getIdSiswa());
            String keputusanAwal = "Perlu Ditinjau".equalsIgnoreCase(s.getRekomendasi())
                    ? "Tinggal" : "Naik";
            
            tm.addRow(new Object[]{
                no++,
                s.getNisn(),
                s.getNamaSiswa(),
                s.getKehadiran(),
                s.getRekomendasi(),
                keputusanAwal
            });
        }
        setupTabel();
    }
    
    private String nextTahun(String t) {
        try {
            String[] b = t.split("/");
            return (Integer.parseInt(b[0].trim()) + 1) + "/" + (Integer.parseInt(b[1].trim()) + 1);
        } catch (Exception e) {
            return "?";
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
        java.awt.GridBagConstraints gridBagConstraints;

        jPanel2 = new javax.swing.JPanel();
        lSelamatNama = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        panelHeader = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        cTahunAsal = new javax.swing.JComboBox<>();
        cTahunTujuan = new javax.swing.JComboBox<>();
        cKelasAsal = new javax.swing.JComboBox<>();
        cKelasTujuan = new javax.swing.JComboBox<>();
        panah1 = new javax.swing.JLabel();
        panah2 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        panelUtama = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        pHeader = new javax.swing.JPanel();
        pCari = new javax.swing.JPanel();
        iconCari = new javax.swing.JLabel();
        tCari = new javax.swing.JTextField();
        jPanel10 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tKenaikan = new javax.swing.JTable();
        jPanel9 = new javax.swing.JPanel();
        btnProses = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setLayout(new java.awt.BorderLayout());

        jPanel2.setPreferredSize(new java.awt.Dimension(1083, 89));

        lSelamatNama.setFont(new java.awt.Font("Poppins SemiBold", 0, 28)); // NOI18N
        lSelamatNama.setText("Kenaikan Kelas");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(lSelamatNama)
                .addGap(0, 854, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(lSelamatNama)
                .addGap(0, 46, Short.MAX_VALUE))
        );

        add(jPanel2, java.awt.BorderLayout.PAGE_START);

        jPanel3.setLayout(new java.awt.BorderLayout());

        panelHeader.setBackground(new java.awt.Color(255, 255, 255));
        panelHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 20, 24));
        panelHeader.setPreferredSize(new java.awt.Dimension(1035, 180));
        panelHeader.setLayout(new java.awt.BorderLayout());

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setPreferredSize(new java.awt.Dimension(1035, 200));
        jPanel7.setLayout(new java.awt.BorderLayout());

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setPreferredSize(new java.awt.Dimension(1035, 90));
        jPanel4.setLayout(new java.awt.BorderLayout());

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setPreferredSize(new java.awt.Dimension(1272, 100));
        jPanel6.setLayout(new java.awt.GridBagLayout());

        cTahunAsal.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cTahunAsal.setPreferredSize(new java.awt.Dimension(230, 50));
        cTahunAsal.addActionListener(this::cTahunAsalActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipady = 25;
        gridBagConstraints.weightx = 1.0;
        jPanel6.add(cTahunAsal, gridBagConstraints);

        cTahunTujuan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cTahunTujuan.setPreferredSize(new java.awt.Dimension(230, 50));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipady = 25;
        gridBagConstraints.weightx = 1.0;
        jPanel6.add(cTahunTujuan, gridBagConstraints);

        cKelasAsal.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cKelasAsal.setPreferredSize(new java.awt.Dimension(230, 50));
        cKelasAsal.addActionListener(this::cKelasAsalActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 4;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipady = 25;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 20, 0, 0);
        jPanel6.add(cKelasAsal, gridBagConstraints);

        cKelasTujuan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cKelasTujuan.setPreferredSize(new java.awt.Dimension(230, 50));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 6;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.ipady = 25;
        gridBagConstraints.weightx = 1.0;
        jPanel6.add(cKelasTujuan, gridBagConstraints);

        panah1.setPreferredSize(new java.awt.Dimension(37, 50));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 0, 8);
        jPanel6.add(panah1, gridBagConstraints);

        panah2.setPreferredSize(new java.awt.Dimension(37, 50));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 5;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.VERTICAL;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 0, 8);
        jPanel6.add(panah2, gridBagConstraints);

        jLabel5.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel5.setText("Tahun Ajaran Asal (Genap)");
        jLabel5.setPreferredSize(new java.awt.Dimension(230, 50));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.FIRST_LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        jPanel6.add(jLabel5, gridBagConstraints);

        jLabel6.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel6.setText("Tahun Ajaran Tujuan (Otomatis)");
        jLabel6.setPreferredSize(new java.awt.Dimension(230, 50));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.FIRST_LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        jPanel6.add(jLabel6, gridBagConstraints);

        jLabel7.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel7.setText("Kelas Asal");
        jLabel7.setPreferredSize(new java.awt.Dimension(230, 50));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 4;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.FIRST_LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 20, 5, 0);
        jPanel6.add(jLabel7, gridBagConstraints);

        jLabel8.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel8.setText("Kelas Tujuan");
        jLabel8.setPreferredSize(new java.awt.Dimension(230, 50));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 6;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.FIRST_LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        jPanel6.add(jLabel8, gridBagConstraints);

        jPanel4.add(jPanel6, java.awt.BorderLayout.PAGE_END);

        jPanel7.add(jPanel4, java.awt.BorderLayout.PAGE_START);

        jPanel5.setBackground(new java.awt.Color(224, 235, 254));
        jPanel5.setPreferredSize(new java.awt.Dimension(1272, 50));

        jLabel1.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel1.setText("Kenaikan kelas hanya dilakukan di akhir semester genap, menuju semester ganjil ajaran berikutnya.  Pergantian ganjil dan genap");
        jLabel1.setPreferredSize(new java.awt.Dimension(1035, 25));

        jLabel2.setFont(new java.awt.Font("Poppins", 0, 14)); // NOI18N
        jLabel2.setText("tidak mengubah kelas siswa.");
        jLabel2.setPreferredSize(new java.awt.Dimension(1035, 25));

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 991, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 24, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel7.add(jPanel5, java.awt.BorderLayout.CENTER);

        panelHeader.add(jPanel7, java.awt.BorderLayout.CENTER);

        jPanel3.add(panelHeader, java.awt.BorderLayout.PAGE_START);

        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 1, 1, 1));
        jPanel1.setLayout(new java.awt.BorderLayout());

        panelUtama.setBackground(new java.awt.Color(255, 255, 255));
        panelUtama.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        panelUtama.setLayout(new java.awt.BorderLayout());

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));
        jPanel8.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 24, 1, 24));
        jPanel8.setPreferredSize(new java.awt.Dimension(1035, 98));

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
        tCari.setPreferredSize(new java.awt.Dimension(385, 41));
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
        pHeader.add(jPanel10, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pHeader, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 977, Short.MAX_VALUE)
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                .addContainerGap(21, Short.MAX_VALUE)
                .addComponent(pHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26))
        );

        panelUtama.add(jPanel8, java.awt.BorderLayout.NORTH);

        jScrollPane1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));

        tKenaikan.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        tKenaikan.setModel(new javax.swing.table.DefaultTableModel(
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
        tKenaikan.setFillsViewportHeight(true);
        tKenaikan.setFocusable(false);
        tKenaikan.setGridColor(new java.awt.Color(229, 231, 235));
        tKenaikan.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tKenaikan.setRowHeight(52);
        tKenaikan.setSelectionBackground(new java.awt.Color(234, 242, 254));
        tKenaikan.setShowHorizontalLines(true);
        jScrollPane1.setViewportView(tKenaikan);

        panelUtama.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setPreferredSize(new java.awt.Dimension(1073, 60));

        btnProses.setBackground(new java.awt.Color(35, 127, 234));
        btnProses.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnProses.setForeground(new java.awt.Color(255, 255, 255));
        btnProses.setText("Proses Kenaikan Kelas");
        btnProses.setIconTextGap(8);
        btnProses.setMaximumSize(new java.awt.Dimension(216, 49));
        btnProses.setMinimumSize(new java.awt.Dimension(216, 49));
        btnProses.setPreferredSize(new java.awt.Dimension(216, 41));
        btnProses.addActionListener(this::btnProsesActionPerformed);

        btnBatal.setFont(new java.awt.Font("Poppins Medium", 0, 16)); // NOI18N
        btnBatal.setText("Batal");
        btnBatal.setIconTextGap(8);
        btnBatal.setMaximumSize(new java.awt.Dimension(216, 49));
        btnBatal.setMinimumSize(new java.awt.Dimension(216, 49));
        btnBatal.setPreferredSize(new java.awt.Dimension(216, 41));
        btnBatal.addActionListener(this::btnBatalActionPerformed);

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addContainerGap(683, Short.MAX_VALUE)
                .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnProses, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel9Layout.createSequentialGroup()
                .addGap(0, 19, Short.MAX_VALUE)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnProses, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        panelUtama.add(jPanel9, java.awt.BorderLayout.PAGE_END);

        jPanel1.add(panelUtama, java.awt.BorderLayout.CENTER);

        jPanel3.add(jPanel1, java.awt.BorderLayout.CENTER);

        add(jPanel3, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void cKelasAsalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cKelasAsalActionPerformed
        // TODO add your handling code here:
        Pilihan kelasAsal = (Pilihan) cKelasAsal.getSelectedItem();
        cKelasTujuan.removeAllItems();

        if (kelasAsal != null) {
            for (Pilihan kt : model.getKelasTujuan(kelasAsal.getTingkat())) {
                cKelasTujuan.addItem(kt);
            }
            muatSiswaKeTabel();
        }
    }//GEN-LAST:event_cKelasAsalActionPerformed

    private void cTahunAsalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cTahunAsalActionPerformed
        // TODO add your handling code here:
        Pilihan tahunAsal = (Pilihan) cTahunAsal.getSelectedItem();
        cTahunTujuan.removeAllItems();
        cKelasAsal.removeAllItems();
        cKelasTujuan.removeAllItems();
        idTahunTujuanTerpilih = null;

        // bersihin tabel waktu ganti tahun
        DefaultTableModel tm = (DefaultTableModel) tKenaikan.getModel();
        tm.setRowCount(0);
        listIdSiswaTabel.clear();

        if (tahunAsal != null) {
            Pilihan tahunTujuan = model.getTahunTujuan(tahunAsal.getTeks());
            if (tahunTujuan != null) {
                cTahunTujuan.addItem(tahunTujuan);
                idTahunTujuanTerpilih = tahunTujuan.getId();
                for (Pilihan k : model.getKelasAsal()) {
                    cKelasAsal.addItem(k);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                    "Tahun ajaran Ganjil berikutnya (" + nextTahun(tahunAsal.getTeks()) +
                    ") belum dibuat di database!");
            }
        }
    }//GEN-LAST:event_cTahunAsalActionPerformed

    private void btnProsesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsesActionPerformed
        // TODO add your handling code here:
        if (tKenaikan.isEditing()) {
            tKenaikan.getCellEditor().stopCellEditing();
        }

        Pilihan kelasAsal = (Pilihan) cKelasAsal.getSelectedItem();
        Pilihan kelasTujuan = (Pilihan) cKelasTujuan.getSelectedItem();

        if (kelasAsal == null || kelasTujuan == null || idTahunTujuanTerpilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih Tahun Ajaran dan Kelas dengan lengkap!");
            return;
        }
        if (listIdSiswaTabel.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada siswa yang bisa diproses.");
            return;
        }

        List<String> siswaNaik = new ArrayList<>();
        List<String> siswaTinggal = new ArrayList<>();

        for (int i = 0; i < tKenaikan.getRowCount(); i++) {
            // kalau ada sorter aktif, index view beda dengan index model
            int modelRow = tKenaikan.convertRowIndexToModel(i);
            String idSiswa = listIdSiswaTabel.get(modelRow);
            String keputusan = String.valueOf(tKenaikan.getValueAt(i, 5));

            if ("Naik".equalsIgnoreCase(keputusan)) {
                siswaNaik.add(idSiswa);
            } else {
                siswaTinggal.add(idSiswa);
            }
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Apakah anda yakin ingin memproses data kenaikan?\n"
                + "Total siswa: " + tKenaikan.getRowCount()
                + " (Naik/Lulus: " + siswaNaik.size() + " | Tinggal: " + siswaTinggal.size() + ")",
                "Konfirmasi Proses Kenaikan",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            boolean sukses = model.prosesKenaikanMassal(
                    kelasAsal.getId(),
                    kelasTujuan.getId(),
                    idTahunTujuanTerpilih,
                    siswaNaik,
                    siswaTinggal
            );

            if (sukses) {
                JOptionPane.showMessageDialog(this, "Data kenaikan kelas berhasil diproses!");
                muatSiswaKeTabel();
            }
        }
    }//GEN-LAST:event_btnProsesActionPerformed

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        // TODO add your handling code here:
        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Apakah anda ingin membatalkan data kenaikan?",
            "Konfirmasi Batal",
            JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            initDataKenaikan();
            DefaultTableModel tm = (DefaultTableModel) tKenaikan.getModel();
            tm.setRowCount(0);
            listIdSiswaTabel.clear();
            tCari.setText("");
        }
    }//GEN-LAST:event_btnBatalActionPerformed

    private void tCariKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tCariKeyReleased
        // TODO add your handling code here:
        filterTabel();
    }//GEN-LAST:event_tCariKeyReleased


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnProses;
    private javax.swing.JComboBox<Object> cKelasAsal;
    private javax.swing.JComboBox<Object> cKelasTujuan;
    private javax.swing.JComboBox<Object> cTahunAsal;
    private javax.swing.JComboBox<Object> cTahunTujuan;
    private javax.swing.JLabel iconCari;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lSelamatNama;
    private javax.swing.JPanel pCari;
    private javax.swing.JPanel pHeader;
    private javax.swing.JLabel panah1;
    private javax.swing.JLabel panah2;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelUtama;
    private javax.swing.JTextField tCari;
    private javax.swing.JTable tKenaikan;
    // End of variables declaration//GEN-END:variables

}
