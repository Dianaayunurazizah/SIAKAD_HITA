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

/**
 *
 * @author Acer
 */
public class modelAbsGuru {
 private String idAbsensiGuru, idGuru, tanggal, jamMasuk, jamPulang, status, keterangan;

    public modelAbsGuru(String idAbsensiGuru, String idGuru, String tanggal, String jamMasuk, String jamPulang, String status, String keterangan) {
        this.idAbsensiGuru = idAbsensiGuru;
        this.idGuru = idGuru;
        this.tanggal = tanggal;
        this.jamMasuk = jamMasuk;
        this.jamPulang = jamPulang;
        this.status = status;
        this.keterangan = keterangan;
    }

    public modelAbsGuru() {
    }

    public String getIdAbsensiGuru() {
        return idAbsensiGuru;
    }

    public void setIdAbsensiGuru() {
        this.idAbsensiGuru = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    public String getIdGuru() {
        return idGuru;
    }

    public void setIdGuru(String idGuru) {
        this.idGuru = idGuru;
    }

    public String getTanggal() {
        return tanggal;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    public String getJamMasuk() {
        return jamMasuk;
    }

    public void setJamMasuk(String jamMasuk) {
        this.jamMasuk = jamMasuk;
    }

    public String getJamPulang() {
        return jamPulang;
    }

    public void setJamPulang(String jamPulang) {
        this.jamPulang = jamPulang;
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
 // String Kosong jadi null supaya kolom TIME tidak ERROR
 private String kosongJadiNull(String s){
     return (s == null || s.trim().isEmpty()) ? null : s.trim();
 }
 
 public boolean tambah(){
        String sql = "INSERT INTO absensi_guru (id_absensi_guru, id_guru, tanggal, jam_masuk, jam_pulang, status, keterangan) VALUES (?,?,?,?,?,?,?)";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, idAbsensiGuru);
            ps.setString(2, idGuru);
            ps.setString(3, tanggal);
            ps.setString(4, kosongJadiNull(jamMasuk));
            ps.setString(5, kosongJadiNull(jamPulang));
            ps.setString(6, status);
            ps.setString(7, keterangan);
           
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Menambahkan Data!"+e.getMessage());
        }
        return false;
    }
    
    
       public boolean ubah(){
        String sql = "UPDATE absensi_guru SET id_guru = ?, tanggal = ?, jam_masuk = ?, "
                + "jam_pulang = ?, status = ?, keterangan = ? "
                + "WHERE id_absensi_guru = ?";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
           
            ps.setString(1, idGuru);
            ps.setString(2, tanggal);
            ps.setString(3, kosongJadiNull(jamMasuk));
            ps.setString(4, kosongJadiNull(jamPulang));
            ps.setString(5, status);
            ps.setString(6, keterangan);
            ps.setString(7, idAbsensiGuru);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Mengubah Data!"+e.getMessage());
        }
        return false;
    }
       
         public boolean hapus(){
        String sql = "DELETE FROM absensi_guru WHERE id_absensi_guru= ?  ";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, idAbsensiGuru);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Menghapus Data!"+e.getMessage());
        }
        return false;
    }
    
         public List<modelAbsGuru> tampilSemua(){
             List< modelAbsGuru> daftar = new ArrayList<>();
             
             String sql = "SELECT * FROM absensi_guru ORDER BY tanggal DESC, jam_masuk ASC";
             
             try {
                 Connection conn = koneksi.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery();
                 
                 while (rs.next()) {
                     modelAbsGuru absGuru = new modelAbsGuru(
                             rs.getString("id_absensi_guru"),
                             rs.getString("id_guru"),
                             rs.getString("tanggal"),
                             rs.getString("jam_masuk"),
                             rs.getString("jam_pulang"),
                             rs.getString("status"),
                             rs.getString("keterangan")
                     );
                     daftar.add(absGuru);
                 }
             } catch (SQLException e) {
                 System.out.println("Gagal menampilkan absensi guru!"+e.getMessage());
             }
             return daftar;
         }
         
    public boolean absensiSudahAda() {
        String sql = "SELECT COUNT(*) FROM absensi_guru "
                + "WHERE id_guru = ? AND tanggal =? AND id_absensi_guru <> ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idGuru);
            ps.setString(2, tanggal);
            ps.setString(3, idAbsensiGuru == null ? "" : idAbsensiGuru);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.out.println("Gagal cek absensi guru: " + e.getMessage());
        }
        return false;
    }         
         
    
}
