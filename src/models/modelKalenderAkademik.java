package models;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class modelKalenderAkademik {

    private static final String[] KONDISI_AKTIF = {
        "status = 'aktif'",
        "status_aktif = 1",
        "is_aktif = 1",
        "aktif = 1",
        "status = 1"
    };

    public static String idTahunAktif() {
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return null;
            }
            for (String kondisi : KONDISI_AKTIF) {
                String sql = "SELECT id_tahun FROM tahun_ajaran WHERE " + kondisi + " LIMIT 1";
                try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getString(1);
                    }
                } catch (SQLException e) {
                    // kolom tidak ada: coba kondisi berikutnya
                }
            }
            String cadangan = "SELECT id_tahun FROM tahun_ajaran ORDER BY nama_tahun DESC, semester DESC LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(cadangan); ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            System.out.println("Gagal membaca tahun ajaran aktif: " + e.getMessage());
        }
        return null;
    }

    public static Map<LocalDate, List<modelKegiatanAkademik>> agendaPerTanggal(String idTahun) {
        Map<LocalDate, List<modelKegiatanAkademik>> peta = new HashMap<>();
        if (idTahun == null) {
            return peta;
        }
        for (modelKegiatanAkademik k : modelKegiatanAkademik.tampilSemua(idTahun)) {
            if (k.getTanggalMulai() == null) {
                continue;
            }
            LocalDate mulai = k.getTanggalMulai().toLocalDate();
            LocalDate selesai = k.getTanggalSelesai() == null ? mulai : k.getTanggalSelesai().toLocalDate();
            int batas = 0;
            for (LocalDate d = mulai; !d.isAfter(selesai) && batas < 400; d = d.plusDays(1), batas++) {
                peta.computeIfAbsent(d, x -> new ArrayList<>()).add(k);
            }
        }
        return peta;
    }

    // BARU: dipakai dashboard untuk menandai tanggal yang punya kegiatan
    public static Set<LocalDate> tanggalAgendaTahunAktif() {
        return agendaPerTanggal(idTahunAktif()).keySet();
    }
}