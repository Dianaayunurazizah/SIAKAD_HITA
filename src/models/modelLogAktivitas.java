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
// simpan 1 log aktivitas pakai koneksi dari luar (biar bisa ikut transaksi)
    public static boolean catat(Connection conn, String namaPengguna, String aksi, String keterangan) throws SQLException {
        String sql = "INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, UUID.randomUUID().toString());
            ps.setString(2, namaPengguna);
            ps.setString(3, aksi);
            ps.setString(4, keterangan);
            return ps.executeUpdate() > 0;
        }
    }

    // simpan log tanpa transaksi (buka koneksi sendiri)
    public static boolean catat(String namaPengguna, String aksi, String keterangan) {
        try (Connection conn = koneksi.getConnection()) {
            return catat(conn, namaPengguna, aksi, keterangan);
        } catch (SQLException e) {
            System.out.println("Gagal mencatat log: " + e.getMessage());
            return false;
        }
    }

    // ambil data dengan filter kata kunci, tanggal (yyyy-MM-dd), dan aksi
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

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new modelLogAktivitas(
                            rs.getString("id_log"),
                            rs.getString("nama_pengguna"),
                            rs.getString("aksi"),
                            rs.getString("waktu"),
                            rs.getString("keterangan")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat log aktivitas: " + e.getMessage());
        }
        return list;
    }
}       

//CREATE TABLE log_aktivitas (
//    id_log VARCHAR(50) PRIMARY KEY,
//    nama_pengguna VARCHAR(100) NOT NULL,
//    aksi VARCHAR(20) NOT NULL,
//    waktu DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
//    keterangan TEXT NOT NULL
//);
//
//trigger ada di 11 tabel 
//siswa, kelas, tahun_ajaran, guru, mapel, pengguna, 
//sekolah, plus penugasan_guru, wali_kelas, jadwal, 
//jadwal_ujian, kegiatan_akademik.

//total trigger = 33

//DELIMITER $$
//
// SISWA 
//DROP TRIGGER IF EXISTS trg_siswa_insert$$
//CREATE TRIGGER trg_siswa_insert AFTER INSERT ON siswa FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menambah',
//        CONCAT('Menambah siswa: ', NEW.nama_siswa, ' (NISN ', NEW.nisn, ')'));
//END$$
//
//DROP TRIGGER IF EXISTS trg_siswa_update$$
//CREATE TRIGGER trg_siswa_update AFTER UPDATE ON siswa FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Mengubah',
//        CONCAT('Mengubah siswa: ', NEW.nama_siswa, ' (NISN ', NEW.nisn, ')'));
//END$$
//
//DROP TRIGGER IF EXISTS trg_siswa_delete$$
//CREATE TRIGGER trg_siswa_delete AFTER DELETE ON siswa FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menghapus',
//        CONCAT('Menghapus siswa: ', OLD.nama_siswa, ' (NISN ', OLD.nisn, ')'));
//END$$
//
// GURU 
//DROP TRIGGER IF EXISTS trg_guru_insert$$
//CREATE TRIGGER trg_guru_insert AFTER INSERT ON guru FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menambah',
//        CONCAT('Menambah guru: ', NEW.nama_guru, ' (NIP/NIY ', IFNULL(NEW.nip_niy,'-'), ')'));
//END$$
//
//DROP TRIGGER IF EXISTS trg_guru_update$$
//CREATE TRIGGER trg_guru_update AFTER UPDATE ON guru FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Mengubah',
//        CONCAT('Mengubah guru: ', NEW.nama_guru, ' (NIP/NIY ', IFNULL(NEW.nip_niy,'-'), ')'));
//END$$
//
//DROP TRIGGER IF EXISTS trg_guru_delete$$
//CREATE TRIGGER trg_guru_delete AFTER DELETE ON guru FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menghapus',
//        CONCAT('Menghapus guru: ', OLD.nama_guru, ' (NIP/NIY ', IFNULL(OLD.nip_niy,'-'), ')'));
//END$$
//
// KELAS 
//DROP TRIGGER IF EXISTS trg_kelas_insert$$
//CREATE TRIGGER trg_kelas_insert AFTER INSERT ON kelas FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menambah',
//        CONCAT('Menambah kelas: ', NEW.tingkat, ' ', NEW.nama_kelas));
//END$$
//
//DROP TRIGGER IF EXISTS trg_kelas_update$$
//CREATE TRIGGER trg_kelas_update AFTER UPDATE ON kelas FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Mengubah',
//        CONCAT('Mengubah kelas: ', OLD.tingkat, ' ', OLD.nama_kelas, ' -> ', NEW.tingkat, ' ', NEW.nama_kelas));
//END$$
//
//DROP TRIGGER IF EXISTS trg_kelas_delete$$
//CREATE TRIGGER trg_kelas_delete AFTER DELETE ON kelas FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menghapus',
//        CONCAT('Menghapus kelas: ', OLD.tingkat, ' ', OLD.nama_kelas));
//END$$
//
// MAPEL 
//DROP TRIGGER IF EXISTS trg_mapel_insert$$
//CREATE TRIGGER trg_mapel_insert AFTER INSERT ON mapel FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menambah',
//        CONCAT('Menambah mapel: ', NEW.nama_mapel));
//END$$
//
//DROP TRIGGER IF EXISTS trg_mapel_update$$
//CREATE TRIGGER trg_mapel_update AFTER UPDATE ON mapel FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Mengubah',
//        CONCAT('Mengubah mapel: ', OLD.nama_mapel, ' -> ', NEW.nama_mapel));
//END$$
//
//DROP TRIGGER IF EXISTS trg_mapel_delete$$
//CREATE TRIGGER trg_mapel_delete AFTER DELETE ON mapel FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menghapus',
//        CONCAT('Menghapus mapel: ', OLD.nama_mapel));
//END$$
//
// TAHUN AJARAN 
//DROP TRIGGER IF EXISTS trg_tahun_insert$$
//CREATE TRIGGER trg_tahun_insert AFTER INSERT ON tahun_ajaran FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menambah',
//        CONCAT('Menambah tahun ajaran: ', NEW.nama_tahun, ' (', IF(NEW.semester='Ga','Ganjil','Genap'), ')'));
//END$$
//
//DROP TRIGGER IF EXISTS trg_tahun_update$$
//CREATE TRIGGER trg_tahun_update AFTER UPDATE ON tahun_ajaran FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Mengubah',
//        CONCAT('Mengubah tahun ajaran: ', NEW.nama_tahun, ' (', IF(NEW.semester='Ga','Ganjil','Genap'), ', ', IF(NEW.status='A','Aktif','Nonaktif'), ')'));
//END$$
//
//DROP TRIGGER IF EXISTS trg_tahun_delete$$
//CREATE TRIGGER trg_tahun_delete AFTER DELETE ON tahun_ajaran FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menghapus',
//        CONCAT('Menghapus tahun ajaran: ', OLD.nama_tahun));
//END$$
//
// PENGGUNA
//DROP TRIGGER IF EXISTS trg_pengguna_insert$$
//CREATE TRIGGER trg_pengguna_insert AFTER INSERT ON pengguna FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menambah',
//        CONCAT('Menambah akun: ', NEW.nama_pengguna, ' (', NEW.username, ')'));
//END$$
//
//DROP TRIGGER IF EXISTS trg_pengguna_update$$
//CREATE TRIGGER trg_pengguna_update AFTER UPDATE ON pengguna FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Mengubah',
//        CONCAT('Mengubah akun: ', NEW.nama_pengguna, ' (', NEW.username, ')'));
//END$$
//
//DROP TRIGGER IF EXISTS trg_pengguna_delete$$
//CREATE TRIGGER trg_pengguna_delete AFTER DELETE ON pengguna FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menghapus',
//        CONCAT('Menghapus akun: ', OLD.nama_pengguna, ' (', OLD.username, ')'));
//END$$
//
// SEKOLAH 
//DROP TRIGGER IF EXISTS trg_sekolah_insert$$
//CREATE TRIGGER trg_sekolah_insert AFTER INSERT ON sekolah FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menambah',
//        CONCAT('Menambah data sekolah: ', NEW.nama_sekolah));
//END$$
//
//DROP TRIGGER IF EXISTS trg_sekolah_update$$
//CREATE TRIGGER trg_sekolah_update AFTER UPDATE ON sekolah FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Mengubah',
//        CONCAT('Mengubah profil sekolah: ', NEW.nama_sekolah, ' (Akreditasi ', IFNULL(NEW.akreditasi,'-'), ')'));
//END$$
//
//DROP TRIGGER IF EXISTS trg_sekolah_delete$$
//CREATE TRIGGER trg_sekolah_delete AFTER DELETE ON sekolah FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menghapus',
//        CONCAT('Menghapus data sekolah: ', OLD.nama_sekolah));
//END$$
//
// PENUGASAN GURU 
//DROP TRIGGER IF EXISTS trg_penugasan_insert$$
//CREATE TRIGGER trg_penugasan_insert AFTER INSERT ON penugasan_guru FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menambah',
//        CONCAT('Menambah penugasan guru mapel ',
//            IFNULL((SELECT nama_mapel FROM mapel WHERE id_mapel = NEW.id_mapel), '-'),
//            ' di kelas ',
//            IFNULL((SELECT CONCAT(tingkat, nama_kelas) FROM kelas WHERE id_kelas = NEW.id_kelas), '-')));
//END$$
//
//DROP TRIGGER IF EXISTS trg_penugasan_update$$
//CREATE TRIGGER trg_penugasan_update AFTER UPDATE ON penugasan_guru FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Mengubah',
//        CONCAT('Mengubah penugasan guru mapel ',
//            IFNULL((SELECT nama_mapel FROM mapel WHERE id_mapel = NEW.id_mapel), '-'),
//            ' di kelas ',
//            IFNULL((SELECT CONCAT(tingkat, nama_kelas) FROM kelas WHERE id_kelas = NEW.id_kelas), '-')));
//END$$
//
//DROP TRIGGER IF EXISTS trg_penugasan_delete$$
//CREATE TRIGGER trg_penugasan_delete AFTER DELETE ON penugasan_guru FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menghapus',
//        CONCAT('Menghapus penugasan guru mapel ',
//            IFNULL((SELECT nama_mapel FROM mapel WHERE id_mapel = OLD.id_mapel), '-'),
//            ' di kelas ',
//            IFNULL((SELECT CONCAT(tingkat, nama_kelas) FROM kelas WHERE id_kelas = OLD.id_kelas), '-')));
//END$$
//
// WALI KELAS
//DROP TRIGGER IF EXISTS trg_wali_insert$$
//CREATE TRIGGER trg_wali_insert AFTER INSERT ON wali_kelas FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menambah',
//        CONCAT('Menetapkan wali kelas ',
//            IFNULL((SELECT CONCAT(tingkat, nama_kelas) FROM kelas WHERE id_kelas = NEW.id_kelas), '-'),
//            ' : ',
//            IFNULL((SELECT nama_guru FROM guru WHERE id_guru = NEW.id_guru), '-')));
//END$$
//
//DROP TRIGGER IF EXISTS trg_wali_update$$
//CREATE TRIGGER trg_wali_update AFTER UPDATE ON wali_kelas FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Mengubah',
//        CONCAT('Mengubah wali kelas ',
//            IFNULL((SELECT CONCAT(tingkat, nama_kelas) FROM kelas WHERE id_kelas = NEW.id_kelas), '-'),
//            ' : ',
//            IFNULL((SELECT nama_guru FROM guru WHERE id_guru = NEW.id_guru), '-')));
//END$$
//
//DROP TRIGGER IF EXISTS trg_wali_delete$$
//CREATE TRIGGER trg_wali_delete AFTER DELETE ON wali_kelas FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menghapus',
//        CONCAT('Menghapus wali kelas ',
//            IFNULL((SELECT CONCAT(tingkat, nama_kelas) FROM kelas WHERE id_kelas = OLD.id_kelas), '-'),
//            ' : ',
//            IFNULL((SELECT nama_guru FROM guru WHERE id_guru = OLD.id_guru), '-')));
//END$$
//
// JADWAL 
//DROP TRIGGER IF EXISTS trg_jadwal_insert$$
//CREATE TRIGGER trg_jadwal_insert AFTER INSERT ON jadwal FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menambah',
//        CONCAT('Menambah jadwal pelajaran hari ', NEW.hari));
//END$$
//
//DROP TRIGGER IF EXISTS trg_jadwal_update$$
//CREATE TRIGGER trg_jadwal_update AFTER UPDATE ON jadwal FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Mengubah',
//        CONCAT('Mengubah jadwal: ', OLD.hari, ' -> ', NEW.hari));
//END$$
//
//DROP TRIGGER IF EXISTS trg_jadwal_delete$$
//CREATE TRIGGER trg_jadwal_delete AFTER DELETE ON jadwal FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menghapus',
//        CONCAT('Menghapus jadwal pelajaran hari ', OLD.hari));
//END$$
//
// KEGIATAN AKADEMIK
//DROP TRIGGER IF EXISTS trg_kegiatan_insert$$
//CREATE TRIGGER trg_kegiatan_insert AFTER INSERT ON kegiatan_akademik FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menambah',
//        CONCAT('Menambah agenda akademik: ', NEW.judul, ' (', NEW.jenis, ')'));
//END$$
//
//DROP TRIGGER IF EXISTS trg_kegiatan_update$$
//CREATE TRIGGER trg_kegiatan_update AFTER UPDATE ON kegiatan_akademik FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Mengubah',
//        CONCAT('Mengubah agenda akademik: ', NEW.judul));
//END$$
//
//DROP TRIGGER IF EXISTS trg_kegiatan_delete$$
//CREATE TRIGGER trg_kegiatan_delete AFTER DELETE ON kegiatan_akademik FOR EACH ROW
//BEGIN
//    INSERT INTO log_aktivitas (id_log, nama_pengguna, aksi, keterangan)
//    VALUES (UUID(), IFNULL(@nama_pengguna, 'Admin'), 'Menghapus',
//        CONCAT('Menghapus agenda akademik: ', OLD.judul));
//END$$
//
//DELIMITER ;
    
