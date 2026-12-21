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
import java.util.LinkedHashMap;
import java.util.Map;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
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
 * Kerangka aplikasi: header, menu samping, status bar, dan pergantian halaman.
 *
 * @author Kelompok 7
 */
public class MainController {
    private static final String JUDUL_KESALAHAN_FILE = "Kesalahan File";

    @FXML private Label lblJudulToko, lblAdminAktif, lblStatusBar, lblStatistik;
    @FXML private Button navDashboard, navKatalog, navTransaksi, navRiwayat, navKelola;
    @FXML private StackPane konten;

    private TokoKuda toko;
    private Runnable onLogoutCallback;
    private final Map<String, Parent> halaman = new LinkedHashMap<>();
    private final Map<String, HalamanController> pengendali = new LinkedHashMap<>();

    public void initData(TokoKuda toko, String namaAdmin, Runnable onLogout) throws IOException {
        this.toko = toko;
        this.onLogoutCallback = onLogout;
        for (String nama : new String[]{"Dashboard", "Katalog", "Transaksi", "Riwayat", "Kelola"}) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/" + nama + "View.fxml"));
            halaman.put(nama, loader.load());
            HalamanController c = loader.getController();
            c.init(toko, this);
            pengendali.put(nama, c);
        }
        lblJudulToko.setText(toko.getNamaToko().toUpperCase());
        lblAdminAktif.setText("Admin: " + namaAdmin);
        refreshSemua();
        tampilkanHalaman("Dashboard");
    }

    public void status(String pesan) {
        lblStatusBar.setText(pesan);
    }

    public void refreshSemua() {
        pengendali.values().forEach(HalamanController::refresh);
        lblStatistik.setText("Kuda: " + toko.getJumlahKuda()
                + " (tersedia " + toko.getJumlahTersedia() + ")"
                + " | Pembeli: " + toko.getJumlahPembeli()
                + " | Transaksi: " + toko.getJumlahTransaksi()
                + " | Pendapatan: " + Kuda.formatRupiah(toko.getTotalPendapatan()));
    }

    public void beli(Kuda kuda) {
        ((TransaksiController) pengendali.get("Transaksi")).pilihKuda(kuda);
        tampilkanHalaman("Transaksi");
    }

    private void tampilkanHalaman(String nama) {
        konten.getChildren().setAll(halaman.get(nama));
        for (Button b : new Button[]{navDashboard, navKatalog, navTransaksi, navRiwayat, navKelola}) {
            b.setStyle(b.getUserData().equals(nama) ? "-fx-background-color: #8b5a2b; -fx-text-fill: white;"
                    : "-fx-background-color: transparent;");
        }
    }

    @FXML
    private void handleNavigasi(ActionEvent event) {
        tampilkanHalaman((String) ((Node) event.getSource()).getUserData());
    }

    @FXML
    private void handleUbahNamaToko(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Toko", "Pembaruan Identitas Sistem",
                "Masukkan nama toko baru:", toko.getNamaToko());

        hasil.ifPresent(namaBaru -> {
            try {
                toko.setNamaToko(namaBaru);
                lblJudulToko.setText(toko.getNamaToko().toUpperCase());
                status("Nama toko diubah menjadi: " + toko.getNamaToko());
            } catch (IllegalArgumentException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Tidak Valid", e.getMessage());
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        if (simpanData()) {
            status("Data berhasil disimpan ke " + TokoKuda.NAMA_FILE_DATA + ".");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                    "Seluruh data kuda, pembeli, dan transaksi telah diserialisasi ke "
                            + TokoKuda.NAMA_FILE_DATA + ".");
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout", "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?");
        if (setuju && simpanData() && onLogoutCallback != null) {
            onLogoutCallback.run();
        }
    }

    private boolean simpanData() {
        try {
            toko.simpanDataKeFile();
            return true;
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, JUDUL_KESALAHAN_FILE,
                    "Gagal Menyimpan Data", e.getMessage());
            return false;
        }
    }

}
