package model;

import java.io.Serializable;

public class ZonaParkir implements Serializable {
    private static final long serialVersionUID = 1L;
    private String nama;
    private final JenisKendaraan jenisDiterima;
    private final int kapasitas;
    private int terisi;

    public ZonaParkir(String nama, JenisKendaraan jenisDiterima, int kapasitas) {
        this(nama, jenisDiterima, kapasitas, 0);
    }

    // Dipakai saat memulihkan data dari file
    public ZonaParkir(String nama, JenisKendaraan jenisDiterima, int kapasitas, int terisi) {
        if (kapasitas <= 0) {
            throw new IllegalArgumentException("Kapasitas harus lebih dari 0");
        }
        if (terisi < 0 || terisi > kapasitas) {
            throw new IllegalArgumentException("Jumlah terisi tidak valid");
        }
        this.nama = nama;
        this.jenisDiterima = jenisDiterima;
        this.kapasitas = kapasitas;
        this.terisi = terisi;
    }

    public String getNama() { return nama; }
    public JenisKendaraan getJenisDiterima() { return jenisDiterima; }
    public int getKapasitas() { return kapasitas; }
    public int getTerisi() { return terisi; }

    // Setter
    public void setNama(String nama) {
        this.nama = nama;
    }

    public void setTerisi(int terisi) {
        if (terisi < 0 || terisi > kapasitas) {
            throw new IllegalArgumentException("Jumlah terisi tidak valid");
        }
        this.terisi = terisi;
    }

    public int getSlotTersedia() { return kapasitas - terisi; }

    public boolean isPenuh() { return terisi >= kapasitas; }

    public boolean isSesuai(JenisKendaraan jenis) {
        return jenisDiterima == jenis;
    }

    public double getPersentaseKeterisian() {
        return terisi * 100.0 / kapasitas;
    }

    // Mengembalikan false jika zona sudah penuh
    public boolean tambahKendaraan() {
        if (isPenuh()) return false;
        terisi++;
        return true;
    }

    public void kurangiKendaraan() {
        if (terisi > 0) terisi--;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - terisi %d/%d, tersedia %d, keterisian %.0f%%",
                nama, jenisDiterima, terisi, kapasitas,
                getSlotTersedia(), getPersentaseKeterisian());
    }
}
