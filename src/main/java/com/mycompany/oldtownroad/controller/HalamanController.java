package com.mycompany.oldtownroad.controller;

import com.mycompany.oldtownroad.model.TokoKuda;
import javafx.scene.control.Control;
import javafx.scene.control.TextInputControl;

/**
 * Induk semua controller halaman.
 *
 * @author Kelompok 7
 */
public abstract class HalamanController {
    protected static final String STYLE_ERROR_BORDER = "-fx-border-color: #dc2626;";
    protected static final String STYLE_NORMAL = "";
    protected static final String PESAN_WAJIB_DIISI = "Semua kolom bertanda merah wajib diisi.";
    protected static final String JUDUL_ATURAN_BISNIS = "Aturan Bisnis Dilanggar";
    protected static final String JUDUL_BELUM_DIPILIH = "Belum Dipilih";
    protected static final String JUDUL_KESALAHAN_FILE = "Kesalahan File";
    protected static final String SEMUA_JENIS = "Semua jenis";
    protected static final String SEMUA_STATUS = "Semua status";

    protected TokoKuda toko;
    protected MainController main;

    public void init(TokoKuda toko, MainController main) {
        this.toko = toko;
        this.main = main;
    }

    public abstract void refresh();

    protected boolean periksaWajibIsi(TextInputControl field) {
        if (field.getText() == null || field.getText().trim().isEmpty()) {
            setErrorField(field);
            return false;
        }
        return true;
    }

    protected void setErrorField(Control field) {
        field.setStyle(STYLE_ERROR_BORDER);
    }
}
