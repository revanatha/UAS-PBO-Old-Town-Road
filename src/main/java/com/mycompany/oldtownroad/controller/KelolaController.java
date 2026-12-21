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
 * @author Kelompok 7
 */
public class KelolaController extends HalamanController {
    @FXML private RadioButton rbBalap;
    @FXML private RadioButton rbPekerja;
    @FXML private RadioButton rbPolo;
    @FXML private RadioButton rbTernak;
    @FXML private Label lblJudulForm;
    @FXML private TextField tfIdKuda;
    @FXML private TextField tfUmur;
    @FXML private TextField tfWarna;
    @FXML private TextField tfHarga;
    @FXML private ComboBox<JenisKelamin> cbKelamin;
    @FXML private Label lblKhusus;
    @FXML private TextField tfKhusus;
    @FXML private TextArea taCatatan;
    @FXML private Label lblErrorForm;
    @FXML private Button btnSimpanKuda;
    @FXML private TextField tfCariKuda;
    @FXML private ComboBox<String> cbFilterJenis;
    @FXML private ComboBox<String> cbFilterStatus;
    @FXML private TableView<Kuda> tvKuda;
    @FXML private TableColumn<Kuda, String> colId;
    @FXML private TableColumn<Kuda, String> colJenis;
    @FXML private TableColumn<Kuda, String> colUmur;
    @FXML private TableColumn<Kuda, String> colWarna;
    @FXML private TableColumn<Kuda, String> colKelamin;
    @FXML private TableColumn<Kuda, String> colSpesifikasi;
    @FXML private TableColumn<Kuda, String> colHarga;
    @FXML private TableColumn<Kuda, String> colStatus;

    private Kuda sedangDiubah;

    @FXML
    public void initialize() {
        cbKelamin.getItems().addAll(JenisKelamin.values());
        cbKelamin.setValue(JenisKelamin.JANTAN);
        cbFilterJenis.getItems().addAll(SEMUA_JENIS, "Balap", "Pekerja", "Polo", "Ternak");
        cbFilterJenis.setValue(SEMUA_JENIS);
        cbFilterStatus.getItems().addAll(SEMUA_STATUS, "TERSEDIA", "TIDAK_TERSEDIA");
        cbFilterStatus.setValue(SEMUA_STATUS);
        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
        colJenis.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJenis()));
        colUmur.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUmur() + " th"));
        colWarna.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getWarna()));
        colKelamin.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJenisKelamin().toString()));
        colSpesifikasi.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSpesifikasi()));
        colHarga.setCellValueFactory(c -> new SimpleStringProperty(Kuda.formatRupiah(c.getValue().hitungHarga())));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().toString()));
        tvKuda.setPlaceholder(new Label("Tidak ada data kuda"));
        tfCariKuda.textProperty().addListener((obs, lama, baru) -> muatTabelKuda());
        perbaruiFormJenis();
    }

    @Override
    public void refresh() {
        muatTabelKuda();
    }

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        perbaruiFormJenis();
    }

    private void perbaruiFormJenis() {
        if (rbBalap.isSelected()) {
            aturFieldKhusus("Kecepatan (km/jam):", "Contoh: 60");
        } else if (rbPekerja.isSelected()) {
            aturFieldKhusus("Kapasitas beban (kg):", "Contoh: 300");
        } else if (rbPolo.isSelected()) {
            aturFieldKhusus("Kelincahan (1-10):", "Contoh: 8");
        } else {
            aturFieldKhusus("Produktivitas (1-10):", "Contoh: 6");
        }
    }

    private void aturFieldKhusus(String label, String prompt) {
        lblKhusus.setText(label);
        tfKhusus.setPromptText(prompt);
    }

    @FXML
    private void handleSimpanKuda(ActionEvent event) {
        prosesSimpanKuda();
    }

    @FXML
    private void handleResetKuda(ActionEvent event) {
        resetFormKuda();
        main.status("Form kuda dibersihkan.");
    }

    @FXML
    private void handleKeyFormKuda(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesSimpanKuda();
        }
    }

    private void prosesSimpanKuda() {
        bersihkanErrorKuda();
        if (!validasiFormKuda()) {
            lblErrorForm.setText(PESAN_WAJIB_DIISI);
            return;
        }

        try {
            if (sedangDiubah == null) {
                Kuda baru = buatKudaDariForm();
                toko.tambahKuda(baru);
                main.status("Kuda " + baru.getId() + " berhasil ditambahkan.");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                        "Kuda " + baru.getId() + " (" + baru.getJenis() + ") berhasil ditambahkan.");
            } else {
                String id = sedangDiubah.getId();
                terapkanPerubahan(sedangDiubah);
                main.status("Data kuda " + id + " berhasil diperbarui.");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                        "Data kuda " + id + " berhasil diperbarui.");
            }
            resetFormKuda();
            main.refreshSemua();
        } catch (NumberFormatException e) {
            setErrorField(tfUmur);
            setErrorField(tfHarga);
            setErrorField(tfKhusus);
            lblErrorForm.setText("Umur, harga, dan kolom spesifikasi harus berupa angka.");
        } catch (IllegalArgumentException e) {
            lblErrorForm.setText(e.getMessage());
            main.status("Gagal: " + e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, JUDUL_ATURAN_BISNIS,
                    "Data Tidak Memenuhi Ketentuan", e.getMessage());
        }
    }

    private boolean validasiFormKuda() {
        boolean valid = true;
        if (sedangDiubah == null) {
            valid &= periksaWajibIsi(tfIdKuda);
        }
        valid &= periksaWajibIsi(tfUmur);
        valid &= periksaWajibIsi(tfWarna);
        valid &= periksaWajibIsi(tfHarga);
        valid &= periksaWajibIsi(tfKhusus);
        return valid;
    }

    private Kuda buatKudaDariForm() {
        String id = tfIdKuda.getText().trim().toUpperCase();
        int umur = Integer.parseInt(tfUmur.getText().trim());
        String warna = tfWarna.getText().trim();
        double harga = Double.parseDouble(tfHarga.getText().trim());
        JenisKelamin jk = cbKelamin.getValue();
        int khusus = Integer.parseInt(tfKhusus.getText().trim());

        Kuda kuda;
        if (rbBalap.isSelected()) {
            kuda = new KudaBalap(id, umur, warna, harga, jk, khusus);
        } else if (rbPekerja.isSelected()) {
            kuda = new KudaPekerja(id, umur, warna, harga, jk, khusus);
        } else if (rbPolo.isSelected()) {
            kuda = new KudaPolo(id, umur, warna, harga, jk, khusus);
        } else {
            kuda = new KudaTernak(id, umur, warna, harga, jk, khusus);
        }
        kuda.setCatatan(taCatatan.getText().trim());
        return kuda;
    }

    private void terapkanPerubahan(Kuda k) {
        int umurLama = k.getUmur();
        String warnaLama = k.getWarna();
        double hargaLama = k.getHargaDasar();
        JenisKelamin jkLama = k.getJenisKelamin();
        String catatanLama = k.getCatatan();
        int khususLama = ambilKhusus(k);

        try {
            k.setUmur(Integer.parseInt(tfUmur.getText().trim()));
            k.setWarna(tfWarna.getText().trim());
            k.setHargaDasar(Double.parseDouble(tfHarga.getText().trim()));
            k.setJenisKelamin(cbKelamin.getValue());
            k.setCatatan(taCatatan.getText().trim());
            aturKhusus(k, Integer.parseInt(tfKhusus.getText().trim()));
        } catch (RuntimeException e) {
            k.setUmur(umurLama);
            k.setWarna(warnaLama);
            k.setHargaDasar(hargaLama);
            k.setJenisKelamin(jkLama);
            k.setCatatan(catatanLama);
            aturKhusus(k, khususLama);
            throw e;
        }
    }

    private int ambilKhusus(Kuda k) {
        if (k instanceof KudaBalap b) return b.getKecepatanMaks();
        if (k instanceof KudaPekerja p) return p.getKapasitasBeban();
        if (k instanceof KudaPolo p) return p.getKelincahan();
        if (k instanceof KudaTernak t) return t.getProduktivitas();
        return 0;
    }

    private void aturKhusus(Kuda k, int nilai) {
        if (k instanceof KudaBalap b) b.setKecepatanMaks(nilai);
        else if (k instanceof KudaPekerja p) p.setKapasitasBeban(nilai);
        else if (k instanceof KudaPolo p) p.setKelincahan(nilai);
        else if (k instanceof KudaTernak t) t.setProduktivitas(nilai);
    }

    @FXML
    private void handleFilter(ActionEvent event) {
        muatTabelKuda();
    }

    @FXML
    private void handleKlikTabel(MouseEvent event) {
        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            tampilkanDetail();
        }
    }

    @FXML
    private void handleDetailKuda(ActionEvent event) {
        tampilkanDetail();
    }

    private void tampilkanDetail() {
        Kuda k = getKudaTerpilih();
        if (k == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, JUDUL_BELUM_DIPILIH,
                    "Pilih kuda pada tabel terlebih dahulu.");
            return;
        }
        String detail = k.getDetailLengkap();
        if (k instanceof BersertifikatResmi s) {
            detail += "\nSertifikat    : " + s.buatSertifikat();
        }
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Kuda",
                "Kuda " + k.getJenis() + " - " + k.getId(), detail);
    }

    @FXML
    private void handleUbahKuda(ActionEvent event) {
        Kuda k = getKudaTerpilih();
        if (k == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, JUDUL_BELUM_DIPILIH,
                    "Pilih kuda yang ingin diubah dari tabel terlebih dahulu.");
            return;
        }
        resetFormKuda();
        sedangDiubah = k;

        switch (k.getJenis()) {
            case "Balap" -> rbBalap.setSelected(true);
            case "Pekerja" -> rbPekerja.setSelected(true);
            case "Polo" -> rbPolo.setSelected(true);
            default -> rbTernak.setSelected(true);
        }
        perbaruiFormJenis();
        for (RadioButton rb : new RadioButton[]{rbBalap, rbPekerja, rbPolo, rbTernak}) {
            rb.setDisable(true);
        }

        tfIdKuda.setText(k.getId());
        tfIdKuda.setDisable(true);
        tfUmur.setText(String.valueOf(k.getUmur()));
        tfWarna.setText(k.getWarna());
        tfHarga.setText(String.valueOf((long) k.getHargaDasar()));
        cbKelamin.setValue(k.getJenisKelamin());
        tfKhusus.setText(String.valueOf(ambilKhusus(k)));
        taCatatan.setText("-".equals(k.getCatatan()) ? "" : k.getCatatan());

        lblJudulForm.setText("Form Ubah Kuda " + k.getId());
        btnSimpanKuda.setText("Simpan Perubahan");
        main.status("Mengubah kuda " + k.getId() + " (ID dan jenis tidak dapat diubah).");
    }

    @FXML
    private void handleHapusKuda(ActionEvent event) {
        Kuda target = getKudaTerpilih();
        if (target == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, JUDUL_BELUM_DIPILIH,
                    "Pilih kuda yang ingin dihapus dari tabel terlebih dahulu.");
            return;
        }

        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Penghapusan",
                "Hapus Kuda: " + target.getId() + " (" + target.getJenis() + ")",
                "Apakah Anda yakin ingin menghapus kuda ini secara permanen?");

        if (setuju) {
            try {
                toko.hapusKuda(target.getId());
                if (sedangDiubah == target) {
                    resetFormKuda();
                }
                main.refreshSemua();
                main.status("Kuda " + target.getId() + " telah dihapus.");
            } catch (KudaTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menghapus",
                        "Custom Exception Tertangkap", e.getMessage());
            }
        } else {
            main.status("Penghapusan dibatalkan.");
        }
    }

    private void muatTabelKuda() {
        if (toko == null) {
            return;
        }
        String kunci = tfCariKuda.getText() == null ? "" : tfCariKuda.getText().trim().toLowerCase();
        String fj = cbFilterJenis.getValue();
        String fs = cbFilterStatus.getValue();

        List<Kuda> hasil = new ArrayList<>();
        for (Kuda k : toko.getDaftarKuda()) {
            boolean cocokKata = kunci.isEmpty()
                    || k.getId().toLowerCase().contains(kunci)
                    || k.getWarna().toLowerCase().contains(kunci);
            boolean cocokJenis = fj == null || SEMUA_JENIS.equals(fj) || k.getJenis().equals(fj);
            boolean cocokStatus = fs == null || SEMUA_STATUS.equals(fs) || k.getStatus().toString().equals(fs);
            if (cocokKata && cocokJenis && cocokStatus) {
                hasil.add(k);
            }
        }
        tvKuda.getItems().setAll(hasil);
    }

    private Kuda getKudaTerpilih() {
        return tvKuda.getSelectionModel().getSelectedItem();
    }

    private void bersihkanErrorKuda() {
        for (TextInputControl f : new TextInputControl[]{tfIdKuda, tfUmur, tfWarna, tfHarga, tfKhusus}) {
            f.setStyle(STYLE_NORMAL);
        }
        lblErrorForm.setText("");
    }

    private void resetFormKuda() {
        sedangDiubah = null;
        tfIdKuda.clear();
        tfUmur.clear();
        tfWarna.clear();
        tfHarga.clear();
        tfKhusus.clear();
        taCatatan.clear();
        cbKelamin.setValue(JenisKelamin.JANTAN);
        tfIdKuda.setDisable(false);
        for (RadioButton rb : new RadioButton[]{rbBalap, rbPekerja, rbPolo, rbTernak}) {
            rb.setDisable(false);
        }
        rbBalap.setSelected(true);
        perbaruiFormJenis();
        lblJudulForm.setText("Form Tambah Kuda");
        btnSimpanKuda.setText("Tambah Kuda");
        bersihkanErrorKuda();
    }

}
