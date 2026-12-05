package model;

import java.time.LocalDateTime;

public class Motor extends Kendaraan {
    private static final long serialVersionUID = 1L;
    public static final long TARIF_DEFAULT = 2000;
    private static long tarifPerJam = TARIF_DEFAULT;

    public Motor(String nomorPolisi, String namaZona) {
        super(nomorPolisi, JenisKendaraan.MOTOR, namaZona);
    }

    public Motor(String nomorPolisi, String namaZona, LocalDateTime waktuMasuk) {
        super(nomorPolisi, JenisKendaraan.MOTOR, namaZona, waktuMasuk);
    }

    public static long getTarifDefault() {
        return tarifPerJam;
    }

    public static void setTarifDefault(long tarif) {
        if (tarif <= 0) {
            throw new IllegalArgumentException("Tarif motor harus lebih dari 0.");
        }
        tarifPerJam = tarif;
    }

    @Override
    public long getTarifPerJam() {
        return tarifPerJam;
    }
}
