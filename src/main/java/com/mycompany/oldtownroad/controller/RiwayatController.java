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

public class RiwayatController extends HalamanController {
    @FXML private TextArea taLogPenjualan;
    @FXML private TableView<Transaksi> tvTransaksi;
    @FXML private TableColumn<Transaksi, String> colTrxId;
    @FXML private TableColumn<Transaksi, String> colTrxWaktu;
    @FXML private TableColumn<Transaksi, String> colTrxPembeli;
    @FXML private TableColumn<Transaksi, String> colTrxKuda;
    @FXML private TableColumn<Transaksi, String> colTrxHarga;

    @FXML
    public void initialize() {
        colTrxId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIdTransaksi()));
        colTrxWaktu.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getWaktu()));
        colTrxPembeli.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaPembeli()));
        colTrxKuda.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJenisKuda() + " " + c.getValue().getIdKuda()));
        colTrxHarga.setCellValueFactory(c -> new SimpleStringProperty(Kuda.formatRupiah(c.getValue().getHargaJual())));
        tvTransaksi.setPlaceholder(new Label("Belum ada transaksi"));
    }

    @Override
    public void refresh() {
        tvTransaksi.getItems().setAll(toko.getDaftarTransaksi());
        muatLogPenjualan();
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        muatLogPenjualan();
        main.status("File " + TokoKuda.NAMA_FILE_LOG + " berhasil dimuat ulang.");
    }

    private void muatLogPenjualan() {
        try {
            taLogPenjualan.setText(toko.getLogPenjualanTeks());
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, JUDUL_KESALAHAN_FILE,
                    "Gagal Membaca Log Penjualan", e.getMessage());
        }
    }

}
