/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.util.UUID;
import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 *
 * @author Acer
 */
public class modelAbsGuru extends modelAbsensi {

    private String idAbsensiGuru, idGuru, jamMasuk, jamPulang;

    public modelAbsGuru(String idAbsensiGuru, String idGuru, String tanggal, String jamMasuk, String jamPulang, String status, String keterangan) {
        super(tanggal, status, keterangan);
        this.idAbsensiGuru = idAbsensiGuru;
        this.idGuru = idGuru;
        this.jamMasuk = jamMasuk;
        this.jamPulang = jamPulang;
    }

    public modelAbsGuru() {
    }

    public String getIdAbsensiGuru() {
        return idAbsensiGuru;
    }

    public void setIdAbsensiGuru() {
        this.idAbsensiGuru = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    public String getIdGuru() {
        return idGuru;
    }

    public void setIdGuru(String idGuru) {
        this.idGuru = idGuru;
    }

    public String getJamMasuk() {
        return jamMasuk;
    }

    public void setJamMasuk(String jamMasuk) {
        this.jamMasuk = jamMasuk;
    }

    public String getJamPulang() {
        return jamPulang;
    }

    public void setJamPulang(String jamPulang) {
        this.jamPulang = jamPulang;
    }

    @Override
    public boolean tambah() {
        // tolak hari Minggu
        if (isTanggalLibur(tanggal)) {
            System.out.println("Gagal Menambahkan Data! Tanggal libur");
            return false;
        }
        String sql = "INSERT INTO absensi_guru (id_absensi_guru, id_guru, tanggal, jam_masuk, jam_pulang, status, keterangan) VALUES (?,?,?,?,?,?,?)";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idAbsensiGuru);
            ps.setString(2, idGuru);
            ps.setString(3, tanggal);
            ps.setString(4, kosongJadiNull(jamMasuk));
            ps.setString(5, kosongJadiNull(jamPulang));
            ps.setString(6, status);
            ps.setString(7, keterangan);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Menambahkan Data!" + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean ubah() {
        String sql = "UPDATE absensi_guru SET id_guru = ?, tanggal = ?, jam_masuk = ?, "
                + "jam_pulang = ?, status = ?, keterangan = ? "
                + "WHERE id_absensi_guru = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idGuru);
            ps.setString(2, tanggal);
            ps.setString(3, kosongJadiNull(jamMasuk));
            ps.setString(4, kosongJadiNull(jamPulang));
            ps.setString(5, status);
            ps.setString(6, keterangan);
            ps.setString(7, idAbsensiGuru);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Mengubah Data!" + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean hapus() {
        String sql = "DELETE FROM absensi_guru WHERE id_absensi_guru= ?  ";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idAbsensiGuru);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Menghapus Data!" + e.getMessage());
        }
        return false;
    }

    public List<modelAbsGuru> tampilSemua() {
        List< modelAbsGuru> daftar = new ArrayList<>();

        String sql = "SELECT * FROM absensi_guru ORDER BY tanggal DESC, jam_masuk ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelAbsGuru absGuru = new modelAbsGuru(
                        rs.getString("id_absensi_guru"),
                        rs.getString("id_guru"),
                        rs.getString("tanggal"),
                        rs.getString("jam_masuk"),
                        rs.getString("jam_pulang"),
                        rs.getString("status"),
                        rs.getString("keterangan")
                );
                daftar.add(absGuru);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan absensi guru!" + e.getMessage());
        }
        return daftar;
    }

    public boolean absensiSudahAda() {
        String sql = "SELECT COUNT(*) FROM absensi_guru "
                + "WHERE id_guru = ? AND tanggal =? AND id_absensi_guru <> ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idGuru);
            ps.setString(2, tanggal);
            ps.setString(3, idAbsensiGuru == null ? "" : idAbsensiGuru);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.out.println("Gagal cek absensi guru: " + e.getMessage());
        }
        return false;
    }

// Atribut hanya untuk tampilan di panel, tidak disimpan ke tabel absensi_guru
    private String namaGuru;

    public String getNamaGuru() {
        return namaGuru;
    }

    public void setNamaGuru(String namaGuru) {
        this.namaGuru = namaGuru;
    }

//index fulltext index dengan natural language mode untuk pencarian pada kolom nama guru   
//ALTER TABLE guru 
//ADD FULLTEXT INDEX idx_ft_nama_guru (nama_guru);  
    // Data untuk panel: sudah digabung dengan nama guru & nip_niy dan bisa difilter
    public List<modelAbsGuru> tampilFilter(String kata, String tanggal, String status) {
        List<modelAbsGuru> daftar = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT a.*, g.nama_guru FROM absensi_guru a "
                + "JOIN guru g ON a.id_guru = g.id_guru WHERE 1=1");
        List<String> param = new ArrayList<>();

        if (kata != null && !kata.trim().isEmpty()) {
            String keyword = kata.trim();
            if (keyword.length() < 3) {
                sql.append(" AND g.nama_guru LIKE ?");
                param.add(keyword + "%");
            } else {
                sql.append(" AND MATCH(g.nama_guru) AGAINST(?)");
                param.add(keyword);
            }
        }
        if (tanggal != null) {
            sql.append(" AND a.tanggal = ?");
            param.add(tanggal);
        }
        if (status != null) {
            sql.append(" AND a.status = ?");
            param.add(kodeStatus(status));
        }
        sql.append(" ORDER BY a.tanggal DESC, a.jam_masuk ASC, g.nama_guru ASC");

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < param.size(); i++) {
                ps.setString(i + 1, param.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelAbsGuru a = new modelAbsGuru(
                            rs.getString("id_absensi_guru"),
                            rs.getString("id_guru"),
                            rs.getString("tanggal"),
                            rs.getString("jam_masuk"),
                            rs.getString("jam_pulang"),
                            rs.getString("status"),
                            rs.getString("keterangan"));
                    a.setNamaGuru(rs.getString("nama_guru"));
                    daftar.add(a);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan absensi guru! " + e.getMessage());
        }
        return daftar;
    }

    // id guru yang sudah punya absensi pada tanggal tertentu (yyyy-MM-dd)
    public Set<String> idGuruSudahAbsen(String tanggal) {
        Set<String> hasil = new HashSet<>();
        String sql = "SELECT id_guru FROM absensi_guru WHERE tanggal = ?";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tanggal);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(rs.getString("id_guru"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal cek absensi tanggal: " + e.getMessage());
        }
        return hasil;
    }

    // Simpan banyak baris sekaligus. Kalau satu baris gagal, semuanya dibatalkan.
    public static boolean tambahBanyak(List<modelAbsGuru> daftar) {
        if (daftar == null || daftar.isEmpty()) {
            return false;
        }

        String tgl = daftar.get(0).tanggal;
        if (isTanggalLibur(tgl)) {
            System.out.println("Gagal Menambahkan Data! Tanggal libur");
            return false;
        }

        String sql = "INSERT INTO absensi_guru (id_absensi_guru, id_guru, tanggal, "
                + "jam_masuk, jam_pulang, status, keterangan) VALUES (?,?,?,?,?,?,?)";

        Connection conn = null;
        try {
            conn = koneksi.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (modelAbsGuru a : daftar) {
                    a.setIdAbsensiGuru();   // buat id baru untuk tiap baris
                    ps.setString(1, a.idAbsensiGuru);
                    ps.setString(2, a.idGuru);
                    ps.setString(3, a.tanggal);
                    ps.setString(4, a.kosongJadiNull(a.jamMasuk));
                    ps.setString(5, a.kosongJadiNull(a.jamPulang));
                    ps.setString(6, a.status);
                    ps.setString(7, a.keterangan);
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.out.println("Gagal menyimpan absensi guru! " + e.getMessage());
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

    public static boolean isTanggalLibur(String tanggal) {
        if (tanggal == null || tanggal.trim().isEmpty()) {
            return false;
        }
        try {
            java.time.LocalDate ld = java.time.LocalDate.parse(tanggal);
            if (ld.getDayOfWeek() == java.time.DayOfWeek.SUNDAY) {
                return true;
            }
            String efek = modelKegiatanAkademik.efekPadaTanggal(java.sql.Date.valueOf(ld), null);
            return "libur_total".equals(efek);
        } catch (Exception e) {
            return false;
        }
    }

    public static int isiAlpaOtomatis(String tanggal) {
        if (tanggal == null || tanggal.trim().isEmpty()) {
            return 0;
        }
        if (isTanggalLibur(tanggal)) {
            return 0; // hari libur/Minggu tidak perlu diisi Alpa
        }
        try {
            // jangan isi untuk tanggal yang belum lewat / masa depan
            java.time.LocalDate ld = java.time.LocalDate.parse(tanggal);
            if (ld.isAfter(java.time.LocalDate.now())) {
                return 0;
            }
        } catch (Exception e) {
            return 0;
        }

        // INSERT guru aktif yang belum punya absensi di tanggal itu
        String sql = "INSERT INTO absensi_guru "
                + "(id_absensi_guru, id_guru, tanggal, jam_masuk, jam_pulang, status, keterangan) "
                + "SELECT LEFT(REPLACE(UUID(), '-', ''), 10), g.id_guru, ?, NULL, NULL, 'A', 'Tidak absen (otomatis)' "
                + "FROM guru g "
                + "WHERE g.status_guru = 'A' "
                + "AND NOT EXISTS ("
                + "    SELECT 1 FROM absensi_guru a "
                + "    WHERE a.id_guru = g.id_guru AND a.tanggal = ?"
                + ")";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tanggal);
            ps.setString(2, tanggal);
            return ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Gagal mengisi Alpa otomatis: " + e.getMessage());
            return 0;
        }
    }
}
