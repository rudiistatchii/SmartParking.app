package model;

import java.time.LocalDateTime;

public class Motor extends Kendaraan {
    private static final long serialVersionUID = 1L;
    private static final long TARIF_PER_JAM = 2000;

    public Motor(String nomorPolisi, String namaZona) {
        super(nomorPolisi, JenisKendaraan.MOTOR, namaZona);
    }

    public Motor(String nomorPolisi, String namaZona, LocalDateTime waktuMasuk) {
        super(nomorPolisi, JenisKendaraan.MOTOR, namaZona, waktuMasuk);
    }

    @Override
    public long getTarifPerJam() {
        return TARIF_PER_JAM;
    }
}
