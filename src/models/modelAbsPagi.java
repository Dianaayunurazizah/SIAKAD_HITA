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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.swing.JOptionPane;

/**
 *
 * @author Acer
 */
public class modelAbsPagi {

    private String idAbsensiPagi, tanggal, jamAbsensi, status, metode, keterangan, idSiswa;

    private String namaSiswa, nisn, namaKelas;

    public modelAbsPagi() {
    }

    public modelAbsPagi(String idAbsensiPagi, String tanggal, String jamAbsensi, String status, String metode, String keterangan, String idSiswa, String namaSiswa, String nisn, String namaKelas) {
        this.idAbsensiPagi = idAbsensiPagi;
        this.tanggal = tanggal;
        this.jamAbsensi = jamAbsensi;
        this.status = status;
        this.metode = metode;
        this.keterangan = keterangan;
        this.idSiswa = idSiswa;
        this.namaSiswa = namaSiswa;
        this.nisn = nisn;
        this.namaKelas = namaKelas;
    }

    public String getIdAbsensiPagi() {
        return idAbsensiPagi;
    }

    public void setIdAbsensiPagi() {
        this.idAbsensiPagi = UUID.randomUUID().toString();
    }

    public String getTanggal() {
        return tanggal;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    public String getJamAbsensi() {
        return jamAbsensi;
    }

    public void setJamAbsensi(String jamAbsensi) {
        this.jamAbsensi = jamAbsensi;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMetode() {
        return metode;
    }

    public void setMetode(String metode) {
        this.metode = metode;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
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
    
//    public boolean tambah() {
//       String sql = "INSERT" 
//    }

}
