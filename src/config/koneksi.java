/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
/**
 *
 * @author Acer
 */
public class koneksi {
    private  static Connection mysqlconfig;
    public static Connection koneksi(){
        
        try {
            String url
                    = "jdbc:mysql://localhost:3306/siakadhitakelompok2";

            //username db
            String user = "root";

            //password db
            String pass = "";

            //membuka koneksi ke database dan menyimpannya di variable mysqlconfig
            mysqlconfig = DriverManager.getConnection(url, user, pass);
        } catch (SQLException sQLException) {
            //menampilkan pesan error jika gagal
            System.err.println(sQLException.getMessage());
        }
        //mengembalikan objek koneksi jika nul
        return mysqlconfig;
    }
    public static void main(String[] args) {
        Connection c = koneksi();
        System.out.println(c != null ? "koneksi berhasil" : "koneksi gagal");
    }
           
}
