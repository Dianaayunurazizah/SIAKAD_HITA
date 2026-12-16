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
 * @author Eka Melawan Error
 */
public class modelMapel {
    private String idMapel, namaMapel, statusMapel;

    public modelMapel(String idMapel, String namaMapel, String statusMapel) {
        this.idMapel = idMapel;
        this.namaMapel = namaMapel;
        this.statusMapel = statusMapel;
    }

    public modelMapel() {
    }

    public String getIdMapel() {
        return idMapel;
    }

    public void setIdMapel() {
        this.idMapel = this.idMapel = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    public String getNamaMapel() {
        return namaMapel;
    }

    public void setNamaMapel(String namaMapel) {
        this.namaMapel = namaMapel;
    }

    public String getStatusMapel() {
        return statusMapel;
    }

    public void setStatusMapel(String statusMapel) {
        this.statusMapel = statusMapel;
    }
    public boolean tambah(){
        String sql = "INSERT INTO mapel (id_mapel, nama_mapel, status_mapel) VALUES (?,?,?)";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, idMapel);
            ps.setString(2, namaMapel);
            ps.setString(3, statusMapel);
           
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Menambahkan Data!"+e.getMessage());
        }
        return false;
    }
    
    
       public boolean ubah(){
        String sql = "UPDATE mapel SET nama_mapel= ?, status_mapel= ? "
        +"WHERE id_mapel= ?";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
           
            ps.setString(1, namaMapel);
            ps.setString(2, statusMapel);
            ps.setString(3, idMapel);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Mengubah Data!"+e.getMessage());
        }
        return false;
    }
       
         public boolean hapus(){
        String sql = "DELETE FROM mapel WHERE id_mapel = ?  ";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, idMapel);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Menghapus Data!"+e.getMessage());
        }
        return false;
    }
    
         public List<modelMapel> tampilSemua(){
             List< modelMapel> daftar = new ArrayList<>();
             
             String sql = "SELECT * FROM mapel ORDER BY nama_mapel ASC";
             
             try {
                 Connection conn = koneksi.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery();
                 
                 while (rs.next()) {
                     modelMapel mapel = new modelMapel(
                             rs.getString("id_mapel"),
                             rs.getString("nama_mapel"),
                             rs.getString("status_mapel")
                     );
                     daftar.add(mapel);
                 }
             } catch (SQLException e) {
                 System.out.println("Gagal menampilkan mapel!"+e.getMessage());
             }
             return daftar;
         }
         
    public boolean namaSudahAda() {
        String sql = "SELECT COUNT(*) FROM mapel "
                + "WHERE nama_mapel = ? AND id_mapel <> ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, namaMapel);
            ps.setString(2, idMapel == null ? "" : idMapel);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.out.println("Gagal cek nama mapel: " + e.getMessage());
        }
        return false;
    }         
    
    //gunakan index reguler (biasa) dengan query 
    //ALTER TABLE mapel ADD INDEX nama_mapel(nama_mapel);
        public List<modelMapel> tampilFilter(String kata, String status) {
        List<modelMapel> daftar = new ArrayList<>();

        StringBuilder sql = new StringBuilder("SELECT * FROM mapel WHERE 1=1");
        List<String> param = new ArrayList<>();

        if (kata != null && !kata.trim().isEmpty()) {
                sql.append(" AND nama_mapel LIKE ?");
                param.add(kata.trim() + "%");
             
        }
        if (status != null) {
            sql.append(" AND status_mapel = ?");
            param.add(status);
        }
        sql.append(" ORDER BY nama_mapel ASC");

        try (Connection conn = koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {
        for (int i = 0; i < param.size(); i++) {
                ps.setString(i + 1, param.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelMapel mapel = new modelMapel(
                            rs.getString("id_mapel"),
                            rs.getString("nama_mapel"),
                            rs.getString("status_mapel")
                    );
                    daftar.add(mapel);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan data mapel! " + e.getMessage());
        }
        return daftar;
    }    
    
}



