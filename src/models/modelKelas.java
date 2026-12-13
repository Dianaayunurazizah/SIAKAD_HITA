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
public class modelKelas {

    private String idKelas;
    private int tingkat;
    private String namaKelas;

    public modelKelas() {
    }

    public modelKelas(String idKelas, int tingkat, String namaKelas) {
        this.idKelas = idKelas;
        this.tingkat = tingkat;
        this.namaKelas = namaKelas;
    }

    //GETTER & SETTER
    public String getIdKelas() {
        return idKelas;
    }

    public void setIdKelas() {
        this.idKelas = UUID.randomUUID().toString();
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

    public int getTingkat() {
        return tingkat;
    }

    public void setTingkat(int tingkat) {
        this.tingkat = tingkat;
    }

    //konversi angka ke romawi 
    private static final String[] ROMAWI = {"",
        "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII"
    };

    public static String toRomawi(int n) {
        return (n >= 1 && n <= 12) ? ROMAWI[n] : String.valueOf(n);
    }

    public static int fromRomawi(String s) {
        for (int i = 1; i <= 12; i++) {
            if (ROMAWI[i].equalsIgnoreCase(s.trim())) {
                return i;
            }
        }
        return 0;
    }

    //CREATE
    public boolean tambah() {
        String sql = "INSERT INTO kelas "
                + "(id_kelas, tingkat, nama_kelas) "
                + "VALUES (?,?,?)";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idKelas);
            ps.setInt(2, tingkat);
            ps.setString(3, namaKelas);

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Gagal menambah kelas: " + e.getMessage());
            return false;
        }
    }

    //UPDATE
    public boolean ubah() {
        String sql = "UPDATE kelas SET "
                + "tingkat = ?, nama_kelas = ? "
                + "WHERE id_kelas = ?";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, tingkat);
            ps.setString(2, namaKelas);
            ps.setString(3, idKelas);

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Gagal mengubah kelas: " + e.getMessage());
            return false;
        }
    }

    //DELETE
    public boolean hapus() {
        String sql = "DELETE FROM kelas WHERE id_kelas = ?";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idKelas);

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Gagal menghapus kelas: " + e.getMessage());
            return false;
        }
    }

    //READ 
    public List<modelKelas> tampilSemua() {
        List<modelKelas> daftar = new ArrayList<>();

        String sql = "SELECT * FROM kelas ORDER BY tingkat ASC, nama_kelas ASC";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                modelKelas kelas = new modelKelas(
                        rs.getString("id_kelas"),
                        rs.getInt("tingkat"),
                        rs.getString("nama_kelas")
                );
                daftar.add(kelas);
            }
        } catch (Exception e) {
            System.out.println("Gagal menampilkan kelas: " + e.getMessage());
        }
        return daftar;
    }

    // Mengambil daftar kelas dari database
    private String label;

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public List<modelKelas> getDaftarKelasLengkap() {
        List<modelKelas> daftar = new ArrayList<>();
        String sql = "SELECT id_kelas, CONCAT(tingkat, nama_kelas) AS label "
                + "FROM kelas ORDER BY tingkat ASC, nama_kelas ASC";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modelKelas k = new modelKelas();
                k.setIdKelas(rs.getString("id_kelas"));
                k.setLabel(rs.getString("label"));
                daftar.add(k);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return daftar;
    }
    
    //gunakan index reguler (biasa) dengan query 
    //ALTER TABLE kelas ADD INDEX nama_kelas(nama_kelas);
        public List<modelKelas> tampilFilter(String kata) {
        List<modelKelas> daftar = new ArrayList<>();

        StringBuilder sql = new StringBuilder("SELECT * FROM kelas WHERE 1=1");
        List<String> param = new ArrayList<>();

        if (kata != null && !kata.trim().isEmpty()) {
            String keyword = kata.trim();
            if (keyword.length() < 3) {
                sql.append(" AND nama_kelas LIKE ?");
                param.add(keyword + "%");
            }    
        }
        sql.append(" ORDER BY tingkat ASC, nama_kelas ASC");

        try (Connection conn = koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {
        for (int i = 0; i < param.size(); i++) {
                ps.setString(i + 1, param.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelKelas kelas = new modelKelas(
                            rs.getString("id_kelas"),
                            rs.getInt("tingkat"),
                            rs.getString("nama_kelas")
                    );
                    daftar.add(kelas);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan data kelas! " + e.getMessage());
        }
        return daftar;
    }
}
