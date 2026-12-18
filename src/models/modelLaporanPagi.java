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

/**
 *
 * @author ASUS
 */
public class modelLaporanPagi {

    private String labelKelas;
    private String namaSiswa;
    private String nisn;
    private final List<String> hari = new ArrayList<>();   // 31 isi: "H","S","I","A" atau null
    private long hadir, sakit, izin, alpa;

    public modelLaporanPagi() {
        for (int i = 0; i < 31; i++) {
            hari.add(null);
        }
    }

    public String getLabel_kelas() {
        return labelKelas;
    }

    public String getNama_siswa() {
        return namaSiswa;
    }

    public String getNisn() {
        return nisn;
    }

    public List<String> getHari() {
        return hari;
    }

    public long getHadir() {
        return hadir;
    }

    public long getSakit() {
        return sakit;
    }

    public long getIzin() {
        return izin;
    }

    public long getAlpa() {
        return alpa;
    }

    public long getTotal() {
        return hadir + sakit + izin + alpa;
    }

    // pecahan 0..1 (laporan memformatnya "0.0%")
    public double getKehadiran() {
        long t = getTotal();
        return t == 0 ? 0.0 : (double) hadir / t;
    }

    private void catat(int tanggal, String status) {
        if (status == null) {
            return;
        }
        if (tanggal >= 1 && tanggal <= 31) {
            hari.set(tanggal - 1, status);
        }
        switch (status) {
            case "H":
                hadir++;
                break;
            case "S":
                sakit++;
                break;
            case "I":
                izin++;
                break;
            case "A":
                alpa++;
                break;
            default:
                break;
        }
    }

    private PreparedStatement siapkan(Connection conn, String sql, List<String> param)
            throws SQLException {
        PreparedStatement ps = conn.prepareStatement(sql);
        for (int i = 0; i < param.size(); i++) {
            ps.setString(i + 1, param.get(i));
        }
        return ps;
    }

    // idKelas null = semua kelas. Urut: tingkat, kelas, nama siswa.
    public List<modelLaporanPagi> tampilLaporan(String tglAwal, String tglAkhir,
            String idTahun, String idKelas) {
        List<modelLaporanPagi> data = new ArrayList<>();
        String sql = "SELECT s.id_siswa, s.nama_siswa, s.nisn, "
                + "COALESCE(CONCAT('Kelas ', k.tingkat, ' ', k.nama_kelas), 'Tanpa Kelas') AS label_kelas, "
                + "DAY(a.tanggal) AS tgl, a.status "
                + "FROM siswa s "
                + "LEFT JOIN riwayat_kelas rk ON rk.id_siswa = s.id_siswa AND rk.id_tahun = ? "
                + "LEFT JOIN kelas k ON k.id_kelas = rk.id_kelas "
                + "LEFT JOIN absensi_pagi a ON a.id_siswa = s.id_siswa AND a.tanggal BETWEEN ? AND ? "
                + "WHERE (s.status_siswa = 'A' OR a.id_siswa IS NOT NULL) "
                + (idKelas != null ? "AND rk.id_kelas = ? " : "")
                + "ORDER BY COALESCE(k.tingkat, 99), k.nama_kelas, s.nama_siswa, s.id_siswa, a.tanggal";

        List<String> param = new ArrayList<>();
        param.add(idTahun);
        param.add(tglAwal);
        param.add(tglAkhir);
        if (idKelas != null) {
            param.add(idKelas);
        }

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = siapkan(conn, sql, param); ResultSet rs = ps.executeQuery()) {
            String kunci = null;
            modelLaporanPagi cur = null;
            while (rs.next()) {
                String k = rs.getString("id_siswa") + "|" + rs.getString("label_kelas");
                if (!k.equals(kunci)) {              // siswa (di kelas) baru
                    cur = new modelLaporanPagi();
                    cur.labelKelas = rs.getString("label_kelas");
                    cur.namaSiswa = rs.getString("nama_siswa");
                    cur.nisn = rs.getString("nisn");
                    data.add(cur);
                    kunci = k;
                }
                cur.catat(rs.getInt("tgl"), rs.getString("status"));
            }
        } catch (SQLException e) {
            System.out.println("Gagal ambil laporan pagi: " + e.getMessage());
        }
        return data;
    }

    // jumlah hari sekolah yang tercatat absensinya (untuk keterangan "xx Sesi" di panel)
    public int hitungSesi(String tglAwal, String tglAkhir, String idTahun, String idKelas) {
        String sql = "SELECT COUNT(DISTINCT a.tanggal) FROM siswa s "
                + "JOIN absensi_pagi a ON a.id_siswa = s.id_siswa "
                + "WHERE a.tanggal BETWEEN ? AND ? "
                + (idKelas != null
                        ? "AND EXISTS (SELECT 1 FROM riwayat_kelas rk WHERE rk.id_siswa = s.id_siswa "
                        + "AND rk.id_tahun = ? AND rk.id_kelas = ?) " : "");
        List<String> param = new ArrayList<>();
        param.add(tglAwal);
        param.add(tglAkhir);
        if (idKelas != null) {
            param.add(idTahun);
            param.add(idKelas);
        }
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = siapkan(conn, sql, param); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Gagal hitung sesi: " + e.getMessage());
        }
        return 0;
    }
}
