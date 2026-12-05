package model;

import java.util.ArrayList;

/**
 * Kontrak layanan utama manajemen parkir (Pertemuan 9: Interface).
 */
public interface LayananParkir {
    Kendaraan kendaraanMasuk(String nopol, JenisKendaraan jenis) throws ParkirException;

    TransaksiParkir kendaraanKeluar(String nopol) throws ParkirException;

    Kendaraan cariAktif(String nopol);

    ArrayList<Kendaraan> cariAktif(JenisKendaraan jenis);

    long getTotalPendapatan();
}
