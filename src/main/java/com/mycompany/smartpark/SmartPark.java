package com.mycompany.smartpark;

import model.JenisKendaraan;
import model.Kendaraan;
import model.Mobil;
import model.Motor;
import model.TransaksiParkir;
import model.ZonaParkir;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Scanner;

public class SmartPark {
    private static final ArrayList<ZonaParkir> daftarZona = new ArrayList<>();
    private static final ArrayList<Kendaraan> kendaraanAktif = new ArrayList<>();
    private static final ArrayList<TransaksiParkir> riwayat = new ArrayList<>();
    private static final Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        // Instansiasi object zona awal
        daftarZona.add(new ZonaParkir("Zona A", JenisKendaraan.MOTOR, 20));
        daftarZona.add(new ZonaParkir("Zona B", JenisKendaraan.MOBIL, 10));

        boolean jalan = true;
        while (jalan) {
            tampilMenu();
            int pilihan = bacaAngka("Pilih menu: ");

            switch (pilihan) {
                case 1:
                    tampilDashboard();
                    break;
                case 2:
                    kendaraanMasuk();
                    break;
                case 3:
                    kendaraanKeluar();
                    break;
                case 4:
                    cariKendaraan();
                    break;
                case 5:
                    tampilRiwayat();
                    break;
                case 0:
                    jalan = false;
                    System.out.println("Terima kasih. Program selesai.");
                    break;
                default:
                    System.out.println("Menu tidak valid.");
            }
        }
    }

    private static void tampilMenu() {
        System.out.println("\n=== SMART PARKING ===");
        System.out.println("1. Dashboard parkir");
        System.out.println("2. Kendaraan masuk");
        System.out.println("3. Kendaraan keluar");
        System.out.println("4. Cari kendaraan aktif");
        System.out.println("5. Riwayat transaksi");
        System.out.println("0. Keluar");
    }

    private static int bacaAngka(String pesan) {
        System.out.print(pesan);
        try {
            return Integer.parseInt(input.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static void tampilDashboard() {
        int totalKapasitas = 0;
        int totalTerisi = 0;
        System.out.println("\n--- Dashboard Parkir ---");
        for (ZonaParkir z : daftarZona) {
            System.out.println(z);
            totalKapasitas += z.getKapasitas();
            totalTerisi += z.getTerisi();
        }
        System.out.printf("Total kapasitas : %d%n", totalKapasitas);
        System.out.printf("Sedang parkir   : %d%n", totalTerisi);
        System.out.printf("Slot tersedia   : %d%n", totalKapasitas - totalTerisi);
        System.out.printf("Keterisian      : %.0f%%%n", totalTerisi * 100.0 / totalKapasitas);
    }

    private static ZonaParkir rekomendasiZona(JenisKendaraan jenis) {
        for (ZonaParkir z : daftarZona) {
            if (z.isSesuai(jenis) && !z.isPenuh()) {
                return z;
            }
        }
        return null;
    }

    private static Kendaraan cariAktif(String nopol) {
        String cari = nopol.trim().replaceAll("\\s+", " ").toUpperCase();
        for (Kendaraan k : kendaraanAktif) {
            if (k.getNomorPolisi().equals(cari)) {
                return k;
            }
        }
        return null;
    }

    private static ZonaParkir cariZona(String nama) {
        for (ZonaParkir z : daftarZona) {
            if (z.getNama().equals(nama)) {
                return z;
            }
        }
        return null;
    }

    private static void kendaraanMasuk() {
        System.out.print("Nomor polisi: ");
        String nopol = input.nextLine();
        if (nopol.trim().isEmpty()) {
            System.out.println("Nomor polisi tidak boleh kosong.");
            return;
        }
        if (cariAktif(nopol) != null) {
            System.out.println("Kendaraan dengan nomor polisi itu sudah parkir.");
            return;
        }

        System.out.println("Jenis kendaraan: 1. Motor  2. Mobil");
        int jenisPilihan = bacaAngka("Pilih jenis: ");
        JenisKendaraan jenis;
        if (jenisPilihan == 1) {
            jenis = JenisKendaraan.MOTOR;
        } else if (jenisPilihan == 2) {
            jenis = JenisKendaraan.MOBIL;
        } else {
            System.out.println("Jenis tidak valid.");
            return;
        }

        ZonaParkir zona = rekomendasiZona(jenis);
        if (zona == null) {
            System.out.println("Maaf, tidak ada zona " + jenis + " yang tersedia.");
            return;
        }
        System.out.println("Rekomendasi: " + zona);

        Kendaraan k;
        if (jenis == JenisKendaraan.MOTOR) {
            k = new Motor(nopol, zona.getNama());
        } else {
            k = new Mobil(nopol, zona.getNama());
        }
        zona.tambahKendaraan();
        kendaraanAktif.add(k);
        System.out.println("Berhasil dicatat: " + k);
    }

    private static void kendaraanKeluar() {
        System.out.print("Nomor polisi: ");
        Kendaraan k = cariAktif(input.nextLine());
        if (k == null) {
            System.out.println("Kendaraan tidak ditemukan di area parkir.");
            return;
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
        System.out.println("Transaksi selesai: " + t);
    }

    private static void cariKendaraan() {
        System.out.print("Nomor polisi: ");
        Kendaraan k = cariAktif(input.nextLine());
        if (k == null) {
            System.out.println("Kendaraan tidak ditemukan.");
        } else {
            System.out.println(k);
        }
    }

    private static void tampilRiwayat() {
        System.out.println("\n--- Riwayat Transaksi ---");
        if (riwayat.isEmpty()) {
            System.out.println("Belum ada transaksi.");
            return;
        }
        long total = 0;
        for (TransaksiParkir t : riwayat) {
            System.out.println(t);
            total += t.getBiaya();
        }
        System.out.println("Total pendapatan: Rp" + total);
    }
}
