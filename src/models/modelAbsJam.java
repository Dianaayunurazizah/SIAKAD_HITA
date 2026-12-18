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
public class modelAbsJam extends modelAbsensi {

    private boolean sudahDiabsen;
    private boolean ujian;

    public boolean isSudahDiabsen() {
        return sudahDiabsen;
    }

    public void setSudahDiabsen(boolean sudahDiabsen) {
        this.sudahDiabsen = sudahDiabsen;
    }

    public boolean isUjian() {
        return ujian;
    }

    public void setUjian(boolean ujian) {
        this.ujian = ujian;
    }

    private String idAbsensiJam, idSiswa, idJadwal;
    private String nisn, namaSiswa, hari, idKelas, namaKelas, namaMapel, namaGuru;
    private String jamMulai, jamSelesai;
    private int totalSiswa, totalHadir, totalIzin, totalSakit, totalAlpa;

    public modelAbsJam() {
    }

    public modelAbsJam(String idAbsensiJam, String tanggal, String status, String keterangan, String idSiswa, String idJadwal) {
        super(tanggal, status, keterangan);
        this.idAbsensiJam = idAbsensiJam;
        this.idSiswa = idSiswa;
        this.idJadwal = idJadwal;
    }

    public String getIdAbsensiJam() {
        return idAbsensiJam;
    }

    public void setIdAbsensiJam() {
        this.idAbsensiJam = UUID.randomUUID().toString();
    }

    public String getIdSiswa() {
        return idSiswa;
    }

    public void setIdSiswa(String idSiswa) {
        this.idSiswa = idSiswa;
    }

    public String getIdJadwal() {
        return idJadwal;
    }

    public void setIdJadwal(String idJadwal) {
        this.idJadwal = idJadwal;
    }

    public String getNamaSiswa() {
        return namaSiswa;
    }

    public void setNamaSiswa(String namaSiswa) {
        this.namaSiswa = namaSiswa;
    }

    public String getNisn() {
        return nisn;
    }

    public void setNisn(String nisn) {
        this.nisn = nisn;
    }

    public String getHari() {
        return hari;
    }

    public void setHari(String hari) {
        this.hari = hari;
    }

    public String getIdKelas() {
        return idKelas;
    }

    public void setIdKelas(String idKelas) {
        this.idKelas = idKelas;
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

    public String getJamMulai() {
        return jamMulai;
    }

    public void setJamMulai(String jamMulai) {
        this.jamMulai = jamMulai;
    }

    public String getJamSelesai() {
        return jamSelesai;
    }

    public void setJamSelesai(String jamSelesai) {
        this.jamSelesai = jamSelesai;
    }

    public int getTotalSiswa() {
        return totalSiswa;
    }

    public void setTotalSiswa(int totalSiswa) {
        this.totalSiswa = totalSiswa;
    }

    public int getTotalHadir() {
        return totalHadir;
    }

    public void setTotalHadir(int totalHadir) {
        this.totalHadir = totalHadir;
    }

    public int getTotalIzin() {
        return totalIzin;
    }

    public void setTotalIzin(int totalIzin) {
        this.totalIzin = totalIzin;
    }

    public int getTotalSakit() {
        return totalSakit;
    }

    public void setTotalSakit(int totalSakit) {
        this.totalSakit = totalSakit;
    }

    public int getTotalAlpa() {
        return totalAlpa;
    }

    public void setTotalAlpa(int totalAlpa) {
        this.totalAlpa = totalAlpa;
    }

    @Override
    public boolean tambah() {
        if (ujian || idJadwal == null || idJadwal.trim().isEmpty()) {
            System.out.println("Absensi sesi ujian tidak bisa disimpan ke absensi_jam.");
            return false;
        }
        if (tanggal != null && !tanggal.isEmpty()) {
            String alasan = modelHariLibur.alasan(java.time.LocalDate.parse(tanggal), null);
            if (alasan != null) {
                System.out.println("Tanggal libur (" + alasan + "). Absensi tidak bisa ditambahkan.");
                return false;
            }
        }

        String sql = "INSERT INTO absensi_jam "
                + "(id_absensi_jam, tanggal, status, keterangan, id_siswa, id_jadwal) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idAbsensiJam);
            ps.setString(2, tanggal);
            ps.setString(3, status);
            ps.setString(4, keterangan);
            ps.setString(5, idSiswa);
            ps.setString(6, idJadwal);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Menambah Data Absensi Siswa per mapel! " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean ubah() {
        String sql = "UPDATE absensi_jam SET tanggal = ?, status = ?, keterangan = ?, id_siswa = ?, id_jadwal = ? "
                + "WHERE id_absensi_jam = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, tanggal);
            ps.setString(2, status);
            ps.setString(3, keterangan);
            ps.setString(4, idSiswa);
            ps.setString(5, idJadwal);
            ps.setString(6, idAbsensiJam);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Mengubah Data Absensi siswa per mapel!" + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean hapus() {
        String sql = "DELETE FROM absensi_jam WHERE id_absensi_jam = ?  ";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idAbsensiJam);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Menghapus Data!" + e.getMessage());
        }
        return false;
    }

    public List<modelAbsJam> tampilSiswaByJadwal(String idJadwal) {
        List<modelAbsJam> daftar = new ArrayList<>();
        String sql = "SELECT s.id_siswa, s.nisn, s.nama_siswa, k.id_kelas, "
                + "CONCAT(COALESCE(ELT(k.tingkat - 6, 'VII', 'VIII', 'IX'), k.tingkat), ' ', k.nama_kelas) AS nama_kelas "
                + "FROM jadwal j "
                + "JOIN penugasan_guru pen ON j.id_penugasan = pen.id_penugasan "
                + "JOIN kelas k ON pen.id_kelas = k.id_kelas "
                + "JOIN siswa s ON s.id_kelas = k.id_kelas "
                + "WHERE j.id_jadwal = ? AND s.status_siswa = 'A' "
                + "ORDER BY s.nama_siswa ASC";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idJadwal);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelAbsJam m = new modelAbsJam();
                    m.setIdSiswa(rs.getString("id_siswa"));
                    m.setNisn(rs.getString("nisn"));
                    m.setNamaSiswa(rs.getString("nama_siswa"));
                    m.setIdKelas(rs.getString("id_kelas"));
                    m.setNamaKelas(rs.getString("nama_kelas"));
                    m.setIdJadwal(idJadwal);
                    m.setStatus("H");
                    daftar.add(m);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat siswa per jadwal: " + e.getMessage());
        }
        return daftar;
    }

    public List<modelAbsJam> tampilSiswaByKelas(String idKelas) {
        List<modelAbsJam> daftar = new ArrayList<>();
        String sql = "SELECT s.id_siswa, s.nisn, s.nama_siswa, k.id_kelas, "
                + "CONCAT(COALESCE(ELT(k.tingkat - 6, 'VII', 'VIII', 'IX'), k.tingkat), ' ', k.nama_kelas) AS nama_kelas "
                + "FROM siswa s "
                + "JOIN kelas k ON s.id_kelas = k.id_kelas "
                + "WHERE s.id_kelas = ? AND s.status_siswa = 'A' "
                + "ORDER BY s.nama_siswa ASC";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idKelas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelAbsJam m = new modelAbsJam();
                    m.setIdSiswa(rs.getString("id_siswa"));
                    m.setNisn(rs.getString("nisn"));
                    m.setNamaSiswa(rs.getString("nama_siswa"));
                    m.setIdKelas(rs.getString("id_kelas"));
                    m.setNamaKelas(rs.getString("nama_kelas"));
                    m.setStatus("H");
                    daftar.add(m);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat siswa per kelas: " + e.getMessage());
        }
        return daftar;
    }

    public List<modelAbsJam> tampilDetailSesi(String idJadwal, String tanggal) {
        List<modelAbsJam> daftar = new ArrayList<>();
        String sql = "SELECT aj.id_absensi_jam, aj.tanggal, aj.status, aj.keterangan, "
                + "aj.id_siswa, aj.id_jadwal, s.nisn, s.nama_siswa, "
                + "CONCAT(COALESCE(ELT(k.tingkat - 6, 'VII', 'VIII', 'IX'), k.tingkat), ' ', k.nama_kelas) AS nama_kelas, "
                + "m.nama_mapel "
                + "FROM absensi_jam aj "
                + "JOIN siswa s ON aj.id_siswa = s.id_siswa "
                + "JOIN jadwal j ON aj.id_jadwal = j.id_jadwal "
                + "JOIN penugasan_guru pen ON j.id_penugasan = pen.id_penugasan "
                + "JOIN kelas k ON pen.id_kelas = k.id_kelas "
                + "JOIN mapel m ON pen.id_mapel = m.id_mapel "
                + "WHERE aj.id_jadwal = ? AND aj.tanggal = ? "
                + "ORDER BY s.nama_siswa ASC";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idJadwal);
            ps.setString(2, tanggal);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelAbsJam m = new modelAbsJam(
                            rs.getString("id_absensi_jam"),
                            rs.getString("tanggal"),
                            rs.getString("status"),
                            rs.getString("keterangan"),
                            rs.getString("id_siswa"),
                            rs.getString("id_jadwal")
                    );
                    m.setNisn(rs.getString("nisn"));
                    m.setNamaSiswa(rs.getString("nama_siswa"));
                    m.setNamaKelas(rs.getString("nama_kelas"));
                    m.setNamaMapel(rs.getString("nama_mapel"));
                    daftar.add(m);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat detail absensi mapel: " + e.getMessage());
        }
        return daftar;
    }

    public List<modelAbsJam> tampilRekapCard(boolean hanyaHariIni) {
        List<modelAbsJam> daftar = new ArrayList<>();
        String sql = "SELECT j.id_jadwal, aj.tanggal, j.hari, k.id_kelas, "
                + "CONCAT(COALESCE(ELT(k.tingkat - 6, 'VII', 'VIII', 'IX'), k.tingkat), ' ', k.nama_kelas) AS nama_kelas, "
                + "m.nama_mapel, g.nama_guru, "
                + "TIME_FORMAT(jm.jam_mulai, '%H:%i') AS jam_mulai, "
                + "TIME_FORMAT(js.jam_selesai, '%H:%i') AS jam_selesai, "
                + "COUNT(DISTINCT aj.id_siswa) AS total_siswa, "
                + "SUM(CASE WHEN aj.status = 'H' THEN 1 ELSE 0 END) AS total_hadir, "
                + "SUM(CASE WHEN aj.status = 'I' THEN 1 ELSE 0 END) AS total_izin, "
                + "SUM(CASE WHEN aj.status = 'S' THEN 1 ELSE 0 END) AS total_sakit, "
                + "SUM(CASE WHEN aj.status = 'A' THEN 1 ELSE 0 END) AS total_alpa "
                + "FROM absensi_jam aj "
                + "JOIN jadwal j ON aj.id_jadwal = j.id_jadwal "
                + "JOIN penugasan_guru pen ON j.id_penugasan = pen.id_penugasan "
                + "JOIN kelas k ON pen.id_kelas = k.id_kelas "
                + "JOIN mapel m ON pen.id_mapel = m.id_mapel "
                + "JOIN guru g ON pen.id_guru = g.id_guru "
                + "JOIN jam_pelajaran jm ON j.id_jam_mulai = jm.id_jam "
                + "JOIN jam_pelajaran js ON j.id_jam_selesai = js.id_jam "
                + (hanyaHariIni ? "WHERE aj.tanggal = CURDATE() " : "")
                + "GROUP BY j.id_jadwal, aj.tanggal, j.hari, k.id_kelas, k.tingkat, k.nama_kelas, "
                + "m.nama_mapel, g.nama_guru, jm.jam_mulai, js.jam_selesai "
                + "ORDER BY aj.tanggal DESC, nama_kelas ASC";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modelAbsJam m = new modelAbsJam();
                m.setIdJadwal(rs.getString("id_jadwal"));
                m.setTanggal(rs.getString("tanggal"));
                m.setHari(rs.getString("hari"));
                m.setIdKelas(rs.getString("id_kelas"));
                m.setNamaKelas(rs.getString("nama_kelas"));
                m.setNamaMapel(rs.getString("nama_mapel"));
                m.setNamaGuru(rs.getString("nama_guru"));
                m.setJamMulai(rs.getString("jam_mulai"));
                m.setJamSelesai(rs.getString("jam_selesai"));
                m.setTotalSiswa(rs.getInt("total_siswa"));
                m.setTotalHadir(rs.getInt("total_hadir"));
                m.setTotalIzin(rs.getInt("total_izin"));
                m.setTotalSakit(rs.getInt("total_sakit"));
                m.setTotalAlpa(rs.getInt("total_alpa"));
                m.setSudahDiabsen(true);
                daftar.add(m);
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat rekap card: " + e.getMessage());
        }
        return daftar;
    }

    public List<modelAbsJam> tampilJadwalBelumDiabsenHariIni() {
        List<modelAbsJam> daftar = new ArrayList<>();

        // (a) Libur total semua tingkat / libur mingguan
        if (modelHariLibur.alasan(java.time.LocalDate.now(), null) != null) {
            return daftar;
        }

        // Cek apakah hari ini ada agenda berefek 'ujian'
        boolean adaUjian = false;
        String sqlCek = "SELECT 1 FROM kegiatan_akademik "
                + "WHERE efek = 'ujian' AND CURDATE() BETWEEN tanggal_mulai AND tanggal_selesai LIMIT 1";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sqlCek); ResultSet rs = ps.executeQuery()) {
            adaUjian = rs.next();
        } catch (SQLException e) {
            System.out.println("Gagal cek agenda ujian: " + e.getMessage());
        }

        // (b) Hari ujian: ambil dari jadwal_ujian (lewati tingkat yang libur)
        String sql = adaUjian
                ? "SELECT NULL AS id_jadwal, CURDATE() AS tanggal, "
                + "ELT(DAYOFWEEK(CURDATE()), 'Minggu','Senin','Selasa','Rabu','Kamis','Jumat','Sabtu') AS hari, "
                + "k.id_kelas, "
                + "CONCAT(COALESCE(ELT(k.tingkat - 6, 'VII', 'VIII', 'IX'), k.tingkat), ' ', k.nama_kelas) AS nama_kelas, "
                + "m.nama_mapel, g.nama_guru, COUNT(s.id_siswa) AS total_siswa, "
                + "TIME_FORMAT(ju.jam_mulai, '%H:%i') AS jam_mulai, "
                + "TIME_FORMAT(ju.jam_selesai, '%H:%i') AS jam_selesai "
                + "FROM jadwal_ujian ju "
                + "JOIN kelas k ON ju.id_kelas = k.id_kelas "
                + "JOIN mapel m ON ju.id_mapel = m.id_mapel "
                + "JOIN guru g ON ju.id_pengawas = g.id_guru "
                + "LEFT JOIN siswa s ON s.id_kelas = k.id_kelas AND s.status_siswa = 'A' "
                + "WHERE ju.tanggal = CURDATE() "
                + "AND NOT EXISTS (SELECT 1 FROM kegiatan_akademik ka WHERE ka.efek = 'libur_total' "
                + "    AND CURDATE() BETWEEN ka.tanggal_mulai AND ka.tanggal_selesai "
                + "    AND (ka.tingkat IS NULL OR ka.tingkat = k.tingkat)) "
                + "GROUP BY ju.id_jdwl_ujian, k.id_kelas, k.tingkat, k.nama_kelas, m.nama_mapel, g.nama_guru, ju.jam_mulai, ju.jam_selesai "
                + "ORDER BY ju.jam_mulai ASC, k.tingkat ASC, k.nama_kelas ASC"
                // Hari biasa: ambil dari jadwal (lewati tingkat yang libur)
                : "SELECT j.id_jadwal, CURDATE() AS tanggal, j.hari, k.id_kelas, "
                + "CONCAT(COALESCE(ELT(k.tingkat - 6, 'VII', 'VIII', 'IX'), k.tingkat), ' ', k.nama_kelas) AS nama_kelas, "
                + "m.nama_mapel, g.nama_guru, COUNT(s.id_siswa) AS total_siswa, "
                + "TIME_FORMAT(jm.jam_mulai, '%H:%i') AS jam_mulai, "
                + "TIME_FORMAT(js.jam_selesai, '%H:%i') AS jam_selesai "
                + "FROM jadwal j "
                + "JOIN penugasan_guru pen ON j.id_penugasan = pen.id_penugasan "
                + "JOIN kelas k ON pen.id_kelas = k.id_kelas "
                + "JOIN mapel m ON pen.id_mapel = m.id_mapel "
                + "JOIN guru g ON pen.id_guru = g.id_guru "
                + "JOIN jam_pelajaran jm ON j.id_jam_mulai = jm.id_jam "
                + "JOIN jam_pelajaran js ON j.id_jam_selesai = js.id_jam "
                + "LEFT JOIN siswa s ON s.id_kelas = k.id_kelas AND s.status_siswa = 'A' "
                + "WHERE j.hari = ELT(DAYOFWEEK(CURDATE()), 'Minggu','Senin','Selasa','Rabu','Kamis','Jumat','Sabtu') "
                + "AND NOT EXISTS (SELECT 1 FROM kegiatan_akademik ka WHERE ka.efek = 'libur_total' "
                + "    AND CURDATE() BETWEEN ka.tanggal_mulai AND ka.tanggal_selesai "
                + "    AND (ka.tingkat IS NULL OR ka.tingkat = k.tingkat)) "
                + "AND j.id_jadwal NOT IN (SELECT id_jadwal FROM absensi_jam WHERE tanggal = CURDATE()) "
                + "GROUP BY j.id_jadwal, j.hari, k.id_kelas, k.tingkat, k.nama_kelas, m.nama_mapel, g.nama_guru, jm.jam_mulai, js.jam_selesai "
                + "ORDER BY jm.jam_mulai ASC, k.tingkat ASC, k.nama_kelas ASC";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modelAbsJam m = new modelAbsJam();
                m.setIdJadwal(rs.getString("id_jadwal"));
                m.setTanggal(rs.getString("tanggal"));
                m.setHari(rs.getString("hari"));
                m.setIdKelas(rs.getString("id_kelas"));
                m.setNamaKelas(rs.getString("nama_kelas"));
                m.setNamaMapel(rs.getString("nama_mapel"));
                m.setNamaGuru(rs.getString("nama_guru"));
                m.setJamMulai(rs.getString("jam_mulai"));
                m.setJamSelesai(rs.getString("jam_selesai"));
                m.setTotalSiswa(rs.getInt("total_siswa"));
                m.setUjian(adaUjian);
                daftar.add(m);
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat jadwal belum diabsen: " + e.getMessage());
        }
        return daftar;
    }

    public List<modelAbsJam> tampilJadwalHariIni() {
        List<modelAbsJam> daftar = new ArrayList<>();
        String sql = "SELECT j.id_jadwal, CURDATE() AS tanggal, j.hari, k.id_kelas, "
                + "CONCAT(COALESCE(ELT(k.tingkat - 6, 'VII', 'VIII', 'IX'), k.tingkat), ' ', k.nama_kelas) AS nama_kelas, "
                + "m.nama_mapel, g.nama_guru, COUNT(DISTINCT s.id_siswa) AS total_siswa, "
                + "COUNT(DISTINCT aj.id_absensi_jam) AS total_diabsen, "
                + "TIME_FORMAT(jm.jam_mulai, '%H:%i') AS jam_mulai, "
                + "TIME_FORMAT(js.jam_selesai, '%H:%i') AS jam_selesai "
                + "FROM jadwal j "
                + "JOIN penugasan_guru pen ON j.id_penugasan = pen.id_penugasan "
                + "JOIN kelas k ON pen.id_kelas = k.id_kelas "
                + "JOIN mapel m ON pen.id_mapel = m.id_mapel "
                + "JOIN guru g ON pen.id_guru = g.id_guru "
                + "JOIN jam_pelajaran jm ON j.id_jam_mulai = jm.id_jam "
                + "JOIN jam_pelajaran js ON j.id_jam_selesai = js.id_jam "
                + "LEFT JOIN siswa s ON s.id_kelas = k.id_kelas AND s.status_siswa = 'A' "
                + "LEFT JOIN absensi_jam aj ON aj.id_jadwal = j.id_jadwal "
                + "    AND aj.tanggal = CURDATE() AND aj.id_siswa = s.id_siswa "
                + "WHERE j.hari = ELT(DAYOFWEEK(CURDATE()), 'Minggu','Senin','Selasa','Rabu','Kamis','Jumat','Sabtu') "
                + "GROUP BY j.id_jadwal, j.hari, k.id_kelas, k.tingkat, k.nama_kelas, "
                + "    m.nama_mapel, g.nama_guru, jm.jam_mulai, js.jam_selesai "
                + "ORDER BY jm.jam_mulai ASC, k.tingkat ASC, k.nama_kelas ASC";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modelAbsJam m = new modelAbsJam();
                m.setIdJadwal(rs.getString("id_jadwal"));
                m.setTanggal(rs.getString("tanggal"));
                m.setHari(rs.getString("hari"));
                m.setIdKelas(rs.getString("id_kelas"));
                m.setNamaKelas(rs.getString("nama_kelas"));
                m.setNamaMapel(rs.getString("nama_mapel"));
                m.setNamaGuru(rs.getString("nama_guru"));
                m.setJamMulai(rs.getString("jam_mulai"));
                m.setJamSelesai(rs.getString("jam_selesai"));
                m.setTotalSiswa(rs.getInt("total_siswa"));
                m.setSudahDiabsen(rs.getInt("total_diabsen") > 0);
                daftar.add(m);
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat jadwal hari ini: " + e.getMessage());
        }
        return daftar;
    }

    public List<String> tampilNamaMapel() {
        List<String> daftar = new ArrayList<>();
        String sql = "SELECT nama_mapel FROM mapel WHERE status_mapel = 'A' ORDER BY nama_mapel ASC";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(rs.getString("nama_mapel"));
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat mapel: " + e.getMessage());
        }
        return daftar;
    }

    public List<String> tampilNamaKelas() {
        List<String> daftar = new ArrayList<>();
        String sql = "SELECT CONCAT(COALESCE(ELT(tingkat - 6, 'VII', 'VIII', 'IX'), tingkat), ' ', nama_kelas) AS nama_kelas "
                + "FROM kelas ORDER BY tingkat ASC, nama_kelas ASC";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(rs.getString("nama_kelas"));
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat kelas: " + e.getMessage());
        }
        return daftar;
    }

    public List<String[]> tampilTahunAjaran() {
        List<String[]> daftar = new ArrayList<>();
        String sql = "SELECT id_tahun, nama_tahun, semester FROM tahun_ajaran ORDER BY nama_tahun DESC";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String semester = "Ga".equals(rs.getString("semester")) ? "Ganjil" : "Genap";
                String label = rs.getString("nama_tahun") + " - " + semester;
                daftar.add(new String[]{rs.getString("id_tahun"), label});
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat tahun ajaran: " + e.getMessage());
        }
        return daftar;
    }

    public List<modelAbsJam> tampilRekapFilter(String namaMapel, String namaKelas, String idTahun) {
        return tampilRekapFilter(namaMapel, namaKelas, idTahun, false);
    }

    public List<modelAbsJam> tampilRekapFilter(String namaMapel, String namaKelas, String idTahun, boolean hanyaHariIni) {
        List<modelAbsJam> daftar = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT j.id_jadwal, aj.tanggal, j.hari, k.id_kelas, "
                + "CONCAT(COALESCE(ELT(k.tingkat - 6, 'VII', 'VIII', 'IX'), k.tingkat), ' ', k.nama_kelas) AS nama_kelas, "
                + "m.nama_mapel, g.nama_guru, "
                + "TIME_FORMAT(jm.jam_mulai, '%H:%i') AS jam_mulai, "
                + "TIME_FORMAT(js.jam_selesai, '%H:%i') AS jam_selesai, "
                + "COUNT(DISTINCT aj.id_siswa) AS total_siswa, "
                + "SUM(CASE WHEN aj.status = 'H' THEN 1 ELSE 0 END) AS total_hadir, "
                + "SUM(CASE WHEN aj.status = 'I' THEN 1 ELSE 0 END) AS total_izin, "
                + "SUM(CASE WHEN aj.status = 'S' THEN 1 ELSE 0 END) AS total_sakit, "
                + "SUM(CASE WHEN aj.status = 'A' THEN 1 ELSE 0 END) AS total_alpa "
                + "FROM absensi_jam aj "
                + "JOIN jadwal j ON aj.id_jadwal = j.id_jadwal "
                + "JOIN penugasan_guru pen ON j.id_penugasan = pen.id_penugasan "
                + "JOIN tahun_ajaran ta ON pen.id_tahun = ta.id_tahun "
                + "JOIN kelas k ON pen.id_kelas = k.id_kelas "
                + "JOIN mapel m ON pen.id_mapel = m.id_mapel "
                + "JOIN guru g ON pen.id_guru = g.id_guru "
                + "JOIN jam_pelajaran jm ON j.id_jam_mulai = jm.id_jam "
                + "JOIN jam_pelajaran js ON j.id_jam_selesai = js.id_jam "
                + "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (hanyaHariIni) {
            sql.append("AND aj.tanggal = CURDATE() ");
        }
        if (namaMapel != null && !namaMapel.trim().isEmpty()) {
            sql.append("AND m.nama_mapel = ? ");
            params.add(namaMapel);
        }
        if (namaKelas != null && !namaKelas.trim().isEmpty()) {
            sql.append("AND CONCAT(COALESCE(ELT(k.tingkat - 6, 'VII', 'VIII', 'IX'), k.tingkat), ' ', k.nama_kelas) = ? ");
            params.add(namaKelas);
        }
        if (idTahun != null && !idTahun.trim().isEmpty()) {
            sql.append("AND ta.id_tahun = ? ");
            params.add(idTahun);
        }
        sql.append("GROUP BY j.id_jadwal, aj.tanggal, j.hari, k.id_kelas, k.tingkat, k.nama_kelas, "
                + "m.nama_mapel, g.nama_guru, jm.jam_mulai, js.jam_selesai "
                + "ORDER BY aj.tanggal DESC, nama_kelas ASC, jm.jam_mulai ASC");

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelAbsJam m = new modelAbsJam();
                    m.setIdJadwal(rs.getString("id_jadwal"));
                    m.setTanggal(rs.getString("tanggal"));
                    m.setHari(rs.getString("hari"));
                    m.setIdKelas(rs.getString("id_kelas"));
                    m.setNamaKelas(rs.getString("nama_kelas"));
                    m.setNamaMapel(rs.getString("nama_mapel"));
                    m.setNamaGuru(rs.getString("nama_guru"));
                    m.setJamMulai(rs.getString("jam_mulai"));
                    m.setJamSelesai(rs.getString("jam_selesai"));
                    m.setTotalSiswa(rs.getInt("total_siswa"));
                    m.setTotalHadir(rs.getInt("total_hadir"));
                    m.setTotalIzin(rs.getInt("total_izin"));
                    m.setTotalSakit(rs.getInt("total_sakit"));
                    m.setTotalAlpa(rs.getInt("total_alpa"));
                    m.setSudahDiabsen(true);
                    daftar.add(m);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat laporan absensi mapel: " + e.getMessage());
        }
        return daftar;
    }
}
