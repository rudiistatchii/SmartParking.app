package com.mycompany.smartpark;

import model.JenisKendaraan;
import model.Kendaraan;
import model.Mobil;
import model.Motor;
import model.TransaksiParkir;
import model.ZonaParkir;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Scanner;

// Logika aplikasi & File Handling (Materi Pertemuan 11: File I/O & Object Serialization)
public class ParkirService {
    private final ArrayList<ZonaParkir> daftarZona = new ArrayList<>();
    private final ArrayList<Kendaraan> kendaraanAktif = new ArrayList<>();
    private final ArrayList<TransaksiParkir> riwayat = new ArrayList<>();

    public ParkirService() {
        // Otomatis memuat data objek saat aplikasi pertama kali berjalan
        muatDataObjek();
    }

    public ArrayList<ZonaParkir> getDaftarZona() { return daftarZona; }
    public ArrayList<Kendaraan> getKendaraanAktif() { return kendaraanAktif; }
    public ArrayList<TransaksiParkir> getRiwayat() { return riwayat; }

    public long getTotalPendapatan() {
        long total = 0;
        for (TransaksiParkir t : riwayat) {
            total += t.getBiaya();
        }
        return total;
    }

    public ZonaParkir rekomendasiZona(JenisKendaraan jenis) {
        for (ZonaParkir z : daftarZona) {
            if (z.isSesuai(jenis) && !z.isPenuh()) {
                return z;
            }
        }
        return null;
    }

    public Kendaraan cariAktif(String nopol) {
        String cari = nopol.trim().replaceAll("\\s+", " ").toUpperCase();
        for (Kendaraan k : kendaraanAktif) {
            if (k.getNomorPolisi().equals(cari)) {
                return k;
            }
        }
        return null;
    }

    private ZonaParkir cariZona(String nama) {
        for (ZonaParkir z : daftarZona) {
            if (z.getNama().equals(nama)) {
                return z;
            }
        }
        return null;
    }

    // Melempar IllegalArgumentException jika data tidak valid
    public Kendaraan kendaraanMasuk(String nopol, JenisKendaraan jenis) {
        if (nopol == null || nopol.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor polisi tidak boleh kosong.");
        }
        if (jenis == null) {
            throw new IllegalArgumentException("Pilih jenis kendaraan terlebih dahulu.");
        }
        if (cariAktif(nopol) != null) {
            throw new IllegalArgumentException("Kendaraan dengan nomor polisi itu sudah parkir.");
        }
        ZonaParkir zona = rekomendasiZona(jenis);
        if (zona == null) {
            throw new IllegalArgumentException("Maaf, tidak ada zona " + jenis + " yang tersedia (penuh).");
        }

        Kendaraan k;
        if (jenis == JenisKendaraan.MOTOR) {
            k = new Motor(nopol, zona.getNama());
        } else {
            k = new Mobil(nopol, zona.getNama());
        }
        zona.tambahKendaraan();
        kendaraanAktif.add(k);

        // Simpan objek secara otomatis agar data tidak hilang (Persistensi)
        simpanDataObjek();
        return k;
    }

    public TransaksiParkir kendaraanKeluar(String nopol) {
        if (nopol == null || nopol.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor polisi tidak boleh kosong.");
        }
        Kendaraan k = cariAktif(nopol);
        if (k == null) {
            throw new IllegalArgumentException("Kendaraan tidak ditemukan di area parkir.");
        }

        LocalDateTime keluar = LocalDateTime.now();
        long jam = TransaksiParkir.hitungJamDibulatkan(
                Duration.between(k.getWaktuMasuk(), keluar));
        long biaya = jam * k.getTarifPerJam();

        TransaksiParkir t = new TransaksiParkir(k, keluar, biaya);
        riwayat.add(t);
        kendaraanAktif.remove(k);

        ZonaParkir zona = cariZona(k.getNamaZona());
        if (zona != null) {
            zona.kurangiKendaraan();
        }

        // 1. Simpan perubahan objek ke file biner (.dat)
        simpanDataObjek();

        // 2. Tulis log struk transaksi ke file teks (.txt) menggunakan FileWriter
        catatLogTeks(t);

        return t;
    }

    // =========================================================================
    // IMPLEMENTASI MATERI PERTEMUAN 11: FILE I/O TEKS & OBJECT SERIALIZATION
    // =========================================================================

    // 1. FILE I/O TEKS DASAR (Menulis dengan FileWriter)
    public void catatLogTeks(TransaksiParkir t) {
        try {
            // Membuka pipa tulis ke file log_parkir.txt (mode append = true agar menambah ke bawah)
            FileWriter pipaTulis = new FileWriter("log_parkir.txt", true);
            pipaTulis.write(t.toString() + "\n");
            pipaTulis.close();
            System.out.println("Sukses menulis riwayat ke log_parkir.txt");
        } catch (IOException e) {
            System.err.println("Gagal menulis file log: " + e.getMessage());
        }
    }

    // 2. FILE I/O TEKS DASAR (Membaca dengan File dan Scanner)
    public String bacaLogTeks() {
        StringBuilder isiLog = new StringBuilder();
        try {
            File fileYangDibaca = new File("log_parkir.txt");
            if (!fileYangDibaca.exists()) {
                return "File log_parkir.txt belum ada. Lakukan transaksi keluar terlebih dahulu.";
            }

            // Scanner dicolokkan ke objek File fisik
            Scanner mesinBaca = new Scanner(fileYangDibaca);
            while (mesinBaca.hasNextLine()) {
                isiLog.append(mesinBaca.nextLine()).append("\n");
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            return "Gagal: File log_parkir.txt tidak ditemukan!";
        }
        return isiLog.toString();
    }

    // 3. OBJECT SERIALIZATION (Membekukan objek ke data_parkir.dat)
    public void simpanDataObjek() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_parkir.dat");
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);

            // Serialisasi data zona, kendaraan aktif, dan riwayat transaksi
            mesinPembeku.writeObject(daftarZona);
            mesinPembeku.writeObject(kendaraanAktif);
            mesinPembeku.writeObject(riwayat);

            mesinPembeku.close();
            System.out.println("Objek data parkir berhasil disimpan ke data_parkir.dat!");
        } catch (Exception e) {
            System.err.println("Gagal menyimpan objek: " + e.getMessage());
        }
    }

    // 4. OBJECT DESERIALIZATION (Menghidupkan kembali objek dari data_parkir.dat)
    @SuppressWarnings("unchecked")
    public void muatDataObjek() {
        File fileFisik = new File("data_parkir.dat");
        if (!fileFisik.exists()) {
            inisialisasiZonaDefault();
            return;
        }

        try {
            FileInputStream fileMasuk = new FileInputStream(fileFisik);
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);

            ArrayList<ZonaParkir> zonaDimuat = (ArrayList<ZonaParkir>) mesinPembangkit.readObject();
            ArrayList<Kendaraan> aktifDimuat = (ArrayList<Kendaraan>) mesinPembangkit.readObject();
            ArrayList<TransaksiParkir> riwayatDimuat = (ArrayList<TransaksiParkir>) mesinPembangkit.readObject();

            daftarZona.clear();
            daftarZona.addAll(zonaDimuat);

            kendaraanAktif.clear();
            kendaraanAktif.addAll(aktifDimuat);

            riwayat.clear();
            riwayat.addAll(riwayatDimuat);

            mesinPembangkit.close();
            System.out.println("Objek data parkir berhasil dimuat dari data_parkir.dat!");
        } catch (Exception e) {
            System.err.println("Gagal memuat objek: " + e.getMessage());
            if (daftarZona.isEmpty()) {
                inisialisasiZonaDefault();
            }
        }
    }

    private void inisialisasiZonaDefault() {
        daftarZona.clear();
        daftarZona.add(new ZonaParkir("Zona A", JenisKendaraan.MOTOR, 20));
        daftarZona.add(new ZonaParkir("Zona B", JenisKendaraan.MOBIL, 10));
    }
}