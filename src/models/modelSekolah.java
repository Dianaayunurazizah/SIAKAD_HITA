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
public class modelSekolah {

    private String idSekolah, namaSekolah, npsn, jenjang, statusSekolah, akreditasi, tahunBerdiri, alamat,
            desa, kecamatan, kabupaten, provinsi, kodePos, noTelepon, email, website, logo, idGuru;
    private static final String ID_TETAP = "1";

    public modelSekolah() {
    }

    public modelSekolah(String idSekolah, String namaSekolah, String npsn, String jenjang, String statusSekolah,
            String akreditasi, String tahunBerdiri, String alamat, String desa, String kecamatan, String kabupaten,
            String provinsi, String kodePos, String noTelepon, String email, String website, String logo, String idGuru) {
        this.idSekolah = idSekolah;
        this.namaSekolah = namaSekolah;
        this.npsn = npsn;
        this.jenjang = jenjang;
        this.statusSekolah = statusSekolah;
        this.akreditasi = akreditasi;
        this.tahunBerdiri = tahunBerdiri;
        this.alamat = alamat;
        this.desa = desa;
        this.kecamatan = kecamatan;
        this.kabupaten = kabupaten;
        this.provinsi = provinsi;
        this.kodePos = kodePos;
        this.noTelepon = noTelepon;
        this.email = email;
        this.website = website;
        this.logo = logo;
        this.idGuru = idGuru;
    }

    public void setIdSekolah() {
        this.idSekolah = UUID.randomUUID().toString();
    }

    public void setIdSekolah(String idSekolah) {
        this.idSekolah = idSekolah;
    }

    public void setNamaSekolah(String namaSekolah) {
        this.namaSekolah = namaSekolah;
    }

    public void setNpsn(String npsn) {
        this.npsn = npsn;
    }

    public void setJenjang(String jenjang) {
        this.jenjang = jenjang;
    }

    public void setStatusSekolah(String statusSekolah) {
        this.statusSekolah = statusSekolah;
    }

    public void setAkreditasi(String akreditasi) {
        this.akreditasi = akreditasi;
    }

    public void setTahunBerdiri(String tahunBerdiri) {
        this.tahunBerdiri = tahunBerdiri;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public void setDesa(String desa) {
        this.desa = desa;
    }

    public void setKecamatan(String kecamatan) {
        this.kecamatan = kecamatan;
    }

    public void setKabupaten(String kabupaten) {
        this.kabupaten = kabupaten;
    }

    public void setProvinsi(String provinsi) {
        this.provinsi = provinsi;
    }

    public void setKodePos(String kodePos) {
        this.kodePos = kodePos;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public void setIdGuru(String idGuru) {
        this.idGuru = idGuru;
    }

    public String getIdSekolah() {
        return idSekolah;
    }

    public String getNamaSekolah() {
        return namaSekolah;
    }

    public String getNpsn() {
        return npsn;
    }

    public String getJenjang() {
        return jenjang;
    }

    public String getStatusSekolah() {
        return statusSekolah;
    }

    public String getAkreditasi() {
        return akreditasi;
    }

    public String getTahunBerdiri() {
        return tahunBerdiri;
    }

    public String getAlamat() {
        return alamat;
    }

    public String getDesa() {
        return desa;
    }

    public String getKecamatan() {
        return kecamatan;
    }

    public String getKabupaten() {
        return kabupaten;
    }

    public String getProvinsi() {
        return provinsi;
    }

    public String getKodePos() {
        return kodePos;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public String getEmail() {
        return email;
    }

    public String getWebsite() {
        return website;
    }

    public String getLogo() {
        return logo;
    }

    public String getIdGuru() {
        return idGuru;
    }

    // ada data sekolah atau belum
    public boolean ada() {
        String sql = "SELECT COUNT(*) FROM sekolah";
        try {
            Connection conn = koneksi.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean tambah() {
        String sql = "INSERT INTO sekolah (nama_sekolah, npsn, jenjang, status_sekolah, "
                + "akreditasi, tahun_berdiri, alamat, desa, kecamatan, kabupaten, provinsi, "
                + "kode_pos, no_telepon, email, website, logo, id_guru, id_sekolah) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";   // 18 kolom, 18 tanda ?
        try {
            Connection conn = koneksi.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                idSekolah = ID_TETAP;
                isiParameter(ps);              // parameter 1-17
                ps.setString(18, idSekolah);
                return ps.executeUpdate() > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean ubah() {
        String sql = "UPDATE sekolah SET nama_sekolah=?, npsn=?, jenjang=?, status_sekolah=?, "
                + "akreditasi=?, tahun_berdiri=?, alamat=?, desa=?, kecamatan=?, kabupaten=?, "
                + "provinsi=?, kode_pos=?, no_telepon=?, email=?, website=?, logo=?, id_guru=? "
                + "WHERE id_sekolah=?";
        try {
            Connection conn = koneksi.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                isiParameter(ps);
                ps.setString(18, (idSekolah == null || idSekolah.isEmpty()) ? ID_TETAP : idSekolah);
                return ps.executeUpdate() > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean simpan() {
        return ada() ? ubah() : tambah();
    }

    private void isiParameter(PreparedStatement ps) throws SQLException {
        ps.setString(1, namaSekolah);
        ps.setString(2, npsn);
        ps.setString(3, jenjang);
        ps.setString(4, statusSekolah);
        ps.setString(5, akreditasi);
        ps.setString(6, tahunBerdiri);
        ps.setString(7, alamat);
        ps.setString(8, desa);
        ps.setString(9, kecamatan);
        ps.setString(10, kabupaten);
        ps.setString(11, provinsi);
        ps.setString(12, kodePos);
        ps.setString(13, noTelepon);
        ps.setString(14, email);
        ps.setString(15, website);
        ps.setString(16, logo);
        ps.setString(17, idGuru);
    }

    private String namaKepsek;

    public void setNamaKepsek(String namaKepsek) {
        this.namaKepsek = namaKepsek;
    }

    public String getNamaKepsek() {
        return namaKepsek;
    }

    // CREATE VIEW v_sekolas AS
    // SELECT s.id_sekolah, s.nama_sekolah, s.npsn, s.jenjang, s.status_sekolah,
    //        s.akreditasi, s.tahun_berdiri, s.alamat, s.desa, s.kecamatan,
    //        s.kabupaten, s.provinsi, s.kode_pos, s.no_telepon, s.email,
    //        s.website, s.logo, s.id_guru,
    //        g.nama_guru AS nama_kepsek 
    // FROM sekolah s
    // LEFT JOIN guru g ON g.id_guru = s.id_guru;
    // ambil data sekolah, null kalau belum ada
    public static modelSekolah tampil() {
        String sql = "SELECT * FROM v_sekolah LIMIT 1";
        try {
            Connection conn = koneksi.getConnection();
            try (
                    PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    modelSekolah s = new modelSekolah();
                    s.setIdSekolah(rs.getString("id_sekolah"));
                    s.setNamaSekolah(rs.getString("nama_sekolah"));
                    s.setNpsn(rs.getString("npsn"));
                    s.setJenjang(rs.getString("jenjang"));
                    s.setStatusSekolah(rs.getString("status_sekolah"));
                    s.setAkreditasi(rs.getString("akreditasi"));
                    
                    String tahun = rs.getString("tahun_berdiri");
                    s.setTahunBerdiri(tahun == null ? null : tahun.substring(0, Math.min(4, tahun.length())));
                    
                    s.setAlamat(rs.getString("alamat"));
                    s.setDesa(rs.getString("desa"));
                    s.setKecamatan(rs.getString("kecamatan"));
                    s.setKabupaten(rs.getString("kabupaten"));
                    s.setProvinsi(rs.getString("provinsi"));
                    s.setKodePos(rs.getString("kode_pos"));
                    s.setNoTelepon(rs.getString("no_telepon"));
                    s.setEmail(rs.getString("email"));
                    s.setWebsite(rs.getString("website"));
                    s.setLogo(rs.getString("logo"));
                    s.setIdGuru(rs.getString("id_guru"));
                    s.setNamaKepsek(rs.getString("nama_kepsek"));
                    // null kalau belum dipilih
                    return s;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
