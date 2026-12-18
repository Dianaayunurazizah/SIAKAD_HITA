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
public class modelLaporanGuru {

    private String namaGuru;
    private String nipNiy;
    private long hadir, sakit, izin, alpa;

    public String getNamaGuru() {
        return namaGuru;
    }

    public void setNamaGuru(String namaGuru) {
        this.namaGuru = namaGuru;
    }

    public String getNipNiy() {
        return nipNiy;
    }

    public void setNipNiy(String nipNiy) {
        this.nipNiy = nipNiy;
    }

    public long getHadir() {
        return hadir;
    }

    public void setHadir(long hadir) {
        this.hadir = hadir;
    }

    public long getSakit() {
        return sakit;
    }

    public void setSakit(long sakit) {
        this.sakit = sakit;
    }

    public long getIzin() {
        return izin;
    }

    public void setIzin(long izin) {
        this.izin = izin;
    }

    public long getAlpa() {
        return alpa;
    }

    public void setAlpa(long alpa) {
        this.alpa = alpa;
    }

    public long getTotal() {
        return hadir + sakit + izin + alpa;
    }

    public String getNama_guru() {
        return namaGuru;
    }

    public String getNip_niy() {
        return nipNiy;
    }

    // pecahan 0..1 (laporan memformatnya "0.0%")
    public double getKehadiran() {
        long t = getTotal();
        return t == 0 ? 0.0 : (double) hadir / t;
    }

    // filter kelas/mapel = guru yang ditugaskan di kelas/mapel tersebut
    private String filter(String idKelas, String idMapel) {
        if (idKelas == null && idMapel == null) {
            return "";
        }
        return "AND EXISTS (SELECT 1 FROM penugasan_guru p "
                + "WHERE p.id_guru = g.id_guru AND p.id_tahun = ? "
                + (idKelas != null ? "AND p.id_kelas = ? " : "")
                + (idMapel != null ? "AND p.id_mapel = ? " : "")
                + ") ";
    }

    private List<String> param(String tglAwal, String tglAkhir, String idTahun,
            String idKelas, String idMapel) {
        List<String> p = new ArrayList<>();
        p.add(tglAwal);
        p.add(tglAkhir);
        if (idKelas != null || idMapel != null) {
            p.add(idTahun);
            if (idKelas != null) {
                p.add(idKelas);
            }
            if (idMapel != null) {
                p.add(idMapel);
            }
        }
        return p;
    }

    private PreparedStatement siapkan(Connection conn, String sql, List<String> param)
            throws SQLException {
        PreparedStatement ps = conn.prepareStatement(sql);
        for (int i = 0; i < param.size(); i++) {
            ps.setString(i + 1, param.get(i));
        }
        return ps;
    }

    // idKelas / idMapel null = semua
    public List<modelLaporanGuru> tampilLaporan(String tglAwal, String tglAkhir,
            String idTahun, String idKelas, String idMapel) {
        List<modelLaporanGuru> data = new ArrayList<>();
        isiAlpaRentang(tglAwal, tglAkhir);
        String sql = "SELECT g.nama_guru, g.nip_niy, "
                + "COALESCE(SUM(a.status = 'H'), 0) AS h, "
                + "COALESCE(SUM(a.status = 'S'), 0) AS s, "
                + "COALESCE(SUM(a.status = 'I'), 0) AS i, "
                + "COALESCE(SUM(a.status = 'A'), 0) AS al "
                + "FROM guru g LEFT JOIN absensi_guru a ON a.id_guru = g.id_guru "
                + "AND a.tanggal BETWEEN ? AND ? "
                + "WHERE (g.status_guru = 'A' OR a.id_absensi_guru IS NOT NULL) "
                + filter(idKelas, idMapel)
                + "GROUP BY g.id_guru, g.nama_guru, g.nip_niy ORDER BY g.nama_guru";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = siapkan(conn, sql,
                param(tglAwal, tglAkhir, idTahun, idKelas, idMapel)); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modelLaporanGuru m = new modelLaporanGuru();
                m.setNamaGuru(rs.getString("nama_guru"));
                m.setNipNiy(rs.getString("nip_niy"));
                m.setHadir(rs.getLong("h"));
                m.setSakit(rs.getLong("s"));
                m.setIzin(rs.getLong("i"));
                m.setAlpa(rs.getLong("al"));
                data.add(m);
            }
        } catch (SQLException e) {
            System.out.println("Gagal ambil laporan guru: " + e.getMessage());
        }
        return data;
    }

    // isi Alpa otomatis untuk semua hari kerja dalam rentang tanggal (skip Minggu & libur)
    private void isiAlpaRentang(String tglAwal, String tglAkhir) {
        try {
            java.time.LocalDate awal = java.time.LocalDate.parse(tglAwal);
            java.time.LocalDate akhir = java.time.LocalDate.parse(tglAkhir);
            java.time.LocalDate hariIni = java.time.LocalDate.now();

            // jangan isi untuk tanggal masa depan
            if (akhir.isAfter(hariIni)) {
                akhir = hariIni;
            }

            for (java.time.LocalDate d = awal; !d.isAfter(akhir); d = d.plusDays(1)) {
                if (d.getDayOfWeek() == java.time.DayOfWeek.SUNDAY) {
                    continue; // Minggu libur, skip
                }
                modelAbsGuru.isiAlpaOtomatis(d.toString());
            }
        } catch (Exception e) {
            System.out.println("Gagal isi alpa otomatis: " + e.getMessage());
        }
    }

    // jumlah hari yang tercatat absensinya (untuk keterangan "xx Hari" di panel)
    public int hitungHari(String tglAwal, String tglAkhir, String idTahun,
            String idKelas, String idMapel) {
        String sql = "SELECT COUNT(DISTINCT a.tanggal) FROM guru g "
                + "JOIN absensi_guru a ON a.id_guru = g.id_guru "
                + "WHERE a.tanggal BETWEEN ? AND ? " + filter(idKelas, idMapel);
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = siapkan(conn, sql,
                param(tglAwal, tglAkhir, idTahun, idKelas, idMapel)); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Gagal hitung hari: " + e.getMessage());
        }
        return 0;
    }
}
