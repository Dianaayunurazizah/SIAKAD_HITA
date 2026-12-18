/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package helper;

import java.awt.Component;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Callable;
import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import models.modelKartu;
import models.modelKopSekolah;
import models.modelLaporanGuru;
import models.modelLaporanMapel;
import models.modelLaporanPagi;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration;

/**
 *
 * @author ASUS
 */
public class ExportLaporan {

    // Ukuran ini harus sama dengan desain di kartu_siswa.jrxml
    private static final int MARGIN_KIRI = 35;
    private static final int MARGIN_ATAS = 30;
    private static final int TINGGI_BARIS = 154;       // tinggi band Detail 1
    private static final int TINGGI_KARTU = 153;
    private static final int LEBAR_KARTU = 496;        // kartu depan sampai ujung kartu belakang (253 + 243)
    private static final int BARIS_PER_HALAMAN = 5;
    private static final float DPI = 300f;

    private static JasperPrint isiLaporan(String lokasiJrxml,
            Map<String, Object> parameter, List<?> data) throws Exception {
        try (InputStream in = ExportLaporan.class.getResourceAsStream(lokasiJrxml)) {
            if (in == null) {
                throw new Exception("File template tidak ditemukan: " + lokasiJrxml);
            }
            JasperReport report = JasperCompileManager.compileReport(in);
            return JasperFillManager.fillReport(report, parameter,
                    new JRBeanCollectionDataSource(data));
        }
    }

    private static File pilihFile(Component parent, String ext,
            String deskripsi, String namaDefault) {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter(deskripsi, ext));
        fc.setSelectedFile(new File(namaDefault + "." + ext));
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith("." + ext)) {
            f = new File(f.getParentFile(), f.getName() + "." + ext);
        }
        if (f.exists() && JOptionPane.showConfirmDialog(parent,
                "File sudah ada. Timpa?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return null;
        }
        return f;
    }

    private static String urlResource(String lokasi) throws Exception {
        URL u = ExportLaporan.class.getResource(lokasi);
        if (u == null) {
            throw new Exception("File tidak ditemukan: " + lokasi);
        }
        return u.toString();
    }

    private static boolean kosong(Object o) {
        return o == null || o.toString().trim().isEmpty();
    }

    private static JasperPrint isiKartu(List<modelKartu> data) throws Exception {
        Map<String, Object> p = modelKartu.dataSekolah();   // NAMA_SEKOLAH, WEBSITE, LOGO_SEKOLAH
        p.put("BG_DEPAN", urlResource("/report/frame kts depan.png"));
        p.put("BG_BELAKANG", urlResource("/report/frame kts belakang.png"));
        return isiLaporan("/report/kartu_siswa.jrxml", p, data);
    }

    // kelas terisi  -> semua siswa aktif di kelas itu (misalnya "7A")
    // idSiswa terisi -> hanya siswa itu
    // keduanya null -> semua siswa aktif
    public static void exportKartuPng(Component parent, String kelas,
            String idSiswa, String namaDefault) {
        try {
            List<modelKartu> data = modelKartu.ambil(kelas, idSiswa);
            if (data.isEmpty()) {
                JOptionPane.showMessageDialog(parent, "Tidak ada siswa untuk dicetak.");
                return;
            }

            if (data.isEmpty()) {
                JOptionPane.showMessageDialog(parent, "Tidak ada siswa untuk dicetak.");
                return;
            }

            // Satu siswa: pilih nama file. Banyak siswa: pilih folder, nama file otomatis.
            File fileTunggal = null;
            File folder = null;
            if (data.size() == 1) {
                fileTunggal = pilihFile(parent, "png", "Gambar PNG (*.png)", namaDefault);
                if (fileTunggal == null) {
                    return;
                }
            } else {
                JFileChooser fc = new JFileChooser();
                fc.setDialogTitle("Pilih folder tujuan");
                fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
                if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
                    return;
                }
                folder = fc.getSelectedFile();
                if (!folder.exists() && !folder.mkdirs()) {
                    throw new Exception("Folder tidak bisa dibuat: " + folder);
                }
            }

            JasperPrint print = isiKartu(data);
            float zoom = DPI / 72f;
            int nomor = 0;

            for (int hal = 0; hal < print.getPages().size() && nomor < data.size(); hal++) {
                BufferedImage halaman = keBuffered(
                        JasperPrintManager.printPageToImage(print, hal, zoom));

                for (int baris = 0; baris < BARIS_PER_HALAMAN && nomor < data.size(); baris++) {
                    int x = Math.round(MARGIN_KIRI * zoom);
                    int y = Math.round((MARGIN_ATAS + baris * TINGGI_BARIS) * zoom);
                    int w = Math.round(LEBAR_KARTU * zoom);
                    int h = Math.round(TINGGI_KARTU * zoom);
                    BufferedImage kartu = halaman.getSubimage(x, y, w, h);

                    File tujuan = (fileTunggal != null) ? fileTunggal
                            : new File(folder, "kartu_" + data.get(nomor).getNisn() + ".png");
                    ImageIO.write(kartu, "png", tujuan);
                    nomor++;
                }
            }
            JOptionPane.showMessageDialog(parent, nomor + " kartu berhasil disimpan.");

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent, "Gagal membuat kartu: " + e.getMessage());
        }
    }

    private static BufferedImage keBuffered(Image img) {
        if (img instanceof BufferedImage) {
            return (BufferedImage) img;
        }
        BufferedImage b = new BufferedImage(img.getWidth(null), img.getHeight(null),
                BufferedImage.TYPE_INT_RGB);
        Graphics2D g = b.createGraphics();
        g.drawImage(img, 0, 0, null);
        g.dispose();
        return b;
    }

    // =====================================================
    // LAPORAN ABSENSI (guru, siswa pagi, mata pelajaran)
    // Data diambil oleh model (models/modelLaporan...), template tanpa query.
    // Kop surat = /report/kop_surat.jrxml, dipanggil sebagai subreport.
    // =====================================================
    // excel = true -> satu lembar panjang tanpa pemisah halaman
    private static JasperPrint isiAbsensi(String lokasiJrxml, Map<String, Object> parameter,
            List<?> data, boolean excel) throws Exception {
        Map<String, Object> p = new HashMap<>(parameter);
        p.putAll(new modelKopSekolah().dataKop());          // kop + tanda tangan dari tabel sekolah
        try (InputStream in = ExportLaporan.class.getResourceAsStream("/report/kop_surat.jrxml")) {
            if (in == null) {
                throw new Exception("File template tidak ditemukan: /report/kop_surat.jrxml");
            }
            p.put("SUBREPORT_KOP", JasperCompileManager.compileReport(in));
        }
        p.put(JRParameter.REPORT_LOCALE, new Locale("id", "ID"));
        if (excel) {
            p.put(JRParameter.IS_IGNORE_PAGINATION, Boolean.TRUE);
        }
        return isiLaporan(lokasiJrxml, p, data);
    }

    private static void simpanPdf(Component parent, JasperPrint print,
            String namaDefault) throws Exception {
        File f = pilihFile(parent, "pdf", "File PDF (*.pdf)", namaDefault);
        if (f == null) {
            return;
        }
        JasperExportManager.exportReportToPdfFile(print, f.getAbsolutePath());
        JOptionPane.showMessageDialog(parent, "PDF berhasil disimpan:\n" + f);
    }

    private static void simpanExcel(Component parent, JasperPrint print,
            String namaDefault, String namaSheet) throws Exception {
        File f = pilihFile(parent, "xlsx", "File Excel (*.xlsx)", namaDefault);
        if (f == null) {
            return;
        }
        JRXlsxExporter ex = new JRXlsxExporter();
        ex.setExporterInput(new SimpleExporterInput(print));
        ex.setExporterOutput(new SimpleOutputStreamExporterOutput(f));
        SimpleXlsxReportConfiguration cfg = new SimpleXlsxReportConfiguration();
        cfg.setOnePagePerSheet(false);
        cfg.setDetectCellType(true);
        cfg.setRemoveEmptySpaceBetweenRows(true);
        cfg.setRemoveEmptySpaceBetweenColumns(true);
        cfg.setWhitePageBackground(false);
        cfg.setSheetNames(new String[]{namaSheet});
        ex.setConfiguration(cfg);
        ex.exportReport();
        JOptionPane.showMessageDialog(parent, "Excel berhasil disimpan:\n" + f);
    }

    // Satu pintu untuk semua laporan absensi: siapkan data -> pilih file -> simpan
    private static void eksporAbsensi(Component parent, boolean excel, String namaFile,
            String namaSheet, Callable<JasperPrint> siapkan) {
        try {
            JasperPrint print = siapkan.call();
            if (print == null) {
                JOptionPane.showMessageDialog(parent, "Tidak ada data pada filter ini.");
                return;
            }
            if (excel) {
                simpanExcel(parent, print, namaFile, namaSheet);
            } else {
                simpanPdf(parent, print, namaFile);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent,
                    "Gagal export " + (excel ? "Excel" : "PDF") + ": " + e.getMessage());
        }
    }

    // ---------- Absensi Guru ----------
    // idKelas / idMapel null = semua
    private static JasperPrint siapkanGuru(boolean excel, String tglAwal, String tglAkhir,
            String idTahun, String idKelas, String idMapel,
            String periodeInfo, String filterInfo) throws Exception {
        List<modelLaporanGuru> data = new modelLaporanGuru()
                .tampilLaporan(tglAwal, tglAkhir, idTahun, idKelas, idMapel);
        if (data.isEmpty()) {
            return null;
        }
        Map<String, Object> p = new HashMap<>();
        p.put("PERIODE_INFO", periodeInfo);
        p.put("FILTER_INFO", filterInfo);
        return isiAbsensi("/report/laporan_absensi_guru.jrxml", p, data, excel);
    }

    public static void exportGuruPdf(Component parent, String tglAwal, String tglAkhir,
            String idTahun, String idKelas, String idMapel, String periodeInfo, String filterInfo) {
        eksporAbsensi(parent, false, "laporan_absensi_guru", "Absensi Guru",
                () -> siapkanGuru(false, tglAwal, tglAkhir, idTahun, idKelas, idMapel, periodeInfo, filterInfo));
    }

    public static void exportGuruExcel(Component parent, String tglAwal, String tglAkhir,
            String idTahun, String idKelas, String idMapel, String periodeInfo, String filterInfo) {
        eksporAbsensi(parent, true, "laporan_absensi_guru", "Absensi Guru",
                () -> siapkanGuru(true, tglAwal, tglAkhir, idTahun, idKelas, idMapel, periodeInfo, filterInfo));
    }

    // ---------- Absensi Siswa Pagi (satu bulan, per kelas) ----------
    // tglAwal/tglAkhir = awal & akhir satu bulan. idKelas null = semua kelas
    private static JasperPrint siapkanPagi(boolean excel, String tglAwal, String tglAkhir,
            String idTahun, String idKelas, String periodeInfo, String filterInfo) throws Exception {
        List<modelLaporanPagi> data = new modelLaporanPagi()
                .tampilLaporan(tglAwal, tglAkhir, idTahun, idKelas);
        if (data.isEmpty()) {
            return null;
        }
        Map<String, Object> p = new HashMap<>();
        p.put("PERIODE_INFO", periodeInfo);
        p.put("FILTER_INFO", filterInfo);
        p.put("JML_HARI", java.time.LocalDate.parse(tglAkhir).getDayOfMonth());  // kolom tgl 29-31
        return isiAbsensi("/report/laporan_absensi_siswa_pagi.jrxml", p, data, excel);
    }

    public static void exportPagiPdf(Component parent, String tglAwal, String tglAkhir,
            String idTahun, String idKelas, String periodeInfo, String filterInfo) {
        eksporAbsensi(parent, false, "laporan_absensi_pagi", "Absensi Pagi",
                () -> siapkanPagi(false, tglAwal, tglAkhir, idTahun, idKelas, periodeInfo, filterInfo));
    }

    public static void exportPagiExcel(Component parent, String tglAwal, String tglAkhir,
            String idTahun, String idKelas, String periodeInfo, String filterInfo) {
        eksporAbsensi(parent, true, "laporan_absensi_pagi", "Absensi Pagi",
                () -> siapkanPagi(true, tglAwal, tglAkhir, idTahun, idKelas, periodeInfo, filterInfo));
    }

    // ---------- Absensi Mata Pelajaran ----------
    // idTahun / namaKelas (mis. "VII A") / namaMapel null = semua
    private static JasperPrint siapkanMapel(boolean excel, String idTahun, String namaKelas,
            String namaMapel, String tahunInfo, String filterInfo) throws Exception {
        List<modelLaporanMapel> data = new modelLaporanMapel()
                .tampilLaporan(idTahun, namaKelas, namaMapel);
        if (data.isEmpty()) {
            return null;
        }
        Map<String, Object> p = new HashMap<>();
        p.put("TAHUN_INFO", tahunInfo);
        p.put("FILTER_INFO", filterInfo);
        return isiAbsensi("/report/laporan_absensi_mapel.jrxml", p, data, excel);
    }

    public static void exportMapelPdf(Component parent, String idTahun, String namaKelas,
            String namaMapel, String tahunInfo, String filterInfo) {
        eksporAbsensi(parent, false, "laporan_absensi_mapel", "Absensi Mapel",
                () -> siapkanMapel(false, idTahun, namaKelas, namaMapel, tahunInfo, filterInfo));
    }

    public static void exportMapelExcel(Component parent, String idTahun, String namaKelas,
            String namaMapel, String tahunInfo, String filterInfo) {
        eksporAbsensi(parent, true, "laporan_absensi_mapel", "Absensi Mapel",
                () -> siapkanMapel(true, idTahun, namaKelas, namaMapel, tahunInfo, filterInfo));
    }

    public static void main(String[] args) {
        exportKartuPng(null, null, "c6025656-7e01-4a4d-84c3-9e877cf57e7e", "kartu_tes");
    }

}
