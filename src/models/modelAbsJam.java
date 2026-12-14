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
public class modelAbsJam {
    private String idAbsensiJam, tanggal, status, keterangan, idSiswa, idJadwal;
    private String nisn, namaSiswa, hari, idKelas, namaKelas, namaMapel, namaGuru;
    private int totalSiswa, totalHadir, totalIzin, totalSakit, totalAlpa;

    public modelAbsJam() {
    }
//untuk insert dan update
    public modelAbsJam(String idAbsensiJam, String tanggal, String status, String keterangan, String idSiswa, String idJadwal) {
        this.idAbsensiJam = idAbsensiJam;
        this.tanggal = tanggal;
        this.status = status;
        this.keterangan = keterangan;
        this.idSiswa = idSiswa;
        this.idJadwal = idJadwal;
    }

    public String getIdAbsensiJam() {
        return idAbsensiJam;
    }

    public void setIdAbsensiJam() {
        this.idAbsensiJam = UUID.randomUUID().toString();
    }

    public String getTanggal() {
        return tanggal;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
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


     
    public boolean tambah() {
        String sql = "INSERT INTO absensi_jam "
                + "(id_absensi_jam, tanggal, status, keterangan, id_siswa, id_jadwal) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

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
    
//Ambil daftar siswa di kelas sesuai jadwal (untuk popUp mode Tambah)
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

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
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
//CREATE OR REPLACE VIEW view_absensi_jam AS
//SELECT 
//    aj.id_absensi_jam,
//    aj.tanggal,
//    aj.status,
//    aj.keterangan,
//    aj.id_siswa,
//    aj.id_jadwal,
//    s.nisn,
//    s.nama_siswa,
//    k.id_kelas,
//    CONCAT(COALESCE(ELT(k.tingkat - 6, 'VII', 'VIII', 'IX'), k.tingkat), ' ', k.nama_kelas) AS nama_kelas,
//    m.nama_mapel,
//    g.nama_guru
//FROM absensi_jam aj
//JOIN siswa s ON aj.id_siswa = s.id_siswa
//JOIN jadwal j ON aj.id_jadwal = j.id_jadwal
//JOIN penugasan_guru pen ON j.id_penugasan = pen.id_penugasan
//JOIN kelas k ON pen.id_kelas = k.id_kelas
//JOIN mapel m ON pen.id_mapel = m.id_mapel
//JOIN guru g ON pen.id_guru = g.id_guru;   
////Ambil detail absensi yang sudah tersimpan (untuk popUp mode Lihat Detail / Ubah)
    public List<modelAbsJam> tampilDetailSesi(String idJadwal, String tanggal) {
        List<modelAbsJam> daftar = new ArrayList<>();
        String sql = "SELECT * FROM view_absensi_jam WHERE id_jadwal = ? AND tanggal = ? ORDER BY nama_siswa ASC";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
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

//CREATE OR REPLACE VIEW view_rekap_absensi_mapel AS
//SELECT 
//    aj.id_jadwal,
//    aj.tanggal,
//    j.hari,
//    k.id_kelas,
//    CONCAT(COALESCE(ELT(k.tingkat - 6, 'VII', 'VIII', 'IX'), k.tingkat), ' ', k.nama_kelas) AS nama_kelas,
//    m.nama_mapel,
//    g.nama_guru,
//    COUNT(aj.id_absensi_jam) AS total_siswa,
//    SUM(CASE WHEN aj.status IN ('H', 'Hadir') THEN 1 ELSE 0 END) AS total_hadir,
//    SUM(CASE WHEN aj.status IN ('I', 'Izin') THEN 1 ELSE 0 END) AS total_izin,
//    SUM(CASE WHEN aj.status IN ('S', 'Sakit') THEN 1 ELSE 0 END) AS total_sakit,
//    SUM(CASE WHEN aj.status IN ('A', 'Alpa') THEN 1 ELSE 0 END) AS total_alpa
//FROM absensi_jam aj
//JOIN jadwal j ON aj.id_jadwal = j.id_jadwal
//JOIN penugasan_guru pen ON j.id_penugasan = pen.id_penugasan
//JOIN kelas k ON pen.id_kelas = k.id_kelas
//JOIN mapel m ON pen.id_mapel = m.id_mapel
//JOIN guru g ON pen.id_guru = g.id_guru
//GROUP BY 
//    aj.id_jadwal, 
//    aj.tanggal, 
//    j.hari, 
//    k.id_kelas, 
//    k.tingkat, 
//    k.nama_kelas, 
//    m.nama_mapel, 
//    g.nama_guru;    
    //  Data untuk cardMapel: filter "Hari ini" (true) atau "Semua" (false)
    public List<modelAbsJam> tampilRekapCard(boolean hanyaHariIni) {
        List<modelAbsJam> daftar = new ArrayList<>();
        String sql = "SELECT * FROM view_rekap_absensi_mapel "
                   + (hanyaHariIni ? "WHERE tanggal = CURDATE() " : "")
                   + "ORDER BY tanggal DESC, nama_kelas ASC";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modelAbsJam m = new modelAbsJam();
                m.setIdJadwal(rs.getString("id_jadwal"));
                m.setTanggal(rs.getString("tanggal"));
                m.setHari(rs.getString("hari"));
                m.setIdKelas(rs.getString("id_kelas"));
                m.setNamaKelas(rs.getString("nama_kelas"));
                m.setNamaMapel(rs.getString("nama_mapel"));
                m.setNamaGuru(rs.getString("nama_guru"));
                m.setTotalSiswa(rs.getInt("total_siswa"));
                m.setTotalHadir(rs.getInt("total_hadir"));
                m.setTotalIzin(rs.getInt("total_izin"));
                m.setTotalSakit(rs.getInt("total_sakit"));
                m.setTotalAlpa(rs.getInt("total_alpa"));
                daftar.add(m);
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat rekap card: " + e.getMessage());
        }
        return daftar;
    }
    
    //Data untuk cardMapel: filter "Belum Diabsen" hari ini
    public List<modelAbsJam> tampilJadwalBelumDiabsenHariIni() {
        List<modelAbsJam> daftar = new ArrayList<>();
        String sql = "SELECT j.id_jadwal, CURDATE() AS tanggal, j.hari, k.id_kelas, "
                   + "CONCAT(COALESCE(ELT(k.tingkat - 6, 'VII', 'VIII', 'IX'), k.tingkat), ' ', k.nama_kelas) AS nama_kelas, "
                   + "m.nama_mapel, g.nama_guru, COUNT(s.id_siswa) AS total_siswa "
                   + "FROM jadwal j "
                   + "JOIN penugasan_guru pen ON j.id_penugasan = pen.id_penugasan "
                   + "JOIN kelas k ON pen.id_kelas = k.id_kelas "
                   + "JOIN mapel m ON pen.id_mapel = m.id_mapel "
                   + "JOIN guru g ON pen.id_guru = g.id_guru "
                   + "LEFT JOIN siswa s ON s.id_kelas = k.id_kelas AND s.status_siswa = 'A' "
                   + "WHERE j.hari = ELT(DAYOFWEEK(CURDATE()), 'Minggu','Senin','Selasa','Rabu','Kamis','Jumat','Sabtu') "
                   + "AND j.id_jadwal NOT IN (SELECT id_jadwal FROM absensi_jam WHERE tanggal = CURDATE()) "
                   + "GROUP BY j.id_jadwal, j.hari, k.id_kelas, k.tingkat, k.nama_kelas, m.nama_mapel, g.nama_guru "
                   + "ORDER BY k.tingkat ASC, k.nama_kelas ASC";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modelAbsJam m = new modelAbsJam();
                m.setIdJadwal(rs.getString("id_jadwal"));
                m.setTanggal(rs.getString("tanggal"));
                m.setHari(rs.getString("hari"));
                m.setIdKelas(rs.getString("id_kelas"));
                m.setNamaKelas(rs.getString("nama_kelas"));
                m.setNamaMapel(rs.getString("nama_mapel"));
                m.setNamaGuru(rs.getString("nama_guru"));
                m.setTotalSiswa(rs.getInt("total_siswa"));
                daftar.add(m);
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat jadwal belum diabsen: " + e.getMessage());
        }
        return daftar;
    }    
}
