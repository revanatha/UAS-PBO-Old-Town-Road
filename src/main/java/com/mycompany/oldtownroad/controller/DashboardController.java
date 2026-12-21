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

public class DashboardController extends HalamanController {
    @FXML private Label lblTotalKuda;
    @FXML private Label lblTersedia;
    @FXML private Label lblTotalPembeli;
    @FXML private Label lblTotalTransaksi;
    @FXML private Label lblPendapatan;
    @FXML private Label lblNilaiStok;

    @Override
    public void refresh() {
        lblTotalKuda.setText(String.valueOf(toko.getJumlahKuda()));
        lblTersedia.setText(String.valueOf(toko.getJumlahTersedia()));
        lblTotalPembeli.setText(String.valueOf(toko.getJumlahPembeli()));
        lblTotalTransaksi.setText(String.valueOf(toko.getJumlahTransaksi()));
        lblPendapatan.setText(Kuda.formatRupiah(toko.getTotalPendapatan()));
        lblNilaiStok.setText(Kuda.formatRupiah(toko.getNilaiStok()));
    }
}
