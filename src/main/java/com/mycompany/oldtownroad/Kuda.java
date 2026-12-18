/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.oldtownroad;

import java.io.Serializable;

/**
 *
 * @author Kelompok 7
 */

public abstract class Kuda implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private int umur;
    private String warna;
    private double hargaDasar;
    private JenisKelamin jenisKelamin;
    private StatusKuda status;
    
    public Kuda(String id, int umur, String warna, double hargaDasar, JenisKelamin jenisKelamin) {
        this.id = id;
        this.umur = umur;
        this.warna = warna;
        setHargaDasar(hargaDasar);
        this.jenisKelamin = jenisKelamin;
        this.status = StatusKuda.TERSEDIA;
    }
    
    public String getId() { return id; }
    public int getUmur() { return umur; }
    public String getWarna() { return warna; }
    public double getHargaDasar() { return hargaDasar; }
    public JenisKelamin getJenisKelamin() { return jenisKelamin; }
    public StatusKuda getStatus() { return status; }
    
    public void setHargaDasar(double hargaDasar) {
        if (hargaDasar <= 0) {
            throw new IllegalArgumentException("Harga harus lebih dari 0");
        }
        this.hargaDasar = hargaDasar;
    }
    
    public void setJenisKelamin(JenisKelamin jenisKelamin) { 
        this.jenisKelamin = jenisKelamin; 
    }

    public void setStatus(StatusKuda status) { 
        this.status = status; 
    }

    public abstract String getJenis();
    public abstract double hitungHarga();
    
    public void tampilkanInfo() {
        System.out.println("ID            : " + id);
        System.out.println("Jenis         : " + getJenis());
        System.out.println("Umur          : " + umur + " tahun");
        System.out.println("Warna         : " + warna);
        System.out.println("Jenis Kelamin : " + jenisKelamin);
        System.out.println("Harga Dasar   : Rp" + hargaDasar);
        System.out.println("Harga Jual    : Rp" + hitungHarga());
        System.out.println("Status        : " + status);
    }
}
