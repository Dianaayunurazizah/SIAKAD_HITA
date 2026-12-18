/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


import config.koneksi;
/**
 *
 * @author Eka Melawan ERROR
 */
public class modelDashboard {
 public static class SekolahInfo {
     public String nama, alamat, kontak;
 }  

public static class TahunAjaranAktif {
   public String tahun, semester; 
} 

public static class KehadiranHarian{
    public LocalDate tanggal;
    public int hadir, izin, sakit, alpa;
}

public static class Aktivitas {
    public Timestamp waktu;
    public String nama, peran, status;
}

private int hitung(String sql) {
    try (Connection c = koneksi.getConnection();
         PreparedStatement ps = c.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {
        if (rs.next()) return rs.getInt(1);
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return 0;
}

public int getTotalSiswa() {
    return hitung("SELECT COUNT(*) FROM siswa WHERE status_siswa = 'A'");
}

public int getTotalGuru(){
    return hitung("SELECT COUNT(*) FROM guru WHERE status_guru = 'A'");
}

public int getTotalKelas(){
    return hitung("SELECT COUNT(*) FROM kelas");
}

public int getTotalMapel(){
    return hitung("SELECT COUNT(*) FROM mapel WHERE status_mapel = 'A'");
}



public List<KehadiranHarian> getRekapKehadiranMingguan(){
    LocalDate akhir = LocalDate.now();
    LocalDate awal = akhir.minusDays(6);
    
    Map<LocalDate, KehadiranHarian> peta = new LinkedHashMap<>();
    for (int i = 0; i < 7; i++ ){
        KehadiranHarian k = new KehadiranHarian();
        k.tanggal = awal.plusDays(i);
        peta.put(k.tanggal, k);
    }
    
    String sql = "SELECT tanggal, "
            + "SUM(status = 'H') AS hadir, "
            + "SUM(status = 'I') AS izin, "
            + "SUM(status = 'S') AS sakit, "
            + "SUM(status = 'A') AS alpa "
            + "FROM absensi_pagi "
            + "WHERE tanggal BETWEEN ? AND ? "
            + "GROUP BY tanggal";
    
    try (Connection c = koneksi.getConnection();
        PreparedStatement ps = c.prepareStatement(sql)){
       ps.setDate(1, java.sql.Date.valueOf(awal));
        ps.setDate(2, java.sql.Date.valueOf(akhir)); 
                    try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
               KehadiranHarian k = peta.get(rs.getDate("tanggal").toLocalDate());
                    if (k != null) {
                   k.hadir =  rs.getInt("hadir");
                   k.izin = rs.getInt("izin");
                   k.sakit = rs.getInt("sakit");
                   k.alpa= rs.getInt("alpa");
                }
            }
            }  
    } catch (SQLException e){
        e.printStackTrace();
    }
    return new ArrayList<>(peta.values());
    
}

public List<Aktivitas> getAktivitasTerbaru(int limit){
 List<Aktivitas> list = new ArrayList<>();
 String sql = "SELECT * FROM ("
                + " SELECT TIMESTAMP(a.tanggal, a.jam_absensi) AS waktu, s.nama_siswa AS nama,"
                + "        'Siswa' AS peran, a.status AS status"
                + " FROM absensi_pagi a JOIN siswa s ON s.id_siswa = a.id_siswa"
                + " UNION ALL"
                + " SELECT TIMESTAMP(g.tanggal, COALESCE(g.jam_masuk, '00:00:00')) AS waktu, gr.nama_guru," 
         + "    'Guru', g.status"
         + " FROM absensi_guru g JOIN guru gr ON gr.id_guru = g.id_guru"
         + ") x ORDER BY waktu DESC LIMIT ?";
 
 try (Connection c = koneksi.getConnection();
        PreparedStatement ps = c.prepareStatement(sql)){
       ps.setInt(1, limit);
                    try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Aktivitas a = new Aktivitas();
             
                   a.waktu =  rs.getTimestamp("waktu");
                   a.nama=  rs.getString("nama");
                   a.peran =  rs.getString("peran");
                   a.status =  labelStatus(rs.getString("status"));
                   list.add(a);
            }
            }  
    } catch (SQLException e){
        e.printStackTrace();
    }
    return list;
    
}

private static String labelStatus(String kode){
    if(kode == null) return "-";
    switch (kode){
        case "H": return "Hadir";
        case "I": return "Izin";
        case "S": return "Sakit";
        case "A": return "Alpa";
        default: return kode;
    }
}

public SekolahInfo getInfoSekolah(){
    SekolahInfo s = new SekolahInfo();
    String sql = "SELECT nama_sekolah, alamat, desa, kecamatan, kabupaten, "
            + "website, email, no_telepon FROM sekolah LIMIT 1";
    
  try (Connection c = koneksi.getConnection();
        PreparedStatement ps = c.prepareStatement(sql)){
                    try (ResultSet rs = ps.executeQuery()) {
           if (rs.next()) {
               
              s.nama = rs.getString("nama_sekolah");
            s.alamat = gabung(", ",
                    rs.getString("alamat"),
                    rs.getString("desa"),
                    rs.getString("kecamatan"),
                    rs.getString("kabupaten"));

            s.kontak = gabung(" | ",
                    rs.getString("website"),
                    rs.getString("email"),
                    rs.getString("no_telepon"));
            }
            }  
    } catch (SQLException e){
        e.printStackTrace();
    }
    return s;
    
}
 
private static String gabung(String pemisah, String... bagian) {
    StringBuilder sb = new StringBuilder();
    for (String b : bagian) {
            if (b != null && !b.trim().isEmpty()) {
                if (sb.length() > 0) sb.append(pemisah);
                        sb.append(b.trim());
            }
        }
        return sb.toString();
    }
    
    public TahunAjaranAktif getTahunAjaranAktif(){
        TahunAjaranAktif t = new TahunAjaranAktif();
        
        String sql = "SELECT nama_tahun, semester FROM tahun_ajaran WHERE status = 'A' LIMIT 1";
        
     try (Connection c = koneksi.getConnection();
        PreparedStatement ps = c.prepareStatement(sql)){
                    try (ResultSet rs = ps.executeQuery()) {
           if (rs.next()) {
               
               t.tahun = rs.getString("nama_tahun");
               t.semester = "Ga".equals(rs.getString("semester")) ? "Ganjil" : "Genap";
               
            }
            }  
    } catch (SQLException e){
        e.printStackTrace();
    }
    return t;   
    }
    
    public static String getSalam(){
        int jam = java.time.LocalTime.now().getHour();
        if(jam < 11) return "Selamat Pagi";
        if(jam < 15) return "Selamat Siang";
        if(jam < 18) return "Selamat Sore";
        return "Selamat Malam";
    }
    
    public String getNamaPengguna(String idPengguna) {
        String sql = "SELECT nama_pengguna FROM pengguna WHERE id_pengguna = ?";
       try (Connection c = koneksi.getConnection();
        PreparedStatement ps = c.prepareStatement(sql)){
           ps.setString(1, idPengguna);
                    try (ResultSet rs = ps.executeQuery()) {
           if (rs.next()) {
               
               return rs.getString("nama_pengguna");  
            }
            }  
    } catch (SQLException e){
        e.printStackTrace();
    }
    return "";   
    } 
        
    public static class LogAktivitas {
        public String namaPengguna, aksi, keterangan;
        public Timestamp waktu;
    }

    public List<LogAktivitas> getLogAktivitasHariIni(int limit) {
        List<LogAktivitas> list = new ArrayList<>();
        String sql = "SELECT nama_pengguna, aksi, waktu, keterangan "
                + "FROM log_aktivitas "
                + "WHERE DATE(waktu) = CURDATE() "
                + "ORDER BY waktu DESC LIMIT ?";

        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LogAktivitas log = new LogAktivitas();
                    log.namaPengguna = rs.getString("nama_pengguna");
                    log.aksi = rs.getString("aksi");
                    log.waktu = rs.getTimestamp("waktu");
                    log.keterangan = rs.getString("keterangan");
                    list.add(log);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
  }


