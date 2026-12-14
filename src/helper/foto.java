/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package helper;

import java.io.File;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 *
 * @author ASUS
 */
public class foto {

    // Salin file ke folder tujuan, kembalikan path hasil salinan (null jika sourcePath kosong)
    public static String salin(String sourcePath, String folder, String prefix) throws Exception {
        if (sourcePath == null || sourcePath.trim().isEmpty()) {
            return null;
        }

        File sourceFile = new File(sourcePath);
        File folderTujuan = new File(folder);
        if (!folderTujuan.exists()) {
            folderTujuan.mkdirs();
        }

        String ext = sourcePath.substring(sourcePath.lastIndexOf('.') + 1).toLowerCase();
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
        File fileTujuan = new File(folderTujuan, prefix + "-" + timestamp + "." + ext);

        Files.copy(sourceFile.toPath(), fileTujuan.toPath());
        return fileTujuan.getPath();
    }

    // Hapus file (dipakai kalau simpan ke database gagal)
    public static void hapus(String path) {
        if (path != null) {
            new File(path).delete();
        }
    }

//    // Tampilkan gambar ke JLabel sebagai preview
//    public static void preview(JLabel label, String path) {
//        if (path == null || path.isEmpty() || !new File(path).exists()) {
//            label.setIcon(null);   // tidak ada foto atau file tidak ditemukan
//            return;
//        }
//
//        // Ukuran label bisa masih 0 kalau belum tampil, jadi pakai preferred size sebagai cadangan
//        int w = label.getWidth() > 0 ? label.getWidth() : label.getPreferredSize().width;
//        int h = label.getHeight() > 0 ? label.getHeight() : label.getPreferredSize().height;
//
//        try {
//            BufferedImage img = ImageIO.read(new File(path));    // tanpa cache
//            if (img == null) {
//                label.setIcon(null);
//                return;
//            }
//            double skala = Math.min((double) w / img.getWidth(), (double) h / img.getHeight());
//            int lebar = Math.max(1, (int) (img.getWidth() * skala));
//            int tinggi = Math.max(1, (int) (img.getHeight() * skala));
//            label.setIcon(new ImageIcon(img.getScaledInstance(lebar, tinggi, Image.SCALE_SMOOTH)));
//            label.setText("");
//        } catch (IOException e) {
//            label.setIcon(null);
//        }
//    }
    // Muat gambar dan kecilkan proporsional agar muat di kotak w x h.
    // Aman dipanggil di thread latar belakang.
    public static ImageIcon muat(String path, int w, int h) {
        if (path == null || path.trim().isEmpty() || w <= 0 || h <= 0) {
            return null;
        }
        File f = new File(path);
        if (!f.exists()) {
            return null;
        }
        try {
            BufferedImage img = ImageIO.read(f);            // tanpa cache, selalu file terbaru
            if (img == null) {
                return null;
            }
            double skala = Math.min((double) w / img.getWidth(), (double) h / img.getHeight());
            int lebar = Math.max(1, (int) (img.getWidth() * skala));
            int tinggi = Math.max(1, (int) (img.getHeight() * skala));
            return new ImageIcon(img.getScaledInstance(lebar, tinggi, Image.SCALE_SMOOTH));
        } catch (IOException e) {
            return null;
        }
    }

    // Tampilkan ke label dengan ukuran tertentu
    public static void preview(JLabel label, String path, int w, int h) {
        ImageIcon icon = muat(path, w, h);
        label.setIcon(icon);
        if (icon != null) {
            label.setText("");
        }
    }

    // Tampilkan ke label sesuai ukuran label saat ini (dipakai popUpGuru dan popUpSiswa)
    public static void preview(JLabel label, String path) {
        preview(label, path, label.getWidth(), label.getHeight());
    }
}
