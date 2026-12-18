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
import java.time.LocalDate;

/**
 *
 * @author Acer
 */
public class modelAbsPagi extends modelAbsensi {

    private String idAbsensiPagi, jamAbsensi, metode, idSiswa;
    private String namaSiswa, nisn, namaKelas;

    private String pesanError;
    private Integer tingkat;

    private static final String EXPR_TINGKAT_ROMAWI
            = "CASE k.tingkat "
            + "WHEN 1 THEN 'I' WHEN 2 THEN 'II' WHEN 3 THEN 'III' "
            + "WHEN 4 THEN 'IV' WHEN 5 THEN 'V' WHEN 6 THEN 'VI' "
            + "WHEN 7 THEN 'VII' WHEN 8 THEN 'VIII' WHEN 9 THEN 'IX' "
            + "WHEN 10 THEN 'X' WHEN 11 THEN 'XI' WHEN 12 THEN 'XII' "
            + "ELSE CAST(k.tingkat AS CHAR) END";

    private static final String EXPR_KELAS_LENGKAP
            = "CASE WHEN k.nama_kelas LIKE CONCAT(" + EXPR_TINGKAT_ROMAWI + ", ' %') "
            + "THEN k.nama_kelas "
            + "ELSE CONCAT(" + EXPR_TINGKAT_ROMAWI + ", ' ', k.nama_kelas) END";

    public modelAbsPagi() {
    }

    public modelAbsPagi(String idAbsensiPagi, String tanggal, String jamAbsensi, String status, String metode, String keterangan, String idSiswa, String namaSiswa, String nisn, String namaKelas) {
        super(tanggal, status, keterangan);
        this.idAbsensiPagi = idAbsensiPagi;
        this.jamAbsensi = jamAbsensi;
        this.metode = metode;
        this.idSiswa = idSiswa;
        this.namaSiswa = namaSiswa;
        this.nisn = nisn;
        this.namaKelas = namaKelas;
    }

    public String getIdAbsensiPagi() {
        return idAbsensiPagi;
    }

    public void setIdAbsensiPagi() {
        this.idAbsensiPagi = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    public String getJamAbsensi() {
        return jamAbsensi;
    }

    public void setJamAbsensi(String jamAbsensi) {
        this.jamAbsensi = jamAbsensi;
    }

    public String getMetode() {
        return metode;
    }

    public void setMetode(String metode) {
        this.metode = metode;
    }

    public String getIdSiswa() {
        return idSiswa;
    }

    public void setIdSiswa(String idSiswa) {
        this.idSiswa = idSiswa;
    }

    public String getNamaSiswa() {
        return namaSiswa;
    }

    public void setNamaSiswa(String namaSiswa) {
        this.namaSiswa = namaSiswa;
    }

    public String getNisn() {
        return nisn;
    }

    public void setNisn(String nisn) {
        this.nisn = nisn;
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public void setNamaKelas(String namaKelas) {
        this.namaKelas = namaKelas;
    }
    
    public String getPesanError() {
        return pesanError;
    }

    public void setPesanError(String pesanError) {
        this.pesanError = pesanError;
    }

    public Integer getTingkat() {
        return tingkat;
    }

    public void setTingkat(Integer tingkat) {
        this.tingkat = tingkat;
    }
    
    private Integer tingkatSiswa(Connection conn) throws SQLException {
        String sql = "SELECT k.tingkat FROM siswa s "
                + "LEFT JOIN kelas k ON s.id_kelas = k.id_kelas "
                + "WHERE s.id_siswa = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idSiswa);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getObject("tingkat") != null) {
                    return rs.getInt("tingkat");
                }
            }
        }
        return null;
    }

    @Override
    public boolean tambah() {
        pesanError =  null;
        String sql = "INSERT INTO absensi_pagi (id_absensi_pagi, id_siswa, tanggal, jam_absensi, status, metode, keterangan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try {
            Connection conn = koneksi.getConnection();
            if (conn == null) {
                pesanError = "Tidak bisa terhubung ke database.";
                return false;
            }

            // cek hari libur berdasarkan tanggal & tingkat kelas siswa
            String alasan = modelHariLibur.alasan(LocalDate.parse(tanggal), tingkatSiswa(conn));
            if (alasan != null) {
                pesanError = "Hari libur: " + alasan;
                return false;
            }

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idAbsensiPagi);
            ps.setString(2, idSiswa);
            ps.setString(3, tanggal);
            ps.setString(4, jamAbsensi);
            ps.setString(5, status);
            ps.setString(6, metode);
            ps.setString(7, keterangan);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            pesanError = "Gagal menyimpan absensi pagi: " + e.getMessage();
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            System.out.println("Gagal Menambahkan Data Absensi Pagi! " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean ubah() {
        String sql = "UPDATE absensi_pagi SET id_siswa = ?, tanggal = ?, jam_absensi = ?, status = ?, metode = ?, keterangan = ? "
                + "WHERE id_absensi_pagi = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idSiswa);
            ps.setString(2, tanggal);
            ps.setString(3, jamAbsensi);
            ps.setString(4, status);
            ps.setString(5, metode);
            ps.setString(6, keterangan);
            ps.setString(7, idAbsensiPagi);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Mengubah Data Absensi Pagi! " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean hapus() {
        String sql = "DELETE FROM absensi_pagi WHERE id_absensi_pagi = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idAbsensiPagi);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal Menghapus Data Absensi Pagi! " + e.getMessage());
        }
        return false;
    }

    public List<modelAbsPagi> tampilSemua() {
        return tampilFilter("", null, "Semua kelas");
    }

    public boolean sudahAbsenHariIni() {
        String sql = "SELECT COUNT(*) FROM absensi_pagi "
                + "WHERE id_siswa = ? AND tanggal = ? AND id_absensi_pagi <> ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idSiswa);
            ps.setString(2, tanggal);
            ps.setString(3, idAbsensiPagi == null ? "" : idAbsensiPagi);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Gagal cek duplikat absensi pagi: " + e.getMessage());
        }
        return false;
    }

    public List<modelAbsPagi> tampilFilter(String kata, Date tglFilter, String kelasFilter) {
        List<modelAbsPagi> daftar = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT ap.id_absensi_pagi, "
                + "DATE_FORMAT(ap.tanggal, '%d/%m/%Y') AS tgl_tampil, "
                + "TIME_FORMAT(ap.jam_absensi, '%H.%i') AS jamAbsensi_tampil, "
                + "ap.status, ap.metode, ap.keterangan, ap.id_siswa, "
                + "s.nama_siswa, s.nisn, "
                + "(" + EXPR_KELAS_LENGKAP + ") AS nama_kelas_lengkap "
                + "FROM absensi_pagi ap "
                + "JOIN siswa s ON ap.id_siswa = s.id_siswa "
                + "LEFT JOIN kelas k ON s.id_kelas = k.id_kelas "
                + "WHERE 1=1"
        );
        List<String> param = new ArrayList<>();

        if (kata != null && !kata.trim().isEmpty()) {
            String[] tokens = kata.trim().split("\\s+");
            StringBuilder queryBoolean = new StringBuilder();
            for (String t : tokens) {
                String bersih = t.replaceAll("[+\\-><()~*\"@]", "");
                if (!bersih.isEmpty()) {
                    queryBoolean.append("+").append(bersih).append("* ");
                }
            }
            if (queryBoolean.length() > 0) {
                sql.append(" AND MATCH(s.nama_siswa) AGAINST(? IN BOOLEAN MODE)");
                param.add(queryBoolean.toString().trim());
            }
        }
        if (tglFilter != null) {
            sql.append(" AND ap.tanggal = ?");
            param.add(new SimpleDateFormat("yyyy-MM-dd").format(tglFilter));
        }
        if (kelasFilter != null && !kelasFilter.equalsIgnoreCase("Semua kelas")) {
            sql.append(" AND (" + EXPR_KELAS_LENGKAP + ") = ?");
            param.add(kelasFilter);
        }

        sql.append(" ORDER BY ap.tanggal DESC, ap.jam_absensi DESC");

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < param.size(); i++) {
                ps.setString(i + 1, param.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelAbsPagi abs = new modelAbsPagi(
                            rs.getString("id_absensi_pagi"),
                            rs.getString("tgl_tampil"),
                            rs.getString("jamAbsensi_tampil"),
                            rs.getString("status"),
                            rs.getString("metode"),
                            rs.getString("keterangan"),
                            rs.getString("id_siswa"),
                            rs.getString("nama_siswa"),
                            rs.getString("nisn"),
                            rs.getString("nama_kelas_lengkap")
                    );
                    daftar.add(abs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan data absensi pagi! " + e.getMessage());
        }
        return daftar;
    }

    public List<String> daftarNamaKelas() {
        List<String> daftar = new ArrayList<>();
        String sql = "SELECT DISTINCT (" + EXPR_KELAS_LENGKAP + ") AS nama_kelas_lengkap "
                + "FROM kelas k ORDER BY k.tingkat ASC, k.nama_kelas ASC";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(rs.getString("nama_kelas_lengkap"));
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat daftar kelas! " + e.getMessage());
        }
        return daftar;
    }

    // tambahan code untuk proses AbsensiQR
    public modelAbsPagi cariSiswaById(String idSiswaScan) {
        String sql = "SELECT s.id_siswa, s.nama_siswa, s.nisn, k.tingkat, "
                + "(" + EXPR_KELAS_LENGKAP + ") AS nama_kelas_lengkap "
                + "FROM siswa s LEFT JOIN kelas k ON s.id_kelas = k.id_kelas "
                + "WHERE s.id_siswa = ? LIMIT 1";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idSiswaScan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    modelAbsPagi m = new modelAbsPagi();
                    m.setIdSiswa(rs.getString("id_siswa"));
                    m.setNamaSiswa(rs.getString("nama_siswa"));
                    m.setNisn(rs.getString("nisn"));
                    m.setNamaKelas(rs.getString("nama_kelas_lengkap"));
                    m.setTingkat(rs.getObject("tingkat") == null ? null : rs.getInt("tingkat"));
                    return m;
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal mencari siswa hasil scan: " + e.getMessage());
        }
        return null;
    }

//    ALTER TABLE siswa ADD FULLTEXT INDEX ft_siswa_nama (nama_siswa);
}
