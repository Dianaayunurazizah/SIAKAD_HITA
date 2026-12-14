/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import config.koneksi;
import helper.foto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import javax.swing.JOptionPane;

/**
 *
 * @author Acer
 */
public class modelGuru {

    private String idGuru, nipNiy, namaGuru, jenisKelamin, tmptLahir,
            alamat, noTelepon, fotoGuru, ttdGuru, status, idPengguna;
    private Date tanggalLahir;

    public modelGuru() {
    }

    public modelGuru(String idGuru, String nipNiy, String namaGuru, String jenisKelamin,
            String tmptLahir, Date tanggalLahir, String alamat, String noTelepon, String fotoGuru,
            String ttdGuru, String status, String idPengguna) {
        this.idGuru = idGuru;
        this.nipNiy = nipNiy;
        this.namaGuru = namaGuru;
        this.jenisKelamin = jenisKelamin;
        this.tmptLahir = tmptLahir;
        this.alamat = alamat;
        this.noTelepon = noTelepon;
        this.fotoGuru = fotoGuru;
        this.ttdGuru = ttdGuru;
        this.status = status;
        this.idPengguna = idPengguna;
        this.tanggalLahir = tanggalLahir;
    }

    public void setIdGuru() {
        this.idGuru = UUID.randomUUID().toString();
    }

    public void setIdGuru(String idGuru) {
        this.idGuru = idGuru;
    }

    public void setNipNiy(String nipNiy) {
        this.nipNiy = nipNiy;
    }

    public void setNamaGuru(String namaGuru) {

        this.namaGuru = namaGuru;
    }

    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }

    public void setTmptLahir(String tmptLahir) {
        this.tmptLahir = tmptLahir;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public void setFotoGuru(String fotoGuru) {
        this.fotoGuru = fotoGuru;
    }

    public void setTtdGuru(String ttdGuru) {
        this.ttdGuru = ttdGuru;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setIdPengguna(String idPengguna) {
        this.idPengguna = idPengguna;
    }

    public void setTanggalLahir(Date tanggalLahir) {
        this.tanggalLahir = tanggalLahir;
    }

    public String getIdGuru() {
        return idGuru;
    }

    public String getNipNiy() {
        return nipNiy;
    }

    public String getNamaGuru() {
        return namaGuru;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public String getTmptLahir() {
        return tmptLahir;
    }

    public String getAlamat() {
        return alamat;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public String getFotoGuru() {
        return fotoGuru;
    }

    public String getTtdGuru() {
        return ttdGuru;
    }

    public String getStatus() {
        return status;
    }

    public String getIdPengguna() {

        return idPengguna;
    }

    public Date getTanggalLahir() {
        return tanggalLahir;
    }

    //variabel untuk menyimpan nilai status akun
    private String email;
    private String opsiAkun; //aktif, nonaktif, tidak dibuat

    public void setEmail(String email) {
        this.email = email;
    }

    public void setOpsiAkun(String opsiAkun) {
        this.opsiAkun = opsiAkun;
    }

    public String getEmail() {
        return email;
    }

    public String getOpsiAkun() {
        return opsiAkun;
    }

    public boolean tambahGuru() {
        String sqlGuru = "INSERT INTO guru "
                + "(id_guru, nip_niy, nama_guru, jenis_kelamin, tmpt_lahir, tgl_lahir, "
                + "alamat, no_telepon, foto_guru, ttd, status_guru, id_pengguna) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;

        try {
            conn = koneksi.getConnection();
            conn.setAutoCommit(false);

            boolean buatAkun = "A".equals(opsiAkun) || "N".equals(opsiAkun);

            if (buatAkun) {
                modelPengguna pengguna = modelPengguna.buatAkun(
                        nipNiy, namaGuru,
                        new SimpleDateFormat("ddMMyyyy").format(tanggalLahir), "G", email, opsiAkun.toLowerCase());

                pengguna.tambah(conn);
                this.idPengguna = pengguna.getIdPengguna();
            } else {
                this.idPengguna = null;
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlGuru)) {
                ps.setString(1, idGuru);
                ps.setString(2, nipNiy);
                ps.setString(3, namaGuru);
                ps.setString(4, jenisKelamin);
                ps.setString(5, tmptLahir);
                ps.setDate(6, new java.sql.Date(tanggalLahir.getTime()));
                ps.setString(7, alamat);
                ps.setString(8, noTelepon);
                ps.setString(9, fotoGuru);
                ps.setString(10, ttdGuru);
                ps.setString(11, status);
                ps.setString(12, idPengguna);
                ps.executeUpdate();
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public boolean ubahGuru() {
        String sqlGuru = "UPDATE guru SET "
                + "nip_niy = ?, nama_guru = ?, jenis_kelamin = ?, tmpt_lahir = ?, tgl_lahir = ?, "
                + "alamat = ?, no_telepon = ?, foto_guru = ?, ttd = ?, status_guru = ? "
                + "WHERE id_guru = ?";
        String sqlEmail = "UPDATE pengguna SET email = ? WHERE id_pengguna = ?";

        Connection conn = null;
        try {
            conn = koneksi.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlGuru)) {
                ps.setString(1, nipNiy);
                ps.setString(2, namaGuru);
                ps.setString(3, jenisKelamin);
                ps.setString(4, tmptLahir);
                ps.setDate(5, new java.sql.Date(tanggalLahir.getTime()));
                ps.setString(6, alamat);
                ps.setString(7, noTelepon);
                ps.setString(8, fotoGuru);
                ps.setString(9, ttdGuru);
                ps.setString(10, status);
                ps.setString(11, idGuru);
                ps.executeUpdate();
            }

            // email ada di tabel pengguna, hanya diubah kalau guru punya akun
            if (idPengguna != null) {
                try (PreparedStatement ps = conn.prepareStatement(sqlEmail)) {
                    ps.setString(1, email);
                    ps.setString(2, idPengguna);
                    ps.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // hapusAkun = true -> akun pengguna milik guru ini ikut dihapus
    public boolean hapusGuru() {
        Connection conn = null;
        String pathFoto = null, pathTtd = null, idPenggunaDb = null;

        try {
            conn = koneksi.getConnection();
            conn.setAutoCommit(false);

            // 0. Ambil path file dan id pengguna dari database
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT foto_guru, ttd, id_pengguna FROM guru WHERE id_guru = ?")) {
                ps.setString(1, idGuru);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Data guru tidak ditemukan");
                    }
                    pathFoto = rs.getString("foto_guru");
                    pathTtd = rs.getString("ttd");
                    idPenggunaDb = rs.getString("id_pengguna");
                }
            }

            // 1. Guru dulu (guru merujuk ke pengguna)
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM guru WHERE id_guru = ?")) {
                ps.setString(1, idGuru);
                ps.executeUpdate();
            }

            // 2. Pengguna
            modelPengguna.hapus(conn, idPenggunaDb, "G");

            conn.commit();

            // 3. File dihapus setelah commit berhasil
            if (pathFoto != null && !pathFoto.endsWith("default.jpg")) {
                foto.hapus(pathFoto);
            }
            foto.hapus(pathTtd);

            return true;

        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            JOptionPane.showMessageDialog(null,
                    "Guru ini sudah dipakai di data lain, jadi tidak bisa dihapus.\n"
                    + "Ubah statusnya menjadi Nonaktif saja.");
            return false;
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Gagal menghapus guru: " + e.getMessage());
            return false;
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // CREATE VIEW v_guru AS
    // SELECT g.id_guru, g.nip_niy, g.nama_guru, g.jenis_kelamin, g.tmpt_lahir, g.tgl_lahir,
    //        g.alamat, g.no_telepon, g.foto_guru, g.ttd, g.status_guru, g.id_pengguna,
    //        p.nama_pengguna, p.email 
    // FROM guru g
    // LEFT JOIN pengguna p ON g.id_pengguna = p.id_pengguna;
    
    // Tanpa parameter: default hanya guru Aktif
    public List<modelGuru> tampil() {
        return tampil("Aktif");
    }

    // Parameter: "Aktif", "Nonaktif" (atau "Tidak Aktif"), "Cuti", "Semua"
    public List<modelGuru> tampil(String status) {
        List<modelGuru> daftar = new ArrayList<>();

        String kode = kodeStatus(status);   // null berarti Semua
        String sql = "SELECT * FROM v_guru"
                + (kode == null ? "" : " WHERE status_guru = ?")
                + " ORDER BY nama_guru ASC";

        try (
                Connection conn = koneksi.getConnection(); 
                PreparedStatement ps = conn.prepareStatement(sql)) {

            if (kode != null) {
                ps.setString(1, kode);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelGuru guru = new modelGuru(
                            rs.getString("id_guru"),
                            rs.getString("nip_niy"),
                            rs.getString("nama_guru"),
                            rs.getString("jenis_kelamin"),
                            rs.getString("tmpt_lahir"),
                            rs.getDate("tgl_lahir"),
                            rs.getString("alamat"),
                            rs.getString("no_telepon"),
                            rs.getString("foto_guru"),
                            rs.getString("ttd"),
                            rs.getString("status_guru"),
                            rs.getString("id_pengguna")
                    );
                    guru.setEmail(rs.getString("email"));
                    daftar.add(guru);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan guru: " + e.getMessage());
        }
        return daftar;
    }

    // Ubah teks pilihan menjadi kode database
    private String kodeStatus(String status) {
        if (status == null) {
            return "A";                 // tidak diisi = Aktif
        }
        switch (status.trim()) {
            case "Aktif":
                return "A";
            case "Nonaktif":
                return "N";
            case "Cuti":
                return "C";
            case "Semua":
                return null;   // tanpa filter
            default:
                return "A";    // teks tak dikenal (mis. " ") = Aktif
        }
    }
    
    public List<modelGuru> getDaftarGuru() {
        List<modelGuru> daftar = new ArrayList<>();
        String sql = "SELECT id_guru, nama_guru "
                + "FROM guru ORDER BY nama_guru ASC";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modelGuru g = new modelGuru();
                g.setIdGuru(rs.getString("id_guru"));
                g.setNamaGuru(rs.getString("nama_guru"));
                daftar.add(g);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return daftar;
    }
//
//ALTER TABLE guru 
//ADD FULLTEXT INDEX idx_ft_guru (nama_guru, nip_niy);
    public List<modelGuru> tampilFilter(String kata, String status) {
        List<modelGuru> daftar = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT g.*, p.email FROM guru g "
                + "LEFT JOIN pengguna p ON g.id_pengguna = p.id_pengguna "
                + "WHERE 1=1");
        List<String> param = new ArrayList<>();

        if (kata != null && !kata.trim().isEmpty()) {
            String keyword = kata.trim();
            if (keyword.length() < 3) {
                sql.append(" AND (g.nama_guru LIKE ? OR g.nip_niy LIKE ?)");
                param.add(keyword + "%");
                param.add(keyword + "%");
            } else {
                String clean = keyword.replaceAll("[+\\-><()~*\"@]+", " ").trim();
                if (!clean.isEmpty()) {
                    sql.append(" AND MATCH(g.nama_guru, g.nip_niy) AGAINST(? IN BOOLEAN MODE)");
                    param.add(clean.replaceAll("\\s+", "* ") + "*");
                }
            }
        }
        if (status != null) {
            sql.append(" AND g.status_guru = ?");
            param.add(status);
        }
        sql.append(" ORDER BY g.nama_guru ASC");

        try (Connection conn = koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < param.size(); i++) {
                ps.setString(i + 1, param.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelGuru guru = new modelGuru(
                            rs.getString("id_guru"),
                            rs.getString("nip_niy"),
                            rs.getString("nama_guru"),
                            rs.getString("jenis_kelamin"),
                            rs.getString("tmpt_lahir"),
                            rs.getDate("tgl_lahir"),
                            rs.getString("alamat"),
                            rs.getString("no_telepon"),
                            rs.getString("foto_guru"),
                            rs.getString("ttd"),
                            rs.getString("status_guru"),
                            rs.getString("id_pengguna")
                    );
                    guru.setEmail(rs.getString("email"));
                    daftar.add(guru);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan data guru! " + e.getMessage());
        }
        return daftar;
    }
}
