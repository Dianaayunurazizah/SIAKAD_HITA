/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.util.UUID;
import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import models.modelWaliKelas;
/**
 *
 * @author Acer
 */
public class modelWaliKelas {
    private String idWali, idKelas, idGuru, idTahun, namaGuru, namaKelas, tahunAjaran;

    public modelWaliKelas() {
    }

    public modelWaliKelas(String idWali, String idKelas, String idGuru, String idTahun) {
        this.idWali = idWali;
        this.idKelas = idKelas;
        this.idGuru = idGuru;
        this.idTahun = idTahun;
    }

    public modelWaliKelas(String idWali, String idKelas, String idGuru, String idTahun, String namaGuru, String namaKelas, String tahunAjaran) {
        this.idWali = idWali;
        this.idKelas = idKelas;
        this.idGuru = idGuru;
        this.idTahun = idTahun;
        this.namaGuru = namaGuru;
        this.namaKelas = namaKelas;
        this.tahunAjaran = tahunAjaran;
    }

    public String getIdWali() {
        return idWali;
    }

    public void setIdWali() {
        this.idWali = UUID.randomUUID().toString();
    }

    public String getIdKelas() {
        return idKelas;
    }

    public void setIdKelas(String idKelas) {
        this.idKelas = idKelas;
    }

    public String getIdGuru() {
        return idGuru;
    }

    public void setIdGuru(String idGuru) {
        this.idGuru = idGuru;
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
        String sql = "INSERT INTO wali_kelas "
                + "(id_wali, id_kelas, id_guru, id_tahun) "
                + "VALUES (?,?,?,?)";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idWali);
            ps.setString(2, idKelas);
            ps.setString(3, idGuru);
            ps.setString(4, idTahun);
           
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            return false;
        }
    }

    public boolean ubah() {
        String sql;
            sql = "UPDATE wali_kelas SET "
                    + "id_kelas = ?, id_guru = ?, id_tahun = ? "
                    + "WHERE id_wali = ? ";
       
            try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idKelas);
            ps.setString(2, idGuru);
            ps.setString(3, idTahun);
            ps.setString(4, idWali);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal mengubah walikelas: " + e.getMessage());
            return false;
        }
    }
    public boolean hapus() {
        String sql = "DELETE FROM wali_kelas WHERE id_wali = ? ";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idWali);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            return false;
        }
    }

//CREATE OR REPLACE VIEW view_wali_kelas AS
//SELECT 
//    wk.id_wali,
//    wk.id_kelas,
//    k.nama_kelas,
//    wk.id_guru,
//    g.nama_guru,
//    wk.id_tahun,
//    CONCAT(ta.nama_tahun, ' (', IF(ta.semester = 'Ga', 'Ganjil', 'Genap'), ')') AS tahun_ajaran
//FROM wali_kelas wk
//JOIN kelas k ON wk.id_kelas = k.id_kelas
//JOIN guru g ON wk.id_guru = g.id_guru
//JOIN tahun_ajaran ta ON wk.id_tahun = ta.id_tahun;    
    
    public List<modelWaliKelas> tampilSemua() {
        List<modelWaliKelas> daftar = new ArrayList<>();

        String sql = "SELECT * FROM view_wali_kelas ORDER BY nama_kelas ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelWaliKelas wl = new modelWaliKelas(
                        rs.getString("id_wali"),
                        rs.getString("id_kelas"),
                        rs.getString("id_guru"),
                        rs.getString("id_tahun"),
                        rs.getString("nama_guru"),
                        rs.getString("nama_kelas"),
                        rs.getString("tahun_ajaran")
           
                );

                daftar.add(wl);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan walikelas: " + e.getMessage());
        }

        return daftar;
    }
}

   