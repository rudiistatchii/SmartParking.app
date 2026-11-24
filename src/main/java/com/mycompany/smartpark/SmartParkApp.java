package com.mycompany.smartpark;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.JenisKendaraan;
import model.Kendaraan;
import model.TransaksiParkir;
import model.ZonaParkir;

public class SmartParkApp extends Application {
    private final ParkirService service = new ParkirService();
    private final Label labelHasil = new Label("Hasil akan ditampilkan di sini.");
    private final Label labelDashboard = new Label();
    private final Label labelRiwayat = new Label();

    @Override
    public void start(Stage primaryStage) {
        // ==========================================
        // 1. FORM INPUT & KONTROL UI
        // ==========================================
        Label labelJudul = new Label("SMART PARKING");

        Label labelNopolMasuk = new Label("Nomor Polisi:");
        TextField fieldNopolMasuk = new TextField();
        fieldNopolMasuk.setPromptText("Contoh: BE 1234 AB");
        Button btnMasukMotor = new Button("Masuk (Motor)");
        Button btnMasukMobil = new Button("Masuk (Mobil)");
        Button btnResetMasuk = new Button("Reset");

        Label labelNopolKeluar = new Label("Nomor Polisi:");
        TextField fieldNopolKeluar = new TextField();
        fieldNopolKeluar.setPromptText("Nomor polisi yang keluar");
        Button btnKeluar = new Button("Keluar");
        Button btnResetKeluar = new Button("Reset");

        // Tombol fitur File I/O & Serialization (Modul 11)
        Button btnLihatLog = new Button("Buka File Log (.txt)");
        Button btnSimpanObjek = new Button("Simpan Objek (.dat)");

        // ==========================================
        // 2. EVENT HANDLING: TOMBOL MASUK, KELUAR, & FILE HANDLING
        // ==========================================
        btnMasukMotor.setOnAction(e -> prosesMasuk(fieldNopolMasuk, JenisKendaraan.MOTOR));
        btnMasukMobil.setOnAction(e -> prosesMasuk(fieldNopolMasuk, JenisKendaraan.MOBIL));
        btnKeluar.setOnAction(e -> prosesKeluar(fieldNopolKeluar));

        // Event Handling File Handling: Membaca teks log_parkir.txt dengan Scanner
        btnLihatLog.setOnAction(e -> {
            String isiLog = service.bacaLogTeks();
            tampilkanAlert(AlertType.INFORMATION, "Catatan Log Parkir (log_parkir.txt)", isiLog);
        });

        // Event Handling File Handling: Serialisasi objek ke data_parkir.dat
        btnSimpanObjek.setOnAction(e -> {
            service.simpanDataObjek();
            tampilkanAlert(AlertType.INFORMATION, "Serialisasi Berhasil",
                    "Seluruh data zona dan kendaraan parkir berhasil disimpan ke 'data_parkir.dat'!");
        });

        // ==========================================
        // 3. EVENT HANDLING: TOMBOL RESET
        // ==========================================
        btnResetMasuk.setOnAction(e -> {
            fieldNopolMasuk.clear();
            fieldNopolMasuk.requestFocus();
        });

        btnResetKeluar.setOnAction(e -> {
            fieldNopolKeluar.clear();
            fieldNopolKeluar.requestFocus();
        });

        // ==========================================
        // 4. TATA LETAK FORM DENGAN GRIDPANE & HBOX
        // ==========================================
        HBox boxTombolMasuk = new HBox(10, btnMasukMotor, btnMasukMobil, btnResetMasuk);

        GridPane formMasuk = new GridPane();
        formMasuk.setHgap(10);
        formMasuk.setVgap(10);
        formMasuk.setAlignment(Pos.CENTER);
        formMasuk.add(labelNopolMasuk, 0, 0);
        formMasuk.add(fieldNopolMasuk, 1, 0);
        formMasuk.add(boxTombolMasuk, 1, 1);

        HBox formKeluar = new HBox(10, labelNopolKeluar, fieldNopolKeluar, btnKeluar, btnResetKeluar);
        formKeluar.setAlignment(Pos.CENTER);

        HBox boxFileHandling = new HBox(10, btnLihatLog, btnSimpanObjek);
        boxFileHandling.setAlignment(Pos.CENTER);

        VBox rootLayout = new VBox();
        rootLayout.setSpacing(12);
        rootLayout.setPadding(new Insets(20));
        rootLayout.setAlignment(Pos.CENTER);
        rootLayout.getChildren().addAll(
                labelJudul,
                new Label("--- Form Kendaraan Masuk ---"), formMasuk,
                new Label("--- Form Kendaraan Keluar ---"), formKeluar,
                labelHasil,
                new Label("--- Dashboard Parkir ---"), labelDashboard,
                new Label("--- File Handling & Riwayat (Modul 11) ---"), boxFileHandling,
                labelRiwayat);

        perbarui();

        // ==========================================
        // 5. KONFIGURASI SCENE & STAGE
        // ==========================================
        Scene scene = new Scene(rootLayout, 620, 560);

        primaryStage.setTitle("SmartParking - Praktikum PBO");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    private void prosesMasuk(TextField fieldNopol, JenisKendaraan jenis) {
        String strNopol = fieldNopol.getText().trim();

        // A. Validasi Kolom Kosong
        if (strNopol.isEmpty()) {
            tampilkanAlert(AlertType.WARNING, "Peringatan", "Nomor polisi wajib diisi!");
            return;
        }

        // B. Validasi Pola Nomor Polisi (Regex)
        if (!strNopol.matches("^[a-zA-Z]{1,2}\\s*\\d{1,4}\\s*[a-zA-Z]{0,3}$")) {
            tampilkanAlert(AlertType.WARNING, "Peringatan", "Format nomor polisi tidak valid!\nContoh format yang benar: BE 1234 AB");
            return;
        }

        // C. Error Handling & Eksekusi Simpan
        try {
            Kendaraan k = service.kendaraanMasuk(strNopol, jenis);

            // D. Alert Dialog Sukses
            String pesanSukses = "Data Kendaraan Berhasil Disimpan!\n\n"
                    + "No. Polisi  : " + k.getNomorPolisi() + "\n"
                    + "Jenis       : " + k.getJenis() + "\n"
                    + "Zona Parkir : " + k.getNamaZona() + "\n"
                    + "Waktu Masuk : " + k.getWaktuMasukFormatted();

            tampilkanAlert(AlertType.INFORMATION, "Pendaftaran Masuk Berhasil", pesanSukses);

            fieldNopol.clear();
            labelHasil.setText("Berhasil masuk: " + k);
            perbarui();
        } catch (IllegalArgumentException ex) {
            tampilkanAlert(AlertType.WARNING, "Peringatan", ex.getMessage());
        } catch (Exception ex) {
            tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem", "Terjadi kesalahan: " + ex.getMessage());
        }
    }

    private void prosesKeluar(TextField fieldNopol) {
        String strNopol = fieldNopol.getText().trim();

        // A. Validasi Kolom Kosong
        if (strNopol.isEmpty()) {
            tampilkanAlert(AlertType.WARNING, "Peringatan", "Nomor polisi kendaraan keluar wajib diisi!");
            return;
        }

        // B. Error Handling & Eksekusi Transaksi Keluar
        try {
            TransaksiParkir t = service.kendaraanKeluar(strNopol);

            // C. Alert Dialog Sukses
            String pesanSukses = "Kendaraan Berhasil Keluar!\n\n"
                    + "No. Polisi  : " + t.getKendaraan().getNomorPolisi() + "\n"
                    + "Zona Parkir : " + t.getKendaraan().getNamaZona() + "\n"
                    + "Durasi      : " + t.getDurasiFormatted() + "\n"
                    + "Total Biaya : Rp" + t.getBiaya();

            tampilkanAlert(AlertType.INFORMATION, "Pembayaran Berhasil", pesanSukses);

            fieldNopol.clear();
            labelHasil.setText("Keluar: " + t.getKendaraan().getNomorPolisi()
                    + " | Durasi: " + t.getDurasiFormatted()
                    + " | Biaya: Rp" + t.getBiaya());
            perbarui();
        } catch (IllegalArgumentException ex) {
            tampilkanAlert(AlertType.WARNING, "Peringatan", ex.getMessage());
        } catch (Exception ex) {
            tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem", "Terjadi kesalahan: " + ex.getMessage());
        }
    }

    // Menyegarkan teks dashboard dan riwayat dari data service
    private void perbarui() {
        String teks = "";
        for (ZonaParkir z : service.getDaftarZona()) {
            teks = teks + z + "\n";
        }
        labelDashboard.setText(teks);
        labelRiwayat.setText("Total transaksi: " + service.getRiwayat().size()
                + " | Total pendapatan: Rp" + service.getTotalPendapatan()
                + "\n[Persistensi: data_parkir.dat | Log: log_parkir.txt]");
    }

    // Helper method untuk menampilkan dialog Alert secara dinamis (sesuai modul PBO)
    private void tampilkanAlert(AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}