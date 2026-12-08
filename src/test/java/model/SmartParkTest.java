package model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test JUnit 5 untuk memverifikasi logika inti SmartPark (Model & Service).
 * File data_parkir.dat dan log_parkir.txt lokal otomatis di-backup sebelum test
 * dan dipulihkan kembali setelah test selesai.
 */
public class SmartParkTest {

    private static final Path DATA_FILE = Path.of("data_parkir.dat");
    private static final Path LOG_FILE = Path.of("log_parkir.txt");

    private byte[] backupData;
    private byte[] backupLog;

    @BeforeEach
    void setUp() throws IOException {
        backupData = Files.exists(DATA_FILE) ? Files.readAllBytes(DATA_FILE) : null;
        backupLog = Files.exists(LOG_FILE) ? Files.readAllBytes(LOG_FILE) : null;

        Files.deleteIfExists(DATA_FILE);
        Files.deleteIfExists(LOG_FILE);

        Motor.setTarifDefault(Motor.TARIF_DEFAULT);
        Mobil.setTarifDefault(Mobil.TARIF_DEFAULT);
    }

    @AfterEach
    void tearDown() throws IOException {
        Motor.setTarifDefault(Motor.TARIF_DEFAULT);
        Mobil.setTarifDefault(Mobil.TARIF_DEFAULT);

        if (backupData != null) {
            Files.write(DATA_FILE, backupData);
        } else {
            Files.deleteIfExists(DATA_FILE);
        }

        if (backupLog != null) {
            Files.write(LOG_FILE, backupLog);
        } else {
            Files.deleteIfExists(LOG_FILE);
        }
    }

    @Test
    void testNormalisasiNomorPolisiDanValidasiKosong() {
        Kendaraan motor = new Motor("  be   1234   ab  ", "Zona A");
        assertEquals("BE 1234 AB", motor.getNomorPolisi());
        assertEquals(JenisKendaraan.MOTOR, motor.getJenis());

        assertThrows(IllegalArgumentException.class, () -> new Motor("   ", "Zona A"));
    }

    @Test
    void testPolimorfismeDanTarifDefault() {
        Kendaraan kMotor = new Motor("BE 1111 AA", "Zona A");
        Kendaraan kMobil = new Mobil("BE 2222 BB", "Zona B");

        assertEquals(2000L, kMotor.getTarifPerJam());
        assertEquals(5000L, kMobil.getTarifPerJam());
    }

    @Test
    void testPembulatanDurasiParkir() {
        assertEquals(1L, TransaksiParkir.hitungJamDibulatkan(Duration.ofMinutes(0)));
        assertEquals(1L, TransaksiParkir.hitungJamDibulatkan(Duration.ofMinutes(45)));
        assertEquals(1L, TransaksiParkir.hitungJamDibulatkan(Duration.ofMinutes(60)));
        assertEquals(2L, TransaksiParkir.hitungJamDibulatkan(Duration.ofMinutes(61)));
        assertEquals(3L, TransaksiParkir.hitungJamDibulatkan(Duration.ofMinutes(125)));
    }

    @Test
    void testZonaParkirKapasitasDanValidasi() {
        ZonaParkir zona = new ZonaParkir("Zona Test", JenisKendaraan.MOTOR, 1);
        assertTrue(zona.isSesuai(JenisKendaraan.MOTOR));
        assertFalse(zona.isSesuai(JenisKendaraan.MOBIL));
        assertFalse(zona.isPenuh());

        zona.tambahKendaraan();
        assertTrue(zona.isPenuh());
        assertEquals(1, zona.getTerisi());

        zona.kurangiKendaraan();
        assertFalse(zona.isPenuh());
        assertEquals(0, zona.getTerisi());
    }

    @Test
    void testKendaraanMasukPencarianDanOverloading() throws ParkirException {
        ParkirService service = new ParkirService();

        Kendaraan motor = service.kendaraanMasuk("be 1001 aa", JenisKendaraan.MOTOR);
        Kendaraan mobil = service.kendaraanMasuk("b 2002 bb", JenisKendaraan.MOBIL);

        assertEquals("Zona A", motor.getNamaZona());
        assertEquals("Zona B", mobil.getNamaZona());
        assertEquals(2, service.getTotalTerisi());

        // Pencarian cepat HashMap berdasarkan nomor polisi
        assertNotNull(service.cariAktif("BE 1001 AA"));
        assertNotNull(service.cariAktif("B 2002 BB"));
        assertNull(service.cariAktif("D 9999 ZZ"));

        // Method overloading cariAktif(JenisKendaraan)
        ArrayList<Kendaraan> daftarMotor = service.cariAktif(JenisKendaraan.MOTOR);
        ArrayList<Kendaraan> daftarMobil = service.cariAktif(JenisKendaraan.MOBIL);
        assertEquals(1, daftarMotor.size());
        assertEquals(1, daftarMobil.size());
    }

    @Test
    void testTolakNomorPolisiDuplikat() throws ParkirException {
        ParkirService service = new ParkirService();
        service.kendaraanMasuk("BE 5555 CC", JenisKendaraan.MOTOR);

        ParkirException ex = assertThrows(ParkirException.class,
                () -> service.kendaraanMasuk("be   5555   cc", JenisKendaraan.MOTOR));
        assertTrue(ex.getMessage().toLowerCase().contains("sudah parkir"));
    }

    @Test
    void testKendaraanKeluarPendapatanDanLogTeks() throws ParkirException {
        ParkirService service = new ParkirService();
        service.kendaraanMasuk("BE 7777 DD", JenisKendaraan.MOBIL);

        TransaksiParkir transaksi = service.kendaraanKeluar("BE 7777 DD");

        assertEquals(5000L, transaksi.getBiaya());
        assertEquals(5000L, service.getTotalPendapatan());
        assertEquals(0, service.getTotalTerisi());
        assertNull(service.cariAktif("BE 7777 DD"));

        String log = service.bacaLogTeks();
        assertTrue(log.contains("BE 7777 DD"));
        assertTrue(log.contains("Rp5000"));
    }

    @Test
    void testKendaraanKeluarTidakDitemukan() {
        ParkirService service = new ParkirService();
        assertThrows(ParkirException.class, () -> service.kendaraanKeluar("Z 4040 XX"));
    }

    @Test
    void testAturTarifDinamisDanPersistensiObjek() throws ParkirException {
        ParkirService serviceAwal = new ParkirService();
        serviceAwal.aturTarif(3000L, 7000L);
        serviceAwal.kendaraanMasuk("BE 8888 EE", JenisKendaraan.MOTOR);

        // Simulasikan aplikasi dibuka ulang: muat ulang dari data_parkir.dat
        ParkirService serviceBaru = new ParkirService();
        assertEquals(3000L, serviceBaru.getTarifMotor());
        assertEquals(7000L, serviceBaru.getTarifMobil());
        assertNotNull(serviceBaru.cariAktif("BE 8888 EE"));
        assertEquals(1, serviceBaru.getTotalTerisi());

        // Validasi tarif <= 0 ditolak
        assertThrows(ParkirException.class, () -> serviceBaru.aturTarif(0, 5000));
        assertThrows(ParkirException.class, () -> serviceBaru.aturTarif(2000, -1000));
    }
}
