/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

/**
 *
 * @author Acer
 */
public class modelMapel {
String idMapel, namaMapel, statusMapel;

    public modelMapel(String idMapel, String namaMapel, String statusMapel) {
        this.idMapel = idMapel;
        this.namaMapel = namaMapel;
        this.statusMapel = statusMapel;
    }

    public modelMapel() {
    }

    public String getIdMapel() {
        return idMapel;
    }

    public void setIdMapel(String idMapel) {
        this.idMapel = idMapel;
    }

    public String getNamaMapel() {
        return namaMapel;
    }

    public void setNamaMapel(String namaMapel) {
        this.namaMapel = namaMapel;
    }

    public String getStatusMapel() {
        return statusMapel;
    }

    public void setStatusMapel(String statusMapel) {
        this.statusMapel = statusMapel;
    }


}
