/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import config.koneksi;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 *
 * @author Acer
 */
public class modelJadwalUjian {

    private String idJdwlUjian, idKegiatan, idKelas, idMapel, idPengawas, ruang;
    private Date tanggal;
    private Time jamMulai, jamSelesai;

    // hanya terisi saat membaca dari database (untuk tampilan tabel)
    private int tingkat;
    private String namaKelas, namaMapel, namaPengawas;

    // alasan terakhir jadwal gagal disimpan, untuk ditampilkan ke pengguna
    private String pesanError;

    public modelJadwalUjian() {
    }

    public String getIdJdwlUjian() {
        return idJdwlUjian;
    }

    public void setIdJdwlUjian() {
        this.idJdwlUjian = UUID.randomUUID().toString();
    }

    public void setIdJdwlUjian(String id) {
        this.idJdwlUjian = id;
    }

    public String getIdKegiatan() {
        return idKegiatan;
    }

    public void setIdKegiatan(String idKegiatan) {
        this.idKegiatan = idKegiatan;
    }

    public Date getTanggal() {
        return tanggal;
    }

    public void setTanggal(Date tanggal) {
        this.tanggal = tanggal;
    }

    public Time getJamMulai() {
        return jamMulai;
    }

    public void setJamMulai(Time jamMulai) {
        this.jamMulai = jamMulai;
    }

    public Time getJamSelesai() {
        return jamSelesai;
    }

    public void setJamSelesai(Time jamSelesai) {
        this.jamSelesai = jamSelesai;
    }

    public String getIdKelas() {
        return idKelas;
    }

    public void setIdKelas(String idKelas) {
        this.idKelas = idKelas;
    }

    public String getIdMapel() {
        return idMapel;
    }

    public void setIdMapel(String idMapel) {
        this.idMapel = idMapel;
    }

    public String getIdPengawas() {
        return idPengawas;
    }

    public void setIdPengawas(String idPengawas) {
        this.idPengawas = idPengawas;
    }

    public String getRuang() {
        return ruang;
    }

    public void setRuang(String ruang) {
        this.ruang = ruang;
    }

    public String getNamaMapel() {
        return namaMapel;
    }

    public String getNamaPengawas() {
        return namaPengawas;
    }

    public String getPesanError() {
        return pesanError;
    }

    // contoh: "VIII A"
    public String getLabelKelas() {
        return modelKelas.toRomawi(tingkat) + " " + namaKelas;
    }

    // cek bentrok waktu (jam saling tumpang tindih, bukan hanya jam mulai yang sama)
    private String cekBentrok(Connection conn) throws SQLException {
        String[][] aturan = {
            {"id_kelas", idKelas, "Kelas ini sudah punya ujian lain di jam yang bertumpuk."},
            {"id_pengawas", idPengawas, "Pengawas ini sudah bertugas di jam yang bertumpuk."},
            {"ruang", ruang, "Ruang ini sudah dipakai di jam yang bertumpuk."}
        };
        for (String[] a : aturan) {
            if (a[1] == null) {
                continue;       // ruang boleh kosong
            }
            String sql = "SELECT COUNT(*) FROM jadwal_ujian WHERE " + a[0] + " = ? AND tanggal = ? "
                    + "AND jam_mulai < ? AND jam_selesai > ? AND id_jdwl_ujian <> ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, a[1]);
                ps.setDate(2, tanggal);
                ps.setTime(3, jamSelesai);
                ps.setTime(4, jamMulai);
                ps.setString(5, idJdwlUjian);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return a[2];
                    }
                }
            }
        }
        return null;
    }

    private Integer tingkatKelas(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT tingkat FROM kelas WHERE id_kelas = ?")) {
            ps.setString(1, idKelas);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    public boolean tambah() {
        String sql = "INSERT INTO jadwal_ujian (id_jdwl_ujian, id_kegiatan, tanggal, jam_mulai, jam_selesai, "
                + "id_kelas, id_mapel, id_pengawas, ruang) VALUES (?,?,?,?,?,?,?,?,?)";
        return simpan(sql, true);
    }

    public boolean ubah() {
        String sql = "UPDATE jadwal_ujian SET id_kegiatan=?, tanggal=?, jam_mulai=?, jam_selesai=?, "
                + "id_kelas=?, id_mapel=?, id_pengawas=?, ruang=? WHERE id_jdwl_ujian=?";
        return simpan(sql, false);
    }

    private boolean simpan(String sql, boolean baru) {
        pesanError = null;
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                pesanError = "Tidak bisa terhubung ke database.";
                return false;
            }
            String alasan = modelHariLibur.alasan(tanggal.toLocalDate(), tingkatKelas(conn));
            if (alasan != null) {
                pesanError = "Ujian tidak bisa dijadwalkan di tanggal ini karena " + alasan + ".";
                return false;
            }
            pesanError = cekBentrok(conn);
            if (pesanError != null) {
                return false;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                int i = 1;
                if (baru) {
                    ps.setString(i++, idJdwlUjian);
                }
                ps.setString(i++, idKegiatan);
                ps.setDate(i++, tanggal);
                ps.setTime(i++, jamMulai);
                ps.setTime(i++, jamSelesai);
                ps.setString(i++, idKelas);
                ps.setString(i++, idMapel);
                ps.setString(i++, idPengawas);
                ps.setString(i++, ruang);
                if (!baru) {
                    ps.setString(i, idJdwlUjian);
                }
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Gagal menyimpan jadwal ujian! " + e.getMessage());
            pesanError = (e.getErrorCode() == 1062)
                    ? "Jadwal bentrok dengan jadwal ujian lain." : "Jadwal belum tersimpan.";
        }
        return false;
    }

    public boolean hapus() {
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM jadwal_ujian WHERE id_jdwl_ujian=?")) {
                ps.setString(1, idJdwlUjian);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Gagal Menghapus Data! " + e.getMessage());
        }
        return false;
    }

    public static List<modelJadwalUjian> tampil(String idKegiatan) {
        List<modelJadwalUjian> daftar = new ArrayList<>();
        String sql = "SELECT j.*, k.tingkat, k.nama_kelas, m.nama_mapel, g.nama_guru "
                + "FROM jadwal_ujian j "
                + "JOIN kelas k ON k.id_kelas = j.id_kelas "
                + "JOIN mapel m ON m.id_mapel = j.id_mapel "
                + "JOIN guru g ON g.id_guru = j.id_pengawas "
                + "WHERE j.id_kegiatan = ? "
                + "ORDER BY j.tanggal, j.jam_mulai, k.tingkat, k.nama_kelas";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return daftar;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idKegiatan);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        modelJadwalUjian j = new modelJadwalUjian();
                        j.idJdwlUjian = rs.getString("id_jdwl_ujian");
                        j.idKegiatan = rs.getString("id_kegiatan");
                        j.tanggal = rs.getDate("tanggal");
                        j.jamMulai = rs.getTime("jam_mulai");
                        j.jamSelesai = rs.getTime("jam_selesai");
                        j.idKelas = rs.getString("id_kelas");
                        j.idMapel = rs.getString("id_mapel");
                        j.idPengawas = rs.getString("id_pengawas");
                        j.ruang = rs.getString("ruang");
                        j.tingkat = rs.getInt("tingkat");
                        j.namaKelas = rs.getString("nama_kelas");
                        j.namaMapel = rs.getString("nama_mapel");
                        j.namaPengawas = rs.getString("nama_guru");
                        daftar.add(j);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan jadwal ujian: " + e.getMessage());
        }
        return daftar;
    }
}
