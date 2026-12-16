/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package panelLaporanAdmin;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatLineBorder;
import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import java.awt.print.PrinterException;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import renderer.backgroudPink;
import renderer.headerRenderer;
import renderer.persentaseRenderer;
import renderer.teksRenderer;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Month;


/**
 *
 * @author Eka Melawan Error
 */
public class panelLapGuru extends javax.swing.JPanel {

    private final java.util.List<String> idTahun = new java.util.ArrayList<>();
    private final java.util.List<String> namaTahun = new java.util.ArrayList<>();
    private final java.util.List<String> semester= new java.util.ArrayList<>();
    private final java.util.List<String> idKelas = new java.util.ArrayList<>();
    private final java.util.List<String> idMapel = new java.util.ArrayList<>();
    private boolean memuat = true;
    /**
     * Creates new form panelLapGuru
     */
    public panelLapGuru() {
        initComponents();
        radiusPanel();
        isiTahun();
        isiKelas();
        isiMapel();
        isiPeriode();
        memuat = false;
        
        cTahun.addActionListener(e ->{
        if (memuat) return;
        memuat = true;
        isiPeriode();
        memuat = false;
        tampilLaporan();
    });
   
    cKelas.addActionListener(e -> { if (!memuat) tampilLaporan(); });
    cMapel.addActionListener(e -> { if (!memuat) tampilLaporan(); });
    cPeriode.addActionListener(e -> { if (!memuat) tampilLaporan(); });
    
    klik(bPDF, () -> exportPdf());
    klik(bExcel, () -> exportExcel());
    tampilLaporan();
    }
    
    public void radiusPanel(){
        //panelUtama.putClientProperty("FlatLaf.style", "arc: 20");
        panelAtas.putClientProperty("FlatLaf.style", "arc: 20");
        panelTabel.putClientProperty("FlatLaf.style", "arc: 20");
        boxPersen.putClientProperty("FlatLaf.style", "arc: 20");
        boxHadir.putClientProperty("FlatLaf.style", "arc: 20");
        boxSakit.putClientProperty("FlatLaf.style", "arc: 20");
        boxIzin.putClientProperty("FlatLaf.style", "arc: 20");
        boxAlpa.putClientProperty("FlatLaf.style", "arc: 20");
        bPDF.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 20));
        bExcel.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), new Color(0xA0A0A0), 1, 20));
    }

    public void loadTabel() {
        DefaultTableModel tabel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabel.addColumn("No");
        tabel.addColumn("Nama Guru");
        tabel.addColumn("Hadir");
        tabel.addColumn("Sakit");
        tabel.addColumn("Izin");
        tabel.addColumn("Alpa");
        tabel.addColumn("Persentase Kehadiran");
        
tabel.addRow(new Object[]{1, "HAMDAN ABI ABBAS ALI", 28, 0, 0, 0, 100.0});
tabel.addRow(new Object[]{2, "Yuniar Nadinda",       27, 1, 0, 0, 96.4});
tabel.addRow(new Object[]{3, "Abdul Wahid",          18, 4, 1, 1, 69.0});
tabel.addRow(new Object[]{4, "Yura Mahesa",          28, 0, 0, 0, 100.0});
tabel.addRow(new Object[]{5, "Lukmanullah",          26, 0, 1, 1, 92.9});

        tGuru.setModel(tabel);
        setupTabel();   
    }
    
    private void setupTabel(){
        TableColumnModel kolom = tGuru.getColumnModel();
        
        // font isi baris disamakan dengan header
        tGuru.setFont(new Font("Poppins", Font.PLAIN, 16));

        // lebar kolom
        int[] lebar = {50,260,90,90,90,90,260};
        for (int i = 0; i < lebar.length; i++) {
            kolom.getColumn(i).setPreferredWidth(lebar[i]);
            kolom.getColumn(i).setResizable(false);
        }

         //kolom kecil dikunci supaya tidak ikut melebar
        for (int i : new int[]{0,2,3,4,5}) {
            kolom.getColumn(i).setMinWidth(lebar[i]);
            kolom.getColumn(i).setMaxWidth(lebar[i]);
        }
        
        backgroudPink teks = new backgroudPink();
        for (int i : new int[]{0,1,2,3,4,5})
            kolom.getColumn(i).setCellRenderer(teks);
        kolom.getColumn(6).setCellRenderer(new persentaseRenderer());
        tGuru.getTableHeader().setDefaultRenderer(new headerRenderer(-1));
        tGuru.getTableHeader().setReorderingAllowed(false); //ngunci kolom
        tGuru.getTableHeader().setResizingAllowed(false); //ngunci lebar kolom
    }  
    
    
    void klik(java.awt.Component tombol, Runnable aksi) {
      tombol.addMouseListener(new java.awt.event.MouseAdapter() {
      @Override
      public void mouseClicked(java.awt.event.MouseEvent e){
        aksi.run();
      }
    });
}
    
    
    void isiTahun(){
     javax.swing.DefaultComboBoxModel<String> m = new javax.swing.DefaultComboBoxModel<>();
     int aktif = 0;
     String sql = "SELECT id_tahun, nama_tahun, semester, status FROM tahun_ajaran " + 
             "ORDER BY nama_tahun DESC, semester";
     
     try (java.sql.PreparedStatement ps = config.koneksi.getConnection().prepareStatement(sql);
     java.sql.ResultSet rs = ps.executeQuery()) {
         while (rs.next()){
             if (rs.getString("status").equals("A")) aktif = idTahun.size();
             idTahun.add(rs.getString("id_tahun"));
             namaTahun.add(rs.getString("nama_tahun"));
             semester.add(rs.getString("semester"));
             m.addElement(rs.getString("nama_tahun") +
             (rs.getString("semester").equals("Ga") ? " - Ganjil" : " - Genap "));
         }
     } catch (java.sql.SQLException e){
         System.out.println("Gagal ambil tahun ajaran:"+e.getMessage());
     }
     cTahun.setModel(m);
     if (m.getSize()> 0) cTahun.setSelectedIndex(aktif);
    }
    
    void isiKelas(){
       javax.swing.DefaultComboBoxModel<String> m = new javax.swing.DefaultComboBoxModel<>();
       m.addElement("Semua Kelas");
       idKelas.add(null);
       String sql = "SELECT id_kelas, nama_kelas FROM kelas ORDER BY tingkat, nama_kelas";
       try (java.sql.PreparedStatement ps = config.koneksi.getConnection().prepareStatement(sql);
       java.sql.ResultSet rs = ps.executeQuery()) {
         while (rs.next()){
             idKelas.add(rs.getString("id_kelas"));
             m.addElement(rs.getString("nama_kelas"));
         }
     } catch (java.sql.SQLException e){
         System.out.println("Gagal ambil kelas:"+e.getMessage());
     }
     cKelas.setModel(m);
    }
    
    void isiMapel(){
     javax.swing.DefaultComboBoxModel<String> m = new javax.swing.DefaultComboBoxModel<>();
       m.addElement("Semua Mata Pelajaran");
       idMapel.add(null);
       String sql = "SELECT id_mapel, nama_mapel FROM mapel ORDER BY nama_mapel";
       try (java.sql.PreparedStatement ps = config.koneksi.getConnection().prepareStatement(sql);
       java.sql.ResultSet rs = ps.executeQuery()) {
         while (rs.next()){
             idMapel.add(rs.getString("id_mapel"));
             m.addElement(rs.getString("nama_mapel"));
         }
     } catch (java.sql.SQLException e){
         System.out.println("Gagal ambil mapel:"+e.getMessage());
     }
     cMapel.setModel(m);   
    }
    
    void isiPeriode(){
        javax.swing.DefaultComboBoxModel<String> m = new javax.swing.DefaultComboBoxModel<>();  
        m.addElement("Satu Semester");
        int t = cTahun.getSelectedIndex();
        String[] bulan = ( t>= 0 && semester .get(t).equals("Ge"))
                ? new String[]{"Januari", "Februari", "Maret", "April", "Mei", "Juni"}
                : new String[] {"Juli", "Agustus", "September", "Oktober", "November", "Desember"};
        for (String b : bulan) m.addElement(b);
        cPeriode.setModel(m);
    }
    
    
    java.time.LocalDate[] rentangTanggal(){
     int t = cTahun.getSelectedIndex();
     int tahun = Integer.parseInt(namaTahun.get(t).trim().substring(0,4 ));
     boolean genap = semester.get(t).equals("Ge");
     if(genap) tahun ++;
     int awal = genap ? 1 : 7;
     
     int p = cPeriode.getSelectedIndex();
     java.time.YearMonth mulai = java.time.YearMonth.of(tahun, p <= 0 ? awal : awal + p - 1);
     java.time.YearMonth akhir = p <= 0 ? mulai.plusMonths(5) : mulai;
     return new java.time.LocalDate[]{mulai.atDay(1), akhir.atEndOfMonth()};
    }
    
    
void tampilLaporan() {
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(
                new String[]{"No", "Nama Guru", "Hadir", "Sakit", "Izin", "Alpha",
                    "Persentase Kehadiran"}, 0) {
            @Override
            public boolean isCellEditable(int r, int k) {
                return false;
            }
        };
        int hadir = 0, sakit = 0, izin = 0, alpa = 0, hari = 0;

        if (cTahun.getSelectedIndex() >= 0) {
            java.time.LocalDate[] r = rentangTanggal();
            String kelas = idKelas.get(Math.max(cKelas.getSelectedIndex(), 0));
            String mapel = idMapel.get(Math.max(cMapel.getSelectedIndex(), 0));

            // filter kelas/mapel = guru yang ditugaskan di kelas/mapel tersebut
            String filter = "";
            if (kelas != null || mapel != null) {
                filter = "AND EXISTS (SELECT 1 FROM penugasan_guru p "
                        + "WHERE p.id_guru = g.id_guru AND p.id_tahun = ? "
                        + (kelas != null ? "AND p.id_kelas = ? " : "")
                        + (mapel != null ? "AND p.id_mapel = ? " : "")
                        + ") ";
            }


     
     
 String sql = "SELECT g.nama_guru, "
                    + "COALESCE(SUM(a.status = 'H'), 0) AS h, "
                    + "COALESCE(SUM(a.status = 'S'), 0) AS s, "
                    + "COALESCE(SUM(a.status = 'I'), 0) AS i, "
                    + "COALESCE(SUM(a.status = 'A'), 0) AS al "
                    + "FROM guru g LEFT JOIN absensi_guru a ON a.id_guru = g.id_guru "
                    + "AND a.tanggal BETWEEN ? AND ? "
                    + "WHERE (g.status_guru = 'A' OR a.id_absensi_guru IS NOT NULL) "
                    + filter
                    + "GROUP BY g.id_guru, g.nama_guru ORDER BY g.nama_guru";



    
   String sqlHari = "SELECT COUNT(DISTINCT a.tanggal) FROM guru g "
                    + "JOIN absensi_guru a ON a.id_guru = g.id_guru "
                    + "WHERE a.tanggal BETWEEN ? AND ? " + filter;
   

 java.util.List<String> param = new java.util.ArrayList<>();
            param.add(r[0].toString());
            param.add(r[1].toString());
            if (!filter.isEmpty()) {
                param.add(idTahun.get(cTahun.getSelectedIndex()));
                if (kelas != null) param.add(kelas);
                if (mapel != null) param.add(mapel);
            }

              try (java.sql.PreparedStatement ps = siapkan(sql, param);
                    java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int h = rs.getInt("h"), s = rs.getInt("s"), i = rs.getInt("i"), al = rs.getInt("al");
                    hadir += h;
                    sakit += s;
                    izin += i;
                    alpa += al;
                    int total = h + s + i + al;
                    model.addRow(new Object[]{model.getRowCount() + 1, rs.getString("nama_guru"),
                        h, s, i, al, total == 0 ? 0.0 : h * 100.0 / total});
                }
            } catch (java.sql.SQLException e) {
                System.out.println("Gagal ambil laporan: " + e.getMessage());
            }

            try (java.sql.PreparedStatement ps = siapkan(sqlHari, param);
                    java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) hari = rs.getInt(1);
            } catch (java.sql.SQLException e) {
                System.out.println("Gagal hitung hari!: " + e.getMessage());
            }
  
        
        }
            tGuru.setModel(model);
        setupTabel();
        
        lblPersen.setText(persen(hadir, hadir + sakit + izin + alpa));
        jLabel6.setText(hari + " Hari \u2022 " + model.getRowCount() + " Guru");
        lblHadir.setText(String.valueOf(hadir));
        lblSakit.setText(String.valueOf(sakit));
        lblIzin.setText(String.valueOf(izin));
        lblAlpa.setText(String.valueOf(alpa));
    }

    
String judulPeriode(){
    java.time.format.DateTimeFormatter f = java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy");
    java.time.LocalDate[] r = rentangTanggal();
    return r[0].format(f) + " s.d "+ r[1].format(f);
}

void exportPdf(){
    if(tGuru.getRowCount() == 0){
        System.out.println("Tidak ada data untuk di ekspor!");
        return;
    } 
        
        try {
            tGuru.print(javax.swing.JTable.PrintMode.FIT_WIDTH,
                    new java.text.MessageFormat("Laporan Absensi Guru"),
                    new java.text.MessageFormat("Halaman {0}"));
        } catch (PrinterException printerException) {
            System.out.println("Gagal Ekspor PDF");
        }
}

    
    
    void exportExcel(){
        if(tGuru.getRowCount() == 0){
        System.out.println("Tidak ada data untuk di ekspor!");
        return;
        } 
        
       javax.swing.JFileChooser pilih = new javax.swing.JFileChooser();
        pilih.setSelectedFile(new java.io.File("laporan_absensi_guru.csv"));
        if (pilih.showSaveDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) {
            return;
        }
    try (java.io.PrintWriter out = new java.io.PrintWriter(pilih.getSelectedFile(), "UTF-8")) {
            out.print('\uFEFF'); // supaya Excel membaca UTF-8
            out.println("Laporan Absensi Guru;" + judulPeriode());
            for (int k = 0; k < tGuru.getColumnCount(); k++) {
                out.print((k > 0 ? ";" : "") + tGuru.getColumnName(k));
            }
            out.println();
            for (int r = 0; r < tGuru.getRowCount(); r++) {
                StringBuilder baris = new StringBuilder();
                for (int k = 0; k < tGuru.getColumnCount(); k++) {
                    if (k > 0) baris.append(';');
                    baris.append(String.valueOf(tGuru.getValueAt(r, k)).replace(';', ','));
                }
                out.println(baris);
            } 
            System.out.println("Eksport Excel Berhasil!");
    } catch (java.io.IOException e) {
        System.out.println("Gagal Export Excel: "+e.getMessage());
    }
         
    }
    
     java.sql.PreparedStatement siapkan(String sql, java.util.List<String> param)
     throws java.sql.SQLException{
        java.sql.PreparedStatement ps = config.koneksi.getConnection().prepareStatement(sql);
        for (int i = 0; i < param.size(); i++){
            ps.setString(i + 1, param.get(i));
        }
        return ps ;
     }

     String persen(int hadir, int total){
         if(total == 0) return "-";
         return String.format(new java.util.Locale("id", "ID"), "%.1f%%", hadir * 100.0 / total);
     }

     void pesan(String teks){
         javax.swing.JOptionPane.showMessageDialog(this, teks);
     }
 


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelHeader = new javax.swing.JPanel();
        lblGuru = new javax.swing.JLabel();
        panelUtama = new javax.swing.JPanel();
        panelAtas = new javax.swing.JPanel();
        jPanel12 = new javax.swing.JPanel();
        cTahun = new javax.swing.JComboBox<>();
        cKelas = new javax.swing.JComboBox<>();
        cMapel = new javax.swing.JComboBox<>();
        cPeriode = new javax.swing.JComboBox<>();
        jPanel3 = new javax.swing.JPanel();
        panelBox = new javax.swing.JPanel();
        boxPersen = new javax.swing.JPanel();
        jPanel17 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel16 = new javax.swing.JPanel();
        lblPersen = new javax.swing.JLabel();
        jPanel18 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        boxHadir = new javax.swing.JPanel();
        jPanel38 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jPanel39 = new javax.swing.JPanel();
        lblHadir = new javax.swing.JLabel();
        boxSakit = new javax.swing.JPanel();
        jPanel43 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jPanel44 = new javax.swing.JPanel();
        lblSakit = new javax.swing.JLabel();
        boxIzin = new javax.swing.JPanel();
        jPanel48 = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        jPanel49 = new javax.swing.JPanel();
        lblIzin = new javax.swing.JLabel();
        boxAlpa = new javax.swing.JPanel();
        jPanel53 = new javax.swing.JPanel();
        jLabel22 = new javax.swing.JLabel();
        jPanel54 = new javax.swing.JPanel();
        lblAlpa = new javax.swing.JLabel();
        panelTabel = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        bPDF = new javax.swing.JButton();
        bExcel = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tGuru = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setPreferredSize(new java.awt.Dimension(1083, 693));
        setLayout(new java.awt.BorderLayout());

        panelHeader.setPreferredSize(new java.awt.Dimension(1035, 92));

        lblGuru.setFont(new java.awt.Font("Poppins SemiBold", 0, 28)); // NOI18N
        lblGuru.setText("Laporan Absensi Guru");

        javax.swing.GroupLayout panelHeaderLayout = new javax.swing.GroupLayout(panelHeader);
        panelHeader.setLayout(panelHeaderLayout);
        panelHeaderLayout.setHorizontalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addComponent(lblGuru)
                .addGap(0, 1524, Short.MAX_VALUE))
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addComponent(lblGuru)
                .addGap(0, 49, Short.MAX_VALUE))
        );

        add(panelHeader, java.awt.BorderLayout.NORTH);

        panelUtama.setBackground(new java.awt.Color(255, 255, 255));
        panelUtama.setOpaque(false);
        panelUtama.setPreferredSize(new java.awt.Dimension(1035, 556));
        panelUtama.setLayout(new java.awt.BorderLayout());

        panelAtas.setBackground(new java.awt.Color(255, 255, 255));
        panelAtas.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 8, 8, 8));
        panelAtas.setPreferredSize(new java.awt.Dimension(1035, 80));

        jPanel12.setBackground(new java.awt.Color(255, 255, 255));
        jPanel12.setPreferredSize(new java.awt.Dimension(1035, 44));
        jPanel12.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        cTahun.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tahun Ajaran", "Item 1", "Item 2", "Item 3", "Item 4" }));
        cTahun.setPreferredSize(new java.awt.Dimension(250, 44));
        cTahun.addActionListener(this::cTahunActionPerformed);
        jPanel12.add(cTahun);

        cKelas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Kelas", "Item 1", "Item 2", "Item 3", "Item 4" }));
        cKelas.setPreferredSize(new java.awt.Dimension(250, 44));
        jPanel12.add(cKelas);

        cMapel.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Mata Pelajaran", "Item 1", "Item 2", "Item 3", "Item 4" }));
        cMapel.setPreferredSize(new java.awt.Dimension(250, 44));
        jPanel12.add(cMapel);

        cPeriode.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Periode", "Item 1", "Item 2", "Item 3", "Item 4" }));
        cPeriode.setPreferredSize(new java.awt.Dimension(250, 44));
        jPanel12.add(cPeriode);

        javax.swing.GroupLayout panelAtasLayout = new javax.swing.GroupLayout(panelAtas);
        panelAtas.setLayout(panelAtasLayout);
        panelAtasLayout.setHorizontalGroup(
            panelAtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, 1824, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        panelAtasLayout.setVerticalGroup(
            panelAtasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        panelUtama.add(panelAtas, java.awt.BorderLayout.NORTH);

        jPanel3.setPreferredSize(new java.awt.Dimension(1035, 474));
        jPanel3.setLayout(new java.awt.BorderLayout());

        panelBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 16, 0));
        panelBox.setPreferredSize(new java.awt.Dimension(1035, 138));
        panelBox.setLayout(new java.awt.GridLayout(1, 5, 16, 0));

        boxPersen.setBackground(new java.awt.Color(255, 255, 255));
        boxPersen.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 8, 0));
        boxPersen.setPreferredSize(new java.awt.Dimension(228, 106));
        boxPersen.setLayout(new java.awt.BorderLayout());

        jPanel17.setBackground(new java.awt.Color(255, 255, 255));
        jPanel17.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 15, 0, 0));
        jPanel17.setPreferredSize(new java.awt.Dimension(264, 20));

        jLabel1.setFont(new java.awt.Font("Poppins Medium", 0, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(141, 143, 155));
        jLabel1.setText("Persentase Kehadiran");
        jLabel1.setPreferredSize(new java.awt.Dimension(37, 20));

        javax.swing.GroupLayout jPanel17Layout = new javax.swing.GroupLayout(jPanel17);
        jPanel17.setLayout(jPanel17Layout);
        jPanel17Layout.setHorizontalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel17Layout.createSequentialGroup()
                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 334, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel17Layout.setVerticalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel17Layout.createSequentialGroup()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        boxPersen.add(jPanel17, java.awt.BorderLayout.NORTH);

        jPanel16.setBackground(new java.awt.Color(255, 255, 255));
        jPanel16.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 15, 0, 0));
        jPanel16.setPreferredSize(new java.awt.Dimension(264, 50));

        lblPersen.setBackground(new java.awt.Color(255, 255, 255));
        lblPersen.setFont(new java.awt.Font("Poppins SemiBold", 0, 36)); // NOI18N
        lblPersen.setText("94,0%");
        lblPersen.setPreferredSize(new java.awt.Dimension(31, 50));

        javax.swing.GroupLayout jPanel16Layout = new javax.swing.GroupLayout(jPanel16);
        jPanel16.setLayout(jPanel16Layout);
        jPanel16Layout.setHorizontalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addComponent(lblPersen, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel16Layout.setVerticalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel16Layout.createSequentialGroup()
                .addComponent(lblPersen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        boxPersen.add(jPanel16, java.awt.BorderLayout.CENTER);

        jPanel18.setBackground(new java.awt.Color(255, 255, 255));
        jPanel18.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 15, 0, 0));
        jPanel18.setPreferredSize(new java.awt.Dimension(264, 20));

        jLabel6.setFont(new java.awt.Font("Poppins Medium", 0, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(141, 143, 155));
        jLabel6.setText("16 Sesi • 32 Siswa");
        jLabel6.setPreferredSize(new java.awt.Dimension(37, 20));

        javax.swing.GroupLayout jPanel18Layout = new javax.swing.GroupLayout(jPanel18);
        jPanel18.setLayout(jPanel18Layout);
        jPanel18Layout.setHorizontalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel18Layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(218, Short.MAX_VALUE))
        );
        jPanel18Layout.setVerticalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel18Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        boxPersen.add(jPanel18, java.awt.BorderLayout.SOUTH);

        panelBox.add(boxPersen);

        boxHadir.setBackground(new java.awt.Color(255, 255, 255));
        boxHadir.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 8, 0));
        boxHadir.setPreferredSize(new java.awt.Dimension(228, 106));
        boxHadir.setLayout(new java.awt.BorderLayout());

        jPanel38.setBackground(new java.awt.Color(255, 255, 255));
        jPanel38.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 15, 0, 0));
        jPanel38.setPreferredSize(new java.awt.Dimension(264, 20));

        jLabel3.setFont(new java.awt.Font("Poppins Medium", 0, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(141, 143, 155));
        jLabel3.setText("Hadir");
        jLabel3.setPreferredSize(new java.awt.Dimension(37, 20));

        javax.swing.GroupLayout jPanel38Layout = new javax.swing.GroupLayout(jPanel38);
        jPanel38.setLayout(jPanel38Layout);
        jPanel38Layout.setHorizontalGroup(
            jPanel38Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel38Layout.createSequentialGroup()
                .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, 334, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel38Layout.setVerticalGroup(
            jPanel38Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel38Layout.createSequentialGroup()
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        boxHadir.add(jPanel38, java.awt.BorderLayout.NORTH);

        jPanel39.setBackground(new java.awt.Color(255, 255, 255));
        jPanel39.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 15, 0, 0));
        jPanel39.setPreferredSize(new java.awt.Dimension(264, 50));

        lblHadir.setFont(new java.awt.Font("Poppins SemiBold", 0, 36)); // NOI18N
        lblHadir.setForeground(javax.swing.UIManager.getDefaults().getColor("Actions.Green"));
        lblHadir.setText("842");
        lblHadir.setPreferredSize(new java.awt.Dimension(31, 50));

        javax.swing.GroupLayout jPanel39Layout = new javax.swing.GroupLayout(jPanel39);
        jPanel39.setLayout(jPanel39Layout);
        jPanel39Layout.setHorizontalGroup(
            jPanel39Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel39Layout.createSequentialGroup()
                .addComponent(lblHadir, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel39Layout.setVerticalGroup(
            jPanel39Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel39Layout.createSequentialGroup()
                .addComponent(lblHadir, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        boxHadir.add(jPanel39, java.awt.BorderLayout.CENTER);

        panelBox.add(boxHadir);

        boxSakit.setBackground(new java.awt.Color(255, 255, 255));
        boxSakit.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 8, 0));
        boxSakit.setPreferredSize(new java.awt.Dimension(228, 106));
        boxSakit.setLayout(new java.awt.BorderLayout());

        jPanel43.setBackground(new java.awt.Color(255, 255, 255));
        jPanel43.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 15, 0, 0));
        jPanel43.setPreferredSize(new java.awt.Dimension(264, 20));

        jLabel4.setFont(new java.awt.Font("Poppins Medium", 0, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(141, 143, 155));
        jLabel4.setText("Sakit");
        jLabel4.setPreferredSize(new java.awt.Dimension(37, 20));

        javax.swing.GroupLayout jPanel43Layout = new javax.swing.GroupLayout(jPanel43);
        jPanel43.setLayout(jPanel43Layout);
        jPanel43Layout.setHorizontalGroup(
            jPanel43Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel43Layout.createSequentialGroup()
                .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 334, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel43Layout.setVerticalGroup(
            jPanel43Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel43Layout.createSequentialGroup()
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        boxSakit.add(jPanel43, java.awt.BorderLayout.NORTH);

        jPanel44.setBackground(new java.awt.Color(255, 255, 255));
        jPanel44.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 15, 0, 0));
        jPanel44.setPreferredSize(new java.awt.Dimension(264, 50));

        lblSakit.setFont(new java.awt.Font("Poppins SemiBold", 0, 36)); // NOI18N
        lblSakit.setForeground(java.awt.Color.orange);
        lblSakit.setText("24");
        lblSakit.setPreferredSize(new java.awt.Dimension(31, 50));

        javax.swing.GroupLayout jPanel44Layout = new javax.swing.GroupLayout(jPanel44);
        jPanel44.setLayout(jPanel44Layout);
        jPanel44Layout.setHorizontalGroup(
            jPanel44Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel44Layout.createSequentialGroup()
                .addComponent(lblSakit, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel44Layout.setVerticalGroup(
            jPanel44Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel44Layout.createSequentialGroup()
                .addComponent(lblSakit, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        boxSakit.add(jPanel44, java.awt.BorderLayout.CENTER);

        panelBox.add(boxSakit);

        boxIzin.setBackground(new java.awt.Color(255, 255, 255));
        boxIzin.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 8, 0));
        boxIzin.setPreferredSize(new java.awt.Dimension(228, 106));
        boxIzin.setLayout(new java.awt.BorderLayout());

        jPanel48.setBackground(new java.awt.Color(255, 255, 255));
        jPanel48.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 15, 0, 0));
        jPanel48.setPreferredSize(new java.awt.Dimension(264, 20));

        jLabel19.setFont(new java.awt.Font("Poppins Medium", 0, 14)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(141, 143, 155));
        jLabel19.setText("Izin");
        jLabel19.setPreferredSize(new java.awt.Dimension(37, 20));

        javax.swing.GroupLayout jPanel48Layout = new javax.swing.GroupLayout(jPanel48);
        jPanel48.setLayout(jPanel48Layout);
        jPanel48Layout.setHorizontalGroup(
            jPanel48Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel48Layout.createSequentialGroup()
                .addComponent(jLabel19, javax.swing.GroupLayout.DEFAULT_SIZE, 334, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel48Layout.setVerticalGroup(
            jPanel48Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel48Layout.createSequentialGroup()
                .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        boxIzin.add(jPanel48, java.awt.BorderLayout.NORTH);

        jPanel49.setBackground(new java.awt.Color(255, 255, 255));
        jPanel49.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 15, 0, 0));
        jPanel49.setPreferredSize(new java.awt.Dimension(264, 50));

        lblIzin.setFont(new java.awt.Font("Poppins SemiBold", 0, 36)); // NOI18N
        lblIzin.setForeground(javax.swing.UIManager.getDefaults().getColor("Actions.Yellow"));
        lblIzin.setText("18");
        lblIzin.setPreferredSize(new java.awt.Dimension(31, 50));

        javax.swing.GroupLayout jPanel49Layout = new javax.swing.GroupLayout(jPanel49);
        jPanel49.setLayout(jPanel49Layout);
        jPanel49Layout.setHorizontalGroup(
            jPanel49Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel49Layout.createSequentialGroup()
                .addComponent(lblIzin, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel49Layout.setVerticalGroup(
            jPanel49Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel49Layout.createSequentialGroup()
                .addComponent(lblIzin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        boxIzin.add(jPanel49, java.awt.BorderLayout.CENTER);

        panelBox.add(boxIzin);

        boxAlpa.setBackground(new java.awt.Color(255, 255, 255));
        boxAlpa.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 8, 0));
        boxAlpa.setPreferredSize(new java.awt.Dimension(228, 106));
        boxAlpa.setLayout(new java.awt.BorderLayout());

        jPanel53.setBackground(new java.awt.Color(255, 255, 255));
        jPanel53.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 15, 0, 0));
        jPanel53.setPreferredSize(new java.awt.Dimension(264, 20));

        jLabel22.setFont(new java.awt.Font("Poppins Medium", 0, 14)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(141, 143, 155));
        jLabel22.setText("Alpa");
        jLabel22.setPreferredSize(new java.awt.Dimension(37, 20));

        javax.swing.GroupLayout jPanel53Layout = new javax.swing.GroupLayout(jPanel53);
        jPanel53.setLayout(jPanel53Layout);
        jPanel53Layout.setHorizontalGroup(
            jPanel53Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel53Layout.createSequentialGroup()
                .addComponent(jLabel22, javax.swing.GroupLayout.DEFAULT_SIZE, 334, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel53Layout.setVerticalGroup(
            jPanel53Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel53Layout.createSequentialGroup()
                .addComponent(jLabel22, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        boxAlpa.add(jPanel53, java.awt.BorderLayout.NORTH);

        jPanel54.setBackground(new java.awt.Color(255, 255, 255));
        jPanel54.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 15, 0, 0));
        jPanel54.setPreferredSize(new java.awt.Dimension(264, 50));

        lblAlpa.setFont(new java.awt.Font("Poppins SemiBold", 0, 36)); // NOI18N
        lblAlpa.setForeground(java.awt.Color.red);
        lblAlpa.setText("12");
        lblAlpa.setPreferredSize(new java.awt.Dimension(31, 50));

        javax.swing.GroupLayout jPanel54Layout = new javax.swing.GroupLayout(jPanel54);
        jPanel54.setLayout(jPanel54Layout);
        jPanel54Layout.setHorizontalGroup(
            jPanel54Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel54Layout.createSequentialGroup()
                .addComponent(lblAlpa, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel54Layout.setVerticalGroup(
            jPanel54Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel54Layout.createSequentialGroup()
                .addComponent(lblAlpa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        boxAlpa.add(jPanel54, java.awt.BorderLayout.CENTER);

        panelBox.add(boxAlpa);

        jPanel3.add(panelBox, java.awt.BorderLayout.NORTH);

        panelTabel.setBackground(new java.awt.Color(255, 255, 255));
        panelTabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panelTabel.setPreferredSize(new java.awt.Dimension(1035, 0));
        panelTabel.setLayout(new java.awt.BorderLayout());

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 24, 16));
        jPanel5.setPreferredSize(new java.awt.Dimension(1087, 77));
        jPanel5.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 5));

        bPDF.setFont(new java.awt.Font("Poppins Medium", 0, 14)); // NOI18N
        bPDF.setText("Ekspor PDF");
        bPDF.setBorder(null);
        bPDF.setPreferredSize(new java.awt.Dimension(150, 45));
        jPanel5.add(bPDF);

        bExcel.setBackground(new java.awt.Color(35, 127, 234));
        bExcel.setFont(new java.awt.Font("Poppins Medium", 0, 14)); // NOI18N
        bExcel.setForeground(new java.awt.Color(255, 255, 255));
        bExcel.setText("Ekspor Excel");
        bExcel.setBorder(null);
        bExcel.setPreferredSize(new java.awt.Dimension(150, 45));
        bExcel.addActionListener(this::bExcelActionPerformed);
        jPanel5.add(bExcel);

        panelTabel.add(jPanel5, java.awt.BorderLayout.NORTH);

        jScrollPane1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        jScrollPane1.setPreferredSize(new java.awt.Dimension(1035, 402));

        tGuru.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "No", "Nama Guru", "Hadir", "Sakit", "Izin", "Alpa", "Persentase kehadiran"
            }
        ));
        tGuru.setFillsViewportHeight(true);
        tGuru.setGridColor(new java.awt.Color(245, 247, 250));
        tGuru.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tGuru.setPreferredSize(new java.awt.Dimension(1035, 327));
        tGuru.setRowHeight(52);
        tGuru.setSelectionBackground(new java.awt.Color(234, 242, 254));
        tGuru.setShowHorizontalLines(true);
        jScrollPane1.setViewportView(tGuru);

        panelTabel.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel3.add(panelTabel, java.awt.BorderLayout.CENTER);

        panelUtama.add(jPanel3, java.awt.BorderLayout.CENTER);

        add(panelUtama, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void cTahunActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cTahunActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cTahunActionPerformed

    private void bExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bExcelActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_bExcelActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton bExcel;
    private javax.swing.JButton bPDF;
    private javax.swing.JPanel boxAlpa;
    private javax.swing.JPanel boxHadir;
    private javax.swing.JPanel boxIzin;
    private javax.swing.JPanel boxPersen;
    private javax.swing.JPanel boxSakit;
    private javax.swing.JComboBox<String> cKelas;
    private javax.swing.JComboBox<String> cMapel;
    private javax.swing.JComboBox<String> cPeriode;
    private javax.swing.JComboBox<String> cTahun;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel38;
    private javax.swing.JPanel jPanel39;
    private javax.swing.JPanel jPanel43;
    private javax.swing.JPanel jPanel44;
    private javax.swing.JPanel jPanel48;
    private javax.swing.JPanel jPanel49;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel53;
    private javax.swing.JPanel jPanel54;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblAlpa;
    private javax.swing.JLabel lblGuru;
    private javax.swing.JLabel lblHadir;
    private javax.swing.JLabel lblIzin;
    private javax.swing.JLabel lblPersen;
    private javax.swing.JLabel lblSakit;
    private javax.swing.JPanel panelAtas;
    private javax.swing.JPanel panelBox;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelTabel;
    private javax.swing.JPanel panelUtama;
    private javax.swing.JTable tGuru;
    // End of variables declaration//GEN-END:variables
}
