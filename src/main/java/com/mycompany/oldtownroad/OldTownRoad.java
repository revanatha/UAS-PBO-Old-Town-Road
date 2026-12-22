/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.oldtownroad;

import com.mycompany.oldtownroad.controller.MainController;
import com.mycompany.oldtownroad.controller.LoginController;
import com.mycompany.oldtownroad.model.JenisKelamin;
import com.mycompany.oldtownroad.model.Kuda;
import com.mycompany.oldtownroad.model.KudaBalap;
import com.mycompany.oldtownroad.model.KudaPekerja;
import com.mycompany.oldtownroad.model.KudaPolo;
import com.mycompany.oldtownroad.model.KudaTernak;
import com.mycompany.oldtownroad.model.Pembeli;
import com.mycompany.oldtownroad.model.TokoKuda;
import com.mycompany.oldtownroad.view.DialogHelper;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

/**
 *
 * @author Kelompok 7
 */
public class OldTownRoad extends Application {
    private static final String PATH_LOGIN_FXML = "/fxml/LoginView.fxml";
    private static final String PATH_DASHBOARD_FXML = "/fxml/MainView.fxml";
    private static final String NAMA_TOKO = "Old Town Road";

    private TokoKuda toko;
    private Stage primaryStage;
    
    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        toko = new TokoKuda(NAMA_TOKO);
        try {
            toko.muatDataDariFile();
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Peringatan Muat Data",
                    "Gagal memuat data awal dari berkas: " + e.getMessage());
        }
        isiDataAwalJikaKosong();

        primaryStage.setOnCloseRequest(event -> {
            try {
                toko.simpanDataKeFile();
            } catch (IOException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan",
                        "Data gagal disimpan saat menutup aplikasi: " + e.getMessage());
            }
        });
        
        tampilkanLogin();
        primaryStage.show();
    }
    
    private void isiDataAwalJikaKosong() {
        try {
            if (toko.getJumlahKuda() == 0) {
                toko.tambahKuda(new KudaBalap("KB001", 5, "Hitam", 50_000_000, JenisKelamin.JANTAN, 60));
                toko.tambahKuda(new KudaPekerja("KP001", 8, "Coklat", 15_000_000, JenisKelamin.KEBIRI, 300));
                toko.tambahKuda(new KudaPolo("KO001", 6, "Putih", 40_000_000, JenisKelamin.BETINA, 8));
                toko.tambahKuda(new KudaTernak("KT001", 7, "Belang", 20_000_000, JenisKelamin.BETINA, 6));
            }
            if (toko.getJumlahPembeli() == 0) {
                toko.tambahPembeli(new Pembeli("P01", "Budi Santoso", "0812-3456789"));
                toko.tambahPembeli(new Pembeli("P02", "Siti Rahma", "0857-1122334"));
            }
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Peringatan Data Awal",
                    "Gagal mengisi data awal: " + e.getMessage());
        }
    }
    
    private void tampilkanLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_LOGIN_FXML));
            Parent root = loader.load();

            LoginController controller = loader.getController();
            controller.setOnLoginSuccess(this::tampilkanDashboard);

            Scene sceneLogin = new Scene(root, 420, 460);
            sceneLogin.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    controller.handleShortcutReset();
                }
            });

            primaryStage.setTitle(NAMA_TOKO + " - Login Admin");
            primaryStage.setMinWidth(0);
            primaryStage.setMinHeight(0);
            primaryStage.setMaximized(false);
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.sizeToScene();
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Memuat View",
                    "Gagal memuat LoginView.fxml: " + e.getMessage());
        }
    }
    
    private void tampilkanDashboard(String namaAdmin) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_DASHBOARD_FXML));
            Parent root = loader.load();

            MainController controller = loader.getController();
            controller.initData(toko, namaAdmin, this::tampilkanLogin);

            Scene sceneDashboard = new Scene(root, 1100, 700);
            sceneDashboard.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::handleSimpanData
            );

            primaryStage.setTitle(NAMA_TOKO + " - Dashboard Admin");
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(900);
            primaryStage.setMinHeight(560);
            primaryStage.sizeToScene();
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Memuat View",
                    "Gagal memuat MainView.fxml: " + e.getMessage());
        }
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
