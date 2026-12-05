package model;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TransaksiParkir implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final Kendaraan kendaraan;
    private final LocalDateTime waktuKeluar;
    private final long biaya;

    public TransaksiParkir(Kendaraan kendaraan, LocalDateTime waktuKeluar, long biaya) {
        this.kendaraan = kendaraan;
        this.waktuKeluar = waktuKeluar;
        this.biaya = biaya;
    }

    public Kendaraan getKendaraan() { return kendaraan; }
    public LocalDateTime getWaktuMasuk() { return kendaraan.getWaktuMasuk(); }
    public LocalDateTime getWaktuKeluar() { return waktuKeluar; }
    public String getWaktuKeluarFormatted() { return waktuKeluar.format(FORMAT); }
    public long getBiaya() { return biaya; }

    public Duration getDurasi() {
        return Duration.between(kendaraan.getWaktuMasuk(), waktuKeluar);
    }

    // Durasi dibulatkan ke atas per jam, minimal 1 jam (dipakai untuk hitung tarif)
    public static long hitungJamDibulatkan(Duration durasi) {
        long menit = durasi.toMinutes();
        long jam = (menit + 59) / 60;
        return Math.max(1, jam);
    }

    public long getJamDibulatkan() {
        return hitungJamDibulatkan(getDurasi());
    }

    public String getDurasiFormatted() {
        Duration d = getDurasi();
        return d.toHours() + " jam " + d.toMinutesPart() + " menit";
    }

    @Override
    public String toString() {
        return kendaraan.getNomorPolisi() + " | " + kendaraan.getJenis()
                + " | " + kendaraan.getNamaZona()
                + " | " + kendaraan.getWaktuMasukFormatted()
                + " -> " + waktuKeluar.format(FORMAT)
                + " | " + getDurasiFormatted()
                + " | Rp" + biaya;
    }
}
