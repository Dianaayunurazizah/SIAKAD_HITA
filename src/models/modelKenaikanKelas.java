/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
/**
 *
 * @author Admin
 */
public class modelKenaikanKelas {
    // Sesuaikan tingkat akhir (9 untuk SMP, 12 untuk SMA)
    private static final int TINGKAT_AKHIR = 9;

    // Query Database (Sesuaikan nama kolom jika di databasemu berbeda)
    private static final String SQL_TAHUN_ASAL = 
        "SELECT id_tahun, nama_tahun FROM tahun_ajaran WHERE semester = 'Genap' ORDER BY nama_tahun DESC";
    
    private static final String SQL_TAHUN_TUJUAN = 
        "SELECT id_tahun, nama_tahun FROM tahun_ajaran WHERE semester = 'Ganjil' AND nama_tahun LIKE ?";
    
    private static final String SQL_SEMUA_KELAS = 
        "SELECT id_kelas, CONCAT(tingkat, nama_kelas), tingkat FROM kelas ORDER BY tingkat, nama_kelas";
    
    private static final String SQL_KELAS_TUJUAN = 
        "SELECT id_kelas, CONCAT(tingkat, nama_kelas), tingkat FROM kelas WHERE tingkat = ? ORDER BY nama_kelas";

    private static final String SQL_SISWA_KELAS = 
        "SELECT s.id_siswa, s.nisn, s.nama_siswa FROM siswa s " +
        "WHERE s.id_kelas = ? AND s.status_siswa = 'A' " +
        "AND NOT EXISTS (SELECT 1 FROM riwayat_kelas r WHERE r.id_siswa = s.id_siswa AND r.id_tahun = ?) " +
        "ORDER BY s.nama_siswa";

    // --- CLASS BANTU UNTUK DATA COMBOBOX & TABEL ---
    public static class Pilihan {
        private final String id, teks;
        private final int tingkat;

        public Pilihan(String id, String teks, int tingkat) {
            this.id = id;
            this.teks = teks;
            this.tingkat = tingkat;
        }
        public String getId() { return id; }
        public String getTeks() { return teks; }
        public int getTingkat() { return tingkat; }
        
        @Override
        public String toString() { return teks; } // Agar langsung tampil teksnya di JComboBox
    }

    public static class DataSiswa {
        private final String idSiswa, nisn, namaSiswa;

        public DataSiswa(String idSiswa, String nisn, String namaSiswa) {
            this.idSiswa = idSiswa;
            this.nisn = nisn;
            this.namaSiswa = namaSiswa;
        }
        public String getIdSiswa() { return idSiswa; }
        public String getNisn() { return nisn; }
        public String getNamaSiswa() { return namaSiswa; }
    }

    // --- METHOD MENGAMBIL DATA (SELECT) ---
    public List<Pilihan> getTahunAsal() {
        return ambilPilihan(SQL_TAHUN_ASAL);
    }

    public Pilihan getTahunTujuan(String namaTahunAsal) {
        // Mengubah "2025/2026" menjadi "2026/2027"
        try {
            String[] bagian = namaTahunAsal.split("/");
            int tahun1 = Integer.parseInt(bagian[0].trim()) + 1;
            int tahun2 = Integer.parseInt(bagian[1].trim()) + 1;
            String target = tahun1 + "/" + tahun2 + "%";
            
            List<Pilihan> list = ambilPilihan(SQL_TAHUN_TUJUAN, target);
            return list.isEmpty() ? null : list.get(0);
        } catch (Exception e) {
            return null;
        }
    }

    public List<Pilihan> getKelasAsal() {
        return ambilPilihan(SQL_SEMUA_KELAS);
    }

    public List<Pilihan> getKelasTujuan(int tingkatAsal) {
        List<Pilihan> list = new ArrayList<>();
        if (tingkatAsal >= TINGKAT_AKHIR) {
            // Jika tingkat akhir (misal kelas 9), pilihannya langsung "LULUS"
            list.add(new Pilihan("LULUS", "Lulus", tingkatAsal + 1));
        } else {
            list = ambilPilihan(SQL_KELAS_TUJUAN, String.valueOf(tingkatAsal + 1));
        }
        return list;
    }

    public List<DataSiswa> getSiswaByKelas(String idKelasAsal, String idTahunTujuan) {
        List<DataSiswa> hasil = new ArrayList<>();
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SISWA_KELAS)) {
            
            ps.setString(1, idKelasAsal);
            ps.setString(2, idTahunTujuan);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new DataSiswa(
                        rs.getString("id_siswa"),
                        rs.getString("nisn"),
                        rs.getString("nama_siswa")
                    ));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal memuat siswa: " + e.getMessage());
        }
        return hasil;
    }

    // --- METHOD PROSES MASSAL (TRANSAKSI UPDATE SISWA + INSERT RIWAYAT) ---
    public boolean prosesKenaikanMassal(String idKelasAsal, String idKelasTujuan, String idTahunTujuan, 
                                        List<String> idSiswaNaik, List<String> idSiswaTinggal) {
        Connection conn = null;
        try {
            conn = koneksi.getConnection();
            conn.setAutoCommit(false); // Mulai transaksi (kalau gagal satu, batal semua)

            try (PreparedStatement psUpdateKelas = conn.prepareStatement("UPDATE siswa SET id_kelas = ? WHERE id_siswa = ?");
                 PreparedStatement psUpdateLulus = conn.prepareStatement("UPDATE siswa SET status_siswa = 'L' WHERE id_siswa = ?")) {

                // 1. Proses siswa yang NAIK atau LULUS
                for (String idSiswa : idSiswaNaik) {
                    if ("LULUS".equals(idKelasTujuan)) {
                        psUpdateLulus.setString(1, idSiswa);
                        psUpdateLulus.executeUpdate();
                    } else {
                        psUpdateKelas.setString(1, idKelasTujuan);
                        psUpdateKelas.setString(2, idSiswa);
                        psUpdateKelas.executeUpdate();
                        
                        simpanKeRiwayat(conn, idSiswa, idKelasTujuan, idTahunTujuan);
                    }
                }

                // 2. Proses siswa yang TINGGAL KELAS (id_kelas tetap di tabel siswa, tapi dicatat di riwayat tahun baru)
                for (String idSiswa : idSiswaTinggal) {
                    simpanKeRiwayat(conn, idSiswa, idKelasAsal, idTahunTujuan);
                }
            }

            conn.commit(); // Simpan permanen semua perubahan
            return true;

        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback(); // Batalkan semua jika terjadi error
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            JOptionPane.showMessageDialog(null, "Proses kenaikan gagal, data dibatalkan:\n" + e.getMessage());
            return false;
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // --- FUNGSI BANTU INTERNAL ---
    private void simpanKeRiwayat(Connection conn, String idSiswa, String idKelas, String idTahun) throws SQLException {
        modelRiwayatKelas riwayat = new modelRiwayatKelas();
        riwayat.setIdRiwayat();
        riwayat.setIdSiswa(idSiswa);
        riwayat.setIdKelas(idKelas);
        riwayat.setIdTahun(idTahun);
        riwayat.tambah(conn); // Memakai method tambah(conn) dari modelRiwayatKelas milikmu
    }

    private List<Pilihan> ambilPilihan(String sql, String... param) {
        List<Pilihan> hasil = new ArrayList<>();
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            for (int i = 0; i < param.length; i++) {
                ps.setString(i + 1, param[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                boolean adaTingkat = rs.getMetaData().getColumnCount() >= 3;
                while (rs.next()) {
                    int tingkat = adaTingkat ? rs.getInt(3) : 0;
                    hasil.add(new Pilihan(rs.getString(1), rs.getString(2), tingkat));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error query: " + e.getMessage());
        }
        return hasil;
    }


}
