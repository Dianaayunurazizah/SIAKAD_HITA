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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
/**
 *
 * @author Acer
 */
public class modelPergantianGuru {
    private String idPergantian, keterangan, idJadwal, idGuruPengganti, hari, jamKe, namaKelas, namaMapel, namaGuruAsli, namaGuruPengganti;
    private Date tanggal;

    public modelPergantianGuru() {
    }
//construktor buat tambah dan ubah
    public modelPergantianGuru(String idPergantian, String keterangan, String idJadwal, String idGuruPengganti, Date tanggal) {
        this.idPergantian = idPergantian;
        this.keterangan = keterangan;
        this.idJadwal = idJadwal;
        this.idGuruPengganti = idGuruPengganti;
        this.tanggal = tanggal;
    }
//contruktor buat tampil semua
    public modelPergantianGuru(String idPergantian, String keterangan, String idJadwal, String idGuruPengganti, String hari, String jamKe, String namaKelas, String namaMapel, String namaGuruAsli, String namaGuruPengganti, Date tanggal) {
        this.idPergantian = idPergantian;
        this.keterangan = keterangan;
        this.idJadwal = idJadwal;
        this.idGuruPengganti = idGuruPengganti;
        this.hari = hari;
        this.jamKe = jamKe;
        this.namaKelas = namaKelas;
        this.namaMapel = namaMapel;
        this.namaGuruAsli = namaGuruAsli;
        this.namaGuruPengganti = namaGuruPengganti;
        this.tanggal = tanggal;
    }

    public String getIdPergantian() {
        return idPergantian;
    }

    public void setIdPergantian() {
        this.idPergantian = UUID.randomUUID().toString();
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public String getIdJadwal() {
        return idJadwal;
    }

    public void setIdJadwal(String idJadwal) {
        this.idJadwal = idJadwal;
    }

    public String getIdGuruPengganti() {
        return idGuruPengganti;
    }

    public void setIdGuruPengganti(String idGuruPengganti) {
        this.idGuruPengganti = idGuruPengganti;
    }

    public String getHari() {
        return hari;
    }

    public void setHari(String hari) {
        this.hari = hari;
    }

    public String getJamKe() {
        return jamKe;
    }

    public void setJamKe(String jamKe) {
        this.jamKe = jamKe;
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

    public String getNamaGuruAsli() {
        return namaGuruAsli;
    }

    public void setNamaGuruAsli(String namaGuruAsli) {
        this.namaGuruAsli = namaGuruAsli;
    }

    public String getNamaGuruPengganti() {
        return namaGuruPengganti;
    }

    public void setNamaGuruPengganti(String namaGuruPengganti) {
        this.namaGuruPengganti = namaGuruPengganti;
    }

    public Date getTanggal() {
        return tanggal;
    }

    public void setTanggal(Date tanggal) {
        this.tanggal = tanggal;
    }
    
        public boolean tambah(){
        String sql = "INSERT INTO pergantian_guru (id_pergantian, tanggal, keterangan, id_jadwal, id_guru_pengganti) VALUES (?,?,?,?,?)";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, idPergantian);
            ps.setDate(2, tanggal);
            ps.setString(3, keterangan);
            ps.setString(4, idJadwal);
            ps.setString(5, idGuruPengganti);
           
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Menambahkan Data Pergantian Guru!"+e.getMessage());
        }
        return false;
    }
    public boolean ubah() {
        String sql = "UPDATE pergantian_guru SET tanggal = ?, keterangan = ?, id_jadwal = ?, id_guru_pengganti = ? "
                + "WHERE id_pergantian = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setDate(1, tanggal);
            ps.setString(2, keterangan);
            ps.setString(3, idJadwal);
            ps.setString(4, idGuruPengganti);
            ps.setString(5, idPergantian);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Mengubah Data Pergantian Guru!" + e.getMessage());
        }
        return false;
    }
    
        public boolean hapus() {
        String sql = "DELETE FROM pergantian_guru WHERE id_pergantian = ?  ";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idPergantian);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Menghapus Data!" + e.getMessage());
        }
        return false;
    }
// view untuk pergantian guru
//CREATE OR REPLACE VIEW view_pergantian_guru AS
//SELECT 
//    pg.id_pergantian,
//    pg.tanggal,
//    pg.keterangan,
//    pg.id_jadwal,
//    j.hari,
//    CONCAT(jm.jam_ke, ' - ', js.jam_ke) AS jam_ke,
//    jm.jam_mulai,
//    js.jam_selesai,
//    k.nama_kelas,
//    m.nama_mapel,
//    g_asli.nama_guru AS nama_guru_asli,
//    pg.id_guru_pengganti,
//    g_pengganti.nama_guru AS nama_guru_pengganti
//FROM pergantian_guru pg
//JOIN jadwal j ON pg.id_jadwal = j.id_jadwal
//JOIN jam_pelajaran jm ON j.id_jam_mulai = jm.id_jam
//JOIN jam_pelajaran js ON j.id_jam_selesai = js.id_jam
//JOIN penugasan_guru pen ON j.id_penugasan = pen.id_penugasan
//JOIN kelas k ON pen.id_kelas = k.id_kelas
//JOIN mapel m ON pen.id_mapel = m.id_mapel
//JOIN guru g_asli ON pen.id_guru = g_asli.id_guru
//JOIN guru g_pengganti ON pg.id_guru_pengganti = g_pengganti.id_guru;
        
    public List<modelPergantianGuru> tampilSemua() {
        List< modelPergantianGuru> daftar = new ArrayList<>();

        String sql = "SELECT * FROM view_pergantian_guru ORDER BY tanggal DESC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelPergantianGuru pg = new modelPergantianGuru(
                        rs.getString("id_pergantian"),
                        rs.getString("keterangan"),
                        rs.getString("id_jadwal"),
                        rs.getString("id_guru_pengganti"),
                        rs.getString("hari"),
                        rs.getString("jam_ke"),
                        rs.getString("nama_kelas"),
                        rs.getString("nama_mapel"),
                        rs.getString("nama_guru_asli"),
                        rs.getString("nama_guru_pengganti"),
                        rs.getDate("tanggal")
                );
                daftar.add(pg);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan pergantian guru!" + e.getMessage());
        }
        return daftar;
    }
//index fulltext
//ALTER TABLE pergantian_guru ADD INDEX idx_tanggal (tanggal);
    public List<modelPergantianGuru> tampilFilter(String kata, String tanggal) {
        List<modelPergantianGuru> daftar = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT pg.id_pergantian, pg.tanggal, pg.keterangan, pg.id_jadwal, "
                + "j.hari, CONCAT(jm.jam_ke, ' - ', js.jam_ke) AS jam_ke, "
                + "k.nama_kelas, m.nama_mapel, "
                + "g_asli.nama_guru AS nama_guru_asli, "
                + "pg.id_guru_pengganti, "
                + "g_pengganti.nama_guru AS nama_guru_pengganti "
                + "FROM pergantian_guru pg "
                + "JOIN jadwal j ON pg.id_jadwal = j.id_jadwal "
                + "JOIN jam_pelajaran jm ON j.id_jam_mulai = jm.id_jam "
                + "JOIN jam_pelajaran js ON j.id_jam_selesai = js.id_jam "
                + "JOIN penugasan_guru pen ON j.id_penugasan = pen.id_penugasan "
                + "JOIN kelas k ON pen.id_kelas = k.id_kelas "
                + "JOIN mapel m ON pen.id_mapel = m.id_mapel "
                + "JOIN guru g_asli ON pen.id_guru = g_asli.id_guru "
                + "JOIN guru g_pengganti ON pg.id_guru_pengganti = g_pengganti.id_guru "
                + "WHERE 1=1");
        List<String> param = new ArrayList<>();

        if (kata != null && !kata.trim().isEmpty()) {
            String keyword = kata.trim();
            if (keyword.length() < 3) {
                sql.append(" AND (g_asli.nama_guru LIKE ? OR g_pengganti.nama_guru LIKE ?)");
                param.add(keyword + "%");
                param.add(keyword + "%");
            } else {
                sql.append(" AND (MATCH(g_asli.nama_guru) AGAINST(?) OR MATCH(g_pengganti.nama_guru) AGAINST(?))");
                param.add(keyword);
                param.add(keyword);
            }
        }
        if (tanggal != null) {
            sql.append(" AND pg.tanggal = ?");
            param.add(tanggal);
        }
        sql.append(" ORDER BY pg.tanggal DESC");

        try (Connection conn = koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < param.size(); i++) {
                ps.setString(i + 1, param.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelPergantianGuru pg = new modelPergantianGuru(
                            rs.getString("id_pergantian"),
                            rs.getString("keterangan"),
                            rs.getString("id_jadwal"),
                            rs.getString("id_guru_pengganti"),
                            rs.getString("hari"),
                            rs.getString("jam_ke"),
                            rs.getString("nama_kelas"),
                            rs.getString("nama_mapel"),
                            rs.getString("nama_guru_asli"),
                            rs.getString("nama_guru_pengganti"),
                            rs.getDate("tanggal")
                    );
                    daftar.add(pg);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan pergantian guru! " + e.getMessage());
        }
        return daftar;
    }
}
