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

    // Tampilkan gambar ke JLabel sebagai preview
    public static void preview(JLabel label, String path) {
        if (path == null || path.isEmpty() || !new File(path).exists()) {
            label.setIcon(null);   // tidak ada foto atau file tidak ditemukan
            return;
        }
        
        ImageIcon icon = new ImageIcon(path);
        Image img = icon.getImage().getScaledInstance(
                label.getWidth(), label.getHeight(), Image.SCALE_SMOOTH);
        label.setIcon(new ImageIcon(img));
        label.setText("");
    }
}
