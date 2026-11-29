/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 *
 * @author Acer
 */
public class modelGuru {
    private String idGuru, nipNiy, namaGuru, jenisKelamin, tmptLahir, alamat, 
            noTelepon, fotoGuru, ttdGuru, status, idPengguna;
    private Date tanggalLahir;

    public modelGuru() {
    }

    public modelGuru(String idGuru, String nipNiy, String namaGuru, String jenisKelamin, String tmptLahir, String alamat, String noTelepon, String fotoGuru, String ttdGuru, String status, String idPengguna, Date tanggalLahir) {
        this.idGuru = idGuru;
        this.nipNiy = nipNiy;
        this.namaGuru = namaGuru;
        this.jenisKelamin = jenisKelamin;
        this.tmptLahir = tmptLahir;
        this.alamat = alamat;
        this.noTelepon = noTelepon;
        this.fotoGuru = fotoGuru;
        this.ttdGuru = ttdGuru;
        this.status = status;
        this.idPengguna = idPengguna;
        this.tanggalLahir = tanggalLahir;
    }

    public void setIdGuru() {
        this.idGuru = UUID.randomUUID().toString();
    }

    public void setNipNiy(String nipNiy) {
        this.nipNiy = nipNiy;
    }

    public void setNamaGuru(String namaGuru) {
        
        this.namaGuru = namaGuru;
    }

    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }

    public void setTmptLahir(String tmptLahir) {
        this.tmptLahir = tmptLahir;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public void setFotoGuru(String fotoGuru) {
        this.fotoGuru = fotoGuru;
    }

    public void setTtdGuru(String ttdGuru) {
        this.ttdGuru = ttdGuru;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setIdPengguna(String idPengguna) {
        this.idPengguna = idPengguna;
    }

    public void setTanggalLahir(Date tanggalLahir) {
        this.tanggalLahir = tanggalLahir;
    }

    public String getIdGuru() {
        return idGuru;
    }

    public String getNipNiy() {
        return nipNiy;
    }

    public String getNamaGuru() {
        return namaGuru;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public String getTmptLahir() {
        return tmptLahir;
    }

    public String getAlamat() {
        return alamat;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public String getFotoGuru() {
        return fotoGuru;
    }

    public String getTtdGuru() {
        return ttdGuru;
    }

    public String getStatus() {
        return status;
    }

    public String getIdPengguna() {
        return idPengguna;
    }

    public Date getTanggalLahir() {
        return tanggalLahir;
    }
    
    
    //variabel untuk menyimpan nilai status akun tidak dibuat
    public modelPengguna pengguna;

    public void setPengguna(modelPengguna pengguna) {
        this.pengguna = pengguna;
    }

    public modelPengguna getPengguna() {
        return pengguna;
    }
    
    public enum StatusAkun{
        TIDAK_DIBUAT, AKTIF, NONAKTIF
    }
    private StatusAkun akun = StatusAkun.TIDAK_DIBUAT;
    private String pesanError = "";

    public void setAkun(StatusAkun akun) {
        this.akun = akun;
    }
    
    public StatusAkun getAkun() {
        return akun;
    }

    public String getPesanError() {
        return pesanError;
    }
    
//    public boolean tambahGuru(){
//        Connection conn = null;
//        conn = koneksi.getConnection();
//        conn.setAutoCommit(true);
//        
//        if (pengguna != null){
//            pengguna.tambah();
//            idPengguna = pengguna.getIdPengguna();
//        }
//    }
    
}
