package model;

import java.time.LocalDateTime;

public class Mobil extends Kendaraan {
    private static final long serialVersionUID = 1L;
    private static final long TARIF_PER_JAM = 5000;

    public Mobil(String nomorPolisi, String namaZona) {
        super(nomorPolisi, JenisKendaraan.MOBIL, namaZona);
    }

    public Mobil(String nomorPolisi, String namaZona, LocalDateTime waktuMasuk) {
        super(nomorPolisi, JenisKendaraan.MOBIL, namaZona, waktuMasuk);
    }

    @Override
    public long getTarifPerJam() {
        return TARIF_PER_JAM;
    }
}
