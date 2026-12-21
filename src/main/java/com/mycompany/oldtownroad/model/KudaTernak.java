/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.oldtownroad.model;

/**
 *
 * @author Kelompok 7
 */
public class KudaTernak extends Kuda {
    private static final long serialVersionUID = 1L;
    private int produktivitas; // skala 1-10

    public KudaTernak(
            String id, 
            int umur, 
            String warna, 
            double hargaDasar,
            JenisKelamin jenisKelamin, 
            int produktivitas
    ) 
   
    {
        super(id, umur, warna, hargaDasar, jenisKelamin);
        setProduktivitas(produktivitas);
    }

    public int getProduktivitas() {
        return produktivitas;
    }

    public void setProduktivitas(int produktivitas) {
        if (produktivitas < 1 || produktivitas > 10) {
            throw new IllegalArgumentException("Produktivitas harus 1 sampai 10");
        }
        this.produktivitas = produktivitas;
    }

    @Override
    public String getJenis() {
        return "Ternak";
    }

    @Override
    public double hitungHarga() {
        return getHargaDasar() + produktivitas * 1_500_000;
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
        System.out.println("Produktivitas : " + produktivitas + "/10");
    }
}