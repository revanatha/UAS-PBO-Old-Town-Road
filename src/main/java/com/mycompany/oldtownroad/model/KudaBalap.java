/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.oldtownroad.model;

public class KudaBalap extends Kuda implements BersertifikatResmi {
    private static final long serialVersionUID = 1L;
    private int kecepatanMaks; //kmperjam(?) ya??

    public KudaBalap(
            String id, 
            int umur, 
            String warna, 
            double hargaDasar,
            JenisKelamin jenisKelamin, 
            int kecepatanMaks) 
    
    {
        super(id, umur, warna, hargaDasar, jenisKelamin);
        setKecepatanMaks(kecepatanMaks);
    }

    public int getKecepatanMaks() {
        return kecepatanMaks;
    }

    public void setKecepatanMaks(int kecepatanMaks) {
        if (kecepatanMaks <= 0) {
            throw new IllegalArgumentException("Kecepatan harus lebih dari 0");
        }
        this.kecepatanMaks = kecepatanMaks;
    }

    @Override
    public String getJenis() {
        return "Balap";
    }

    @Override
    public double hitungHarga() {
        return getHargaDasar() + kecepatanMaks * 500_000;
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
        System.out.println("Kecepatan     : " + kecepatanMaks + " km/jam");
    }
    
    @Override
    public void buatSertifikat() {
        System.out.println("Sertifikat Silsilah dan Catatan Lari Kuda " + getId());
    }
}
