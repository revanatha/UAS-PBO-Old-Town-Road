/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.oldtownroad.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author Kelompok 7
 */
public class Transaksi implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final String idTransaksi;
    private final String idKuda;
    private final String jenisKuda;
    private final String idPembeli;
    private final String namaPembeli;
    private final double hargaJual;
    private final LocalDateTime waktu = LocalDateTime.now();
    
    public Transaksi(String idTransaksi, Kuda kuda, Pembeli pembeli) {
        this.idTransaksi = idTransaksi;
        this.idKuda = kuda.getId();
        this.jenisKuda = kuda.getJenis();
        this.idPembeli = pembeli.getIdPembeli();
        this.namaPembeli = pembeli.getNamaPembeli();
        this.hargaJual = kuda.hitungHarga();
    }
    
    public String getIdTransaksi() { return idTransaksi; }
    public String getIdKuda() { return idKuda; }
    public String getJenisKuda() { return jenisKuda; }
    public String getIdPembeli() { return idPembeli; }
    public String getNamaPembeli() { return namaPembeli; }
    public double getHargaJual() { return hargaJual; }
    public String getWaktu() {
        return waktu.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
    }
    
    public String getNota() {
        return "No. Transaksi : " + idTransaksi
                + "\nPembeli       : " + namaPembeli + " (" + idPembeli + ")"
                + "\nKuda          : " + jenisKuda + " (" + idKuda + ")"
                + "\nHarga Jual    : " + Kuda.formatRupiah(hargaJual)
                + "\nStatus        : Penjualan berhasil.";
    }

    public String getBarisLog() {
        return "ID Transaksi: " + idTransaksi + " | Pembeli: " + namaPembeli + " (" + idPembeli + ")"
                + " | Kuda: " + jenisKuda + " (" + idKuda + ")"
                + " | Harga: " + hargaJual + "\n";
    }
}
