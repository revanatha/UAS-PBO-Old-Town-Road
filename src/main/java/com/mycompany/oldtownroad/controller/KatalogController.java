/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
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

/**
 *
 * @author Kelompok 7
 */

public class KatalogController extends HalamanController {
    @FXML private ComboBox<String> cbKatalogJenis;
    @FXML private FlowPane fpKatalog;

    @FXML
    public void initialize() {
        cbKatalogJenis.getItems().addAll(SEMUA_JENIS, "Balap", "Pekerja", "Polo", "Ternak");
        cbKatalogJenis.setValue(SEMUA_JENIS);
    }

    @Override
    public void refresh() {
        muatKatalog();
    }

    @FXML
    private void handleFilterKatalog(ActionEvent event) {
        muatKatalog();
    }

    private void muatKatalog() {
        if (toko == null) {
            return;
        }
        fpKatalog.getChildren().clear();
        for (Kuda k : toko.getKudaTersedia()) {
            String jenis = cbKatalogJenis.getValue();
            if (!SEMUA_JENIS.equals(jenis) && !k.getJenis().equals(jenis)) {
                continue;
            }
            Label judul = new Label("Kuda " + k.getJenis() + " - " + k.getId());
            judul.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
            Button beli = new Button("Beli");
            beli.setOnAction(e -> {
                main.beli(k);
            });
            VBox kartu = new VBox(6, judul,
                    new Label(k.getWarna() + " | " + k.getUmur() + " th | " + k.getJenisKelamin()),
                    new Label(k.getSpesifikasi()),
                    new Label(Kuda.formatRupiah(k.hitungHarga())),
                    beli);
            kartu.setPrefWidth(230);
            kartu.setStyle("-fx-border-color: #d6c7b0; -fx-border-radius: 8; -fx-padding: 12;");
            fpKatalog.getChildren().add(kartu);
        }
    }
}
