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

    private String idSekolah, namaSekolah, npsn, jenjang, statusSekolah, akreditasi, tahunBerdiri, alamat, desa, kecamatan, kabupaten, provinsi, kodePos, noTelepon, email, website, logo, idGuru;

    public modelSekolah() {
    }

    public modelSekolah(String idSekolah, String namaSekolah, String npsn, String jenjang, String statusSekolah, String akreditasi, String tahunBerdiri, String alamat, String desa, String kecamatan, String kabupaten, String provinsi, String kodePos, String noTelepon, String email, String website, String logo, String idGuru) {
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

    public boolean ubah() {
        String sql = "UPDATE sekolah SET "
                + "nama_sekolah = ?, npsn = ?, jenjang = ?, status_sekolah = ?, "
                + "akreditasi = ?, tahun_berdiri = ?, alamat = ?, desa = ?, "
                + "kecamatan = ?, kabupaten = ?, provinsi = ?, kode_pos = ?, "
                + "no_telepon = ?, email = ?, website = ?, logo = ?, id_guru = ? "
                + "WHERE id_sekolah = ?";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, namaSekolah);
            ps.setString(2, npsn);
            ps.setString(3, jenjang);
            ps.setString(4, statusSekolah);
            ps.setString(5, akreditasi);
            if (tahunBerdiri == null || tahunBerdiri.trim().isEmpty() ) {
                ps.setNull(6, java.sql.Types.INTEGER);
            } else {
                ps.setString(6, tahunBerdiri.trim());
            }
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
            ps.setString(18, idSekolah);   // untuk WHERE

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
