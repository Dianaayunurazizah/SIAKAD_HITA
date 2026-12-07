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
public class modelSiswa {
    private String idSiswa, nisn, namaSiswa, jenisKelamin, tempatLahir,
            alamat, noTelepon, fotoSiswa, qrCode, statusSiswa, idKelas, idPengguna;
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
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        Connection conn = null;
        
        try {
            conn = koneksi.getConnection();
            conn.setAutoCommit(false);
            
            boolean buatAkun = "A".equals(opsiAkun)  || "N".equals(opsiAkun);
            
            if (buatAkun) {
                modelPengguna pengguna = modelPengguna.buatAkun(
                        nisn, namaSiswa, 
                        new SimpleDateFormat("ddMMyyyy").format(tanggalLahir), "S", email, opsiAkun.toLowerCase());
                
                pengguna.tambah(conn);
                this.idPengguna = pengguna.getIdPengguna();
            } else {
                this.idPengguna = null;
            }
            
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
                + "alamat = ?, no_telepon = ?, foto_siswa = ?, qr = ?, status_siswa = ?, id_kelas = ?, id_pengguna = ? "
                + "WHERE id_siswa = ?";
        
        String sqlEmail = "UPDATE pengguna SET email = ? WHERE id_pengguna = ?";
        
        Connection conn = null;
        
        try {
            conn = koneksi.getConnection();
            conn.setAutoCommit(false);
            
            try (PreparedStatement ps = conn.prepareStatement(sqlSiswa)) {
                ps.setString(1, nisn);
                ps.setString(2, namaSiswa);
                ps.setString(3, jenisKelamin);
                ps.setString(4, tempatLahir);
                ps.setDate(5, new java.sql.Date(tanggalLahir.getTime()));
                ps.setString(6, alamat);
                ps.setString(7, noTelepon);
                ps.setString(8, fotoSiswa);
                ps.setString(9, qrCode);
                ps.setString(10, statusSiswa);
                ps.setString(11, idKelas);
                ps.setString(12, idPengguna);
                ps.setString(13, idSiswa);
                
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
    
    // CREATE VIEW v_siswa AS
    // SELECT s.id_siswa, s.nisn, s.nama_siswa, s.jenis_kelamin, s.tempat_lahir, s.tgl_lahir,
    //        s.alamat, s.no_telepon, s.foto_siswa, s.qr, s.status_siswa, s.id_kelas,
    //        k.nama_kelas, s.id_pengguna, p.username, p.email 
    // FROM siswa s
    // LEFT JOIN kelas k ON s.id_kelas = k.id_kelas
    // LEFT JOIN pengguna p ON s.id_pengguna = p.id_pengguna;
    
    // Tanpa parameter: default hanya guru Aktif
    public List<modelGuru> tampil() {
        return tampil("Semua Kelas", "Aktif");
    }

    // Parameter: "Aktif", "Nonaktif" (atau "Tidak Aktif"), "Cuti", "Semua"
    public List<modelGuru> tampil(String kelas, String status) {
        List<modelGuru> daftar = new ArrayList<>();

        String kode = kodeStatus(status);   // null berarti Semua
        String sql = "SELECT * FROM v_guru"
                + (kode == null ? "" : " WHERE status_guru = ?")
                + " ORDER BY nama_guru ASC";

        try (
                Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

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
            default:
                return "A";    // teks tak dikenal (mis. " ") = Aktif
        }
    }
    
//    private String kodeKelas(String kelas) {
//        if (kelas == null) {
//            return "Semua";
//        }
//        
//        switch (kelas.trim()) {
//            case ""
//        }
//    }
    
}
