/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 *
 * @author Acer
 */
public class modelJadwal {

    private String idJadwal, hari, idPenugasan, idJamMulai, idJamSelesai;
    private String namaKelas, namaMapel, namaGuru, jam;

    private static final String EXPR_TINGKAT_ROMAWI =
            "CASE k.tingkat "
            + "WHEN 1 THEN 'I' WHEN 2 THEN 'II' WHEN 3 THEN 'III' "
            + "WHEN 4 THEN 'IV' WHEN 5 THEN 'V' WHEN 6 THEN 'VI' "
            + "WHEN 7 THEN 'VII' WHEN 8 THEN 'VIII' WHEN 9 THEN 'IX' "
            + "WHEN 10 THEN 'X' WHEN 11 THEN 'XI' WHEN 12 THEN 'XII' "
            + "ELSE CAST(k.tingkat AS CHAR) END";

    private static final String EXPR_KELAS_LENGKAP =
            "CASE WHEN k.nama_kelas LIKE CONCAT(" + EXPR_TINGKAT_ROMAWI + ", ' %') "
            + "THEN k.nama_kelas "
            + "ELSE CONCAT(" + EXPR_TINGKAT_ROMAWI + ", ' ', k.nama_kelas) END";

    public modelJadwal() {
    }

    public modelJadwal(String idJadwal, String hari, String idPenugasan, String idJamMulai, String idJamSelesai, String namaKelas, String namaMapel, String namaGuru, String jam) {
        this.idJadwal = idJadwal;
        this.hari = hari;
        this.idPenugasan = idPenugasan;
        this.idJamMulai = idJamMulai;
        this.idJamSelesai = idJamSelesai;
        this.namaKelas = namaKelas;
        this.namaMapel = namaMapel;
        this.namaGuru = namaGuru;
        this.jam = jam;
    }

    public String getIdJadwal() {
        return idJadwal;
    }

    public void setIdJadwal() {
        this.idJadwal = UUID.randomUUID().toString();
    }

    public void setIdJadwal(String idJadwal) {
        this.idJadwal = idJadwal;
    }

    public String getHari() {
        return hari;
    }

    public void setHari(String hari) {
        this.hari = hari;
    }

    public String getIdPenugasan() {
        return idPenugasan;
    }

    public void setIdPenugasan(String idPenugasan) {
        this.idPenugasan = idPenugasan;
    }

    public String getIdJamMulai() {
        return idJamMulai;
    }

    public void setIdMulai(String idMulai) {
        this.idJamMulai = idMulai;
    }

    public String getIdJamSelesai() {
        return idJamSelesai;
    }

    public void setIdJamSelesai(String idJamSelesai) {
        this.idJamSelesai = idJamSelesai;
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public void setNamaKelas(String namaKelas) {
        this.namaKelas = namaKelas;
    }

    public String getNamaMapel() {
        return namaMapel;
    }

    public void setNamaMapel(String namaMapel) {
        this.namaMapel = namaMapel;
    }

    public String getNamaGuru() {
        return namaGuru;
    }

    public void setNamaGuru(String namaGuru) {
        this.namaGuru = namaGuru;
    }

    public String getJam() {
        return jam;
    }

    public void setJam(String jam) {
        this.jam = jam;
    }

    // CREATE
    public boolean tambah() {
        String sql = "INSERT INTO jadwal "
                + "(id_jadwal, hari, id_penugasan, id_jam_mulai, id_jam_selesai) "
                + "VALUES (?, ?, ?, ?, ?)";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idJadwal);
            ps.setString(2, hari);
            ps.setString(3, idPenugasan);
            ps.setString(4, idJamMulai);
            ps.setString(5, idJamSelesai);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal tambah jadwal: " + e.getMessage());
            return false;
        }
    }

    // UPDATE
    public boolean ubah() {
        String sql = "UPDATE jadwal SET "
                + "hari = ?, id_penugasan = ?, "
                + "id_jam_mulai = ?, id_jam_selesai = ? "
                + "WHERE id_jadwal = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, hari);
            ps.setString(2, idPenugasan);
            ps.setString(3, idJamMulai);
            ps.setString(4, idJamSelesai);
            ps.setString(5, idJadwal);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal ubah jadwal: " + e.getMessage());
            return false;
        }
    }

    // DELETE
    public boolean hapus() {
        String sql = "DELETE FROM jadwal WHERE id_jadwal = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idJadwal);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal hapus jadwal: " + e.getMessage());
            return false;
        }
    }

    // READ SEMUA
    public List<modelJadwal> tampilSemua() {
        return tampilFilter("", "Semua Tahun", "Semua kelas");
    }

    // READ DENGAN FILTER (Pencarian, Tahun Ajaran, Kelas)
    public List<modelJadwal> tampilFilter(String kata, String idTahunFilter, String kelasFilter) {
        List<modelJadwal> daftar = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT j.id_jadwal, j.hari, j.id_penugasan, "
                + "j.id_jam_mulai, j.id_jam_selesai, "
                + "(" + EXPR_KELAS_LENGKAP + ") AS nama_kelas_lengkap, "
                + "m.nama_mapel, g.nama_guru, "
                + "CONCAT(TIME_FORMAT(jm.jam_mulai, '%H.%i'), "
                + "' - ', TIME_FORMAT(js.jam_selesai, '%H.%i')) AS jam "
                + "FROM jadwal j "
                + "JOIN penugasan_guru p ON p.id_penugasan = j.id_penugasan "
                + "JOIN guru g ON g.id_guru = p.id_guru "
                + "JOIN mapel m ON m.id_mapel = p.id_mapel "
                + "JOIN kelas k ON k.id_kelas = p.id_kelas "
                + "JOIN jam_pelajaran jm ON jm.id_jam = j.id_jam_mulai "
                + "JOIN jam_pelajaran js ON js.id_jam = j.id_jam_selesai "
                + "WHERE 1=1 "
        );

        List<String> param = new ArrayList<>();

        if (kata != null && !kata.trim().isEmpty()) {
            sql.append("AND (g.nama_guru LIKE ? OR m.nama_mapel LIKE ? OR j.hari LIKE ? OR (" + EXPR_KELAS_LENGKAP + ") LIKE ?) ");
            String kw = "%" + kata.trim() + "%";
            param.add(kw);
            param.add(kw);
            param.add(kw);
            param.add(kw);
        }

        if (idTahunFilter != null && !idTahunFilter.equalsIgnoreCase("Semua Tahun")) {
            sql.append("AND p.id_tahun = ? ");
            param.add(idTahunFilter);
        }

        if (kelasFilter != null && !kelasFilter.equalsIgnoreCase("Semua kelas")) {
            sql.append("AND (" + EXPR_KELAS_LENGKAP + ") = ? ");
            param.add(kelasFilter);
        }

        sql.append("ORDER BY FIELD(j.hari, 'Senin', 'Selasa', 'Rabu', 'Kamis', 'Jumat', 'Sabtu'), jm.jam_ke");

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql.toString());
            for (int i = 0; i < param.size(); i++) {
                ps.setString(i + 1, param.get(i));
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelJadwal jadwal = new modelJadwal(
                        rs.getString("id_jadwal"),
                        rs.getString("hari"),
                        rs.getString("id_penugasan"),
                        rs.getString("id_jam_mulai"),
                        rs.getString("id_jam_selesai"),
                        rs.getString("nama_kelas_lengkap"),
                        rs.getString("nama_mapel"),
                        rs.getString("nama_guru"),
                        rs.getString("jam")
                );
                daftar.add(jadwal);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan jadwal: " + e.getMessage());
        }

        return daftar;
    }

    // ComboBox Penugasan Guru (untuk popUpJadwal)
    public List<String[]> daftarPenugasan() {
        List<String[]> daftar = new ArrayList<>();

        String sql = "SELECT p.id_penugasan, "
                + "CONCAT((" + EXPR_KELAS_LENGKAP + "), ' - ', m.nama_mapel, "
                + "' - ', g.nama_guru) AS teks "
                + "FROM penugasan_guru p "
                + "JOIN guru g ON g.id_guru = p.id_guru "
                + "JOIN mapel m ON m.id_mapel = p.id_mapel "
                + "JOIN kelas k ON k.id_kelas = p.id_kelas "
                + "JOIN tahun_ajaran t ON t.id_tahun = p.id_tahun "
                + "WHERE t.status = 'A' "
                + "ORDER BY k.tingkat ASC, k.nama_kelas ASC, m.nama_mapel ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                daftar.add(new String[]{
                    rs.getString("id_penugasan"),
                    rs.getString("teks")
                });
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan penugasan: " + e.getMessage());
        }

        return daftar;
    }

    // ComboBox Jam Pelajaran (untuk popUpJadwal)
    public List<String[]> daftarJam() {
        List<String[]> daftar = new ArrayList<>();

        String sql = "SELECT id_jam, "
                + "CONCAT('Jam ke-', jam_ke, ' (', "
                + "TIME_FORMAT(jam_mulai, '%H.%i'), "
                + "' - ', TIME_FORMAT(jam_selesai, '%H.%i'), ')') AS teks "
                + "FROM jam_pelajaran ORDER BY jam_ke";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                daftar.add(new String[]{
                    rs.getString("id_jam"),
                    rs.getString("teks")
                });
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan jam: " + e.getMessage());
        }

        return daftar;
    }

    // ComboBox Daftar Kelas (untuk Filter & Copy Jadwal)
    public List<String> daftarNamaKelas() {
        List<String> daftar = new ArrayList<>();
        String sql = "SELECT DISTINCT (" + EXPR_KELAS_LENGKAP + ") AS nama_kelas_lengkap "
                + "FROM kelas k ORDER BY k.tingkat ASC, k.nama_kelas ASC";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                daftar.add(rs.getString("nama_kelas_lengkap"));
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat daftar kelas: " + e.getMessage());
        }
        return daftar;
    }

    // ComboBox Daftar Tahun Ajaran + Semester + Status
    public List<String[]> daftarTahunAjaran() {
        List<String[]> daftar = new ArrayList<>();
        String sql = "SELECT id_tahun, "
                + "CONCAT(nama_tahun, ' - ', IF(semester='Ga', 'Ganjil', 'Genap'), "
                + "IF(status='A', ' (Aktif)', ' (Nonaktif)')) AS teks "
                + "FROM tahun_ajaran ORDER BY status ASC, id_tahun DESC";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                daftar.add(new String[]{
                    rs.getString("id_tahun"),
                    rs.getString("teks")
                });
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat tahun ajaran: " + e.getMessage());
        }
        return daftar;
    }

    // COPY JADWAL ANTAR TAHUN AJARAN / SEMESTER
    public int copyJadwalDariTahun(String idTahunSumber, String idTahunTujuan, String filterKelas) {
        StringBuilder sql = new StringBuilder(
                "INSERT INTO jadwal (id_jadwal, hari, id_penugasan, id_jam_mulai, id_jam_selesai) "
                + "SELECT UUID(), j.hari, p_baru.id_penugasan, j.id_jam_mulai, j.id_jam_selesai "
                + "FROM jadwal j "
                + "JOIN penugasan_guru p_lama ON p_lama.id_penugasan = j.id_penugasan "
                + "JOIN kelas k ON k.id_kelas = p_lama.id_kelas "
                + "JOIN penugasan_guru p_baru ON p_baru.id_kelas = p_lama.id_kelas "
                + "  AND p_baru.id_mapel = p_lama.id_mapel "
                + "  AND p_baru.id_guru = p_lama.id_guru "
                + "  AND p_baru.id_tahun = ? "
                + "WHERE p_lama.id_tahun = ? "
                + "AND NOT EXISTS ("
                + "  SELECT 1 FROM jadwal j_cek "
                + "  WHERE j_cek.hari = j.hari "
                + "    AND j_cek.id_penugasan = p_baru.id_penugasan "
                + "    AND j_cek.id_jam_mulai = j.id_jam_mulai"
                + ") "
        );

        boolean perKelas = (filterKelas != null && !filterKelas.equalsIgnoreCase("Semua kelas"));
        if (perKelas) {
            sql.append("AND (" + EXPR_KELAS_LENGKAP + ") = ? ");
        }

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql.toString());
            ps.setString(1, idTahunTujuan);
            ps.setString(2, idTahunSumber);
            if (perKelas) {
                ps.setString(3, filterKelas);
            }
            return ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Gagal copy jadwal: " + e.getMessage());
            return -1;
        }
    }
}
