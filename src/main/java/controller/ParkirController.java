package controller;

import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.TextField;
import model.JenisKendaraan;
import model.Kendaraan;
import model.Mobil;
import model.Motor;
import model.ParkirException;
import model.ParkirService;
import model.TransaksiParkir;
import view.SmartParkView;

import java.util.ArrayList;

/**
 * Layer Controller (MVC): menangani event klik tombol, validasi input,
 * error handling, dan memperbarui tampilan View dari data Model.
 */
public class ParkirController {
    private static final String REGEX_NOPOL = "^[a-zA-Z]{1,2}\\s*\\d{1,4}\\s*[a-zA-Z]{0,3}$";

    private final ParkirService model;
    private final SmartParkView view;

    public ParkirController(ParkirService model, SmartParkView view) {
        this.model = model;
        this.view = view;
        initController();
        perbaruiTampilan();
    }

    private void initController() {
        // 1. Event Handling Tombol Masuk & Keluar (mendukung tombol Enter)
        view.getBtnMasuk().setOnAction(e -> prosesMasuk());
        view.getFieldNopolMasuk().setOnAction(e -> prosesMasuk());
        view.getBtnKeluar().setOnAction(e -> prosesKeluar());
        view.getFieldNopolKeluar().setOnAction(e -> prosesKeluar());

        // 2. Event Handling Tombol Reset
        view.getBtnResetMasuk().setOnAction(e -> resetInput(view.getFieldNopolMasuk()));
        view.getBtnResetKeluar().setOnAction(e -> resetInput(view.getFieldNopolKeluar()));

        // 3. Event Handling Pencarian & Filter Kendaraan Sedang Parkir
        view.getBtnCari().setOnAction(e -> perbaruiDaftarAktif());
        view.getFieldCariAktif().setOnAction(e -> perbaruiDaftarAktif());
        view.getComboFilterJenis().setOnAction(e -> perbaruiDaftarAktif());
        view.getBtnResetCari().setOnAction(e -> {
            view.getFieldCariAktif().clear();
            view.getComboFilterJenis().setValue("Semua");
            perbaruiDaftarAktif();
        });

        // 4. Event Handling Laporan Log Transaksi
        view.getBtnLihatLog().setOnAction(e -> {
            String isiLog = model.bacaLogTeks();
            view.showInteractiveLog(isiLog);
        });

        // 5. Event Handling Pengaturan Tarif Parkir
        view.getBtnSimpanTarif().setOnAction(e -> prosesAturTarif());
        view.getFieldTarifMotor().setOnAction(e -> prosesAturTarif());
        view.getFieldTarifMobil().setOnAction(e -> prosesAturTarif());
        view.getBtnDefaultTarif().setOnAction(e -> resetTarifDefault());
    }

    private void resetInput(TextField field) {
        field.clear();
        field.requestFocus();
    }

    private JenisKendaraan getJenisTerpilih() {
        if (view.getRbMotor().isSelected()) {
            return JenisKendaraan.MOTOR;
        }
        if (view.getRbMobil().isSelected()) {
            return JenisKendaraan.MOBIL;
        }
        return null;
    }

    private JenisKendaraan getFilterJenis() {
        String pilihan = view.getComboFilterJenis().getValue();
        if ("Motor".equals(pilihan)) {
            return JenisKendaraan.MOTOR;
        }
        if ("Mobil".equals(pilihan)) {
            return JenisKendaraan.MOBIL;
        }
        return null;
    }

    private void prosesMasuk() {
        TextField fieldNopol = view.getFieldNopolMasuk();
        String strNopol = fieldNopol.getText().trim();
        JenisKendaraan jenis = getJenisTerpilih();

        // A. Validasi Kolom Kosong
        if (strNopol.isEmpty()) {
            view.tampilkanAlert(AlertType.WARNING, "Peringatan", "Nomor polisi wajib diisi!");
            return;
        }

        // B. Validasi Pola Nomor Polisi (Regex)
        if (!strNopol.matches(REGEX_NOPOL)) {
            view.tampilkanAlert(AlertType.WARNING, "Peringatan",
                    "Format nomor polisi tidak valid!\nContoh format yang benar: BE 1234 AB");
            return;
        }

        if (jenis == null) {
            view.tampilkanAlert(AlertType.WARNING, "Peringatan", "Pilih jenis kendaraan terlebih dahulu!");
            return;
        }

        // C. Error Handling & Eksekusi Simpan
        try {
            Kendaraan k = model.kendaraanMasuk(strNopol, jenis);
            view.showTiketMasuk(k);

            fieldNopol.clear();
            fieldNopol.requestFocus();
            view.setHasil("Berhasil masuk: " + k);
            perbaruiTampilan();
        } catch (ParkirException ex) {
            view.tampilkanAlert(AlertType.WARNING, "Peringatan", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            view.tampilkanAlert(AlertType.WARNING, "Peringatan", ex.getMessage());
        } catch (Exception ex) {
            view.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem", "Terjadi kesalahan: " + ex.getMessage());
        }
    }

    private void prosesKeluar() {
        TextField fieldNopol = view.getFieldNopolKeluar();
        String strNopol = fieldNopol.getText().trim();

        // A. Validasi Kolom Kosong
        if (strNopol.isEmpty()) {
            view.tampilkanAlert(AlertType.WARNING, "Peringatan",
                    "Nomor polisi kendaraan keluar wajib diisi!");
            return;
        }

        // B. Error Handling & Eksekusi Transaksi Keluar
        try {
            TransaksiParkir t = model.kendaraanKeluar(strNopol);
            view.showStrukKeluar(t);

            fieldNopol.clear();
            view.setHasil("Keluar: " + t.getKendaraan().getNomorPolisi()
                    + " | Durasi: " + t.getDurasiFormatted()
                    + " | Biaya: Rp" + SmartParkView.formatNominal(t.getBiaya()));
            perbaruiTampilan();
        } catch (ParkirException ex) {
            view.tampilkanAlert(AlertType.WARNING, "Peringatan", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            view.tampilkanAlert(AlertType.WARNING, "Peringatan", ex.getMessage());
        } catch (Exception ex) {
            view.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem", "Terjadi kesalahan: " + ex.getMessage());
        }
    }

    private void prosesAturTarif() {
        String strMotor = view.getFieldTarifMotor().getText().trim();
        String strMobil = view.getFieldTarifMobil().getText().trim();

        if (strMotor.isEmpty() || strMobil.isEmpty()) {
            view.tampilkanAlert(AlertType.WARNING, "Peringatan",
                    "Tarif motor dan tarif mobil tidak boleh kosong!");
            return;
        }

        try {
            long tarifMotor = Long.parseLong(strMotor);
            long tarifMobil = Long.parseLong(strMobil);

            model.aturTarif(tarifMotor, tarifMobil);
            perbaruiTampilan();
            view.setHasil("Tarif diperbarui: Motor Rp" + SmartParkView.formatNominal(tarifMotor)
                    + "/jam | Mobil Rp" + SmartParkView.formatNominal(tarifMobil) + "/jam");
            view.tampilkanAlert(AlertType.INFORMATION, "Tarif Diperbarui",
                    "Tarif parkir berhasil diubah!\n\n"
                    + "Tarif Motor : Rp" + SmartParkView.formatNominal(tarifMotor) + "/jam\n"
                    + "Tarif Mobil : Rp" + SmartParkView.formatNominal(tarifMobil) + "/jam");
        } catch (NumberFormatException ex) {
            view.tampilkanAlert(AlertType.ERROR, "Kesalahan Format",
                    "Tarif harus berupa angka bulat tanpa huruf/titik (contoh: 3000)!");
        } catch (ParkirException ex) {
            view.tampilkanAlert(AlertType.WARNING, "Peringatan", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            view.tampilkanAlert(AlertType.WARNING, "Peringatan", ex.getMessage());
        }
    }

    private void resetTarifDefault() {
        try {
            model.aturTarif(Motor.TARIF_DEFAULT, Mobil.TARIF_DEFAULT);
            perbaruiTampilan();
            view.setHasil("Tarif dikembalikan ke standar awal (Motor Rp2.000/jam, Mobil Rp5.000/jam).");
            view.tampilkanAlert(AlertType.INFORMATION, "Tarif Default",
                    "Tarif parkir berhasil dikembalikan ke standar awal (Motor Rp2.000/jam, Mobil Rp5.000/jam).");
        } catch (ParkirException ex) {
            view.tampilkanAlert(AlertType.WARNING, "Peringatan", ex.getMessage());
        }
    }

    private void perbaruiTampilan() {
        // 1. Dashboard per zona & ringkasan kapasitas
        int totalKapasitas = model.getTotalKapasitas();
        int totalTerisi = model.getTotalTerisi();
        int totalTersedia = model.getTotalSlotTersedia();
        double persen = totalKapasitas > 0 ? (totalTerisi * 100.0 / totalKapasitas) : 0;

        view.renderDashboard(model.getDaftarZona(), totalTerisi, totalKapasitas, totalTersedia, persen);
        view.renderTarif(model.getTarifMotor(), model.getTarifMobil());

        // 2. Ringkasan transaksi & pendapatan
        view.setRiwayat("Total transaksi: " + model.getRiwayat().size()
                + " | Total pendapatan: Rp" + SmartParkView.formatNominal(model.getTotalPendapatan()));

        // 3. Daftar kendaraan aktif & riwayat transaksi
        perbaruiDaftarAktif();
        perbaruiDaftarRiwayat();
    }

    private void perbaruiDaftarAktif() {
        String kataKunci = view.getFieldCariAktif().getText();
        JenisKendaraan filterJenis = getFilterJenis();
        ArrayList<Kendaraan> daftar = (kataKunci.trim().isEmpty() && filterJenis != null)
                ? model.cariAktif(filterJenis)
                : model.cariDaftarAktif(kataKunci, filterJenis);
        view.renderActiveVehicles(daftar, model.getKendaraanAktif().isEmpty());
    }

    private void perbaruiDaftarRiwayat() {
        ArrayList<TransaksiParkir> daftar = model.getRiwayat();
        view.renderTransactionHistory(daftar);
    }
}
