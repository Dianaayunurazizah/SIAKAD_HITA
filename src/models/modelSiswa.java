/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import config.koneksi;
import helper.foto;
import helper.generateQR;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import javax.swing.JOptionPane;

/**
 *
 * @author Acer
 */
public class modelSiswa extends modelOrang {

    private String idSiswa, nisn, qrCode, statusSiswa, idKelas, idTahun;
    private String kelas, username;

    public modelSiswa() {
        super();
    }

    public modelSiswa(String idSiswa, String nisn, String namaSiswa, String jenisKelamin,
            String tempatLahir, String alamat, String noTelepon, String fotoSiswa,
            String qrCode, String statusSiswa, String idKelas, String idPengguna, Date tanggalLahir) {
        super(namaSiswa, jenisKelamin, tempatLahir, tanggalLahir, alamat, noTelepon, fotoSiswa, idPengguna);
        this.idSiswa = idSiswa;
        this.nisn = nisn;
        this.qrCode = qrCode;
        this.statusSiswa = statusSiswa;
        this.idKelas = idKelas;
    }

    @Override
    public String getIdentitasUtama() {
        return nisn;
    }

    // Setter & Getter khusus siswa
    public void setIdSiswa() {
        this.idSiswa = UUID.randomUUID().toString();
    }

    public void setNisn(String nisn) {
        this.nisn = nisn;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public void setStatusSiswa(String statusSiswa) {
        this.statusSiswa = statusSiswa;
    }

    public void setIdKelas(String idKelas) {
        this.idKelas = idKelas;
    }

    public void setIdTahun(String idTahun) {
        this.idTahun = idTahun;
    }

    public void setKelas(String kelas) {
        this.kelas = kelas;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getIdSiswa() {
        return idSiswa;
    }

    public String getNisn() {
        return nisn;
    }

    public String getQrCode() {
        return qrCode;
    }

    public String getStatusSiswa() {
        return statusSiswa;
    }

    public String getIdKelas() {
        return idKelas;
    }

    public String getIdTahun() {
        return idTahun;
    }

    public String getKelas() {
        return kelas;
    }

    public String getUsername() {
        return username;
    }

    // Alias ke field warisan modelOrang agar panel/popup lama tetap berjalan tanpa diubah
    public void setNamaSiswa(String namaSiswa) {
        this.nama = namaSiswa;
    }

    public String getNamaSiswa() {
        return this.nama;
    }

    public void setFotoSiswa(String fotoSiswa) {
        this.foto = fotoSiswa;
    }

    public String getFotoSiswa() {
        return this.foto;
    }

    public boolean tambahSiswa() {
        String sqlSiswa = "INSERT INTO siswa "
                + "(id_siswa, nisn, nama_siswa, jenis_kelamin, tempat_lahir, "
                + "tgl_lahir, alamat, no_telepon, foto_siswa, qr, status_siswa, "
                + "id_kelas, id_pengguna) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        String fileQR = null;

        try {
            conn = koneksi.getConnection();
            conn.setAutoCommit(false);

            boolean buatAkun = "A".equals(opsiAkun) || "N".equals(opsiAkun);

            if (buatAkun) {
                modelPengguna pengguna = modelPengguna.buatAkun(
                        nisn, nama,
                        new SimpleDateFormat("ddMMyyyy").format(tanggalLahir),
                        "S", email, opsiAkun.toLowerCase());

                pengguna.tambah(conn);
                this.idPengguna = pengguna.getIdPengguna();
            } else {
                this.idPengguna = null;
            }

            fileQR = generateQR.buat(idSiswa);
            this.qrCode = fileQR;

            try (PreparedStatement ps = conn.prepareStatement(sqlSiswa)) {
                ps.setString(1, idSiswa);
                ps.setString(2, nisn);
                ps.setString(3, nama);
                ps.setString(4, jenisKelamin);
                ps.setString(5, tempatLahir);
                ps.setDate(6, new java.sql.Date(tanggalLahir.getTime()));
                ps.setString(7, alamat);
                ps.setString(8, noTelepon);
                ps.setString(9, foto);
                ps.setString(10, qrCode);
                ps.setString(11, statusSiswa);
                ps.setString(12, idKelas);
                ps.setString(13, idPengguna);
                ps.executeUpdate();
            }

            modelRiwayatKelas riwayat = new modelRiwayatKelas();
            riwayat.setIdRiwayat();
            riwayat.setIdSiswa(idSiswa);
            riwayat.setIdKelas(idKelas);
            riwayat.setIdTahun(modelTahunAjaran.tahunAktif(conn));
            riwayat.tambah(conn);

            conn.commit();
            return true;

        } catch (Exception e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            generateQR.hapus(fileQR);
            this.qrCode = null;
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

    public boolean ubahSiswa() {
        String sqlSiswa = "UPDATE siswa SET "
                + "nisn = ?, nama_siswa = ?, jenis_kelamin = ?, tempat_lahir = ?, tgl_lahir = ?, "
                + "alamat = ?, no_telepon = ?, foto_siswa = ?, status_siswa = ?, id_kelas = ?, id_pengguna = ? "
                + "WHERE id_siswa = ?";

        String sqlEmail = "UPDATE pengguna SET email = ? WHERE id_pengguna = ?";

        Connection conn = null;

        try {
            conn = koneksi.getConnection();
            conn.setAutoCommit(false);

            String kelasLama = null;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT id_kelas FROM siswa WHERE id_siswa = ?")) {
                ps.setString(1, idSiswa);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        kelasLama = rs.getString("id_kelas");
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlSiswa)) {
                ps.setString(1, nisn);
                ps.setString(2, nama);
                ps.setString(3, jenisKelamin);
                ps.setString(4, tempatLahir);
                ps.setDate(5, new java.sql.Date(tanggalLahir.getTime()));
                ps.setString(6, alamat);
                ps.setString(7, noTelepon);
                ps.setString(8, foto);
                ps.setString(9, statusSiswa);
                ps.setString(10, idKelas);
                ps.setString(11, idPengguna);
                ps.setString(12, idSiswa);

                ps.executeUpdate();
            }

            if (idPengguna != null) {
                try (PreparedStatement ps = conn.prepareStatement(sqlEmail)) {
                    ps.setString(1, email);
                    ps.setString(2, idPengguna);

                    ps.executeUpdate();
                }
            }

            if (!Objects.equals(kelasLama, idKelas)) {
                modelRiwayatKelas riwayat = new modelRiwayatKelas();
                riwayat.setIdRiwayat();
                riwayat.setIdSiswa(idSiswa);
                riwayat.setIdKelas(idKelas);
                riwayat.setIdTahun(modelTahunAjaran.tahunAktif(conn));
                riwayat.tambah(conn);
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

    public boolean hapusSiswa() {
        Connection conn = null;
        String pathFoto = null, pathQr = null, idPenggunaDb = null;

        try {
            conn = koneksi.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT foto_siswa, qr, id_pengguna FROM siswa WHERE id_siswa = ?")) {
                ps.setString(1, idSiswa);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Data siswa tidak ditemukan");
                    }
                    pathFoto = rs.getString("foto_siswa");
                    pathQr = rs.getString("qr");
                    idPenggunaDb = rs.getString("id_pengguna");
                }
            }

            modelRiwayatKelas.hapusBySiswa(conn, idSiswa);

            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM siswa WHERE id_siswa = ?")) {
                ps.setString(1, idSiswa);
                ps.executeUpdate();
            }

            modelPengguna.hapus(conn, idPenggunaDb, "S");

            conn.commit();

            if (pathFoto != null && !pathFoto.endsWith("default.jpg")) {
                helper.foto.hapus(pathFoto);
            }
            helper.foto.hapus(pathQr);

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
                    "Siswa ini sudah dipakai di data lain, jadi tidak bisa dihapus.\n"
                    + "Ubah statusnya menjadi Lulus, Pindah, atau Keluar saja.");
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
            JOptionPane.showMessageDialog(null, "Gagal menghapus siswa: " + e.getMessage());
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

    public List<modelSiswa> tampil() {
        return tampil("Semua Kelas", "Aktif", "");
    }

    public List<modelSiswa> tampil(String kelas, String status) {
        return tampil(kelas, status, "");
    }

    public List<modelSiswa> tampil(String kelas, String status, String cari) {
        List<modelSiswa> daftar = new ArrayList<>();

        String kode = kodeStatus(status);
        boolean semuaKelas = (kelas == null
                || kelas.trim().isEmpty()
                || kelas.equalsIgnoreCase("Semua Kelas"));
        boolean adaCari = cari != null && !cari.trim().isEmpty();

        StringBuilder sql = new StringBuilder(
                "SELECT s.id_siswa, s.nisn, s.nama_siswa, s.jenis_kelamin, s.tempat_lahir, s.tgl_lahir, "
                + "s.alamat, s.no_telepon, s.foto_siswa, s.qr, s.status_siswa, s.id_kelas, "
                + "k.tingkat, k.nama_kelas, CONCAT(k.tingkat, k.nama_kelas) AS kelas, "
                + "s.id_pengguna, p.username, p.email "
                + "FROM siswa s "
                + "LEFT JOIN kelas k ON s.id_kelas = k.id_kelas "
                + "LEFT JOIN pengguna p ON s.id_pengguna = p.id_pengguna "
                + "WHERE 1=1");

        if (kode != null) {
            sql.append(" AND s.status_siswa = ?");
        }
        if (!semuaKelas) {
            sql.append(" AND CONCAT(k.tingkat, k.nama_kelas) = ?");
        }
        if (adaCari) {
            sql.append(" AND (MATCH(s.nama_siswa) AGAINST (? IN BOOLEAN MODE) "
                    + "OR s.nama_siswa LIKE ? OR s.nisn LIKE ?)");
        }
        sql.append(" ORDER BY k.tingkat ASC, k.nama_kelas ASC, s.nama_siswa ASC");

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int i = 1;
            if (kode != null) {
                ps.setString(i++, kode);
            }
            if (!semuaKelas) {
                ps.setString(i++, kelas.trim());
            }
            if (adaCari) {
                String keyword = cari.trim();
                String bersih = keyword.replaceAll("[^a-zA-Z0-9\\s]", " ").trim();
                StringBuilder matchParam = new StringBuilder();
                for (String token : bersih.split("\\s+")) {
                    if (!token.isEmpty()) {
                        matchParam.append(token).append("* ");
                    }
                }
                ps.setString(i++, matchParam.toString().trim());
                ps.setString(i++, "%" + keyword + "%");
                ps.setString(i++, "%" + keyword + "%");
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelSiswa siswa = new modelSiswa(
                            rs.getString("id_siswa"),
                            rs.getString("nisn"),
                            rs.getString("nama_siswa"),
                            rs.getString("jenis_kelamin"),
                            rs.getString("tempat_lahir"),
                            rs.getString("alamat"),
                            rs.getString("no_telepon"),
                            rs.getString("foto_siswa"),
                            rs.getString("qr"),
                            rs.getString("status_siswa"),
                            rs.getString("id_kelas"),
                            rs.getString("id_pengguna"),
                            rs.getDate("tgl_lahir")
                    );
                    siswa.setKelas(rs.getString("kelas"));
                    siswa.setUsername(rs.getString("username"));
                    siswa.setEmail(rs.getString("email"));
                    daftar.add(siswa);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan siswa: " + e.getMessage());
        }
        return daftar;
    }

    private String kodeStatus(String status) {
        if (status == null) {
            return "A";
        }
        switch (status.trim()) {
            case "Semua":
                return null;
            case "Aktif":
                return "A";
            case "Lulus":
                return "L";
            case "Pindah":
                return "P";
            case "Keluar":
                return "K";
            default:
                return "A";
        }
    }
}
