package model;

import java.io.Closeable;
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
import java.util.HashMap;
import java.util.Scanner;

/**
 * Layer Model (Service): mengelola logika bisnis parkir, Collection Framework,
 * custom exception handling, dan persistensi File I/O.
 */
public class ParkirService implements LayananParkir {
    private final ArrayList<ZonaParkir> daftarZona = new ArrayList<>();
    private final ArrayList<Kendaraan> kendaraanAktif = new ArrayList<>();
    private final HashMap<String, Kendaraan> mapKendaraanAktif = new HashMap<>();
    private final ArrayList<TransaksiParkir> riwayat = new ArrayList<>();

    public ParkirService() {
        // Otomatis memuat data objek saat aplikasi pertama kali berjalan
        muatDataObjek();
    }

    public ArrayList<ZonaParkir> getDaftarZona() { return daftarZona; }
    public ArrayList<Kendaraan> getKendaraanAktif() { return kendaraanAktif; }
    public ArrayList<TransaksiParkir> getRiwayat() { return riwayat; }

    @Override
    public long getTotalPendapatan() {
        long total = 0;
        for (TransaksiParkir t : riwayat) {
            total += t.getBiaya();
        }
        return total;
    }

    public int getTotalKapasitas() {
        int total = 0;
        for (ZonaParkir z : daftarZona) {
            total += z.getKapasitas();
        }
        return total;
    }

    public int getTotalTerisi() {
        int total = 0;
        for (ZonaParkir z : daftarZona) {
            total += z.getTerisi();
        }
        return total;
    }

    public int getTotalSlotTersedia() {
        return getTotalKapasitas() - getTotalTerisi();
    }

    public long getTarifMotor() {
        return Motor.getTarifDefault();
    }

    public long getTarifMobil() {
        return Mobil.getTarifDefault();
    }

    public void aturTarif(long tarifMotor, long tarifMobil) throws ParkirException {
        if (tarifMotor <= 0 || tarifMobil <= 0) {
            throw new ParkirException("Tarif motor dan mobil harus lebih dari 0.");
        }
        Motor.setTarifDefault(tarifMotor);
        Mobil.setTarifDefault(tarifMobil);
        simpanDataObjek();
    }

    /**
     * Mencari daftar kendaraan aktif berdasarkan kata kunci nopol dan filter jenis.
     */
    public ArrayList<Kendaraan> cariDaftarAktif(String keyword, JenisKendaraan filterJenis) {
        String kataKunci = (keyword == null) ? "" : keyword.trim().replaceAll("\\s+", " ").toUpperCase();
        ArrayList<Kendaraan> hasil = new ArrayList<>();
        for (Kendaraan k : kendaraanAktif) {
            boolean cocokNopol = kataKunci.isEmpty() || k.getNomorPolisi().contains(kataKunci);
            boolean cocokJenis = (filterJenis == null) || (k.getJenis() == filterJenis);
            if (cocokNopol && cocokJenis) {
                hasil.add(k);
            }
        }
        return hasil;
    }

    public ZonaParkir rekomendasiZona(JenisKendaraan jenis) {
        for (ZonaParkir z : daftarZona) {
            if (z.isSesuai(jenis) && !z.isPenuh()) {
                return z;
            }
        }
        return null;
    }

    // Pencarian cepat menggunakan HashMap (key = nomor polisi)
    @Override
    public Kendaraan cariAktif(String nopol) {
        if (nopol == null) {
            return null;
        }
        String cari = nopol.trim().replaceAll("\\s+", " ").toUpperCase();
        if (mapKendaraanAktif.containsKey(cari)) {
            return mapKendaraanAktif.get(cari);
        }
        return null;
    }

    // Method Overloading (Pertemuan 4 & 7): cariAktif berdasarkan JenisKendaraan
    @Override
    public ArrayList<Kendaraan> cariAktif(JenisKendaraan jenis) {
        return cariDaftarAktif("", jenis);
    }

    private ZonaParkir cariZona(String nama) {
        for (ZonaParkir z : daftarZona) {
            if (z.getNama().equals(nama)) {
                return z;
            }
        }
        return null;
    }

    // Melempar Custom Exception (ParkirException) jika data/aturan parkir tidak valid
    @Override
    public Kendaraan kendaraanMasuk(String nopol, JenisKendaraan jenis) throws ParkirException {
        if (nopol == null || nopol.trim().isEmpty()) {
            throw new ParkirException("Nomor polisi tidak boleh kosong.");
        }
        if (jenis == null) {
            throw new ParkirException("Pilih jenis kendaraan terlebih dahulu.");
        }
        if (cariAktif(nopol) != null) {
            throw new ParkirException("Kendaraan dengan nomor polisi itu sudah parkir.");
        }
        ZonaParkir zona = rekomendasiZona(jenis);
        if (zona == null) {
            throw new ParkirException("Maaf, tidak ada zona " + jenis + " yang tersedia (penuh).");
        }

        Kendaraan k;
        if (jenis == JenisKendaraan.MOTOR) {
            k = new Motor(nopol, zona.getNama());
        } else {
            k = new Mobil(nopol, zona.getNama());
        }
        zona.tambahKendaraan();
        kendaraanAktif.add(k);
        mapKendaraanAktif.put(k.getNomorPolisi(), k);

        // Simpan objek secara otomatis agar data tidak hilang (Persistensi)
        simpanDataObjek();
        return k;
    }

    @Override
    public TransaksiParkir kendaraanKeluar(String nopol) throws ParkirException {
        if (nopol == null || nopol.trim().isEmpty()) {
            throw new ParkirException("Nomor polisi tidak boleh kosong.");
        }
        Kendaraan k = cariAktif(nopol);
        if (k == null) {
            throw new ParkirException("Kendaraan tidak ditemukan di area parkir.");
        }

        LocalDateTime keluar = LocalDateTime.now();
        long jam = TransaksiParkir.hitungJamDibulatkan(
                Duration.between(k.getWaktuMasuk(), keluar));
        long biaya = jam * k.getTarifPerJam();

        TransaksiParkir t = new TransaksiParkir(k, keluar, biaya);
        riwayat.add(t);
        kendaraanAktif.remove(k);
        mapKendaraanAktif.remove(k.getNomorPolisi());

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
    // IMPLEMENTASI MATERI PERTEMUAN 10 & 11: FILE I/O, SERIALIZATION, & FINALLY
    // =========================================================================

    // 1. FILE I/O TEKS DASAR (Menulis dengan FileWriter)
    public void catatLogTeks(TransaksiParkir t) {
        FileWriter pipaTulis = null;
        try {
            pipaTulis = new FileWriter("log_parkir.txt", true);
            pipaTulis.write(t.toString() + "\n");
            System.out.println("Sukses menulis riwayat ke log_parkir.txt");
        } catch (IOException e) {
            System.err.println("Gagal menulis file log: " + e.getMessage());
        } finally {
            tutupStream(pipaTulis);
        }
    }

    // 2. FILE I/O TEKS DASAR (Membaca dengan File dan Scanner)
    public String bacaLogTeks() {
        StringBuilder isiLog = new StringBuilder();
        Scanner mesinBaca = null;
        try {
            File fileYangDibaca = new File("log_parkir.txt");
            if (!fileYangDibaca.exists()) {
                return "File log_parkir.txt belum ada. Lakukan transaksi keluar terlebih dahulu.";
            }

            mesinBaca = new Scanner(fileYangDibaca);
            while (mesinBaca.hasNextLine()) {
                isiLog.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal: File log_parkir.txt tidak ditemukan!";
        } finally {
            if (mesinBaca != null) {
                mesinBaca.close();
            }
        }
        return isiLog.toString();
    }

    // 3. OBJECT SERIALIZATION (Membekukan objek ke data_parkir.dat)
    public void simpanDataObjek() {
        ObjectOutputStream mesinPembeku = null;
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_parkir.dat");
            mesinPembeku = new ObjectOutputStream(fileKeluar);

            // Serialisasi data zona, kendaraan aktif, riwayat transaksi, dan tarif parkir
            mesinPembeku.writeObject(daftarZona);
            mesinPembeku.writeObject(kendaraanAktif);
            mesinPembeku.writeObject(riwayat);
            mesinPembeku.writeObject(Motor.getTarifDefault());
            mesinPembeku.writeObject(Mobil.getTarifDefault());

            System.out.println("Objek data parkir berhasil disimpan ke data_parkir.dat!");
        } catch (Exception e) {
            System.err.println("Gagal menyimpan objek: " + e.getMessage());
        } finally {
            tutupStream(mesinPembeku);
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

        ObjectInputStream mesinPembangkit = null;
        try {
            FileInputStream fileMasuk = new FileInputStream(fileFisik);
            mesinPembangkit = new ObjectInputStream(fileMasuk);

            ArrayList<ZonaParkir> zonaDimuat = (ArrayList<ZonaParkir>) mesinPembangkit.readObject();
            ArrayList<Kendaraan> aktifDimuat = (ArrayList<Kendaraan>) mesinPembangkit.readObject();
            ArrayList<TransaksiParkir> riwayatDimuat = (ArrayList<TransaksiParkir>) mesinPembangkit.readObject();

            daftarZona.clear();
            daftarZona.addAll(zonaDimuat);

            kendaraanAktif.clear();
            kendaraanAktif.addAll(aktifDimuat);
            sinkronkanMapAktif();

            riwayat.clear();
            riwayat.addAll(riwayatDimuat);

            // Muat tarif tersimpan jika tersedia (tetap aman untuk file data_parkir.dat lama)
            try {
                long tarifMotor = (Long) mesinPembangkit.readObject();
                long tarifMobil = (Long) mesinPembangkit.readObject();
                Motor.setTarifDefault(tarifMotor);
                Mobil.setTarifDefault(tarifMobil);
            } catch (Exception ignored) {
                // File versi lama belum menyimpan tarif; pakai tarif default
            }

            System.out.println("Objek data parkir berhasil dimuat dari data_parkir.dat!");
        } catch (Exception e) {
            System.err.println("Gagal memuat objek: " + e.getMessage());
            if (daftarZona.isEmpty()) {
                inisialisasiZonaDefault();
            }
        } finally {
            tutupStream(mesinPembangkit);
        }
    }

    private void sinkronkanMapAktif() {
        mapKendaraanAktif.clear();
        for (Kendaraan k : kendaraanAktif) {
            mapKendaraanAktif.put(k.getNomorPolisi(), k);
        }
    }

    private void tutupStream(Closeable stream) {
        if (stream != null) {
            try {
                stream.close();
            } catch (IOException ignored) {
                // Abaikan error saat menutup stream
            }
        }
    }

    private void inisialisasiZonaDefault() {
        daftarZona.clear();
        daftarZona.add(new ZonaParkir("Zona A", JenisKendaraan.MOTOR, 20));
        daftarZona.add(new ZonaParkir("Zona B", JenisKendaraan.MOBIL, 10));
    }
}
