/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package helper;

import java.awt.Color;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 *
 * @author ASUS
 */
public class agendaUI {

    private static final Locale ID = new Locale("id", "ID");

    public static final String[] JENIS = {"libur_nasional", "libur_sekolah", "ujian", "acara"};
    public static final String[] LABEL_JENIS = {"Libur nasional", "Libur sekolah", "Ujian (UTS/UAS)", "Acara"};

    public static String labelJenis(String jenis) {
        switch (jenis) {
            case "libur_nasional":
                return "Libur nasional";
            case "libur_sekolah":
                return "Libur sekolah";
            case "ujian":
                return "Ujian";
            default:
                return "Acara";
        }
    }

    public static String labelEfek(String efek) {
        switch (efek) {
            case "libur_total":
                return "Libur total";
            case "ujian":
                return "Ujian";
            default:
                return "Normal";
        }
    }

    // warna latar chip dan badge
    public static Color latar(String jenis) {
        switch (jenis) {
            case "libur_nasional":
                return new Color(254, 226, 226);
            case "libur_sekolah":
                return new Color(255, 237, 213);
            case "ujian":
                return new Color(237, 233, 254);
            default:
                return new Color(219, 234, 254);
        }
    }

    // warna teks di atas latar
    public static Color teks(String jenis) {
        switch (jenis) {
            case "libur_nasional":
                return new Color(185, 28, 28);
            case "libur_sekolah":
                return new Color(154, 52, 18);
            case "ujian":
                return new Color(91, 33, 182);
            default:
                return new Color(30, 64, 175);
        }
    }

    // warna garis kiri dan titik legenda
    public static Color garis(String jenis) {
        switch (jenis) {
            case "libur_nasional":
                return new Color(220, 38, 38);
            case "libur_sekolah":
                return new Color(194, 65, 12);
            case "ujian":
                return new Color(124, 58, 237);
            default:
                return new Color(37, 99, 235);
        }
    }

    // contoh: "10 Nov", "9-13 Nov", "30 Nov - 2 Des"
    public static String periode(Date mulai, Date selesai) {
        if (mulai == null || selesai == null) {
            return "-";
        }
        LocalDate a = mulai.toLocalDate();
        LocalDate b = selesai.toLocalDate();
        DateTimeFormatter dm = DateTimeFormatter.ofPattern("d MMM", ID);
        if (a.equals(b)) {
            return a.format(dm);
        }
        if (a.getMonth() == b.getMonth() && a.getYear() == b.getYear()) {
            return a.getDayOfMonth() + "-" + b.format(dm);
        }
        return a.format(dm) + " - " + b.format(dm);
    }
}
