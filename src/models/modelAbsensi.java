/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.util.UUID;
/**
 *
 * @author Acer
 */
public class modelAbsensi {
    // Atribut bersama (protected agar bisa diakses langsung oleh subclass)
    protected String tanggal;
    protected String status;
    protected String keterangan;

    public modelAbsensi() {
    }

    public modelAbsensi(String tanggal, String status, String keterangan) {
        this.tanggal = tanggal;
        this.status = status;
        this.keterangan = keterangan;
    }

    // Getter & Setter bersama
    public String getTanggal() {
        return tanggal;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    // --- Helper bersama agar tidak duplikasi di tiap subclass ---

    /** Generate UUID 10 karakter (sesuai aturan proyek) */
    protected String generateId10() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    /** Ubah string kosong / spasi menjadi null (aman untuk kolom TIME/keterangan di MySQL) */
    protected String kosongJadiNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    /** Konversi label tampilan ("Hadir") ke kode database ("H") */
    public static String kodeStatus(String label) {
        if (label == null) {
            return null;
        }
        switch (label.trim().toLowerCase()) {
            case "hadir":
                return "H";
            case "izin":
                return "I";
            case "sakit":
                return "S";
            case "alpa":
            case "alpha":
                return "A";
            case "terlambat":
                return "T";
            default:
                return label.trim();
        }
    }

    /** Konversi kode database ("H") ke label tampilan ("Hadir") */
    public static String labelStatus(String kode) {
        if (kode == null) {
            return "-";
        }
        switch (kode.trim().toUpperCase()) {
            case "H":
                return "Hadir";
            case "I":
                return "Izin";
            case "S":
                return "Sakit";
            case "A":
                return "Alpa";
            case "T":
                return "Terlambat";
            default:
                return kode;
        }
    }

    // --- Method CRUD default (bisa di-override oleh tiap subclass) ---
    public boolean tambah() {
        return false;
    }

    public boolean ubah() {
        return false;
    }

    public boolean hapus() {
        return false;
    }
}
