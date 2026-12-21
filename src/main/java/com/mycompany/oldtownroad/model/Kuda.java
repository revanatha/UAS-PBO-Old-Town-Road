/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.oldtownroad.model;

import java.io.Serializable;
import java.util.Locale;

/**
 *
 * @author Kelompok 7
 */

public abstract class Kuda implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public static final String POLA_ID = "[A-Z]{2}\\d{3}";
    public static final int UMUR_MAKS = 50;
    private static final String CATATAN_DEFAULT = "-";
    
    private String id;
    private int umur;
    private String warna;
    private double hargaDasar;
    private JenisKelamin jenisKelamin;
    private StatusKuda status;
    private String catatan = CATATAN_DEFAULT;
    
    public Kuda(String id, int umur, String warna, double hargaDasar, JenisKelamin jenisKelamin) {
        if (id == null || !id.trim().matches(POLA_ID)) {
            throw new IllegalArgumentException("ID kuda harus berformat 2 huruf kapital + 3 angka (contoh: KB001).");
        }
        this.id = id.trim();
        setUmur(umur);
        setWarna(warna);
        setHargaDasar(hargaDasar);
        setJenisKelamin(jenisKelamin);
        this.status = StatusKuda.TERSEDIA;
    }
    
    public String getId() { return id; }
    public int getUmur() { return umur; }
    public String getWarna() { return warna; }
    public double getHargaDasar() { return hargaDasar; }
    public JenisKelamin getJenisKelamin() { return jenisKelamin; }
    public StatusKuda getStatus() { return status; }
    
    public String getCatatan() {
        return (catatan == null || catatan.isBlank()) ? CATATAN_DEFAULT : catatan;
    }

    public void setUmur(int umur) {
        if (umur < 0 || umur > UMUR_MAKS) {
            throw new IllegalArgumentException("Umur harus 0 sampai " + UMUR_MAKS + " tahun.");
        }
        this.umur = umur;
    }
    
    public void setWarna(String warna) {
        if (warna == null || warna.isBlank()) {
            throw new IllegalArgumentException("Warna harus diisi.");
        }
        this.warna = warna.trim();
    }
    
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
    
    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public abstract String getJenis();
    public abstract double hitungHarga();
    public abstract String getSpesifikasi();
    
    public String getDetailLengkap() {
        return "ID            : " + id
                + "\nJenis         : " + getJenis()
                + "\nUmur          : " + umur + " tahun"
                + "\nWarna         : " + warna
                + "\nJenis Kelamin : " + jenisKelamin
                + "\nSpesifikasi   : " + getSpesifikasi()
                + "\nHarga Dasar   : " + formatRupiah(hargaDasar)
                + "\nHarga Jual    : " + formatRupiah(hitungHarga())
                + "\nStatus        : " + status
                + "\nCatatan       : " + getCatatan();
    }
    
    public boolean isTersedia() {
        return status == StatusKuda.TERSEDIA;
    }
    
    public String getInfoTeks() {
        return String.format("[%s] %s | %s | %s | %s",
                getJenis(), id, warna, jenisKelamin, formatRupiah(hitungHarga()));
    }

    public static String formatRupiah(double nilai) {
        return "Rp" + String.format(Locale.US, "%,.0f", nilai).replace(',', '.');
    }
}
