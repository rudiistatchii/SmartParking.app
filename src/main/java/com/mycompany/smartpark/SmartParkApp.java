package com.mycompany.smartpark;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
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
        // 1. Inisialisasi Controls
        Label labelJudul = new Label("SMART PARKING");

        Label labelNopolMasuk = new Label("Nomor Polisi:");
        TextField fieldNopolMasuk = new TextField();
        fieldNopolMasuk.setPromptText("Contoh: BE 1234 AB");
        Button btnMasukMotor = new Button("Masuk (Motor)");
        Button btnMasukMobil = new Button("Masuk (Mobil)");

        Label labelNopolKeluar = new Label("Nomor Polisi:");
        TextField fieldNopolKeluar = new TextField();
        fieldNopolKeluar.setPromptText("Nomor polisi yang keluar");
        Button btnKeluar = new Button("Keluar");

        // 2. Event Handling pada Tombol
        btnMasukMotor.setOnAction(e -> prosesMasuk(fieldNopolMasuk, JenisKendaraan.MOTOR));
        btnMasukMobil.setOnAction(e -> prosesMasuk(fieldNopolMasuk, JenisKendaraan.MOBIL));
        btnKeluar.setOnAction(e -> prosesKeluar(fieldNopolKeluar));

        // 3. Menata Controls ke dalam Layout
        HBox boxTombolMasuk = new HBox(10, btnMasukMotor, btnMasukMobil);

        GridPane formMasuk = new GridPane();
        formMasuk.setHgap(10);
        formMasuk.setVgap(10);
        formMasuk.setAlignment(Pos.CENTER);
        formMasuk.add(labelNopolMasuk, 0, 0);
        formMasuk.add(fieldNopolMasuk, 1, 0);
        formMasuk.add(boxTombolMasuk, 1, 1);

        HBox formKeluar = new HBox(10, labelNopolKeluar, fieldNopolKeluar, btnKeluar);
        formKeluar.setAlignment(Pos.CENTER);

        VBox rootLayout = new VBox();
        rootLayout.setSpacing(12);
        rootLayout.setPadding(new Insets(20));
        rootLayout.setAlignment(Pos.CENTER);
        rootLayout.getChildren().addAll(
                labelJudul,
                new Label("Kendaraan Masuk"), formMasuk,
                new Label("Kendaraan Keluar"), formKeluar,
                labelHasil,
                new Label("Dashboard Parkir"), labelDashboard,
                labelRiwayat);

        perbarui();

        // 4. Memasang Layout ke dalam Scene
        Scene scene = new Scene(rootLayout, 560, 480);

        // 5. Mengonfigurasi Stage
        primaryStage.setTitle("SmartParking");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    private void prosesMasuk(TextField fieldNopol, JenisKendaraan jenis) {
        try {
            Kendaraan k = service.kendaraanMasuk(fieldNopol.getText(), jenis);
            labelHasil.setText("Berhasil masuk: " + k);
            fieldNopol.clear();
            perbarui();
        } catch (IllegalArgumentException ex) {
            tampilkanPeringatan(ex.getMessage());
        }
    }

    private void prosesKeluar(TextField fieldNopol) {
        try {
            TransaksiParkir t = service.kendaraanKeluar(fieldNopol.getText());
            labelHasil.setText("Keluar: " + t.getKendaraan().getNomorPolisi()
                    + " | Durasi: " + t.getDurasiFormatted()
                    + " | Biaya: Rp" + t.getBiaya());
            fieldNopol.clear();
            perbarui();
        } catch (IllegalArgumentException ex) {
            tampilkanPeringatan(ex.getMessage());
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
                + " | Total pendapatan: Rp" + service.getTotalPendapatan());
    }

    private void tampilkanPeringatan(String pesan) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Peringatan");
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}