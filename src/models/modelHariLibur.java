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
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;

/**
 *
 * @author ASUS
 */
public class modelHariLibur {

    private static final String KUNCI = "hari_libur_mingguan";
    private static final String[] NAMA = {"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"};
    private static Set<DayOfWeek> cache;

    public static String namaHari(DayOfWeek d) {
        return NAMA[d.getValue() - 1];
    }

    public static synchronized Set<DayOfWeek> hariMingguan() {
        if (cache != null) {
            return cache;
        }
        Set<DayOfWeek> hasil = EnumSet.noneOf(DayOfWeek.class);
        boolean ada = false;
        try (Connection conn = koneksi.getConnection()) {
            if (conn != null) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT nilai FROM pengaturan WHERE kunci = ?")) {
                    ps.setString(1, KUNCI);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            ada = true;
                            for (String s : rs.getString(1).split(",")) {
                                for (DayOfWeek d : DayOfWeek.values()) {
                                    if (namaHari(d).equalsIgnoreCase(s.trim())) {
                                        hasil.add(d);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal membaca hari libur: " + e.getMessage());
        }
        if (!ada) {
            hasil.add(DayOfWeek.SUNDAY);          // bawaan bila belum diatur
        }
        cache = hasil;
        return cache;
    }

    public static synchronized boolean simpanHariMingguan(Set<DayOfWeek> pilih) {
        StringBuilder sb = new StringBuilder();
        for (DayOfWeek d : DayOfWeek.values()) {
            if (pilih.contains(d)) {
                sb.append(sb.length() > 0 ? "," : "").append(namaHari(d));
            }
        }
        String sql = "INSERT INTO pengaturan (kunci, nilai) VALUES (?, ?) "
                + "ON DUPLICATE KEY UPDATE nilai = VALUES(nilai)";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, KUNCI);
                ps.setString(2, sb.toString());
                ps.executeUpdate();
                cache = null;                     // baca ulang saat dipakai
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Gagal menyimpan hari libur: " + e.getMessage());
        }
        return false;
    }

    public static boolean mingguan(LocalDate d) {
        return hariMingguan().contains(d.getDayOfWeek());
    }

    /**
     * Alasan tanggal itu libur, atau null kalau hari masuk.
     */
    public static String alasan(LocalDate d, Integer tingkat) {
        if (mingguan(d)) {
            return "hari " + namaHari(d.getDayOfWeek()).toLowerCase() + " adalah libur mingguan";
        }
        String sql = "SELECT judul FROM kegiatan_akademik WHERE ? BETWEEN tanggal_mulai AND tanggal_selesai "
                + "AND efek = 'libur_total' AND (tingkat IS NULL OR tingkat = ?) LIMIT 1";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return null;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDate(1, java.sql.Date.valueOf(d));
                ps.setObject(2, tingkat);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return "libur " + rs.getString(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal membaca libur: " + e.getMessage());
        }
        return null;
    }

    public static boolean libur(LocalDate d, Integer tingkat) {
        return alasan(d, tingkat) != null;
    }
}
