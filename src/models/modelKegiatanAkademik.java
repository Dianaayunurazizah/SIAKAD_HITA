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
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 *
 * @author Acer
 */
public class modelKegiatanAkademik {

    private String idKegiatan, idTahun, judul, jenis, efek, keterangan;
    private Date tanggalMulai, tanggalSelesai;
    private Integer tingkat;          // null = semua kelas
    private boolean perluDicek;

    public modelKegiatanAkademik() {
    }

    public String getIdKegiatan() {
        return idKegiatan;
    }

    public void setIdKegiatan() {
        this.idKegiatan = UUID.randomUUID().toString();
    }

    public void setIdKegiatan(String id) {
        this.idKegiatan = id;
    }

    public String getIdTahun() {
        return idTahun;
    }

    public void setIdTahun(String idTahun) {
        this.idTahun = idTahun;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getJenis() {
        return jenis;
    }

    public void setJenis(String jenis) {
        this.jenis = jenis;
    }

    public String getEfek() {
        return efek;
    }

    public void setEfek(String efek) {
        this.efek = efek;
    }

    public Date getTanggalMulai() {
        return tanggalMulai;
    }

    public void setTanggalMulai(Date tanggalMulai) {
        this.tanggalMulai = tanggalMulai;
    }

    public Date getTanggalSelesai() {
        return tanggalSelesai;
    }

    public void setTanggalSelesai(Date tanggalSelesai) {
        this.tanggalSelesai = tanggalSelesai;
    }

    public Integer getTingkat() {
        return tingkat;
    }

    public void setTingkat(Integer tingkat) {
        this.tingkat = tingkat;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public boolean isPerluDicek() {
        return perluDicek;
    }

    public void setPerluDicek(boolean perluDicek) {
        this.perluDicek = perluDicek;
    }

    // efek bawaan saat jenis dipilih (pengguna masih bisa mengubahnya)
    public static String efekBawaan(String jenis) {
        if ("libur_nasional".equals(jenis) || "libur_sekolah".equals(jenis)) {
            return "libur_total";
        }
        if ("ujian".equals(jenis)) {
            return "ujian";
        }
        return "normal";
    }

    public boolean tambah() {
        String sql = "INSERT INTO kegiatan_akademik (id_kegiatan, id_tahun, judul, jenis, efek, "
                + "tanggal_mulai, tanggal_selesai, tingkat, keterangan, perlu_dicek, created_at, updated_at) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,NOW(),NOW())";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idKegiatan);
                ps.setString(2, idTahun);
                ps.setString(3, judul);
                ps.setString(4, jenis);
                ps.setString(5, efek);
                ps.setDate(6, tanggalMulai);
                ps.setDate(7, tanggalSelesai);
                if (tingkat == null) {
                    ps.setNull(8, Types.TINYINT);
                } else {
                    ps.setInt(8, tingkat);
                }
                ps.setString(9, keterangan);
                ps.setBoolean(10, perluDicek);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Gagal Menambahkan Data! " + e.getMessage());
        }
        return false;
    }

    public boolean ubah() {
        String sql = "UPDATE kegiatan_akademik SET id_tahun=?, judul=?, jenis=?, efek=?, tanggal_mulai=?, "
                + "tanggal_selesai=?, tingkat=?, keterangan=?, perlu_dicek=?, updated_at=NOW() "
                + "WHERE id_kegiatan=?";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idTahun);
                ps.setString(2, judul);
                ps.setString(3, jenis);
                ps.setString(4, efek);
                ps.setDate(5, tanggalMulai);
                ps.setDate(6, tanggalSelesai);
                if (tingkat == null) {
                    ps.setNull(7, Types.TINYINT);
                } else {
                    ps.setInt(7, tingkat);
                }
                ps.setString(8, keterangan);
                ps.setBoolean(9, perluDicek);
                ps.setString(10, idKegiatan);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Gagal Mengubah Data! " + e.getMessage());
        }
        return false;
    }

    // jadwal ujian milik agenda ini ikut terhapus (FK ON DELETE CASCADE)
    public boolean hapus() {
        String sql = "DELETE FROM kegiatan_akademik WHERE id_kegiatan=?";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idKegiatan);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Gagal Menghapus Data! " + e.getMessage());
        }
        return false;
    }

    // semua agenda satu tahun ajaran (nama_tahun, mis. "2026/2027"): semester Ganjil + Genap digabung
    public static List<modelKegiatanAkademik> tampilSemuaNama(String namaTahun) {
        List<modelKegiatanAkademik> daftar = new ArrayList<>();
        String sql = "SELECT k.* FROM kegiatan_akademik k JOIN tahun_ajaran t ON t.id_tahun = k.id_tahun "
                + "WHERE t.nama_tahun = ? ORDER BY k.tanggal_mulai ASC, k.judul ASC";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return daftar;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, namaTahun);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        modelKegiatanAkademik k = new modelKegiatanAkademik();
                        k.setIdKegiatan(rs.getString("id_kegiatan"));
                        k.setIdTahun(rs.getString("id_tahun"));
                        k.setJudul(rs.getString("judul"));
                        k.setJenis(rs.getString("jenis"));
                        k.setEfek(rs.getString("efek"));
                        k.setTanggalMulai(rs.getDate("tanggal_mulai"));
                        k.setTanggalSelesai(rs.getDate("tanggal_selesai"));
                        int t = rs.getInt("tingkat");
                        k.setTingkat(rs.wasNull() ? null : t);
                        k.setKeterangan(rs.getString("keterangan"));
                        k.setPerluDicek(rs.getBoolean("perlu_dicek"));
                        daftar.add(k);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan agenda: " + e.getMessage());
        }
        return daftar;
    }

    public static int jumlahNama(String namaTahun) {
        return hitung("SELECT COUNT(*) FROM kegiatan_akademik k JOIN tahun_ajaran t "
                + "ON t.id_tahun = k.id_tahun WHERE t.nama_tahun = ?", namaTahun);
    }

    // jumlah jadwal ujian yang sudah dibuat untuk satu agenda
    public static int jumlahJadwalUjian(String idKegiatan) {
        return hitung("SELECT COUNT(*) FROM jadwal_ujian WHERE id_kegiatan=?", idKegiatan);
    }

    private static int hitung(String sql, String param) {
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return 0;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, param);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal menghitung: " + e.getMessage());
        }
        return 0;
    }

    // nama tahun ajaran sebelumnya, mis. "2025/2026" untuk "2026/2027" (null jika tidak ada)
    public static String namaTahunSebelumnya(String namaTahun) {
        return satuKolom("SELECT MAX(nama_tahun) FROM tahun_ajaran WHERE nama_tahun < ?", namaTahun);
    }

    // nama tahun ajaran dari id_tahun
    public static String namaTahun(String idTahun) {
        return satuKolom("SELECT nama_tahun FROM tahun_ajaran WHERE id_tahun = ?", idTahun);
    }

    private static String satuKolom(String sql, String param) {
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return null;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, param);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getString(1) : null;
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal membaca data: " + e.getMessage());
        }
        return null;
    }

    // salin agenda tahun lalu ke tahun ini: Ganjil ke Ganjil, Genap ke Genap, tanggal digeser
    // sesuai selisih tahun, ditandai perlu dicek. Mengembalikan jumlah salinan, atau -1 jika gagal
    public static int salinDariNama(String asal, String tujuan) {
        int geser = 1;
        try {
            geser = Integer.parseInt(tujuan.substring(0, 4)) - Integer.parseInt(asal.substring(0, 4));
        } catch (RuntimeException e) {
            // nama tahun tidak berformat "2026/2027": pakai geser 1 tahun
        }
        String sql = "INSERT INTO kegiatan_akademik (id_kegiatan, id_tahun, judul, jenis, efek, "
                + "tanggal_mulai, tanggal_selesai, tingkat, keterangan, perlu_dicek, created_at, updated_at) "
                + "SELECT UUID(), tj.id_tahun, k.judul, k.jenis, k.efek, "
                + "DATE_ADD(k.tanggal_mulai, INTERVAL ? YEAR), DATE_ADD(k.tanggal_selesai, INTERVAL ? YEAR), "
                + "k.tingkat, k.keterangan, 1, NOW(), NOW() "
                + "FROM kegiatan_akademik k "
                + "JOIN tahun_ajaran a ON a.id_tahun = k.id_tahun "
                + "JOIN tahun_ajaran tj ON tj.semester = a.semester AND tj.nama_tahun = ? "
                + "WHERE a.nama_tahun = ?";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return -1;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, geser);
                ps.setInt(2, geser);
                ps.setString(3, tujuan);
                ps.setString(4, asal);
                return ps.executeUpdate();
            }
        } catch (SQLException e) {
            System.out.println("Gagal menyalin agenda: " + e.getMessage());
        }
        return -1;
    }

    // efek agenda pada satu tanggal: "libur_total", "ujian", atau "normal".
    // dipakai nanti oleh panel absensi (tingkat null = hanya agenda yang berlaku untuk semua kelas)
    public static String efekPadaTanggal(Date tanggal, Integer tingkat) {
        String sql = "SELECT efek FROM kegiatan_akademik WHERE ? BETWEEN tanggal_mulai AND tanggal_selesai "
                + "AND (tingkat IS NULL OR tingkat = ?) AND efek <> 'normal'";
        String hasil = "normal";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return hasil;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDate(1, tanggal);
                ps.setObject(2, tingkat);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String e = rs.getString(1);
                        if ("libur_total".equals(e)) {
                            return e;
                        }
                        hasil = e;
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal membaca efek tanggal: " + e.getMessage());
        }
        return hasil;
    }
}
