/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import config.koneksi;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 *
 * @author Acer
 */
public class modelLogAktivitas {
    private String idLog, namaPengguna, aksi, waktu, keterangan;

    public modelLogAktivitas() {
    }

    public modelLogAktivitas(String idLog, String namaPengguna, String aksi, String waktu, String keterangan) {
        this.idLog = idLog;
        this.namaPengguna = namaPengguna;
        this.aksi = aksi;
        this.waktu = waktu;
        this.keterangan = keterangan;
    }

    public String getIdLog() {
        return idLog;
    }

    public void setIdLog() {
        this.idLog = UUID.randomUUID().toString();
    }

    public String getNamaPengguna() {
        return namaPengguna;
    }

    public void setNamaPengguna(String namaPengguna) {
        this.namaPengguna = namaPengguna;
    }

    public String getAksi() {
        return aksi;
    }

    public void setAksi(String aksi) {
        this.aksi = aksi;
    }

    public String getWaktu() {
        return waktu;
    }

    public void setWaktu(String waktu) {
        this.waktu = waktu;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }
// Ambil data dengan filter Kata Kunci, Tanggal (yyyy-MM-dd), dan Aksi
    public List<modelLogAktivitas> tampilFilter(String kata, String tanggal, String aksi) {
        List<modelLogAktivitas> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT id_log, nama_pengguna, aksi, waktu, keterangan FROM log_aktivitas WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (kata != null && !kata.trim().isEmpty()) {
            sql.append(" AND (keterangan LIKE ? OR nama_pengguna LIKE ?)");
            String keyword = "%" + kata.trim() + "%";
            params.add(keyword);
            params.add(keyword);
        }
        if (tanggal != null && !tanggal.trim().isEmpty()) {
            sql.append(" AND DATE(waktu) = ?");
            params.add(tanggal);
        }
        if (aksi != null && !aksi.trim().isEmpty()) {
            sql.append(" AND aksi = ?");
            params.add(aksi);
        }

        sql.append(" ORDER BY waktu DESC");

        Connection conn = koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelLogAktivitas log = new modelLogAktivitas(
                    rs.getString("id_log"),
                    rs.getString("nama_pengguna"),
                    rs.getString("aksi"),
                    rs.getString("waktu"),
                    rs.getString("keterangan")
                
                );
                list.add(log);
            }
            }    
        } catch (SQLException e) {
            System.out.println("Gagal memuat log aktivitas: " + e.getMessage());
        }
        return list;
    }
}       
    
