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
public class modelPenugasanGuru {

    private String idPenugasan, idGuru, idMapel, idKelas, idTahun, namaGuru, namaMapel, namaKelas, tahunAjaran;

    public modelPenugasanGuru() {
    }

    //UNTUK TAMBAH, UBAH, HAPUS
    public modelPenugasanGuru(String idPenugasan, String idGuru, String idMapel, String idKelas, String idTahun) {
        this.idPenugasan = idPenugasan;
        this.idGuru = idGuru;
        this.idMapel = idMapel;
        this.idKelas = idKelas;
        this.idTahun = idTahun;
    }

    //UNTUK SELECT DENGAN 9 PARAMETER BUAT TAMPIL SEMUA
    public modelPenugasanGuru(String idPenugasan, String idGuru, String idMapel, String idKelas, String idTahun, String namaGuru, String namaMapel, String namaKelas, String tahunAjaran) {
        this.idPenugasan = idPenugasan;
        this.idGuru = idGuru;
        this.idMapel = idMapel;
        this.idKelas = idKelas;
        this.idTahun = idTahun;
        this.namaGuru = namaGuru;
        this.namaMapel = namaMapel;
        this.namaKelas = namaKelas;
        this.tahunAjaran = tahunAjaran;
    }

    public String getIdPenugasan() {
        return idPenugasan;
    }

    public void setIdPenugasan() {
        this.idPenugasan = UUID.randomUUID().toString();
    }

    public String getIdGuru() {
        return idGuru;
    }

    public void setIdGuru(String idGuru) {
        this.idGuru = idGuru;
    }

    public String getIdMapel() {
        return idMapel;
    }

    public void setIdMapel(String idMapel) {
        this.idMapel = idMapel;
    }

    public String getIdKelas() {
        return idKelas;
    }

    public void setIdKelas(String idKelas) {
        this.idKelas = idKelas;
    }

    public String getIdTahun() {
        return idTahun;
    }

    public void setIdTahun(String idTahun) {
        this.idTahun = idTahun;
    }

    public String getNamaGuru() {
        return namaGuru;
    }

    public void setNamaGuru(String namaGuru) {
        this.namaGuru = namaGuru;
    }

    public String getNamaMapel() {
        return namaMapel;
    }

    public void setNamaMapel(String namaMapel) {
        this.namaMapel = namaMapel;
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public void setNamaKelas(String namaKelas) {
        this.namaKelas = namaKelas;
    }

    public String getTahunAjaran() {
        return tahunAjaran;
    }

    public void setTahunAjaran(String tahunAjaran) {
        this.tahunAjaran = tahunAjaran;
    }

    public boolean tambah() {
        String sql = "INSERT INTO penugasan_guru (id_penugasan, id_guru, id_mapel, id_kelas, id_tahun) VALUES (?,?,?,?,?)";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idPenugasan);
            ps.setString(2, idGuru);
            ps.setString(3, idMapel);
            ps.setString(4, idKelas);
            ps.setString(5, idTahun);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Menambahkan Data Penugasan Guru!" + e.getMessage());
        }
        return false;
    }

    public boolean ubah() {
        String sql = "UPDATE penugasan_guru SET id_guru= ?, id_mapel = ?, id_kelas = ?, id_tahun = ? "
                + "WHERE id_penugasan = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idGuru);
            ps.setString(2, idMapel);
            ps.setString(3, idKelas);
            ps.setString(4, idTahun);
            ps.setString(5, idPenugasan);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Mengubah Data Penugasan Guru!" + e.getMessage());
        }
        return false;
    }

    public boolean hapus() {
        String sql = "DELETE FROM penugasan_guru WHERE id_penugasan = ?  ";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idPenugasan);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Menghapus Data!" + e.getMessage());
        }
        return false;
    }

//BUAT VIEW UNTUK TAMPILKAN PENUGASAN GURU
//CREATE OR REPLACE VIEW view_penugasan_guru AS
//SELECT 
//    pg.id_penugasan,
//    pg.id_guru,
//    g.nama_guru,
//    pg.id_mapel,
//    m.nama_mapel,
//    pg.id_kelas,
//    CONCAT(COALESCE(ELT(k.tingkat - 6, 'VII','VIII','IX'), k.tingkat), ' ', k.nama_kelas) AS nama_kelas,
//    pg.id_tahun,
//    CONCAT(ta.nama_tahun, ' (', IF(ta.semester = 'Ga', 'Ganjil', 'Genap'), ')') AS tahun_ajaran
//FROM penugasan_guru pg
//JOIN guru g ON pg.id_guru = g.id_guru
//JOIN mapel m ON pg.id_mapel = m.id_mapel
//JOIN kelas k ON pg.id_kelas = k.id_kelas
//JOIN tahun_ajaran ta ON pg.id_tahun = ta.id_tahun;
    public List<modelPenugasanGuru> tampilSemua() {
        List< modelPenugasanGuru> daftar = new ArrayList<>();

        String sql = "SELECT * FROM view_penugasan_guru ORDER BY nama_guru ASC, nama_kelas ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelPenugasanGuru pg = new modelPenugasanGuru(
                        rs.getString("id_penugasan"),
                        rs.getString("id_guru"),
                        rs.getString("id_mapel"),
                        rs.getString("id_kelas"),
                        rs.getString("id_tahun"),
                        rs.getString("nama_guru"),
                        rs.getString("nama_mapel"),
                        rs.getString("nama_kelas"),
                        rs.getString("tahun_ajaran")
                );
                daftar.add(pg);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan penugasan guru!" + e.getMessage());
        }
        return daftar;
    }

    //gunakan index reguler (biasa) dengan query 
    //ALTER TABLE penugasan_guru ADD INDEX idx_id_tahun (id_tahun);
    //ALTER TABLE penugasan_guru ADD INDEX idx_id_kelas (id_kelas);
    public List<modelPenugasanGuru> tampilFilter(String kata, String status) {
        List<modelPenugasanGuru> daftar = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT pg.id_penugasan, pg.id_guru, g.nama_guru, "
                + "pg.id_mapel, m.nama_mapel, pg.id_kelas, k.nama_kelas, "
                + "pg.id_tahun, CONCAT(ta.nama_tahun, ' (', IF(ta.semester = 'Ga', 'Ganjil', 'Genap'), ')') AS tahun_ajaran "
                + "FROM penugasan_guru pg "
                + "JOIN guru g ON pg.id_guru = g.id_guru "
                + "JOIN mapel m ON pg.id_mapel = m.id_mapel "
                + "JOIN kelas k ON pg.id_kelas = k.id_kelas "
                + "JOIN tahun_ajaran ta ON pg.id_tahun = ta.id_tahun "
                + "WHERE 1=1"
        );
        List<String> param = new ArrayList<>();

        if (kata != null && !kata.trim().isEmpty()) {
            String keyword = kata.trim();
            if (keyword.length() < 3) {
                sql.append(" AND g.nama_guru LIKE ?");
                param.add(keyword + "%");
            } else {
                sql.append(" AND MATCH(g.nama_guru) AGAINST(? IN BOOLEAN MODE)");
                param.add(keyword + "*");
            }
        }
        if (idTahun != null && !idTahun.isEmpty()) {
            sql.append(" AND pg.id_tahun = ?");
            param.add(idTahun);
        }
        if (idKelas != null && !idKelas.isEmpty()) {
            sql.append(" AND pg.id_kelas = ?");
            param.add(idKelas);
        }
        sql.append(" ORDER BY g.nama_guru ASC, k.nama_kelas ASC");

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < param.size(); i++) {
                ps.setString(i + 1, param.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelPenugasanGuru pg = new modelPenugasanGuru(
                            rs.getString("id_penugasan"),
                            rs.getString("id_guru"),
                            rs.getString("id_mapel"),
                            rs.getString("id_kelas"),
                            rs.getString("id_tahun"),
                            rs.getString("nama_guru"),
                            rs.getString("nama_mapel"),
                            rs.getString("nama_kelas"),
                            rs.getString("tahun_ajaran")
                    );
                    daftar.add(pg);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan data penugasan guru! " + e.getMessage());
        }
        return daftar;
    }

    public List<String[]> getDaftarTahunAjaran() {
        List<String[]> daftar = new ArrayList<>();
        String sql = "SELECT id_tahun, CONCAT(nama_tahun, ' (', IF(semester = 'Ga', 'Ganjil', 'Genap'), ')') AS label "
                + "FROM tahun_ajaran ORDER BY nama_tahun DESC, semester ASC";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new String[]{rs.getString("id_tahun"), rs.getString("label")});
            }
        } catch (SQLException e) {
            System.out.println("Gagal mengambil daftar tahun ajaran: " + e.getMessage());
        }
        return daftar;
    }

    public List<modelPenugasanGuru> tampilFilter(String kata, String idTahun, String idKelas) {
        List<modelPenugasanGuru> daftar = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT pg.id_penugasan, pg.id_guru, g.nama_guru, "
                + "pg.id_mapel, m.nama_mapel, pg.id_kelas, "
                + "CONCAT(COALESCE(ELT(k.tingkat - 6, 'VII','VIII','IX'), k.tingkat), ' ', k.nama_kelas) AS nama_kelas, "
                + "pg.id_tahun, CONCAT(ta.nama_tahun, ' (', IF(ta.semester = 'Ga', 'Ganjil', 'Genap'), ')') AS tahun_ajaran "
                + "FROM penugasan_guru pg "
                + "JOIN guru g ON pg.id_guru = g.id_guru "
                + "JOIN mapel m ON pg.id_mapel = m.id_mapel "
                + "JOIN kelas k ON pg.id_kelas = k.id_kelas "
                + "JOIN tahun_ajaran ta ON pg.id_tahun = ta.id_tahun "
                + "WHERE 1=1"
        );
        List<String> param = new ArrayList<>();

        if (kata != null && !kata.trim().isEmpty()) {
            String keyword = kata.trim();
            if (keyword.length() < 3) {
                sql.append(" AND g.nama_guru LIKE ?");
                param.add(keyword + "%");
            } else {
                sql.append(" AND MATCH(g.nama_guru) AGAINST(? IN BOOLEAN MODE)");
                param.add(keyword + "*");
            }
        }
        if (idTahun != null && !idTahun.isEmpty()) {
            sql.append(" AND pg.id_tahun = ?");
            param.add(idTahun);
        }
        if (idKelas != null && !idKelas.isEmpty()) {
            sql.append(" AND pg.id_kelas = ?");
            param.add(idKelas);
        }
        sql.append(" ORDER BY g.nama_guru ASC, k.nama_kelas ASC");

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < param.size(); i++) {
                ps.setString(i + 1, param.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelPenugasanGuru pg = new modelPenugasanGuru(
                            rs.getString("id_penugasan"),
                            rs.getString("id_guru"),
                            rs.getString("id_mapel"),
                            rs.getString("id_kelas"),
                            rs.getString("id_tahun"),
                            rs.getString("nama_guru"),
                            rs.getString("nama_mapel"),
                            rs.getString("nama_kelas"),
                            rs.getString("tahun_ajaran")
                    );
                    daftar.add(pg);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan data penugasan guru! " + e.getMessage());
        }
        return daftar;
    }
}
