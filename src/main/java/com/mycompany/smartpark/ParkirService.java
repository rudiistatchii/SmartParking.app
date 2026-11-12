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

// Logika aplikasi (dipakai oleh GUI). Tidak ada Scanner/println di sini.
public class ParkirService {
    private final ArrayList<ZonaParkir> daftarZona = new ArrayList<>();
    private final ArrayList<Kendaraan> kendaraanAktif = new ArrayList<>();
    private final ArrayList<TransaksiParkir> riwayat = new ArrayList<>();

    public ParkirService() {
        daftarZona.add(new ZonaParkir("Zona A", JenisKendaraan.MOTOR, 20));
        daftarZona.add(new ZonaParkir("Zona B", JenisKendaraan.MOBIL, 10));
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
        return t;
    }
}