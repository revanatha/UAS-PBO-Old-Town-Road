package com.mycompany.oldtownroad.model;

import java.io.FileWriter;
import java.io.IOException;

public class ProsesPenjualan {
    private ProsesPenjualan() {
    }


    public static Transaksi jual(String idTransaksi, Pembeli pembeli, Kuda kuda) {
        if (!kuda.isTersedia()) {
            throw new IllegalStateException("Kuda " + kuda.getId() + " sudah tidak tersedia.");
        }
        Transaksi transaksi = new Transaksi(idTransaksi, kuda, pembeli);
        kuda.setStatus(StatusKuda.TIDAK_TERSEDIA);
        return transaksi;
    }

    public static void catatLog(Transaksi transaksi, String fileLog) throws IOException {
        try (FileWriter pipaTulis = new FileWriter(fileLog, true)) {
            pipaTulis.write(transaksi.getBarisLog());
        }
    }
}
