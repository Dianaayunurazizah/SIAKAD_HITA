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
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 *
 * @author ASUS
 */
public class modelKopSekolah {
    private static final String FOLDER_LOGO = "foto/logo/";

    // Hasilnya langsung berupa parameter untuk kop_surat.jrxml dan blok tanda tangan
    public Map<String, Object> dataKop() throws Exception {
        String sql = "SELECT s.nama_yayasan, s.nama_sekolah, s.npsn, s.sk_izin_operasional, "
                + "s.alamat, s.desa, s.kecamatan, s.kabupaten, s.provinsi, s.email, "
                + "s.no_telepon, s.logo, g.nama_guru, g.nip_niy "
                + "FROM sekolah s LEFT JOIN guru g ON g.id_guru = s.id_guru "
                + "ORDER BY s.id_sekolah LIMIT 1";

        Map<String, Object> p = new HashMap<>();
        try (Connection conn = koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                throw new Exception("Data sekolah belum diisi.");
            }
            String sk = ada(rs.getString("sk_izin_operasional"))
                    ? "SK IZIN OPERASIONAL : " + rs.getString("sk_izin_operasional") + " / " : "";

            p.put("NAMA_YAYASAN", teks(rs.getString("nama_yayasan")));
            p.put("NAMA_SEKOLAH", teks(rs.getString("nama_sekolah")));
            p.put("SK_NPSN", sk + "NPSN : " + teks(rs.getString("npsn")));
            p.put("ALAMAT_KOP", gabung(" ",
                    rs.getString("alamat"),
                    awalan("Desa ", rs.getString("desa")),
                    awalan("Kec ", rs.getString("kecamatan")),
                    awalan("Kab ", rs.getString("kabupaten")),
                    awalan("Prov. ", rs.getString("provinsi"))));
            p.put("KONTAK_KOP", gabung("   |   ",
                    rs.getString("email"), awalan("WA ", rs.getString("no_telepon"))));
            p.put("LOGO_SEKOLAH", pathLogo(rs.getString("logo")));

            String kota = teks(rs.getString("kabupaten"));
            String tgl = new SimpleDateFormat("d MMMM yyyy", new Locale("id", "ID")).format(new Date());
            p.put("TTD_KOTA_TANGGAL", kota.isEmpty() ? tgl : kota + ", " + tgl);
            p.put("KEPALA_SEKOLAH", teks(rs.getString("nama_guru")));
            p.put("NIP_KEPALA", ada(rs.getString("nip_niy")) ? "NIP/NIY. " + rs.getString("nip_niy") : "");
        }
        return p;
    }

    private static boolean ada(String s) { return s != null && !s.trim().isEmpty(); }
    private static String teks(String s) { return s == null ? "" : s.trim(); }
    private static String awalan(String a, String s) { return ada(s) ? a + s.trim() : null; }

    private static String gabung(String pemisah, String... bagian) {
        StringBuilder sb = new StringBuilder();
        for (String b : bagian) {
            if (ada(b)) {
                if (sb.length() > 0) sb.append(pemisah);
                sb.append(b.trim());
            }
        }
        return sb.toString();
    }

    private static String pathLogo(String dariDb) {
        if (!ada(dariDb)) return null;
        File f = new File(dariDb);
        if (!f.exists()) f = new File(FOLDER_LOGO + dariDb);
        return f.exists() ? f.getPath() : null;
    }
}
