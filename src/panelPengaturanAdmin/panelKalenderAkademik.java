/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package panelPengaturanAdmin;

import java.awt.CardLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

/**
 *
 * @author ASUS
 */
public class panelKalenderAkademik extends javax.swing.JPanel {

    private final CardLayout kartu = new CardLayout();
    private final panelKalenderBulanan kalender = new panelKalenderBulanan();
    private panelJadwalUjian detailUjian;

    /**
     * Creates new form panelKalenderAkademik
     */
    public panelKalenderAkademik() {

        setLayout(kartu);
        add(kalender, "kalender");

        kalender.setBukaUjian(k -> {
            if (detailUjian != null) {
                remove(detailUjian);
            }
            detailUjian = new panelJadwalUjian(k, this::kembali);
            add(detailUjian, "ujian");
            kartu.show(this, "ujian");
        });

        // data selalu segar setiap menu Kalender dibuka
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                kalender.segarkan();
            }
        });
    }

    // dipanggil dari breadcrumb "Kalender Akademik" di panelJadwalUjian
    public void kembali() {
        kartu.show(this, "kalender");
        kalender.segarkan();
    }

}
