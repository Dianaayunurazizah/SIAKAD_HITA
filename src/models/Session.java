/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

/**
 *
 * @author Acer
 */
public class Session {
    public static String idPengguna, username, namaPengguna, password, role, email, statusAktif;
    public static String fotoProfil;
    public static String idGuru, idSiswa, idKelas;

    public static boolean isLogin() {
        return idPengguna != null;
    }
}
