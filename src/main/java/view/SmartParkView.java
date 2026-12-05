package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.JenisKendaraan;
import model.Kendaraan;
import model.TransaksiParkir;
import model.ZonaParkir;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Layer View (MVC): mengelola tampilan antarmuka JavaFX bergaya glassmorphism navy.
 * Seluruh styling diatur melalui styles.css tanpa mengubah logika bisnis.
 */
public class SmartParkView {
    // 1. Komponen Form Kendaraan Masuk
    private final TextField fieldNopolMasuk = new TextField();
    private final ToggleGroup groupJenis = new ToggleGroup();
    private final RadioButton rbMotor = new RadioButton("Motor • Rp2.000/jam");
    private final RadioButton rbMobil = new RadioButton("Mobil • Rp5.000/jam");
    private final Button btnMasuk = new Button("Catat Masuk");
    private final Button btnResetMasuk = new Button("Reset");

    // 2. Komponen Form Kendaraan Keluar
    private final TextField fieldNopolKeluar = new TextField();
    private final Button btnKeluar = new Button("Proses Keluar");
    private final Button btnResetKeluar = new Button("Reset");

    // 3. Komponen Dashboard Statistik (Zona A, Zona B, Total)
    private final HBox boxDashboard = new HBox(16);

    // 4. Komponen Pengaturan Tarif Parkir
    private final TextField fieldTarifMotor = new TextField();
    private final TextField fieldTarifMobil = new TextField();
    private final Button btnSimpanTarif = new Button("Simpan Tarif");
    private final Button btnDefaultTarif = new Button("Default");

    // 5. Komponen Laporan & Penyimpanan Data
    private final Button btnLihatLog = new Button("Lihat Log Transaksi");
    private final Label labelRiwayat = new Label();

    // 6. Komponen Daftar Kendaraan Aktif & Pencarian
    private final TextField fieldCariAktif = new TextField();
    private final ComboBox<String> comboFilterJenis = new ComboBox<>();
    private final Button btnCari = new Button("Cari");
    private final Button btnResetCari = new Button("Reset");
    private final VBox boxDaftarAktif = new VBox(8);

    // 7. Komponen Daftar Riwayat Transaksi
    private final VBox boxDaftarRiwayat = new VBox(8);

    // 8. Label Status Hasil Aksi Terakhir
    private final Label labelHasil = new Label("Siap melayani pencatatan kendaraan masuk dan keluar.");

    public Scene createScene() {
        VBox rootLayout = new VBox(18);
        rootLayout.setPadding(new Insets(22, 26, 22, 26));
        rootLayout.setAlignment(Pos.TOP_CENTER);
        rootLayout.getStyleClass().add("root-container");

        // Header judul & subtitle
        HBox header = buildHeader();

        // Dashboard 3 kartu statistik (Zona A, Zona B, Total)
        boxDashboard.setAlignment(Pos.CENTER);

        // Panel Kiri: Form Masuk, Form Keluar, Pengaturan Tarif, Laporan & Penyimpanan Data
        VBox panelKiri = new VBox(16,
                buildEntryFormCard(),
                buildExitFormCard(),
                buildTariffSettingsCard(),
                buildStorageCard());
        panelKiri.setPrefWidth(430);
        panelKiri.setMinWidth(390);

        // Panel Kanan: Daftar Kendaraan Parkir & Riwayat Transaksi
        VBox panelKanan = new VBox(16,
                buildActiveVehiclesCard(),
                buildHistoryCard());
        HBox.setHgrow(panelKanan, Priority.ALWAYS);

        HBox isiUtama = new HBox(18, panelKiri, panelKanan);
        isiUtama.setAlignment(Pos.TOP_CENTER);

        // Bar Status Bawah
        labelHasil.getStyleClass().add("status-text");
        labelHasil.setWrapText(true);
        HBox statusBar = new HBox(labelHasil);
        statusBar.getStyleClass().add("status-bar");
        statusBar.setAlignment(Pos.CENTER_LEFT);

        rootLayout.getChildren().addAll(header, boxDashboard, isiUtama, statusBar);

        ScrollPane scrollPane = new ScrollPane(rootLayout);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("root-scroll");

        Scene scene = new Scene(scrollPane, 1140, 740);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        return scene;
    }

    private HBox buildHeader() {
        Label labelJudul = new Label("SMART PARKING");
        labelJudul.getStyleClass().add("app-title");

        Label labelSubjudul = new Label("Sistem Manajemen Parkir Pintar  •  Monitoring Slot & Transaksi Real-Time");
        labelSubjudul.getStyleClass().add("app-subtitle");

        VBox titleBox = new VBox(3, labelJudul, labelSubjudul);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label badgeLive = new Label("● Sistem Aktif");
        badgeLive.getStyleClass().add("header-badge");

        HBox header = new HBox(12, titleBox, spacer, badgeLive);
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    private VBox buildEntryFormCard() {
        Label judul = new Label("Kendaraan Masuk");
        judul.getStyleClass().add("section-title");

        fieldNopolMasuk.setPromptText("Contoh: BE 1234 AB");
        fieldNopolMasuk.getStyleClass().add("input-field");
        GridPane.setHgrow(fieldNopolMasuk, Priority.ALWAYS);

        rbMotor.setToggleGroup(groupJenis);
        rbMobil.setToggleGroup(groupJenis);
        rbMotor.setSelected(true);
        rbMotor.setMaxWidth(Double.MAX_VALUE);
        rbMobil.setMaxWidth(Double.MAX_VALUE);
        rbMotor.setMinWidth(RadioButton.USE_PREF_SIZE);
        rbMobil.setMinWidth(RadioButton.USE_PREF_SIZE);
        rbMotor.getStyleClass().addAll("chip-toggle", "chip-motor");
        rbMobil.getStyleClass().addAll("chip-toggle", "chip-mobil");
        VBox boxJenis = new VBox(8, rbMotor, rbMobil);

        btnMasuk.getStyleClass().add("btn-success");
        btnResetMasuk.getStyleClass().add("btn-secondary");
        HBox boxTombol = new HBox(10, btnMasuk, btnResetMasuk);

        Label lblJenis = createFormLabel("Jenis");
        GridPane.setValignment(lblJenis, VPos.TOP);
        lblJenis.setPadding(new Insets(8, 0, 0, 0));

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.add(createFormLabel("Nomor Polisi"), 0, 0);
        grid.add(fieldNopolMasuk, 1, 0);
        grid.add(lblJenis, 0, 1);
        grid.add(boxJenis, 1, 1);
        grid.add(boxTombol, 1, 2);

        return wrapCard(judul, grid);
    }

    private VBox buildExitFormCard() {
        Label judul = new Label("Kendaraan Keluar");
        judul.getStyleClass().add("section-title");

        fieldNopolKeluar.setPromptText("Nomor polisi yang keluar");
        fieldNopolKeluar.getStyleClass().add("input-field");
        GridPane.setHgrow(fieldNopolKeluar, Priority.ALWAYS);

        btnKeluar.getStyleClass().add("btn-danger");
        btnResetKeluar.getStyleClass().add("btn-secondary");
        HBox boxTombol = new HBox(10, btnKeluar, btnResetKeluar);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.add(createFormLabel("Nomor Polisi"), 0, 0);
        grid.add(fieldNopolKeluar, 1, 0);
        grid.add(boxTombol, 1, 1);

        return wrapCard(judul, grid);
    }

    private VBox buildTariffSettingsCard() {
        Label judul = new Label("Pengaturan Tarif (Rp / Jam)");
        judul.getStyleClass().add("section-title");

        fieldTarifMotor.setPromptText("Contoh: 2000");
        fieldTarifMotor.getStyleClass().add("input-field");
        GridPane.setHgrow(fieldTarifMotor, Priority.ALWAYS);

        fieldTarifMobil.setPromptText("Contoh: 5000");
        fieldTarifMobil.getStyleClass().add("input-field");
        GridPane.setHgrow(fieldTarifMobil, Priority.ALWAYS);

        btnSimpanTarif.getStyleClass().add("btn-info");
        btnDefaultTarif.getStyleClass().add("btn-secondary");
        HBox boxTombol = new HBox(10, btnSimpanTarif, btnDefaultTarif);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.add(createFormLabel("Tarif Motor"), 0, 0);
        grid.add(fieldTarifMotor, 1, 0);
        grid.add(createFormLabel("Tarif Mobil"), 0, 1);
        grid.add(fieldTarifMobil, 1, 1);
        grid.add(boxTombol, 1, 2);

        return wrapCard(judul, grid);
    }

    private VBox buildStorageCard() {
        Label judul = new Label("Laporan & Penyimpanan Data");
        judul.getStyleClass().add("section-title");

        btnLihatLog.getStyleClass().add("btn-info");
        HBox boxTombol = new HBox(10, btnLihatLog);

        labelRiwayat.getStyleClass().add("summary-highlight");
        labelRiwayat.setWrapText(true);
        labelRiwayat.setMinHeight(Label.USE_PREF_SIZE);

        Label catatan = new Label("Data parkir dan log transaksi tersimpan secara otomatis.");
        catatan.getStyleClass().add("info-text");
        catatan.setWrapText(true);

        VBox isi = new VBox(12, boxTombol, labelRiwayat, catatan);
        return wrapCard(judul, isi);
    }

    private VBox buildActiveVehiclesCard() {
        Label judul = new Label("Kendaraan yang Sedang Parkir Saat Ini");
        judul.getStyleClass().add("section-title");

        fieldCariAktif.setPromptText("Cari nomor polisi...");
        fieldCariAktif.getStyleClass().add("input-field");
        HBox.setHgrow(fieldCariAktif, Priority.ALWAYS);

        comboFilterJenis.getItems().addAll("Semua", "Motor", "Mobil");
        comboFilterJenis.setValue("Semua");
        comboFilterJenis.getStyleClass().add("filter-combo");

        btnCari.getStyleClass().add("btn-info");
        btnResetCari.getStyleClass().add("btn-secondary");

        HBox boxCari = new HBox(10, fieldCariAktif, comboFilterJenis, btnCari, btnResetCari);
        boxCari.setAlignment(Pos.CENTER_LEFT);

        boxDaftarAktif.getStyleClass().add("list-container");
        ScrollPane scrollAktif = new ScrollPane(boxDaftarAktif);
        scrollAktif.setFitToWidth(true);
        scrollAktif.setPrefHeight(300);
        scrollAktif.setMinHeight(220);
        scrollAktif.getStyleClass().add("list-scroll");

        VBox isi = new VBox(12, boxCari, scrollAktif);
        return wrapCard(judul, isi);
    }

    private VBox buildHistoryCard() {
        Label judul = new Label("Riwayat Transaksi Selesai");
        judul.getStyleClass().add("section-title");

        boxDaftarRiwayat.getStyleClass().add("list-container");
        ScrollPane scrollRiwayat = new ScrollPane(boxDaftarRiwayat);
        scrollRiwayat.setFitToWidth(true);
        scrollRiwayat.setPrefHeight(290);
        scrollRiwayat.setMinHeight(210);
        scrollRiwayat.getStyleClass().add("list-scroll");

        return wrapCard(judul, scrollRiwayat);
    }

    private VBox wrapCard(Label judul, Node isi) {
        VBox kotak = new VBox(14, judul, isi);
        kotak.getStyleClass().add("card");
        return kotak;
    }

    private Label createFormLabel(String teks) {
        Label lbl = new Label(teks);
        lbl.getStyleClass().add("form-label");
        lbl.setMinWidth(95);
        return lbl;
    }

    /**
     * Merender 3 kartu statistik berdampingan (Zona A, Zona B, dan Total) beserta ProgressBar.
     */
    public void renderDashboard(List<ZonaParkir> daftarZona,
                                int totalTerisi, int totalKapasitas, int totalTersedia, double persenTotal) {
        boxDashboard.getChildren().clear();

        for (ZonaParkir z : daftarZona) {
            String cardStyle = z.getJenisDiterima() == JenisKendaraan.MOTOR
                    ? "stat-card-motor" : "stat-card-mobil";
            String judul = z.getNama() + " (" + z.getJenisDiterima() + ")";
            String angka = z.getTerisi() + " / " + z.getKapasitas();
            String meta = String.format("%d slot tersedia • %.0f%% terisi",
                    z.getSlotTersedia(), z.getPersentaseKeterisian());
            double rasio = (double) z.getTerisi() / z.getKapasitas();

            boxDashboard.getChildren().add(buildStatCard(judul, angka, meta, rasio, cardStyle));
        }

        String angkaTotal = totalTerisi + " / " + totalKapasitas;
        String metaTotal = String.format("%d slot tersedia • %.0f%% keterisian total", totalTersedia, persenTotal);
        double rasioTotal = totalKapasitas > 0 ? ((double) totalTerisi / totalKapasitas) : 0.0;
        boxDashboard.getChildren().add(
                buildStatCard("Total Seluruh Zona", angkaTotal, metaTotal, rasioTotal, "stat-card-total"));
    }

    private VBox buildStatCard(String judul, String angka, String meta, double rasio, String accentClass) {
        Label lblJudul = new Label(judul.toUpperCase());
        lblJudul.getStyleClass().add("stat-title");

        Label lblAngka = new Label(angka);
        lblAngka.getStyleClass().add("stat-value");

        Label lblMeta = new Label(meta);
        lblMeta.getStyleClass().add("stat-meta");

        ProgressBar progressBar = new ProgressBar(rasio);
        progressBar.setMaxWidth(Double.MAX_VALUE);
        progressBar.getStyleClass().addAll("zone-progress", resolveProgressClass(rasio));

        VBox card = new VBox(8, lblJudul, lblAngka, progressBar, lblMeta);
        card.getStyleClass().addAll("stat-card", accentClass);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private String resolveProgressClass(double rasio) {
        if (rasio < 0.50) {
            return "progress-low";
        }
        if (rasio <= 0.80) {
            return "progress-mid";
        }
        return "progress-high";
    }

    /**
     * Merender daftar kendaraan yang sedang parkir sebagai baris HBox rapi dengan badge berwarna.
     */
    public void renderActiveVehicles(List<Kendaraan> daftar, boolean belumAdaKendaraan) {
        boxDaftarAktif.getChildren().clear();

        if (daftar.isEmpty()) {
            String pesan = belumAdaKendaraan
                    ? "Belum ada kendaraan yang sedang parkir."
                    : "Kendaraan yang dicari tidak ditemukan.";
            Label empty = new Label(pesan);
            empty.getStyleClass().add("empty-state");
            boxDaftarAktif.getChildren().add(empty);
            return;
        }

        for (int i = 0; i < daftar.size(); i++) {
            Kendaraan k = daftar.get(i);
            HBox row = createRowBox(i);

            Label lblNo = new Label((i + 1) + ".");
            lblNo.getStyleClass().add("row-index");

            Label lblNopol = new Label(k.getNomorPolisi());
            lblNopol.getStyleClass().add("row-nopol");

            Label badgeJenis = createJenisBadge(k.getJenis());
            Label badgeZona = createZonaBadge(k.getNamaZona(), k.getJenis());

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label lblWaktu = new Label("Masuk " + k.getWaktuMasukFormatted());
            lblWaktu.getStyleClass().add("row-time");

            row.getChildren().addAll(lblNo, lblNopol, badgeJenis, badgeZona, spacer, lblWaktu);
            boxDaftarAktif.getChildren().add(row);
        }
    }

    /**
     * Merender riwayat transaksi selesai (urutan terbaru di atas) sebagai baris HBox rapi.
     */
    public void renderTransactionHistory(List<TransaksiParkir> daftar) {
        boxDaftarRiwayat.getChildren().clear();

        if (daftar.isEmpty()) {
            Label empty = new Label("Belum ada transaksi selesai.");
            empty.getStyleClass().add("empty-state");
            boxDaftarRiwayat.getChildren().add(empty);
            return;
        }

        int nomor = 1;
        for (int i = daftar.size() - 1; i >= 0; i--) {
            TransaksiParkir t = daftar.get(i);
            Kendaraan k = t.getKendaraan();
            HBox row = createRowBox(nomor - 1);

            Label lblNo = new Label(nomor + ".");
            lblNo.getStyleClass().add("row-index");

            Label lblNopol = new Label(k.getNomorPolisi());
            lblNopol.getStyleClass().add("row-nopol");

            Label badgeJenis = createJenisBadge(k.getJenis());
            Label badgeZona = createZonaBadge(k.getNamaZona(), k.getJenis());
            HBox topInfo = new HBox(8, lblNopol, badgeJenis, badgeZona);
            topInfo.setAlignment(Pos.CENTER_LEFT);

            Label lblWaktu = new Label(k.getWaktuMasukFormatted() + " → " + t.getWaktuKeluarFormatted()
                    + "  •  " + t.getDurasiFormatted());
            lblWaktu.getStyleClass().add("row-time");

            VBox detailBox = new VBox(4, topInfo, lblWaktu);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label lblBiaya = new Label("Rp" + formatNominal(t.getBiaya()));
            lblBiaya.getStyleClass().add("row-cost");

            row.getChildren().addAll(lblNo, detailBox, spacer, lblBiaya);
            boxDaftarRiwayat.getChildren().add(row);
            nomor++;
        }
    }

    private HBox createRowBox(int index) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add(index % 2 == 0 ? "list-row" : "list-row-alt");
        return row;
    }

    private Label createJenisBadge(JenisKendaraan jenis) {
        Label badge = new Label(jenis.toString());
        String jenisClass = (jenis == JenisKendaraan.MOTOR) ? "badge-motor" : "badge-mobil";
        badge.getStyleClass().addAll("badge", jenisClass);
        return badge;
    }

    private Label createZonaBadge(String namaZona, JenisKendaraan jenis) {
        Label badge = new Label(namaZona);
        String zonaClass = (jenis == JenisKendaraan.MOTOR) ? "badge-zona-a" : "badge-zona-b";
        badge.getStyleClass().addAll("badge", zonaClass);
        return badge;
    }

    /**
     * Memperbarui label nominal tarif pada chip pilihan kendaraan dan kolom pengaturan tarif.
     */
    public void renderTarif(long tarifMotor, long tarifMobil) {
        rbMotor.setText("Motor • Rp" + formatNominal(tarifMotor) + "/jam");
        rbMobil.setText("Mobil • Rp" + formatNominal(tarifMobil) + "/jam");
        fieldTarifMotor.setText(String.valueOf(tarifMotor));
        fieldTarifMobil.setText(String.valueOf(tarifMobil));
    }

    public static String formatNominal(long nominal) {
        return String.format(Locale.GERMAN, "%,d", nominal);
    }

    /**
     * Membuka jendela modal Log Transaksi Interaktif yang mendukung pencarian, filter, dan ringkasan.
     */
    public void showInteractiveLog(String isiLog) {
        Stage dialogStage = new Stage();
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setTitle("Log Transaksi Parkir");
        if (btnLihatLog.getScene() != null && btnLihatLog.getScene().getWindow() != null) {
            dialogStage.initOwner(btnLihatLog.getScene().getWindow());
        }

        dialogStage.setScene(createLogScene(isiLog, dialogStage::close));
        dialogStage.setMinWidth(760);
        dialogStage.setMinHeight(540);
        dialogStage.showAndWait();
    }

    /**
     * Membangun tampilan Scene Log Transaksi Interaktif bergaya glassmorphism.
     */
    public Scene createLogScene(String isiLog, Runnable onClose) {
        ArrayList<String> allEntries = parseLogLines(isiLog);

        Label lblJudul = new Label("Log Transaksi Parkir");
        lblJudul.getStyleClass().add("dialog-title");
        Label lblSub = new Label("Pantau, cari, dan filter catatan transaksi yang tersimpan di sistem");
        lblSub.getStyleClass().add("app-subtitle");
        VBox titleBox = new VBox(2, lblJudul, lblSub);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Label lblBadgeCount = new Label("0 Transaksi");
        lblBadgeCount.getStyleClass().add("header-badge");
        HBox header = new HBox(12, titleBox, headerSpacer, lblBadgeCount);
        header.setAlignment(Pos.CENTER_LEFT);

        // 3 Kartu Ringkasan Log
        Label lblJumlahLog = new Label("0");
        Label lblTotalLog = new Label("Rp0");
        Label lblRincianLog = new Label("0 Motor • 0 Mobil");
        HBox summaryBar = new HBox(12,
                buildMiniStatCard("TRANSAKSI DITAMPILKAN", lblJumlahLog, "mini-stat-value"),
                buildMiniStatCard("TOTAL PENDAPATAN", lblTotalLog, "mini-stat-cost"),
                buildMiniStatCard("RINCIAN KENDARAAN", lblRincianLog, "mini-stat-value"));

        // Toolbar Pencarian, Filter Jenis, dan Urutan
        TextField fieldCariLog = new TextField();
        fieldCariLog.setPromptText("Cari nomor polisi atau tanggal...");
        fieldCariLog.getStyleClass().add("input-field");
        HBox.setHgrow(fieldCariLog, Priority.ALWAYS);

        ComboBox<String> comboJenisLog = new ComboBox<>();
        comboJenisLog.getItems().addAll("Semua Jenis", "Motor", "Mobil");
        comboJenisLog.setValue("Semua Jenis");
        comboJenisLog.getStyleClass().add("filter-combo");

        ComboBox<String> comboUrutanLog = new ComboBox<>();
        comboUrutanLog.getItems().addAll("Terbaru", "Terlama");
        comboUrutanLog.setValue("Terbaru");
        comboUrutanLog.getStyleClass().add("filter-combo");

        Button btnResetLog = new Button("Reset");
        btnResetLog.getStyleClass().add("btn-secondary");

        HBox filterBar = new HBox(10, fieldCariLog, comboJenisLog, comboUrutanLog, btnResetLog);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        // Wadah Baris Log
        VBox boxLogRows = new VBox(8);
        boxLogRows.getStyleClass().add("list-container");
        ScrollPane logScroll = new ScrollPane(boxLogRows);
        logScroll.setFitToWidth(true);
        VBox.setVgrow(logScroll, Priority.ALWAYS);
        logScroll.getStyleClass().add("list-scroll");

        VBox mainCard = new VBox(12, filterBar, logScroll);
        mainCard.getStyleClass().add("card");
        VBox.setVgrow(mainCard, Priority.ALWAYS);

        // Footer Detail & Tombol Tutup
        Label lblDetail = new Label("Klik baris transaksi untuk melihat ringkasan detail.");
        lblDetail.getStyleClass().add("info-text");
        lblDetail.setWrapText(true);
        HBox.setHgrow(lblDetail, Priority.ALWAYS);

        Button btnTutup = new Button("Tutup");
        btnTutup.getStyleClass().add("btn-info");
        btnTutup.setOnAction(e -> onClose.run());

        HBox footer = new HBox(12, lblDetail, btnTutup);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.getStyleClass().add("status-bar");

        final HBox[] selectedRowHolder = new HBox[1];
        Runnable applyFilter = () -> {
            String keyword = fieldCariLog.getText().trim().toLowerCase();
            String jenisFilter = comboJenisLog.getValue();
            boolean terbaru = "Terbaru".equals(comboUrutanLog.getValue());

            ArrayList<String> filtered = filterLogLines(allEntries, keyword, jenisFilter, terbaru);
            selectedRowHolder[0] = null;
            renderFilteredLogRows(filtered, allEntries.isEmpty(), boxLogRows,
                    lblBadgeCount, lblJumlahLog, lblTotalLog, lblRincianLog, lblDetail, selectedRowHolder);
        };

        fieldCariLog.setOnKeyReleased(e -> applyFilter.run());
        fieldCariLog.setOnAction(e -> applyFilter.run());
        comboJenisLog.setOnAction(e -> applyFilter.run());
        comboUrutanLog.setOnAction(e -> applyFilter.run());
        btnResetLog.setOnAction(e -> {
            fieldCariLog.clear();
            comboJenisLog.setValue("Semua Jenis");
            comboUrutanLog.setValue("Terbaru");
            lblDetail.setText("Klik baris transaksi untuk melihat ringkasan detail.");
            applyFilter.run();
        });

        applyFilter.run();

        VBox dialogRoot = new VBox(14, header, summaryBar, mainCard, footer);
        dialogRoot.setPadding(new Insets(20));
        dialogRoot.getStyleClass().add("root-container");

        Scene scene = new Scene(dialogRoot, 860, 620);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        return scene;
    }

    private VBox buildMiniStatCard(String title, Label valueLabel, String valueClass) {
        Label lblTitle = new Label(title);
        lblTitle.getStyleClass().add("stat-title");
        valueLabel.getStyleClass().add(valueClass);

        VBox card = new VBox(4, lblTitle, valueLabel);
        card.getStyleClass().add("stat-card");
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private ArrayList<String> parseLogLines(String isiLog) {
        ArrayList<String> entries = new ArrayList<>();
        if (isiLog == null || isiLog.trim().isEmpty()) {
            return entries;
        }
        String[] lines = isiLog.split("\\R");
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && trimmed.contains("|")) {
                entries.add(trimmed);
            }
        }
        return entries;
    }

    private ArrayList<String> filterLogLines(List<String> entries, String keyword,
                                             String jenisFilter, boolean newestFirst) {
        ArrayList<String> result = new ArrayList<>();
        int start = newestFirst ? entries.size() - 1 : 0;
        int end = newestFirst ? -1 : entries.size();
        int step = newestFirst ? -1 : 1;

        for (int i = start; i != end; i += step) {
            String line = entries.get(i);
            String[] parts = line.split("\\|");
            if (parts.length < 6) {
                continue;
            }
            String jenis = parts[1].trim();
            boolean matchKeyword = keyword.isEmpty() || line.toLowerCase().contains(keyword);
            boolean matchJenis = "Semua Jenis".equals(jenisFilter) || jenis.equalsIgnoreCase(jenisFilter);
            if (matchKeyword && matchJenis) {
                result.add(line);
            }
        }
        return result;
    }

    private void renderFilteredLogRows(List<String> lines, boolean logKosong, VBox container,
                                       Label lblBadge, Label lblJumlah, Label lblTotal,
                                       Label lblRincian, Label lblDetail, HBox[] selectedHolder) {
        container.getChildren().clear();

        int countMotor = 0;
        int countMobil = 0;
        long totalPendapatan = 0;

        if (lines.isEmpty()) {
            String emptyMsg = logKosong
                    ? "Belum ada catatan transaksi yang tersimpan."
                    : "Tidak ada transaksi yang cocok dengan pencarian.";
            Label empty = new Label(emptyMsg);
            empty.getStyleClass().add("empty-state");
            container.getChildren().add(empty);
        } else {
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                String[] parts = line.split("\\|");
                String nopol = parts[0].trim();
                String jenisText = parts[1].trim();
                String zona = parts[2].trim();
                String waktu = parts[3].trim().replace("->", "→");
                String durasi = parts[4].trim();
                long biaya = parseNominalRupiah(parts[5].trim());

                JenisKendaraan jenisEnum = "Mobil".equalsIgnoreCase(jenisText)
                        ? JenisKendaraan.MOBIL : JenisKendaraan.MOTOR;
                if (jenisEnum == JenisKendaraan.MOTOR) {
                    countMotor++;
                } else {
                    countMobil++;
                }
                totalPendapatan += biaya;

                HBox row = createRowBox(i);
                Label lblNo = new Label((i + 1) + ".");
                lblNo.getStyleClass().add("row-index");

                Label lblNopol = new Label(nopol);
                lblNopol.getStyleClass().add("row-nopol");

                Label badgeJenis = createJenisBadge(jenisEnum);
                Label badgeZona = createZonaBadge(zona, jenisEnum);
                HBox topInfo = new HBox(8, lblNopol, badgeJenis, badgeZona);
                topInfo.setAlignment(Pos.CENTER_LEFT);

                Label lblWaktu = new Label(waktu + "  •  " + durasi);
                lblWaktu.getStyleClass().add("row-time");
                VBox detailBox = new VBox(4, topInfo, lblWaktu);

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                Label lblBiaya = new Label("Rp" + formatNominal(biaya));
                lblBiaya.getStyleClass().add("row-cost");

                row.getChildren().addAll(lblNo, detailBox, spacer, lblBiaya);
                int rowIndex = i;
                row.setOnMouseClicked(e -> {
                    if (selectedHolder[0] != null) {
                        selectedHolder[0].getStyleClass().remove("list-row-selected");
                    }
                    row.getStyleClass().add("list-row-selected");
                    selectedHolder[0] = row;
                    lblDetail.setText(String.format("#%d • %s (%s - %s) • %s • %s • Rp%s",
                            rowIndex + 1, nopol, jenisText, zona, waktu, durasi, formatNominal(biaya)));
                });
                container.getChildren().add(row);
            }
        }

        lblBadge.setText(lines.size() + " Transaksi");
        lblJumlah.setText(String.valueOf(lines.size()));
        lblTotal.setText("Rp" + formatNominal(totalPendapatan));
        lblRincian.setText(countMotor + " Motor • " + countMobil + " Mobil");
    }

    private long parseNominalRupiah(String teks) {
        String angka = teks.replaceAll("[^0-9]", "");
        if (angka.isEmpty()) {
            return 0;
        }
        try {
            return Long.parseLong(angka);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    /**
     * Menampilkan tiket masuk kendaraan dalam dialog terstruktur yang mudah dibaca.
     */
    public void showTiketMasuk(Kendaraan k) {
        showCustomAlertDialog(AlertType.INFORMATION, "Pendaftaran Masuk Berhasil",
                createTiketMasukContent(k));
    }

    /**
     * Menampilkan struk pembayaran kendaraan keluar yang jelas dan rapi.
     */
    public void showStrukKeluar(TransaksiParkir t) {
        showCustomAlertDialog(AlertType.INFORMATION, "Pembayaran Berhasil",
                createStrukKeluarContent(t));
    }

    /**
     * Membangun konten tiket masuk kendaraan untuk dialog konfirmasi.
     */
    public VBox createTiketMasukContent(Kendaraan k) {
        Label badgeStatus = new Label("✓ KENDARAAN TERCATAT MASUK");
        badgeStatus.getStyleClass().add("header-badge");

        Label lblNopol = new Label(k.getNomorPolisi());
        lblNopol.getStyleClass().add("receipt-nopol");

        HBox headerInfo = new HBox(10, lblNopol, createJenisBadge(k.getJenis()),
                createZonaBadge(k.getNamaZona(), k.getJenis()));
        headerInfo.setAlignment(Pos.CENTER_LEFT);

        Region divider = new Region();
        divider.getStyleClass().add("receipt-divider");

        GridPane detailGrid = new GridPane();
        detailGrid.setHgap(16);
        detailGrid.setVgap(8);
        addReceiptRow(detailGrid, 0, "Zona Parkir", k.getNamaZona());
        addReceiptRow(detailGrid, 1, "Waktu Masuk", k.getWaktuMasukFormatted());
        addReceiptRow(detailGrid, 2, "Tarif Parkir", "Rp" + formatNominal(k.getTarifPerJam()) + " / jam");

        VBox card = new VBox(12, badgeStatus, headerInfo, divider, detailGrid);
        card.getStyleClass().add("receipt-card");
        card.setPrefWidth(410);
        return card;
    }

    /**
     * Membangun konten struk pembayaran keluar kendaraan dengan total biaya yang menonjol.
     */
    public VBox createStrukKeluarContent(TransaksiParkir t) {
        Kendaraan k = t.getKendaraan();

        Label badgeStatus = new Label("✓ PEMBAYARAN BERHASIL");
        badgeStatus.getStyleClass().add("header-badge");

        Label lblNopol = new Label(k.getNomorPolisi());
        lblNopol.getStyleClass().add("receipt-nopol");

        HBox headerInfo = new HBox(10, lblNopol, createJenisBadge(k.getJenis()),
                createZonaBadge(k.getNamaZona(), k.getJenis()));
        headerInfo.setAlignment(Pos.CENTER_LEFT);

        Region divider = new Region();
        divider.getStyleClass().add("receipt-divider");

        GridPane detailGrid = new GridPane();
        detailGrid.setHgap(16);
        detailGrid.setVgap(8);
        addReceiptRow(detailGrid, 0, "Waktu Masuk", k.getWaktuMasukFormatted());
        addReceiptRow(detailGrid, 1, "Waktu Keluar", t.getWaktuKeluarFormatted());
        addReceiptRow(detailGrid, 2, "Durasi Parkir", t.getDurasiFormatted());
        addReceiptRow(detailGrid, 3, "Rincian Tarif",
                t.getJamDibulatkan() + " jam × Rp" + formatNominal(k.getTarifPerJam()) + "/jam");

        Label lblTotalJudul = new Label("TOTAL BAYAR");
        lblTotalJudul.getStyleClass().add("receipt-total-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label lblTotalNominal = new Label("Rp" + formatNominal(t.getBiaya()));
        lblTotalNominal.getStyleClass().add("receipt-total-amount");

        HBox totalBox = new HBox(12, lblTotalJudul, spacer, lblTotalNominal);
        totalBox.setAlignment(Pos.CENTER_LEFT);
        totalBox.getStyleClass().add("receipt-total-box");

        VBox card = new VBox(12, badgeStatus, headerInfo, divider, detailGrid, totalBox);
        card.getStyleClass().add("receipt-card");
        card.setPrefWidth(430);
        return card;
    }

    private void addReceiptRow(GridPane grid, int row, String label, String value) {
        Label lblKey = new Label(label);
        lblKey.getStyleClass().add("receipt-key");

        Label lblVal = new Label(value);
        lblVal.getStyleClass().add("receipt-value");

        grid.add(lblKey, 0, row);
        grid.add(lblVal, 1, row);
    }

    // Helper method untuk menampilkan dialog Alert secara dinamis (sesuai Modul 12)
    public void tampilkanAlert(AlertType tipe, String judul, String pesan) {
        String badgeTeks = "INFORMASI";
        String badgeClass = "alert-badge-info";
        if (tipe == AlertType.WARNING) {
            badgeTeks = "PERINGATAN";
            badgeClass = "alert-badge-warn";
        } else if (tipe == AlertType.ERROR) {
            badgeTeks = "KESALAHAN";
            badgeClass = "alert-badge-warn";
        }

        Label badge = new Label(badgeTeks);
        badge.getStyleClass().add(badgeClass);

        Label lblPesan = new Label(pesan);
        lblPesan.setWrapText(true);
        lblPesan.getStyleClass().add("alert-message");

        VBox card = new VBox(12, badge, lblPesan);
        card.getStyleClass().add("receipt-card");
        card.setPrefWidth(390);

        showCustomAlertDialog(tipe, judul, card);
    }

    private void showCustomAlertDialog(AlertType tipe, String judul, Node content) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setGraphic(null);

        if (btnLihatLog.getScene() != null && btnLihatLog.getScene().getWindow() != null) {
            alert.initOwner(btnLihatLog.getScene().getWindow());
        }

        alert.getDialogPane().getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        alert.getDialogPane().getStyleClass().add("custom-dialog");
        alert.getDialogPane().setContent(content);
        alert.showAndWait();
    }

    // Getter untuk Controller
    public TextField getFieldNopolMasuk() { return fieldNopolMasuk; }
    public RadioButton getRbMotor() { return rbMotor; }
    public RadioButton getRbMobil() { return rbMobil; }
    public Button getBtnMasuk() { return btnMasuk; }
    public Button getBtnResetMasuk() { return btnResetMasuk; }

    public TextField getFieldNopolKeluar() { return fieldNopolKeluar; }
    public Button getBtnKeluar() { return btnKeluar; }
    public Button getBtnResetKeluar() { return btnResetKeluar; }

    public TextField getFieldTarifMotor() { return fieldTarifMotor; }
    public TextField getFieldTarifMobil() { return fieldTarifMobil; }
    public Button getBtnSimpanTarif() { return btnSimpanTarif; }
    public Button getBtnDefaultTarif() { return btnDefaultTarif; }

    public Button getBtnLihatLog() { return btnLihatLog; }

    public TextField getFieldCariAktif() { return fieldCariAktif; }
    public ComboBox<String> getComboFilterJenis() { return comboFilterJenis; }
    public Button getBtnCari() { return btnCari; }
    public Button getBtnResetCari() { return btnResetCari; }

    public void setRiwayat(String teks) { labelRiwayat.setText(teks); }
    public void setHasil(String teks) { labelHasil.setText(teks); }
}
