package model;

import java.time.LocalDateTime;

public class Mobil extends Kendaraan {
    private static final long serialVersionUID = 1L;
    public static final long TARIF_DEFAULT = 5000;
    private static long tarifPerJam = TARIF_DEFAULT;

    public Mobil(String nomorPolisi, String namaZona) {
        super(nomorPolisi, JenisKendaraan.MOBIL, namaZona);
    }

    public Mobil(String nomorPolisi, String namaZona, LocalDateTime waktuMasuk) {
        super(nomorPolisi, JenisKendaraan.MOBIL, namaZona, waktuMasuk);
    }

    public static long getTarifDefault() {
        return tarifPerJam;
    }

    public static void setTarifDefault(long tarif) {
        if (tarif <= 0) {
            throw new IllegalArgumentException("Tarif mobil harus lebih dari 0.");
        }
        tarifPerJam = tarif;
    }

    @Override
    public long getTarifPerJam() {
        return tarifPerJam;
    }
}
