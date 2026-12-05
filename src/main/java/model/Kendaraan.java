package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Abstract Superclass untuk Motor dan Mobil (Pertemuan 9: Abstract Class)
public abstract class Kendaraan implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private String nomorPolisi;
    private final JenisKendaraan jenis;
    private String namaZona;
    private final LocalDateTime waktuMasuk;

    // Dipakai saat kendaraan baru masuk (waktu masuk = sekarang)
    public Kendaraan(String nomorPolisi, JenisKendaraan jenis, String namaZona) {
        this(nomorPolisi, jenis, namaZona, LocalDateTime.now());
    }

    // Dipakai saat memuat data dari file (waktu masuk sudah diketahui)
    public Kendaraan(String nomorPolisi, JenisKendaraan jenis, String namaZona,
                     LocalDateTime waktuMasuk) {
        setNomorPolisi(nomorPolisi);
        this.jenis = jenis;
        this.namaZona = namaZona;
        this.waktuMasuk = waktuMasuk;
    }

    // Abstract method: wajib di-override oleh subclass Motor dan Mobil
    public abstract long getTarifPerJam();

    public String getNomorPolisi() { return nomorPolisi; }
    public JenisKendaraan getJenis() { return jenis; }
    public String getNamaZona() { return namaZona; }
    public LocalDateTime getWaktuMasuk() { return waktuMasuk; }

    // Setter
    public void setNomorPolisi(String nomorPolisi) {
        if (nomorPolisi == null || nomorPolisi.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor polisi tidak boleh kosong");
        }
        // Normalisasi: huruf besar & tanpa spasi berlebih
        this.nomorPolisi = nomorPolisi.trim().replaceAll("\\s+", " ").toUpperCase();
    }

    public void setNamaZona(String namaZona) {
        this.namaZona = namaZona;
    }

    public String getWaktuMasukFormatted() {
        return waktuMasuk.format(FORMAT);
    }

    @Override
    public String toString() {
        return nomorPolisi + " | " + jenis + " | " + namaZona
                + " | masuk " + getWaktuMasukFormatted();
    }
}
