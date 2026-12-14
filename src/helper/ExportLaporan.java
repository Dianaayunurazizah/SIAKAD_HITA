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
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import models.modelKartu;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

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

    public static void main(String[] args) {
        exportKartuPng(null, null, "c6025656-7e01-4a4d-84c3-9e877cf57e7e", "kartu_tes");
    }

}
