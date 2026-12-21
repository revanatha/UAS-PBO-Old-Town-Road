/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.oldtownroad.model;

/**
 *
 * @author Kelompok 7
 */
public class KudaPolo extends Kuda implements BersertifikatResmi {
    private static final long serialVersionUID = 1L;
    private int kelincahan; // skala 1-10

    public KudaPolo(
            String id, 
            int umur, 
            String warna, 
            double hargaDasar,
            JenisKelamin jenisKelamin,
            int kelincahan
    ) 
    
    {
        super(id, umur, warna, hargaDasar, jenisKelamin);
        setKelincahan(kelincahan);
    }

    public int getKelincahan() {
        return kelincahan;
    }

    public void setKelincahan(int kelincahan) {
        if (kelincahan < 1 || kelincahan > 10) {
            throw new IllegalArgumentException("Kelincahan harus 1 sampai 10");
        }
        this.kelincahan = kelincahan;
    }

    @Override
    public String getJenis() {
        return "Polo";
    }

    @Override
    public double hitungHarga() {
        return getHargaDasar() + kelincahan * 2_000_000;
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
        System.out.println("Kelincahan    : " + kelincahan + "/10");
    }
    
    @Override
    public void buatSertifikat() {
        System.out.println("Sertifikat Tingkat Kemampuan Polo Kuda " + getId());
    }
}