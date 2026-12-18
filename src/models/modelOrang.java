/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.util.Date;

/**
 *
 * @author ASUS
 */
public abstract class modelOrang {

    protected String nama;
    protected String jenisKelamin;
    protected String tempatLahir;
    protected Date tanggalLahir;
    protected String alamat;
    protected String noTelepon;
    protected String foto;
    protected String idPengguna;
    protected String email;
    protected String opsiAkun;

    public modelOrang() {
    }
    
    public modelOrang(String nama, String jenisKelamin, String tempatLahir,
            Date tanggalLahir, String alamat, String noTelepon,
            String foto, String idPengguna) {
        this.nama = nama;
        this.jenisKelamin = jenisKelamin;
        this.tempatLahir = tempatLahir;
        this.tanggalLahir = tanggalLahir;
        this.alamat = alamat;
        this.noTelepon = noTelepon;
        this.foto = foto;
        this.idPengguna = idPengguna;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }

    public void setTempatLahir(String tempatLahir) {
        this.tempatLahir = tempatLahir;
    }

    public void setTanggalLahir(Date tanggalLahir) {
        this.tanggalLahir = tanggalLahir;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public void setIdPengguna(String idPengguna) {
        this.idPengguna = idPengguna;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setOpsiAkun(String opsiAkun) {
        this.opsiAkun = opsiAkun;
    }

    public String getNama() {
        return nama;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public String getTempatLahir() {
        return tempatLahir;
    }

    public Date getTanggalLahir() {
        return tanggalLahir;
    }

    public String getAlamat() {
        return alamat;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public String getFoto() {
        return foto;
    }

    public String getIdPengguna() {
        return idPengguna;
    }

    public String getEmail() {
        return email;
    }

    public String getOpsiAkun() {
        return opsiAkun;
    }
    
    // Method abstrak untuk polimorfisme
    public abstract String getIdentitasUtama();
    
}
