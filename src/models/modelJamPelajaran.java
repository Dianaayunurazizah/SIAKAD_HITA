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
import java.sql.Time;
/**
 *
 * @author Acer
 */
public class modelJamPelajaran {
    
    private String idJam;      
    private int jamKe;        
    private Time jamMulai;
    private Time jamSelesai;

    public modelJamPelajaran(String idJam, int jamKe, Time jamMulai, Time jamSelesai) {
        this.idJam = idJam;
        this.jamKe = jamKe;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
    }

    public modelJamPelajaran() {
    }

    public String getIdJam() {
        return idJam;
    }

    public void setIdJam() {
        this.idJam = UUID.randomUUID().toString();
    }

    public int getJamKe() {
        return jamKe;
    }

    public void setJamKe(int jamKe) {
        this.jamKe = jamKe;
    }

    public Time getJamMulai() {
        return jamMulai;
    }

    public void setJamMulai(Time jamMulai) {
        this.jamMulai = jamMulai;
    }

    public Time getJamSelesai() {
        return jamSelesai;
    }

    public void setJamSelesai(Time jamSelesai) {
        this.jamSelesai = jamSelesai;
    }
   
    public boolean tambah(){
        String sql = "INSERT INTO jam_pelajaran (id_jam, jam_ke, jam_mulai, jam_selesai) VALUES (?,?,?,?)";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, idJam);
            ps.setInt(2, jamKe);
            ps.setTime(3, jamMulai);
            ps.setTime(4, jamSelesai);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Menambahkan Data!"+e.getMessage());
        }
        return false;
    }
    
    
       public boolean ubah(){
        String sql = "UPDATE jam_pelajaran SET jam_ke= ?, jam_mulai= ?, jam_selesai= ? "
        +"WHERE id_jam = ?";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
           
            ps.setInt(1, jamKe);
            ps.setTime(2, jamMulai);
            ps.setTime(3, jamSelesai);
            ps.setString(4, idJam);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Mengubah Data!"+e.getMessage());
        }
        return false;
    }
       
         public boolean hapus(){
        String sql = "DELETE FROM jam_pelajaran WHERE id_jam = ?  ";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, idJam);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Menghapus Data!"+e.getMessage());
        }
        return false;
    }
    
    public List<modelJamPelajaran> tampilSemua() {
        List< modelJamPelajaran> daftar = new ArrayList<>();

        String sql = "SELECT * FROM jam_pelajaran ORDER BY jam_ke ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelJamPelajaran jam = new modelJamPelajaran(
                        rs.getString("id_jam"),
                        rs.getInt("jam_ke"),
                        rs.getTime("jam_mulai"),
                        rs.getTime("jam_selesai")
                );
                daftar.add(jam);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan jam pelajaran!" + e.getMessage());
        }
        return daftar;
    }
         
    public boolean jamKeSudahAda() {
        String sql = "SELECT COUNT(*) FROM jam_pelajaran "
                + "WHERE jam_ke = ? AND id_jam <> ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, jamKe);
            ps.setString(2, idJam == null ? "" : idJam);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Gagal cek jam ke: " + e.getMessage());
        }
        return false;
    }
}


    

