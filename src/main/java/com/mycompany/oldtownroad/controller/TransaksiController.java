package com.mycompany.oldtownroad.controller;

import com.mycompany.oldtownroad.model.BersertifikatResmi;
import com.mycompany.oldtownroad.model.JenisKelamin;
import com.mycompany.oldtownroad.model.Kuda;
import com.mycompany.oldtownroad.model.KudaBalap;
import com.mycompany.oldtownroad.model.KudaPekerja;
import com.mycompany.oldtownroad.model.KudaPolo;
import com.mycompany.oldtownroad.model.KudaTernak;
import com.mycompany.oldtownroad.model.KudaTidakDitemukanException;
import com.mycompany.oldtownroad.model.Pembeli;
import com.mycompany.oldtownroad.model.TokoKuda;
import com.mycompany.oldtownroad.model.Transaksi;
import com.mycompany.oldtownroad.view.DialogHelper;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.Node;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

public class TransaksiController extends HalamanController {
    @FXML private TextField tfIdPembeli;
    @FXML private TextField tfNamaPembeli;
    @FXML private TextField tfKontak;
    @FXML private Label lblErrorPembeli;
    @FXML private ListView<String> lvPembeli;
    @FXML private ComboBox<String> cbPembeliJual;
    @FXML private ComboBox<String> cbKudaJual;
    @FXML private Label lblHargaJual;
    @FXML private Label lblErrorJual;

    private final List<Pembeli> cachePembeli = new ArrayList<>();
    private final List<Kuda> cacheKudaJual = new ArrayList<>();

    @Override
    public void refresh() {
        cachePembeli.clear();
        cachePembeli.addAll(toko.getDaftarPembeli());
        lvPembeli.getItems().clear();
        cbPembeliJual.getItems().clear();
        for (Pembeli p : cachePembeli) {
            lvPembeli.getItems().add(p.getIdPembeli() + " - " + p.getNamaPembeli() + " (" + p.getNoKontak() + ")");
            cbPembeliJual.getItems().add(p.getIdPembeli() + " - " + p.getNamaPembeli());
        }

        cacheKudaJual.clear();
        cacheKudaJual.addAll(toko.getKudaTersedia());
        cbKudaJual.getItems().clear();
        for (Kuda k : cacheKudaJual) {
            cbKudaJual.getItems().add(k.getId() + " - " + k.getJenis() + " " + k.getWarna()
                    + " (" + Kuda.formatRupiah(k.hitungHarga()) + ")");
        }
        lblHargaJual.setText("-");

    }

    public void pilihKuda(Kuda k) {
        cbKudaJual.getSelectionModel().select(cacheKudaJual.indexOf(k));
    }

    @FXML
    private void handleDaftarPembeli(ActionEvent event) {
        bersihkanErrorPembeli();

        boolean valid = periksaWajibIsi(tfIdPembeli);
        valid &= periksaWajibIsi(tfNamaPembeli);
        valid &= periksaWajibIsi(tfKontak);
        if (!valid) {
            lblErrorPembeli.setText("ID, nama, dan kontak wajib diisi.");
            return;
        }

        try {
            String id = tfIdPembeli.getText().trim().toUpperCase();
            String nama = tfNamaPembeli.getText().trim();
            toko.tambahPembeli(new Pembeli(id, nama, tfKontak.getText().trim()));
            resetFormPembeli();
            main.refreshSemua();
            main.status("Pembeli baru terdaftar: " + nama + " (" + id + ")");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pendaftaran Sukses",
                    "Pembeli " + nama + " berhasil didaftarkan.");
        } catch (IllegalArgumentException e) {
            lblErrorPembeli.setText(e.getMessage());
            main.status("Gagal: " + e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, JUDUL_ATURAN_BISNIS,
                    "Gagal Mendaftarkan Pembeli", e.getMessage());
        }
    }

    @FXML
    private void handleResetPembeli(ActionEvent event) {
        resetFormPembeli();
        main.status("Form pembeli dibersihkan.");
    }

    @FXML
    private void handlePilihKudaJual(ActionEvent event) {
        int idx = cbKudaJual.getSelectionModel().getSelectedIndex();
        if (idx >= 0 && idx < cacheKudaJual.size()) {
            lblHargaJual.setText(Kuda.formatRupiah(cacheKudaJual.get(idx).hitungHarga()));
        } else {
            lblHargaJual.setText("-");
        }
    }

    @FXML
    private void handleProsesPenjualan(ActionEvent event) {
        lblErrorJual.setText("");
        cbPembeliJual.setStyle(STYLE_NORMAL);
        cbKudaJual.setStyle(STYLE_NORMAL);

        int idxPembeli = cbPembeliJual.getSelectionModel().getSelectedIndex();
        int idxKuda = cbKudaJual.getSelectionModel().getSelectedIndex();
        if (idxPembeli < 0 || idxKuda < 0) {
            if (idxPembeli < 0) {
                cbPembeliJual.setStyle(STYLE_ERROR_BORDER);
            }
            if (idxKuda < 0) {
                cbKudaJual.setStyle(STYLE_ERROR_BORDER);
            }
            lblErrorJual.setText("Pilih pembeli dan kuda terlebih dahulu.");
            return;
        }

        Pembeli pembeli = cachePembeli.get(idxPembeli);
        Kuda kuda = cacheKudaJual.get(idxKuda);
        try {
            String nota = toko.prosesPenjualan(pembeli, kuda);
            main.refreshSemua();
            main.status("Kuda " + kuda.getId() + " terjual kepada " + pembeli.getNamaPembeli() + ".");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Nota Penjualan", "Penjualan Berhasil", nota);
        } catch (IllegalStateException e) {
            main.refreshSemua();
            lblErrorJual.setText(e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.WARNING, JUDUL_ATURAN_BISNIS, e.getMessage());
        } catch (IOException e) {
            main.refreshSemua();
            DialogHelper.tampilkanAlert(AlertType.ERROR, JUDUL_KESALAHAN_FILE,
                    "Riwayat Penjualan Gagal Dicatat",
                    "Penjualan sudah tercatat, tetapi log gagal ditulis ke "
                            + TokoKuda.NAMA_FILE_LOG + ": " + e.getMessage());
        }
    }

    private void bersihkanErrorPembeli() {
        tfIdPembeli.setStyle(STYLE_NORMAL);
        tfNamaPembeli.setStyle(STYLE_NORMAL);
        tfKontak.setStyle(STYLE_NORMAL);
        lblErrorPembeli.setText("");
    }

    private void resetFormPembeli() {
        tfIdPembeli.clear();
        tfNamaPembeli.clear();
        tfKontak.clear();
        bersihkanErrorPembeli();
    }

}
