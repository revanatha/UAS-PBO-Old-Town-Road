/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.oldtownroad.model;

public class KudaPekerja extends Kuda {
    private static final long serialVersionUID = 1L;
    private int kapasitasBeban; // kg

    public KudaPekerja(
            String id, 
            int umur, 
            String warna, 
            double hargaDasar,
            JenisKelamin jenisKelamin, 
            int kapasitasBeban
    ) 
    {
        super(id, umur, warna, hargaDasar, jenisKelamin);
        setKapasitasBeban(kapasitasBeban);
    }

    public int getKapasitasBeban() {
        return kapasitasBeban;
    }

    public void setKapasitasBeban(int kapasitasBeban) {
        if (kapasitasBeban <= 0) {
            throw new IllegalArgumentException("Kapasitas beban harus lebih dari 0");
        }
        this.kapasitasBeban = kapasitasBeban;
    }

    @Override
    public String getJenis() {
        return "Pekerja";
    }

    @Override
    public double hitungHarga() {
        return getHargaDasar() + kapasitasBeban * 20000;
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
        System.out.println("Kapasitas     : " + kapasitasBeban + " kg");
    }
}
