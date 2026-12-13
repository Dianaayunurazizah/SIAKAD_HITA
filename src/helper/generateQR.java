/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package helper;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author ASUS
 */
public class generateQR {

    public static final String FOLDER = "foto/qr";

    // Buat file QR dari id siswa, kembalikan path relatifnya (yang disimpan di database)
    public static String buat(String idSiswa) throws Exception {
        File dir = new File(FOLDER);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Folder QR tidak bisa dibuat: " + dir.getAbsolutePath());
        }

        String path = FOLDER + "/" + idSiswa + ".png";

        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 1);

        BitMatrix matrix = new MultiFormatWriter()
                .encode(idSiswa, BarcodeFormat.QR_CODE, 400, 400, hints);
        MatrixToImageWriter.writeToPath(matrix, "PNG", Paths.get(path));

        return path;
    }

    // Hapus file QR (dipakai saat rollback), aman dipanggil dengan path null
    public static void hapus(String path) {
        if (path == null) {
            return;
        }
        File f = new File(path);
        if (f.exists() && !f.delete()) {
            System.out.println("Gagal menghapus file QR: " + path);
        }
    }
}
