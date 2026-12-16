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
import java.util.List;

/**
 *
 * @author Acer
 */
public class modelWaliKelas {

    private String idWali, idKelas, idGuru, idTahun, namaGuru, namaKelas, tahunAjaran;

    public modelWaliKelas() {
    }

    public modelWaliKelas(String idWali, String idKelas, String idGuru, String idTahun) {
        this.idWali = idWali;
        this.idKelas = idKelas;
        this.idGuru = idGuru;
        this.idTahun = idTahun;
    }

    public modelWaliKelas(String idWali, String idKelas, String idGuru, String idTahun, String namaGuru, String namaKelas, String tahunAjaran) {
        this.idWali = idWali;
        this.idKelas = idKelas;
        this.idGuru = idGuru;
        this.idTahun = idTahun;
        this.namaGuru = namaGuru;
        this.namaKelas = namaKelas;
        this.tahunAjaran = tahunAjaran;
    }

    public String getIdWali() {
        return idWali;
    }

    public void setIdWali() {
        this.idWali = UUID.randomUUID().toString();
    }

    public String getIdKelas() {
        return idKelas;
    }

    public void setIdKelas(String idKelas) {
        this.idKelas = idKelas;
    }

    public String getIdGuru() {
        return idGuru;
    }

    public void setIdGuru(String idGuru) {
        this.idGuru = idGuru;
    }

    public String getIdTahun() {
        return idTahun;
    }

    public void setIdTahun(String idTahun) {
        this.idTahun = idTahun;
    }

    public String getNamaGuru() {
        return namaGuru;
    }

    public void setNamaGuru(String namaGuru) {
        this.namaGuru = namaGuru;
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public void setNamaKelas(String namaKelas) {
        this.namaKelas = namaKelas;
    }

    public String getTahunAjaran() {
        return tahunAjaran;
    }

    public void setTahunAjaran(String tahunAjaran) {
        this.tahunAjaran = tahunAjaran;
    }

    private int tingkat, jumlahSiswa;

    public void setTingkat(int tingkat) {
        this.tingkat = tingkat;
    }

    public int getTingkat() {
        return tingkat;
    }

    public void setJumlahSiswa(int jumlahSiswa) {
        this.jumlahSiswa = jumlahSiswa;
    }

    public int getJumlahSiswa() {
        return jumlahSiswa;
    }

    // true kalau kelas ini sudah punya wali di tahun ajaran ini; sekaligus mengisi idWali yang ada
    private boolean ada() {
        String sql = "SELECT id_wali FROM wali_kelas WHERE id_kelas = ? AND id_tahun = ? LIMIT 1";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idKelas);
            ps.setString(2, idTahun);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    idWali = rs.getString("id_wali");
                    return true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal memeriksa wali kelas: " + e.getMessage());
        }
        return false;
    }

    // Sudah ada wali untuk kelas dan tahun ini -> ubah, belum -> tambah
    public boolean simpan() {
        if (ada()) {
            return ubah();
        }
        setIdWali();                 // id baru
        return tambah();
    }

    public boolean tambah() {
        String sql = "INSERT INTO wali_kelas (id_wali, id_kelas, id_guru, id_tahun) VALUES (?,?,?,?)";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idWali);
            ps.setString(2, idKelas);
            ps.setString(3, idGuru);
            ps.setString(4, idTahun);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal menambah wali kelas: " + e.getMessage());
            return false;
        }
    }

    public boolean ubah() {
        String sql = "UPDATE wali_kelas SET id_kelas = ?, id_guru = ?, id_tahun = ? WHERE id_wali = ?";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idKelas);
            ps.setString(2, idGuru);
            ps.setString(3, idTahun);
            ps.setString(4, idWali);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal mengubah wali kelas: " + e.getMessage());
            return false;
        }
    }

    public boolean hapus() {
        String sql = "DELETE FROM wali_kelas WHERE id_wali = ? ";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idWali);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            return false;
        }
    }

    // Satu baris per kelas untuk satu tahun ajaran. idWali null berarti kelas belum punya wali.
    public List<modelWaliKelas> tampilPerKelas(String idTahun) {
        List<modelWaliKelas> daftar = new ArrayList<>();

        // Filter tahun ajaran WAJIB di ON, bukan WHERE, supaya kelas tanpa wali tidak ikut tersaring
        String sql = "SELECT k.id_kelas, k.tingkat, k.nama_kelas, "
                + "wk.id_wali, wk.id_guru, g.nama_guru, "
                + "(SELECT COUNT(*) FROM riwayat_kelas rk "
                + " WHERE rk.id_kelas = k.id_kelas AND rk.id_tahun = ?) AS jumlah_siswa "
                + "FROM wali_kelas wk "
                + "RIGHT JOIN kelas k ON k.id_kelas = wk.id_kelas AND wk.id_tahun = ? "
                + "LEFT JOIN guru g ON g.id_guru = wk.id_guru "
                + "ORDER BY k.tingkat ASC, k.nama_kelas ASC";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idTahun);
            ps.setString(2, idTahun);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelWaliKelas w = new modelWaliKelas();
                    w.idKelas = rs.getString("id_kelas");
                    w.tingkat = rs.getInt("tingkat");
                    w.namaKelas = rs.getString("nama_kelas");
                    w.idWali = rs.getString("id_wali");          // null kalau belum ada wali
                    w.idGuru = rs.getString("id_guru");
                    w.namaGuru = rs.getString("nama_guru");
                    w.jumlahSiswa = rs.getInt("jumlah_siswa");
                    w.idTahun = idTahun;
                    daftar.add(w);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan wali per kelas: " + e.getMessage());
        }
        return daftar;
    }

    // Daftar siswa di satu kelas pada satu tahun ajaran: tiap baris {nisn, nama, jenis kelamin}
    public List<String[]> daftarSiswa(String idKelas, String idTahun) {
        List<String[]> daftar = new ArrayList<>();
        String sql = "SELECT s.nisn, s.nama_siswa, s.jenis_kelamin "
                + "FROM riwayat_kelas rk "
                + "JOIN siswa s ON s.id_siswa = rk.id_siswa "
                + "WHERE rk.id_kelas = ? AND rk.id_tahun = ? "
                + "ORDER BY s.nama_siswa ASC";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idKelas);
            ps.setString(2, idTahun);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new String[]{
                        rs.getString("nisn"),
                        rs.getString("nama_siswa"),
                        "L".equals(rs.getString("jenis_kelamin")) ? "Laki-laki" : "Perempuan"
                    });
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan siswa per kelas: " + e.getMessage());
        }
        return daftar;
    }

//    DELIMITER $$
//
//    CREATE FUNCTION fn_jumlah_siswa(p_id_kelas VARCHAR(50), p_id_tahun VARCHAR(50))
//    RETURNS INT
//    READS SQL DATA
//    BEGIN
//        RETURN (SELECT COUNT(*)
//                FROM riwayat_kelas
//                WHERE id_kelas = p_id_kelas AND id_tahun = p_id_tahun);
//    END$$
//
//    CREATE FUNCTION fn_nama_wali(p_id_kelas VARCHAR(50), p_id_tahun VARCHAR(50))
//    RETURNS VARCHAR(255)
//    READS SQL DATA
//    BEGIN
//        RETURN (SELECT g.nama_guru
//                FROM wali_kelas wk
//                JOIN guru g ON g.id_guru = wk.id_guru
//                WHERE wk.id_kelas = p_id_kelas AND wk.id_tahun = p_id_tahun
//                LIMIT 1);
//    END$$
//
//    DELIMITER ;
    
    // Memanggil function database fn_jumlah_siswa
    public int hitungSiswa(String idKelas, String idTahun) {
        String sql = "SELECT fn_jumlah_siswa(?, ?)";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idKelas);
            ps.setString(2, idTahun);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal menghitung siswa: " + e.getMessage());
        }
        return 0;
    }

// Memanggil function database fn_nama_wali; null kalau kelas belum punya wali
    public String cariNamaWali(String idKelas, String idTahun) {
        String sql = "SELECT fn_nama_wali(?, ?)";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idKelas);
            ps.setString(2, idTahun);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(1);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal mencari nama wali: " + e.getMessage());
        }
        return null;
    }
}
