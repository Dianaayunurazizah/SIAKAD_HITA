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

    public static class TahunItem {

        public final String idTahun;
        public final String namaTahun;
        public final String semester;
        public final boolean aktif;

        public TahunItem(String idTahun, String namaTahun, String semester, boolean aktif) {
            this.idTahun = idTahun;
            this.namaTahun = namaTahun;
            this.semester = semester;
            this.aktif = aktif;
        }
    }

    public static class KelasItem {

        public final String idKelas;
        public final String namaKelas;

        public KelasItem(String idKelas, String namaKelas) {
            this.idKelas = idKelas;
            this.namaKelas = namaKelas;
        }
    }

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

    private String ambilHari(int index) {
        return (index >= 0 && index < hari.size()) ? hari.get(index) : null;
    }

    public String getD1() {
        return ambilHari(0);
    }

    public String getD2() {
        return ambilHari(1);
    }

    public String getD3() {
        return ambilHari(2);
    }

    public String getD4() {
        return ambilHari(3);
    }

    public String getD5() {
        return ambilHari(4);
    }

    public String getD6() {
        return ambilHari(5);
    }

    public String getD7() {
        return ambilHari(6);
    }

    public String getD8() {
        return ambilHari(7);
    }

    public String getD9() {
        return ambilHari(8);
    }

    public String getD10() {
        return ambilHari(9);
    }

    public String getD11() {
        return ambilHari(10);
    }

    public String getD12() {
        return ambilHari(11);
    }

    public String getD13() {
        return ambilHari(12);
    }

    public String getD14() {
        return ambilHari(13);
    }

    public String getD15() {
        return ambilHari(14);
    }

    public String getD16() {
        return ambilHari(15);
    }

    public String getD17() {
        return ambilHari(16);
    }

    public String getD18() {
        return ambilHari(17);
    }

    public String getD19() {
        return ambilHari(18);
    }

    public String getD20() {
        return ambilHari(19);
    }

    public String getD21() {
        return ambilHari(20);
    }

    public String getD22() {
        return ambilHari(21);
    }

    public String getD23() {
        return ambilHari(22);
    }

    public String getD24() {
        return ambilHari(23);
    }

    public String getD25() {
        return ambilHari(24);
    }

    public String getD26() {
        return ambilHari(25);
    }

    public String getD27() {
        return ambilHari(26);
    }

    public String getD28() {
        return ambilHari(27);
    }

    public String getD29() {
        return ambilHari(28);
    }

    public String getD30() {
        return ambilHari(29);
    }

    public String getD31() {
        return ambilHari(30);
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

    private static PreparedStatement siapkan(Connection conn, String sql, List<String> param)
            throws SQLException {
        PreparedStatement ps = conn.prepareStatement(sql);
        for (int i = 0; i < param.size(); i++) {
            ps.setString(i + 1, param.get(i));
        }
        return ps;
    }

    public static List<TahunItem> ambilTahunAjaran() {
        List<TahunItem> hasil = new ArrayList<>();
        String sql = "SELECT id_tahun, nama_tahun, semester, status FROM tahun_ajaran "
                + "ORDER BY nama_tahun DESC, semester";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new TahunItem(
                        rs.getString("id_tahun"),
                        rs.getString("nama_tahun"),
                        rs.getString("semester"),
                        "A".equals(rs.getString("status"))
                ));
            }
        } catch (SQLException e) {
            System.out.println("Gagal ambil tahun ajaran: " + e.getMessage());
        }
        return hasil;
    }

    public static List<KelasItem> ambilKelas() {
        List<KelasItem> hasil = new ArrayList<>();
        String sql = "SELECT id_kelas, nama_kelas FROM kelas ORDER BY tingkat, nama_kelas";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new KelasItem(
                        rs.getString("id_kelas"),
                        rs.getString("nama_kelas")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Gagal ambil kelas: " + e.getMessage());
        }
        return hasil;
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
                if (!k.equals(kunci)) {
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
