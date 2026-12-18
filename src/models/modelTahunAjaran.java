/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 *
 * @author Acer
 */
public class modelTahunAjaran {

    private String idTahun, namaTahun, semester, status;

    public modelTahunAjaran() {
    }

    public modelTahunAjaran(String idTahun, String namaTahun, String semester, String status) {
        this.idTahun = idTahun;
        this.namaTahun = namaTahun;
        this.semester = semester;
        this.status = status;
    }

    public void setIdTahun() {
        this.idTahun = UUID.randomUUID().toString();
    }

    public void setNamaTahun(String namaTahun) {
        this.namaTahun = namaTahun;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getIdTahun() {
        return idTahun;
    }

    public String getNamaTahun() {
        return namaTahun;
    }

    public String getSemester() {
        return semester;
    }

    public String getStatus() {
        return status;
    }

    // helper: nonaktifkan semua selain id tertentu (id null = nonaktifkan semua)
    private void nonaktifkanLain(Connection conn, String kecualiId) throws SQLException {
        String sql = "UPDATE tahun_ajaran SET status = 'N' WHERE status = 'A' AND id_tahun <> ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kecualiId == null ? "" : kecualiId);
            ps.executeUpdate();
        }
    }

    public boolean tambah() {
        String sql = "INSERT INTO tahun_ajaran (id_tahun, nama_tahun, semester, status) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = koneksi.getConnection();
            conn.setAutoCommit(false);

            if ("A".equals(status)) {
                nonaktifkanLain(conn, idTahun);
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idTahun);
                ps.setString(2, namaTahun);
                ps.setString(3, semester);
                ps.setString(4, status);
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (Exception e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ignored) {
            }
            System.out.println("error " + e.getMessage());
            return false;
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException ignored) {
            }
        }
    }

    public boolean ubah() {
        String sql = "UPDATE tahun_ajaran SET nama_tahun = ?, semester = ?, status = ? WHERE id_tahun = ?";
        Connection conn = null;
        try {
            conn = koneksi.getConnection();
            conn.setAutoCommit(false);

            if ("A".equals(status)) {
                nonaktifkanLain(conn, idTahun);
            }

            boolean ok;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, namaTahun);
                ps.setString(2, semester);
                ps.setString(3, status);
                ps.setString(4, idTahun);
                ok = ps.executeUpdate() > 0;
            }

            if (ok) {
                conn.commit();
            } else {
                conn.rollback();
            }
            return ok;
        } catch (Exception e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ignored) {
            }
            return false;
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException ignored) {
            }
        }
    }

    public boolean hapus() {
        // tahun ajaran aktif tidak boleh dihapus
        String cek = "SELECT status FROM tahun_ajaran WHERE id_tahun = ?";
        String sql = "DELETE FROM tahun_ajaran WHERE id_tahun = ?";
        try {
            Connection conn = koneksi.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(cek)) {
                ps.setString(1, idTahun);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && "A".equals(rs.getString("status"))) {
                        return false;
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idTahun);
                return ps.executeUpdate() > 0;
            }
        } catch (Exception e) {
            return false;
        }
    }

        public List<modelTahunAjaran> tampilsemua() {
        return tampilsemua("");
    }

    public List<modelTahunAjaran> tampilsemua(String cari) {
        List<modelTahunAjaran> daftar = new ArrayList<>();

        boolean adaCari = cari != null && !cari.trim().isEmpty();
        String sql = "SELECT * FROM tahun_ajaran"
                + (adaCari ? " WHERE nama_tahun LIKE ?" : "")
                + " ORDER BY nama_tahun DESC";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (adaCari) {
                // pakai % di depan belakang biar ketik "2027" tetap nemu "2026/2027"
                ps.setString(1, "%" + cari.trim() + "%");
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new modelTahunAjaran(
                            rs.getString("id_tahun"),
                            rs.getString("nama_tahun"),
                            rs.getString("semester"),
                            rs.getString("status")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan tahun ajaran: " + e.getMessage());
        }

        return daftar;
    }
    
    public List<modelTahunAjaran> tampilFilter(String semester, String status) {
        List<modelTahunAjaran> daftar = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM tahun_ajaran WHERE 1=1");
        List<String> param = new ArrayList<>();

        if (semester != null && !semester.equals("Semua") && !semester.equals("null")) {
            sql.append(" AND semester = ?");
            param.add(semester.equalsIgnoreCase("Ganjil") ? "Ga" : "Ge");
        }

        if (status != null && !status.equals("Semua") && !status.equals("null")) {
            sql.append(" AND status = ?");
            param.add(status.equalsIgnoreCase("Aktif") ? "A" : "N");
        }

        sql.append(" ORDER BY nama_tahun DESC");

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < param.size(); i++) {
                ps.setString(i + 1, param.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new modelTahunAjaran(
                            rs.getString("id_tahun"),
                            rs.getString("nama_tahun"),
                            rs.getString("semester"),
                            rs.getString("status")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Gagal memfilter tahun ajaran: " + e.getMessage());
        }

        return daftar;
    }

    public static String tahunAktif(Connection conn) throws SQLException {
        String sql = "SELECT id_tahun FROM tahun_ajaran WHERE status = 'A' LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getString("id_tahun");
            }
        }
        throw new SQLException("Tahun ajaran aktif belum diatur");
    }
}
