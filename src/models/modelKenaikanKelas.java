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
import javax.swing.JOptionPane;

/**
 *
 * @author Admin
 */
public class modelKenaikanKelas {

    private static final int TINGKAT_AKHIR = 9;
    private static final int BATAS_KEHADIRAN = 75;
    private static final int TARGET_PERTEMUAN = 16;

    private static final String SQL_TAHUN_ASAL
            = "SELECT id_tahun, nama_tahun FROM tahun_ajaran "
            + "WHERE semester = 'Ge' ORDER BY nama_tahun DESC";

    private static final String SQL_TAHUN_TUJUAN
            = "SELECT id_tahun, nama_tahun FROM tahun_ajaran "
            + "WHERE semester = 'Ga' AND nama_tahun = ?";

    private static final String SQL_SEMUA_KELAS
            = "SELECT id_kelas, "
            + "CONCAT(COALESCE(ELT(tingkat - 6, 'VII','VIII','IX'), tingkat), ' ', nama_kelas) AS nama, "
            + "tingkat "
            + "FROM kelas ORDER BY tingkat, nama_kelas";

    private static final String SQL_KELAS_TUJUAN
            = "SELECT id_kelas, "
            + "CONCAT(COALESCE(ELT(tingkat - 6, 'VII','VIII','IX'), tingkat), ' ', nama_kelas) AS nama, "
            + "tingkat "
            + "FROM kelas WHERE tingkat = ? ORDER BY nama_kelas";

    // join ke absensi_jam lewat jadwal -> penugasan_guru sesuai tahun ajaran asal
    private static final String SQL_SISWA_KELAS
            = "SELECT s.id_siswa, s.nisn, s.nama_siswa, "
            + "COALESCE(am.total_mapel, 0) AS total_mapel, "
            + "COALESCE(am.hadir_mapel, 0) AS hadir_mapel, "
            + "COALESCE(ap.total_pagi, 0) AS total_pagi, "
            + "COALESCE(ap.hadir_pagi, 0) AS hadir_pagi "
            + "FROM siswa s "
            + "LEFT JOIN ( "
            + "    SELECT aj.id_siswa, COUNT(*) AS total_mapel, "
            + "           SUM(CASE WHEN aj.status = 'H' THEN 1 ELSE 0 END) AS hadir_mapel "
            + "    FROM absensi_jam aj "
            + "    JOIN jadwal j ON aj.id_jadwal = j.id_jadwal "
            + "    JOIN penugasan_guru pg ON j.id_penugasan = pg.id_penugasan "
            + "    WHERE pg.id_tahun = ? "
            + "    GROUP BY aj.id_siswa "
            + ") am ON am.id_siswa = s.id_siswa "
            + "LEFT JOIN ( "
            + "    SELECT id_siswa, COUNT(*) AS total_pagi, "
            + "           SUM(CASE WHEN status = 'H' THEN 1 ELSE 0 END) AS hadir_pagi "
            + "    FROM absensi_pagi "
            + "    GROUP BY id_siswa "
            + ") ap ON ap.id_siswa = s.id_siswa "
            + "WHERE s.id_kelas = ? AND s.status_siswa = 'A' "
            + "AND NOT EXISTS (SELECT 1 FROM riwayat_kelas r "
            + "WHERE r.id_siswa = s.id_siswa AND r.id_tahun = ?) "
            + "ORDER BY s.nama_siswa";

    public static class Pilihan {

        private final String id, teks;
        private final int tingkat;

        public Pilihan(String id, String teks, int tingkat) {
            this.id = id;
            this.teks = teks;
            this.tingkat = tingkat;
        }

        public String getId() {
            return id;
        }

        public String getTeks() {
            return teks;
        }

        public int getTingkat() {
            return tingkat;
        }

        @Override
        public String toString() {
            return teks;
        }
    }

    public static class DataSiswa {

        private final String idSiswa, nisn, namaSiswa, kehadiran, rekomendasi;

        public DataSiswa(String idSiswa, String nisn, String namaSiswa,
                String kehadiran, String rekomendasi) {
            this.idSiswa = idSiswa;
            this.nisn = nisn;
            this.namaSiswa = namaSiswa;
            this.kehadiran = kehadiran;
            this.rekomendasi = rekomendasi;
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

        public String getKehadiran() {
            return kehadiran;
        }

        public String getRekomendasi() {
            return rekomendasi;
        }
    }

    public List<Pilihan> getTahunAsal() {
        return ambilPilihan(SQL_TAHUN_ASAL);
    }

    public Pilihan getTahunTujuan(String namaTahunAsal) {
        try {
            String[] bagian = namaTahunAsal.split("/");
            int tahun1 = Integer.parseInt(bagian[0].trim()) + 1;
            int tahun2 = Integer.parseInt(bagian[1].trim()) + 1;
            String target = tahun1 + "/" + tahun2;

            List<Pilihan> list = ambilPilihan(SQL_TAHUN_TUJUAN, target);
            return list.isEmpty() ? null : list.get(0);
        } catch (Exception e) {
            return null;
        }
    }

    public List<Pilihan> getKelasAsal() {
        return ambilPilihan(SQL_SEMUA_KELAS);
    }

    public List<Pilihan> getKelasTujuan(int tingkatAsal) {
        List<Pilihan> list = new ArrayList<>();
        if (tingkatAsal >= TINGKAT_AKHIR) {
            list.add(new Pilihan("LULUS", "Lulus", tingkatAsal + 1));
        } else {
            list = ambilPilihan(SQL_KELAS_TUJUAN, String.valueOf(tingkatAsal + 1));
        }
        return list;
    }

    // sekarang butuh idTahunAsal juga buat ngitung absensi di tahun genap
    public List<DataSiswa> getSiswaByKelas(String idKelasAsal, String idTahunAsal, String idTahunTujuan) {
        List<DataSiswa> hasil = new ArrayList<>();
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_SISWA_KELAS)) {

            ps.setString(1, idTahunAsal);
            ps.setString(2, idKelasAsal);
            ps.setString(3, idTahunTujuan);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int hadirMapel = rs.getInt("hadir_mapel");
                    int hadirPagi = rs.getInt("hadir_pagi");

                    int hadirSemua = hadirMapel + hadirPagi;

                    String teksKehadiran;
                    String rekomendasi;
                    if (hadirSemua == 0) {
                        teksKehadiran = "0% (0/" + TARGET_PERTEMUAN + ")";
                        rekomendasi = "Perlu Ditinjau";
                    } else {
                        int persen = (hadirSemua * 100) / TARGET_PERTEMUAN;
                        if (persen > 100) {
                            persen = 100; // jaga-jaga kalau input lebih dari 16
                        }
                        teksKehadiran = persen + "% (" + hadirSemua + "/" + TARGET_PERTEMUAN + ")";
                        rekomendasi = (persen >= BATAS_KEHADIRAN) ? "Memenuhi syarat" : "Perlu Ditinjau";
                    }

                    hasil.add(new DataSiswa(
                            rs.getString("id_siswa"),
                            rs.getString("nisn"),
                            rs.getString("nama_siswa"),
                            teksKehadiran,
                            rekomendasi
                    ));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal memuat siswa: " + e.getMessage());
        }
        return hasil;
    }

    public boolean prosesKenaikanMassal(String idKelasAsal, String idKelasTujuan,
            String idTahunTujuan,
            List<String> idSiswaNaik,
            List<String> idSiswaTinggal) {
        Connection conn = null;
        try {
            conn = koneksi.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psUpdateKelas
                    = conn.prepareStatement("UPDATE siswa SET id_kelas = ? WHERE id_siswa = ?"); PreparedStatement psUpdateLulus
                    = conn.prepareStatement("UPDATE siswa SET status_siswa = 'L' WHERE id_siswa = ?")) {

                for (String idSiswa : idSiswaNaik) {
                    if ("LULUS".equals(idKelasTujuan)) {
                        psUpdateLulus.setString(1, idSiswa);
                        psUpdateLulus.executeUpdate();
                        simpanKeRiwayat(conn, idSiswa, idKelasAsal, idTahunTujuan);
                    } else {
                        psUpdateKelas.setString(1, idKelasTujuan);
                        psUpdateKelas.setString(2, idSiswa);
                        psUpdateKelas.executeUpdate();
                        simpanKeRiwayat(conn, idSiswa, idKelasTujuan, idTahunTujuan);
                    }
                }

                for (String idSiswa : idSiswaTinggal) {
                    simpanKeRiwayat(conn, idSiswa, idKelasAsal, idTahunTujuan);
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

            JOptionPane.showMessageDialog(null,
                    "Proses kenaikan gagal, data dibatalkan:\n" + e.getMessage());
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

    private void simpanKeRiwayat(Connection conn, String idSiswa,
            String idKelas, String idTahun) throws SQLException {
        modelRiwayatKelas riwayat = new modelRiwayatKelas();
        riwayat.setIdRiwayat();
        riwayat.setIdSiswa(idSiswa);
        riwayat.setIdKelas(idKelas);
        riwayat.setIdTahun(idTahun);

        boolean berhasil = riwayat.tambah(conn);
        if (!berhasil) {
            throw new SQLException("Gagal menyimpan riwayat kelas untuk siswa: " + idSiswa);
        }
    }

    private List<Pilihan> ambilPilihan(String sql, String... param) {
        List<Pilihan> hasil = new ArrayList<>();
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 0; i < param.length; i++) {
                ps.setString(i + 1, param[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                boolean adaTingkat = rs.getMetaData().getColumnCount() >= 3;
                while (rs.next()) {
                    int tingkat = adaTingkat ? rs.getInt(3) : 0;
                    hasil.add(new Pilihan(rs.getString(1), rs.getString(2), tingkat));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error query: " + e.getMessage());
        }
        return hasil;
    }

}
