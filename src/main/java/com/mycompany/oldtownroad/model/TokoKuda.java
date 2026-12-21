/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.oldtownroad.model;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

/**
 *
 * @author Kelompok 7
 */
public class TokoKuda {
    public static final String NAMA_FILE_DATA = "data_tokokuda.dat";
    public static final String NAMA_FILE_LOG = "log_penjualan.txt";
    public static final int PANJANG_MINIMAL_NAMA_TOKO = 3;
    private static final String PESAN_LOG_KOSONG = "Belum ada riwayat penjualan.";

    private String namaToko;
    private ArrayList<Kuda> daftarKuda = new ArrayList<>();
    private HashMap<String, Pembeli> dataPembeli = new HashMap<>();
    private ArrayList<Transaksi> daftarTransaksi = new ArrayList<>();

    private final String fileData;
    private final String fileLog;
    
    public TokoKuda(String namaToko) {
        this(namaToko, NAMA_FILE_DATA, NAMA_FILE_LOG);
    }

    public TokoKuda(String namaToko, String fileData, String fileLog) {
        this.namaToko = namaToko;
        this.fileData = fileData;
        this.fileLog = fileLog;
    }
    
    public void tambahKuda(Kuda kuda) {
        if (isIdKudaTerdaftar(kuda.getId())) {
            throw new IllegalArgumentException("ID " + kuda.getId() + " sudah terdaftar (duplikasi ditolak).");
        }
        daftarKuda.add(kuda);
    }

    public Kuda cariKuda(String id) throws KudaTidakDitemukanException {
        for (Kuda k : daftarKuda) {
            if (k.getId().equalsIgnoreCase(id.trim())) {
                return k;
            }
        }
        throw new KudaTidakDitemukanException("Kuda dengan ID '" + id.trim() + "' tidak terdaftar di sistem.");
    }

    public void hapusKuda(String id) throws KudaTidakDitemukanException {
        daftarKuda.remove(cariKuda(id));
    }
    
    public boolean isIdKudaTerdaftar(String id) {
        for (Kuda k : daftarKuda) {
            if (k.getId().equalsIgnoreCase(id.trim())) {
                return true;
            }
        }
        return false;
    }

    public List<Kuda> getDaftarKuda() {
        return Collections.unmodifiableList(daftarKuda);
    }

    public List<Kuda> getKudaTersedia() {
        List<Kuda> hasil = new ArrayList<>();
        for (Kuda k : daftarKuda) {
            if (k.isTersedia()) {
                hasil.add(k);
            }
        }
        return hasil;
    }
    
    public void tambahPembeli(Pembeli pembeli) {
        if (dataPembeli.containsKey(pembeli.getIdPembeli())) {
            throw new IllegalArgumentException("ID " + pembeli.getIdPembeli() + " sudah terdaftar (duplikasi ditolak).");
        }
        dataPembeli.put(pembeli.getIdPembeli(), pembeli);
    }

    public List<Pembeli> getDaftarPembeli() {
        ArrayList<Pembeli> hasil = new ArrayList<>(dataPembeli.values());
        hasil.sort(Comparator.comparing(Pembeli::getIdPembeli));
        return Collections.unmodifiableList(hasil);
    }
    
    /**
     * Memproses penjualan. Jika log gagal ditulis, transaksi sudah terlanjur tercatat di memori.
     *
     * @return teks nota untuk ditampilkan oleh Controller
     * @throws IllegalStateException jika kuda sudah tidak tersedia
     * @throws IOException           jika log gagal ditulis
     */
    public String prosesPenjualan(Pembeli pembeli, Kuda kuda) throws IOException {
        String idTransaksi = String.format("T%03d", daftarTransaksi.size() + 1);
        Transaksi transaksi = ProsesPenjualan.jual(idTransaksi, pembeli, kuda);
        daftarTransaksi.add(transaksi);
        ProsesPenjualan.catatLog(transaksi, fileLog);
        return transaksi.getNota();
    }

    public List<Transaksi> getDaftarTransaksi() {
        return Collections.unmodifiableList(daftarTransaksi);
    }
    
    public int getJumlahKuda() { return daftarKuda.size(); }
    public int getJumlahPembeli() { return dataPembeli.size(); }
    public int getJumlahTransaksi() { return daftarTransaksi.size(); }

    public int getJumlahTersedia() {
        return getKudaTersedia().size();
    }

    public double getNilaiStok() {
        double total = 0;
        for (Kuda k : daftarKuda) {
            if (k.isTersedia()) {
                total += k.hitungHarga();
            }
        }
        return total;
    }

    public double getTotalPendapatan() {
        double total = 0;
        for (Transaksi t : daftarTransaksi) {
            total += t.getHargaJual();
        }
        return total;
    }
    
    public String getNamaToko() {
        return namaToko;
    }

    public void setNamaToko(String namaToko) {
        if (namaToko == null || namaToko.trim().length() < PANJANG_MINIMAL_NAMA_TOKO) {
            throw new IllegalArgumentException("Nama toko minimal " + PANJANG_MINIMAL_NAMA_TOKO + " karakter.");
        }
        this.namaToko = namaToko.trim();
    }
    
    public String getLogPenjualanTeks() throws IOException {
        File berkasLog = new File(fileLog);
        if (!berkasLog.exists()) {
            return PESAN_LOG_KOSONG;
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner mesinBaca = new Scanner(berkasLog)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        }
        return sb.toString();
    }

    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileData))) {
            out.writeObject(daftarKuda);
            out.writeObject(dataPembeli);
            out.writeObject(daftarTransaksi);
        }
    }
    
    @SuppressWarnings("unchecked")
    public void muatDataDariFile() throws IOException, ClassNotFoundException {
        File cekFile = new File(fileData);
        if (!cekFile.exists()) {
            return;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(cekFile))) {
            this.daftarKuda = (ArrayList<Kuda>) in.readObject();
            this.dataPembeli = (HashMap<String, Pembeli>) in.readObject();
            this.daftarTransaksi = (ArrayList<Transaksi>) in.readObject();
        }
    }
}
