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
public class modelSiswa {

    private String idSiswa, nisn, namaSiswa, jenisKelamin, tempatLahir,
            alamat, noTelepon, fotoSiswa, qrCode, statusSiswa, idKelas,
            idPengguna, idTahun;
    private Date tanggalLahir;

    public modelSiswa() {
    }

    public modelSiswa(String idSiswa, String nisn, String namaSiswa, String jenisKelamin, String tempatLahir, String alamat, String noTelepon, String fotoSiswa, String qrCode, String statusSiswa, String idKelas, String idPengguna, Date tanggalLahir) {
        this.idSiswa = idSiswa;
        this.nisn = nisn;
        this.namaSiswa = namaSiswa;
        this.jenisKelamin = jenisKelamin;
        this.tempatLahir = tempatLahir;
        this.alamat = alamat;
        this.noTelepon = noTelepon;
        this.fotoSiswa = fotoSiswa;
        this.qrCode = qrCode;
        this.statusSiswa = statusSiswa;
        this.idKelas = idKelas;
        this.idPengguna = idPengguna;
        this.tanggalLahir = tanggalLahir;
    }

    public void setIdSiswa() {
        this.idSiswa = UUID.randomUUID().toString();
    }

    public void setNisn(String nisn) {
        this.nisn = nisn;
    }

    public void setNamaSiswa(String namaSiswa) {
        this.namaSiswa = namaSiswa;
    }

    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }

    public void setTempatLahir(String tempatLahir) {
        this.tempatLahir = tempatLahir;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public void setFotoSiswa(String fotoSiswa) {
        this.fotoSiswa = fotoSiswa;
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

    public void setIdPengguna(String idPengguna) {
        this.idPengguna = idPengguna;
    }

    public void setTanggalLahir(Date tanggalLahir) {
        this.tanggalLahir = tanggalLahir;
    }

    public void setIdTahun(String idTahun) {
        this.idTahun = idTahun;
    }

    public String getIdSiswa() {
        return idSiswa;
    }

    public String getNisn() {
        return nisn;
    }

    public String getNamaSiswa() {
        return namaSiswa;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public String getTempatLahir() {
        return tempatLahir;
    }

    public String getAlamat() {
        return alamat;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public String getFotoSiswa() {
        return fotoSiswa;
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

    public String getIdPengguna() {
        return idPengguna;
    }

    public Date getTanggalLahir() {
        return tanggalLahir;
    }

    public String getIdTahun() {
        return idTahun;
    }

    //variabel untuk menyimpan nilai status akun 
    private String email;
    private String opsiAkun;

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

    public boolean tambahSiswa() {
        String sqlSiswa = "INSERT INTO siswa "
                + "(id_siswa, nisn, nama_siswa, jenis_kelamin, tempat_lahir, "
                + "tgl_lahir, alamat, no_telepon, foto_siswa, qr, status_siswa, "
                + "id_kelas, id_pengguna) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";   // 13 tanda tanya

        Connection conn = null;
        String fileQR = null;

        try {
            conn = koneksi.getConnection();
            conn.setAutoCommit(false);

            // 1. PENGGUNA (opsional)
            boolean buatAkun = "A".equals(opsiAkun) || "N".equals(opsiAkun);

            if (buatAkun) {
                modelPengguna pengguna = modelPengguna.buatAkun(
                        nisn, namaSiswa,
                        new SimpleDateFormat("ddMMyyyy").format(tanggalLahir),
                        "S", email, opsiAkun.toLowerCase());

                pengguna.tambah(conn);
                this.idPengguna = pengguna.getIdPengguna();
            } else {
                this.idPengguna = null;
            }

            // 2. generate qr (jika gagal dirollback)
            fileQR = generateQR.buat(idSiswa);
            this.qrCode = fileQR;

            // 3. SISWA
            try (PreparedStatement ps = conn.prepareStatement(sqlSiswa)) {
                ps.setString(1, idSiswa);
                ps.setString(2, nisn);
                ps.setString(3, namaSiswa);
                ps.setString(4, jenisKelamin);
                ps.setString(5, tempatLahir);
                ps.setDate(6, new java.sql.Date(tanggalLahir.getTime()));
                ps.setString(7, alamat);
                ps.setString(8, noTelepon);
                ps.setString(9, fotoSiswa);
                ps.setString(10, qrCode);
                ps.setString(11, statusSiswa);
                ps.setString(12, idKelas);
                ps.setString(13, idPengguna);
                ps.executeUpdate();
            }

            // 4. RIWAYAT KELAS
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

            // ambil kelas lama sebelum di-update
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
                ps.setString(2, namaSiswa);
                ps.setString(3, jenisKelamin);
                ps.setString(4, tempatLahir);
                ps.setDate(5, new java.sql.Date(tanggalLahir.getTime()));
                ps.setString(6, alamat);
                ps.setString(7, noTelepon);
                ps.setString(8, fotoSiswa);
                ps.setString(9, statusSiswa);
                ps.setString(10, idKelas);
                ps.setString(11, idPengguna);
                ps.setString(12, idSiswa);

                ps.executeUpdate();
            }

            //email ada ditabel pengguna, hanya diubah kalau siswa punya akun
            if (idPengguna != null) {
                try (PreparedStatement ps = conn.prepareStatement(sqlEmail)) {
                    ps.setString(1, email);
                    ps.setString(2, idPengguna);

                    ps.executeUpdate();
                }
            }

            // 3. Kalau kelas berubah, tambah riwayat baru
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

            // 0. Ambil path file dan id pengguna dari database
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

            // 1. Riwayat kelas (merujuk ke siswa)
            modelRiwayatKelas.hapusBySiswa(conn, idSiswa);

            // 2. Siswa (merujuk ke pengguna)
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM siswa WHERE id_siswa = ?")) {
                ps.setString(1, idSiswa);
                ps.executeUpdate();
            }

            // 3. Pengguna
            modelPengguna.hapus(conn, idPenggunaDb, "S");

            conn.commit();

            // 4. File dihapus setelah commit berhasil
            if (pathFoto != null && !pathFoto.endsWith("default.jpg")) {
                foto.hapus(pathFoto);
            }
            foto.hapus(pathQr);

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

    // CREATE VIEW v_siswa AS
    // SELECT s.id_siswa, s.nisn, s.nama_siswa, s.jenis_kelamin, s.tempat_lahir, s.tgl_lahir
    //        s.alamat, s.no_telepon, s.foto_siswa, s.qr, s.status_siswa, s.id_kelas,
    //        k.tingkat, k.nama_kelas, CONCAT(k.tingkat, k.nama_kelas) AS kelas,
    //        s.id_pengguna, p.username, p.email
    // FROM siswa s
    // LEFT JOIN kelas k ON s.id_kelas = k.id_kelas
    // LEFT JOIN pengguna p ON s.id_pengguna = p.id_pengguna;
    private String kelas, username;

    public void setKelas(String kelas) {
        this.kelas = kelas;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getKelas() {
        return kelas;
    }

    public String getUsername() {
        return username;
    }

    // Tanpa parameter: semua kelas, hanya siswa Aktif
    public List<modelSiswa> tampil() {
        return tampil("Semua Kelas", "Aktif", "");
    }

    public List<modelSiswa> tampil(String kelas, String status) {
        return tampil(kelas, status, "");
    }

// kelas : "Semua Kelas" atau label kelas, misalnya "7A"
// status: "Aktif", "Lulus", "Pindah", "Keluar", atau "Semua"
// cari  : keyword nama siswa / NISN
    public List<modelSiswa> tampil(String kelas, String status, String cari) {
        List<modelSiswa> daftar = new ArrayList<>();

        String kode = kodeStatus(status);
        boolean semuaKelas = (kelas == null
                || kelas.trim().isEmpty()
                || kelas.equalsIgnoreCase("Semua Kelas"));
        boolean adaCari = cari != null && !cari.trim().isEmpty();

        // pakai tabel dasar (bukan v_siswa) supaya MATCH(nama_siswa) bisa pakai index fulltext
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
            // MATCH untuk fulltext nama, LIKE fallback untuk potongan nama & NISN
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
                // sanitasi karakter operator boolean mode, lalu tambah * tiap kata biar prefix match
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

    // Ubah teks pilihan menjadi kode database (A/L/P/K), null berarti Semua
    private String kodeStatus(String status) {
        if (status == null) {
            return "A";                 // tidak diisi = Aktif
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
                return "A";             // teks tak dikenal = Aktif
        }
    }
}
