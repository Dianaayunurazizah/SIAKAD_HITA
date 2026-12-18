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
public class modelLaporanMapel {

    private String idJadwal, tanggal, namaMapel, namaKelas, namaGuru, hari,
            tanggalFmt, jamInfo, nisn, namaSiswa, statusLabel, keterangan;

    public String getIdJadwal() {
        return idJadwal;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getNamaMapel() {
        return namaMapel;
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public String getNamaGuru() {
        return namaGuru;
    }

    public String getHari() {
        return hari;
    }

    public String getTanggalFmt() {
        return tanggalFmt;
    }

    public String getJamInfo() {
        return jamInfo;
    }

    public String getNisn() {
        return nisn;
    }

    public String getNamaSiswa() {
        return namaSiswa;
    }

    public String getStatusLabel() {
        return statusLabel;
    }

    public String getKeterangan() {
        return keterangan;
    }

// idTahun / namaKelas / namaMapel null = semua
    public List<modelLaporanMapel> tampilLaporan(
            String idTahun, String namaKelas, String namaMapel) {

        List<modelLaporanMapel> data = new ArrayList<>();
        List<String> param = new ArrayList<>();

        StringBuilder where = new StringBuilder("WHERE 1 = 1 ");

        if (idTahun != null) {
            where.append("AND pen.id_tahun = ? ");
            param.add(idTahun);
        }

        if (namaKelas != null) {
            where.append("AND ").append(KELAS).append(" = ? ");
            param.add(namaKelas);
        }

        if (namaMapel != null) {
            where.append("AND m.nama_mapel = ? ");
            param.add(namaMapel);
        }

        String sql = "SELECT aj.id_jadwal, "
                + "DATE_FORMAT(aj.tanggal, '%Y-%m-%d') AS tanggal, "
                + "m.nama_mapel, " + KELAS + " AS nama_kelas, "
                + "g.nama_guru, j.hari, "
                + "DATE_FORMAT(aj.tanggal, '%d-%m-%Y') AS tanggal_fmt, "
                + "CONCAT('Jam ke-', jm.jam_ke, "
                + "IF(jm.jam_ke <> js.jam_ke, "
                + "CONCAT(' s.d ', js.jam_ke), ''), "
                + "'  (', TIME_FORMAT(jm.jam_mulai, '%H:%i'), "
                + "' - ', TIME_FORMAT(js.jam_selesai, '%H:%i'), ')') "
                + "AS jam_info, "
                + "s.nisn, s.nama_siswa, "
                + "CASE "
                + "WHEN aj.status IN ('H', 'Hadir') THEN 'Hadir' "
                + "WHEN aj.status IN ('S', 'Sakit') THEN 'Sakit' "
                + "WHEN aj.status IN ('I', 'Izin') THEN 'Izin' "
                + "WHEN aj.status IN ('A', 'Alpa') THEN 'Alpa' "
                + "ELSE aj.status END AS status_label, "
                + "aj.keterangan "
                + "FROM absensi_jam aj "
                + "JOIN siswa s ON s.id_siswa = aj.id_siswa "
                + "JOIN jadwal j ON j.id_jadwal = aj.id_jadwal "
                + "JOIN penugasan_guru pen "
                + "ON pen.id_penugasan = j.id_penugasan "
                + "JOIN kelas k ON k.id_kelas = pen.id_kelas "
                + "JOIN mapel m ON m.id_mapel = pen.id_mapel "
                + "JOIN guru g ON g.id_guru = pen.id_guru "
                + "JOIN jam_pelajaran jm ON jm.id_jam = j.id_jam_mulai "
                + "JOIN jam_pelajaran js ON js.id_jam = j.id_jam_selesai "
                + where
                + "ORDER BY m.nama_mapel, k.tingkat, k.nama_kelas, "
                + "aj.tanggal, jm.jam_mulai, aj.id_jadwal, s.nama_siswa";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 0; i < param.size(); i++) {
                ps.setString(i + 1, param.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelLaporanMapel m = new modelLaporanMapel();

                    m.idJadwal = rs.getString("id_jadwal");
                    m.tanggal = rs.getString("tanggal");
                    m.namaMapel = rs.getString("nama_mapel");
                    m.namaKelas = rs.getString("nama_kelas");
                    m.namaGuru = rs.getString("nama_guru");
                    m.hari = rs.getString("hari");
                    m.tanggalFmt = rs.getString("tanggal_fmt");
                    m.jamInfo = rs.getString("jam_info");
                    m.nisn = rs.getString("nisn");
                    m.namaSiswa = rs.getString("nama_siswa");
                    m.statusLabel = rs.getString("status_label");
                    m.keterangan = rs.getString("keterangan");

                    data.add(m);
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal ambil laporan mapel: "
                    + e.getMessage());
        }

        return data;
    }

    // nama kelas gaya panel: "VII A" (tingkat romawi + nama kelas)
    private static final String KELAS
            = "CONVERT(CONCAT(COALESCE(ELT(k.tingkat - 6, 'VII', 'VIII', 'IX'), "
            + "CAST(k.tingkat AS CHAR)), ' ', k.nama_kelas) USING utf8mb4)";

    // idTahun / namaKelas / namaMapel null = semua
    public List<modelLaporanMapel> tampilDetailSesi(String idJadwal, String tanggal) {
        List<modelLaporanMapel> data = new ArrayList<>();

        String sql = "SELECT j.id_jadwal, DATE_FORMAT(?, '%Y-%m-%d') AS tanggal, "
                + "m.nama_mapel, " + KELAS + " AS nama_kelas, g.nama_guru, j.hari, "
                + "DATE_FORMAT(?, '%d-%m-%Y') AS tanggal_fmt, "
                + "CONCAT('Jam ke-', jm.jam_ke, "
                + "IF(jm.jam_ke <> js.jam_ke, CONCAT(' s.d ', js.jam_ke), ''), "
                + "' (', TIME_FORMAT(jm.jam_mulai, '%H:%i'), "
                + "' - ', TIME_FORMAT(js.jam_selesai, '%H:%i'), ')') AS jam_info, "
                + "s.nisn, s.nama_siswa, "
                + "CASE "
                + "WHEN aj.id_absensi_jam IS NULL THEN 'Belum diabsen' "
                + "WHEN aj.status IN ('H', 'Hadir') THEN 'Hadir' "
                + "WHEN aj.status IN ('S', 'Sakit') THEN 'Sakit' "
                + "WHEN aj.status IN ('I', 'Izin') THEN 'Izin' "
                + "WHEN aj.status IN ('A', 'Alpa') THEN 'Alpa' "
                + "ELSE COALESCE(aj.status, 'Belum diabsen') END AS status_label, "
                + "aj.keterangan "
                + "FROM jadwal j "
                + "JOIN penugasan_guru pen ON pen.id_penugasan = j.id_penugasan "
                + "JOIN kelas k ON k.id_kelas = pen.id_kelas "
                + "JOIN mapel m ON m.id_mapel = pen.id_mapel "
                + "JOIN guru g ON g.id_guru = pen.id_guru "
                + "JOIN jam_pelajaran jm ON jm.id_jam = j.id_jam_mulai "
                + "JOIN jam_pelajaran js ON js.id_jam = j.id_jam_selesai "
                + "JOIN siswa s ON s.id_kelas = k.id_kelas AND s.status_siswa = 'A' "
                + "LEFT JOIN absensi_jam aj "
                + "ON aj.id_jadwal = j.id_jadwal "
                + "AND aj.id_siswa = s.id_siswa "
                + "AND aj.tanggal = ? "
                + "WHERE j.id_jadwal = ? "
                + "ORDER BY s.nama_siswa ASC";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tanggal);
            ps.setString(2, tanggal);
            ps.setString(3, tanggal);
            ps.setString(4, idJadwal);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelLaporanMapel m = new modelLaporanMapel();
                    m.idJadwal = rs.getString("id_jadwal");
                    m.tanggal = rs.getString("tanggal");
                    m.namaMapel = rs.getString("nama_mapel");
                    m.namaKelas = rs.getString("nama_kelas");
                    m.namaGuru = rs.getString("nama_guru");
                    m.hari = rs.getString("hari");
                    m.tanggalFmt = rs.getString("tanggal_fmt");
                    m.jamInfo = rs.getString("jam_info");
                    m.nisn = rs.getString("nisn");
                    m.namaSiswa = rs.getString("nama_siswa");
                    m.statusLabel = rs.getString("status_label");
                    m.keterangan = rs.getString("keterangan");
                    data.add(m);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat detail laporan mapel: " + e.getMessage());
        }

        return data;
    }
}
