/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import config.koneksi;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author ASUS
 */
public class modelKartu {

    private String nisn, nama, tmpt_tgl_lahir, foto, QR_code;

    public String getNisn() {
        return nisn;
    }

    public String getNama() {
        return nama;
    }

    public String getTmpt_tgl_lahir() {
        return tmpt_tgl_lahir;
    }

    public String getFoto() {
        return foto;
    }

    public String getQR_code() {
        return QR_code;
    }

    private static final String FOLDER_FOTO = "foto/siswa/";
    private static final String FOLDER_QR = "foto/qr/";
    private static final String FOLDER_LOGO = "foto/logo/";     // folder logo belum dipakai, jadi kosong dulu

    // idSiswa terisi -> hanya siswa itu (satuan)
    // kelas terisi   -> semua siswa aktif di kelas itu, misalnya "7A"
    // keduanya null  -> semua siswa aktif di semua kelas
    public static List<modelKartu> ambil(String kelas, String idSiswa) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT nisn, nama_siswa, foto_siswa, qr, "
                + "CONCAT(tempat_lahir, ', ', DATE_FORMAT(tgl_lahir, '%d-%m-%Y')) AS ttl "
                + "FROM v_siswa WHERE ");
        if (idSiswa != null) {
            sql.append("id_siswa = ?");
        } else {
            sql.append("status_siswa = 'A'");
            if (kelas != null) {
                sql.append(" AND kelas = ?");
            }
        }
        sql.append(" ORDER BY tingkat ASC, nama_kelas ASC, nama_siswa ASC");

        List<modelKartu> data = new ArrayList<>();
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (idSiswa != null) {
                ps.setString(1, idSiswa);
            } else if (kelas != null) {
                ps.setString(1, kelas);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelKartu k = new modelKartu();
                    k.nisn = rs.getString("nisn");
                    k.nama = rs.getString("nama_siswa");
                    k.tmpt_tgl_lahir = rs.getString("ttl");
                    k.foto = pathAtauNull(rs.getString("foto_siswa"), FOLDER_FOTO);
                    k.QR_code = pathAtauNull(rs.getString("qr"), FOLDER_QR);
                    data.add(k);
                }
            }
        }
        return data;
    }

    // Data yang sama untuk semua kartu: nama sekolah, website, logo
    public static Map<String, Object> dataSekolah() throws SQLException {
        Map<String, Object> p = new HashMap<>();
        String sql = "SELECT nama_sekolah, website, logo FROM sekolah ORDER BY id_sekolah LIMIT 1";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                p.put("NAMA_SEKOLAH", rs.getString("nama_sekolah"));
                p.put("WEBSITE", rs.getString("website"));
                p.put("LOGO_SEKOLAH", pathAtauNull(rs.getString("logo"), FOLDER_LOGO));
            }
        }
        return p;
    }

    // Terima path lengkap maupun nama file saja; null kalau file tidak ada
    private static String pathAtauNull(String dariDb, String folder) {
        if (dariDb == null || dariDb.trim().isEmpty()) {
            return null;
        }
        File f = new File(dariDb);
        if (!f.isAbsolute() && !f.exists()) {
            f = new File(folder + dariDb);
        }
        return f.exists() ? f.getPath() : null;
    }
}
