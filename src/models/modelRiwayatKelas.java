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
import java.util.UUID;

/**
 *
 * @author Acer
 */
public class modelRiwayatKelas {

    private String idRiwayat, idSiswa, idKelas, idTahun;

    public modelRiwayatKelas() {
    }

    public modelRiwayatKelas(String idRiwayat, String idSiswa, String idKelas, String idTahun) {
        this.idRiwayat = idRiwayat;
        this.idSiswa = idSiswa;
        this.idKelas = idKelas;
        this.idTahun = idTahun;
    }

    public void setIdRiwayat() {
        this.idRiwayat = UUID.randomUUID().toString();
    }

    public void setIdSiswa(String idSiswa) {
        this.idSiswa = idSiswa;
    }

    public void setIdKelas(String idKelas) {
        this.idKelas = idKelas;
    }

    public void setIdTahun(String idTahun) {
        this.idTahun = idTahun;
    }

    public String getIdRiwayat() {
        return idRiwayat;
    }

    public String getIdSiswa() {
        return idSiswa;
    }

    public String getIdKelas() {
        return idKelas;
    }

    public String getIdTahun() {
        return idTahun;
    }

    private String nisn, namaSiswa, kelas, tahunAjaran;

    public String getNisn() {
        return nisn;
    }

    public String getNamaSiswa() {
        return namaSiswa;
    }

    public String getKelas() {
        return kelas;
    }

    public String getTahunAjaran() {
        return tahunAjaran;
    }

    //method tambah riwayat kelas yang digunakan bareng dengan menambah dan mengubah kelas siswa
    public boolean tambah(Connection conn) throws SQLException {
        String sql = "INSERT INTO riwayat_kelas "
                + "(id_riwayat, id_siswa, id_kelas, id_tahun) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idRiwayat);
            ps.setString(2, idSiswa);
            ps.setString(3, idKelas);
            ps.setString(4, idTahun);
            return ps.executeUpdate() > 0;
        }
    }

    // Hapus semua riwayat milik satu siswa, dipanggil dari hapusSiswa()
    public static int hapusBySiswa(Connection conn, String idSiswa) throws SQLException {
        String sql = "DELETE FROM riwayat_kelas WHERE id_siswa = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idSiswa);
            return ps.executeUpdate();
        }
    }

    public List<modelRiwayatKelas> tampilSemua() {
        List<modelRiwayatKelas> daftar = new ArrayList<>();

        String sql = "SELECT rk.id_riwayat, rk.id_siswa, rk.id_kelas, rk.id_tahun, "
                + "s.nisn, s.nama_siswa, "
                + "CONCAT(k.tingkat, k.nama_kelas) AS kelas, "
                + "t.nama_tahun AS tahun_ajaran "
                + "FROM riwayat_kelas rk "
                + "JOIN siswa s ON rk.id_siswa = s.id_siswa "
                + "JOIN kelas k ON rk.id_kelas = k.id_kelas "
                + "JOIN tahun_ajaran t ON rk.id_tahun = t.id_tahun "
                + "ORDER BY t.nama_tahun DESC, s.nama_siswa, rk.tanggal_dibuat DESC";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                modelRiwayatKelas r = new modelRiwayatKelas(
                        rs.getString("id_riwayat"),
                        rs.getString("id_siswa"),
                        rs.getString("id_kelas"),
                        rs.getString("id_tahun"));
                r.nisn = rs.getString("nisn");
                r.namaSiswa = rs.getString("nama_siswa");
                r.kelas = rs.getString("kelas");
                r.tahunAjaran = rs.getString("tahun_ajaran");
                daftar.add(r);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan riwayat kelas: " + e.getMessage());
        }
        return daftar;
    }

}
