/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import config.koneksi;
import java.util.UUID;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

/**
 *
 * @author Acer
 */
public class modelPengguna {

    private String idPengguna, username, namaPengguna, password, role, email, statusAktif;

    public modelPengguna() {
    }

    public modelPengguna(String idPengguna, String username, String namaPengguna, String password, String role, String email, String statusAktif) {
        this.idPengguna = idPengguna;
        this.username = username;
        this.namaPengguna = namaPengguna;
        this.password = password;
        this.role = role;
        this.email = email;
        this.statusAktif = statusAktif;
    }

    public String getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna() {
        this.idPengguna = UUID.randomUUID().toString();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNamaPengguna() {
        return namaPengguna;
    }

    public void setNamaPengguna(String namaPengguna) {
        this.namaPengguna = namaPengguna;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getStatusAktif() {
        return statusAktif;
    }

    public void setStatusAktif(String statusAktif) {
        this.statusAktif = statusAktif;
    }

    //method tambah pengguna biasa
    public boolean tambah() {
        try (Connection conn = koneksi.getConnection()) {
            return tambah(conn);
        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "Error" + e.getMessage());
            return false;
        }
    }

    //method tambah pengguna yang digunakan bareng dengan menambah data guru dan siswa
    public boolean tambah(Connection conn) throws SQLException {
        String sql = "INSERT INTO pengguna "
                + "(id_pengguna, username,nama_pengguna, password, role, email, status_aktif)"
                + "VALUES (?,?,?, MD5(?),?,?,?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPengguna);
            ps.setString(2, username);
            ps.setString(3, namaPengguna);
            ps.setString(4, password);
            ps.setString(5, role);
            ps.setString(6, email);
            ps.setString(7, statusAktif);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "Error" + e.getMessage());
            return false;
        }
    }

    //method untuk membuat akun
    public static modelPengguna buatAkun(String username, String nama, String password,
            String role, String email, String statusAktif) {

        modelPengguna p = new modelPengguna();
        p.setIdPengguna();
        p.setUsername(username);
        p.setNamaPengguna(nama);
        p.setPassword(password);
        p.setRole(role);
        p.setEmail(email);
        p.setStatusAktif(statusAktif);

        return p;
    }

    public boolean ubah() {
        String sql;
        if (password == null || password.isEmpty()) {   // jika password kosong
            sql = "UPDATE pengguna SET "
                    + "username = ?, nama_pengguna = ?, role = ?, email = ?, status_aktif = ? "
                    + "WHERE id_pengguna = ?";
        } else {
            sql = "UPDATE pengguna SET " // jika password sudah terisi
                    + "username = ?, nama_pengguna = ?, password = md5(?), role = ?, email = ?, status_aktif = ? "
                    + "WHERE id_pengguna = ?";
        }

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, namaPengguna);

            if (password == null || password.isEmpty()) {   // SUDAH DIPERBAIKI (== dan &&)
                ps.setString(3, role);
                ps.setString(4, email);
                ps.setString(5, statusAktif);
                ps.setString(6, idPengguna);
            } else {    // jika password terisi
                ps.setString(3, password);
                ps.setString(4, role);
                ps.setString(5, email);
                ps.setString(6, statusAktif);
                ps.setString(7, idPengguna);
            }

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Gagal: " + e.getMessage());
            return false;
        }
    }

    public boolean hapus() {
        String sql = "DELETE FROM pengguna WHERE id_pengguna = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idPengguna);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal hapus pengguna: " + e.getMessage());
            return false;
        }
    }

    // Dipanggil dari hapusGuru() dan hapusSiswa(), ikut transaction pemanggil.
    // role: "G" untuk guru, "S" untuk siswa
    public static boolean hapus(Connection conn, String idPengguna, String role) throws SQLException {
        if (idPengguna == null) {
            return false;   // guru/siswa tanpa akun, tidak ada yang dihapus
        }
        String sql = "DELETE FROM pengguna WHERE id_pengguna = ? AND role = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPengguna);
            ps.setString(2, role);
            return ps.executeUpdate() > 0;
        }
    }

    public List<modelPengguna> tampilSemua() {
        List<modelPengguna> daftar = new ArrayList<>();

        String sql = "SELECT * FROM pengguna ORDER BY nama_pengguna ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelPengguna pengguna = new modelPengguna(
                        rs.getString("id_pengguna"),
                        rs.getString("username"),
                        rs.getString("nama_pengguna"),
                        rs.getString("password"),
                        rs.getString("role"),
                        rs.getString("email"),
                        rs.getString("status_aktif")
                );

                daftar.add(pengguna);
            }

        } catch (SQLException e) {
            System.out.println("Gagal menampilkan pengguna: " + e.getMessage());
        }
        return daftar;
    }

    public boolean login() {
        String sql = "SELECT p.*, "
                + "g.id_guru, s.id_siswa, s.id_kelas, "
                + "CASE "
                + "  WHEN p.role = 'G' THEN COALESCE(NULLIF(g.foto_guru, 'default.jpg'), '') "
                + "  WHEN p.role = 'S' THEN COALESCE(NULLIF(s.foto_siswa, 'default.jpg'), '') "
                + "  ELSE '' "
                + "END AS foto_profil "
                + "FROM pengguna p "
                + "LEFT JOIN guru g ON p.id_pengguna = g.id_pengguna "
                + "LEFT JOIN siswa s ON p.id_pengguna = s.id_pengguna "
                + "WHERE p.username = ? AND p.password = md5(?)";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Session.idPengguna = rs.getString("id_pengguna");
                Session.username = rs.getString("username");
                Session.namaPengguna = rs.getString("nama_pengguna");
                Session.password = rs.getString("password");
                Session.role = rs.getString("role");
                Session.email = rs.getString("email");
                Session.statusAktif = rs.getString("status_aktif");
                Session.fotoProfil = rs.getString("foto_profil");
                Session.idGuru = rs.getString("id_guru");
                Session.idSiswa = rs.getString("id_siswa");
                Session.idKelas = rs.getString("id_kelas");
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Gagal login: " + e.getMessage());
        }
        return false;
    }

    public void logout() {
        Session.idPengguna = null;
        Session.username = null;
        Session.namaPengguna = null;
        Session.password = null;
        Session.role = null;
        Session.email = null;
        Session.statusAktif = null;
        Session.fotoProfil = null;
        Session.idGuru = null;
        Session.idSiswa = null;
        Session.idKelas = null;
    }
    
    public List<modelPengguna> tampilFilter(String kata, String role, String status) {
        List<modelPengguna> daftar = new ArrayList<>();

        StringBuilder sql = new StringBuilder("SELECT * FROM pengguna WHERE 1=1");
        List<String> param = new ArrayList<>();

        if (kata != null && !kata.trim().isEmpty()) {
            String keyword = kata.trim();
            if (keyword.length() < 3) {
                sql.append(" AND nama_pengguna LIKE ?");
                param.add(keyword + "%");
            } else {
                sql.append(" AND MATCH(nama_pengguna) AGAINST(?)");
                param.add(keyword);
            }
        }
        if (role != null) {
            sql.append(" AND role = ?");
            param.add(role);
        }
        if (status != null) {
            sql.append(" AND status_aktif = ?");
            param.add(status);
        }
        sql.append(" ORDER BY nama_pengguna ASC");

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < param.size(); i++) {
                ps.setString(i + 1, param.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelPengguna pengguna = new modelPengguna(
                            rs.getString("id_pengguna"),
                            rs.getString("username"),
                            rs.getString("nama_pengguna"),
                            rs.getString("password"),
                            rs.getString("role"),
                            rs.getString("email"),
                            rs.getString("status_aktif")
                    );
                    daftar.add(pengguna);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan data pengguna! " + e.getMessage());
        }
        return daftar;
    }

    // Cek kecocokan password lama dengan MD5 di database
    public boolean cekPasswordLama(String idPengguna, String passwordLama) {
        String sql = "SELECT id_pengguna FROM pengguna WHERE id_pengguna = ? AND password = MD5(?)";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPengguna);
            ps.setString(2, passwordLama);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Gagal cek password lama: " + e.getMessage());
            return false;
        }
    }

    // Update password baru ke database
    public boolean ubahPassword(String idPengguna, String passwordBaru) {
        String sql = "UPDATE pengguna SET password = MD5(?) WHERE id_pengguna = ?";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passwordBaru);
            ps.setString(2, idPengguna);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal ubah password: " + e.getMessage());
            return false;
        }
    }
    
    public boolean cekUsernameAda(String username) {
        String sql = "SELECT id_pengguna FROM pengguna WHERE username = ?";
        try (java.sql.Connection conn = koneksi.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean resetPasswordByUsername(String username, String passwordBaru) {
        String sql = "UPDATE pengguna SET password = MD5(?) WHERE username = ?";
        try (java.sql.Connection conn = koneksi.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            // Catatan: kalau ubahPassword() kamu pakai hash (MD5/BCrypt/SHA), pakai cara hash yang sama di sini
            ps.setString(1, passwordBaru);
            ps.setString(2, username);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}
