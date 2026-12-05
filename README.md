# SmartPark — Sistem Manajemen Parkir Berbasis JavaFX & MVC

![Java](https://img.shields.io/badge/Java-26-ED8B00?logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-25.0.1-4285F4?logo=java&logoColor=white)
![Maven](https://img.shields.io/badge/Apache%20Maven-Build-C71A36?logo=apachemaven&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-MVC-0EA5E9)

**SmartPark** adalah aplikasi desktop manajemen parkir kendaraan (Motor & Mobil) berbasis **Java** dan **JavaFX** dengan pola arsitektur **Model–View–Controller (MVC)**. Aplikasi ini mendukung pengelolaan zona parkir otomatis, perhitungan tarif per jam dengan pembulatan ke atas, pengaturan tarif dinamis, tiket masuk & struk keluar interaktif, log aktivitas, serta persistensi data lokal.

---

## Fitur Utama

- **Dashboard Statistik Real-Time**
  - Pemantauan jumlah kendaraan aktif, total pendapatan, serta kapasitas terisi pada **Zona A (Motor — 20 slot)** dan **Zona B (Mobil — 10 slot)** lengkap dengan `ProgressBar`.
- **Manajemen Kendaraan Masuk & Keluar**
  - Validasi nomor polisi (normalisasi huruf kapital & regex format plat), pemilihan jenis kendaraan via chip toggle (`Motor` / `Mobil`), penentuan zona otomatis, pencetakan **Tiket Masuk**, serta perhitungan durasi & total biaya (**Struk Keluar**, minimal 1 jam dengan pembulatan jam ke atas).
- **Pengaturan Tarif Dinamis**
  - Tarif per jam untuk Motor (default `Rp2.000/jam`) dan Mobil (default `Rp5.000/jam`) dapat diubah langsung melalui UI.
- **Pencarian & Filter Data**
  - Pencarian cepat kendaraan aktif berdasarkan nomor polisi (`HashMap`) maupun filter berdasarkan jenis kendaraan (`Motor` / `Mobil`) melalui method overloading `cariAktif`.
- **Laporan & Log Interaktif**
  - Daftar kendaraan yang sedang terparkir, riwayat transaksi selesai, serta tampilan log interaktif yang membaca catatan dari `log_parkir.txt`.
- **Persistensi Data Lokal**
  - Menyimpan objek kondisi parkir ke file biner `data_parkir.dat` (*Serialization*) dan mencatat riwayat transaksi teks ke `log_parkir.txt` (*File I/O*).
- **Mode CLI Alternatif (`SmartPark.java`)**
  - Tersedia pula versi antarmuka konsol berbasis `Scanner` untuk operasi dasar parkir.

---

## Arsitektur MVC & Alur Aplikasi

```mermaid
flowchart LR
    App["SmartParkApp\n(JavaFX Entry Point)"] --> Ctrl["ParkirController\n(Controller)"]
    View["SmartParkView + styles.css\n(View - Glassmorphism UI)"] <--> Ctrl
    Ctrl --> Service["ParkirService : LayananParkir\n(Service / Model)"]
    Service --> Entities["Kendaraan, Motor, Mobil,\nZonaParkir, TransaksiParkir"]
    Service --> Storage[("data_parkir.dat &\nlog_parkir.txt")]
```

### Struktur Direktori

```text
SmartPark/
├── .gitignore
├── pom.xml
├── README.md
└── src/
    └── main/
        ├── java/
        │   ├── com/mycompany/smartpark/
        │   │   ├── SmartParkApp.java       # Entry point GUI JavaFX
        │   │   └── SmartPark.java          # Entry point versi CLI (Scanner)
        │   ├── controller/
        │   │   └── ParkirController.java   # Penghubung event View & logika Service
        │   ├── model/
        │   │   ├── JenisKendaraan.java     # Enum MOTOR & MOBIL
        │   │   ├── Kendaraan.java          # Abstract class + Serializable
        │   │   ├── Motor.java              # Subclass Kendaraan (tarif dinamis)
        │   │   ├── Mobil.java              # Subclass Kendaraan (tarif dinamis)
        │   │   ├── ZonaParkir.java         # Manajemen kapasitas Zona A & Zona B
        │   │   ├── TransaksiParkir.java    # Perhitungan durasi & total biaya
        │   │   ├── LayananParkir.java      # Interface kontrak layanan parkir
        │   │   ├── ParkirException.java    # Custom checked exception
        │   │   └── ParkirService.java      # Logika bisnis, HashMap/ArrayList, File I/O & Serialization
        │   └── view/
        │       └── SmartParkView.java      # Komponen UI JavaFX, dialog tiket/struk, & log interaktif
        └── resources/
            └── view/
                └── styles.css              # Stylesheet tema glassmorphism navy
```

---

## Penerapan Konsep PBO (Pemrograman Berorientasi Objek)

| Konsep PBO | Implementasi di SmartPark |
| :--- | :--- |
| **Encapsulation & Modifier** | Atribut `private` dengan getter/setter dan validasi/normalisasi pada `Kendaraan`, `ZonaParkir`, `TransaksiParkir`, `ParkirService`. |
| **Inheritance & `abstract class`** | `Motor` dan `Mobil` mewarisi abstract class `Kendaraan` serta mengimplementasikan `getTarifPerJam()`. |
| **Polymorphism & Overloading** | Override `getTarifPerJam()` pada `Motor`/`Mobil`, serta method overloading `cariAktif(String)` dan `cariAktif(JenisKendaraan)` di `ParkirService`. |
| **Interface** | `ParkirService` mengimplementasikan interface `LayananParkir` sebagai kontrak operasi parkir. |
| **Enum** | `JenisKendaraan` (`MOTOR`, `MOBIL`) untuk tipe kendaraan yang type-safe. |
| **Collections Framework** | `ArrayList` untuk daftar zona/riwayat transaksi dan `HashMap<String, Kendaraan>` untuk lookup cepat kendaraan aktif. |
| **Exception Handling & Custom Exception** | Custom checked exception `ParkirException`, penanganan `NumberFormatException` dan `IOException`, serta blok `finally` untuk menutup resource stream. |
| **File Handling & Serialization** | `FileWriter`/`Scanner` untuk `log_parkir.txt` serta `ObjectOutputStream`/`ObjectInputStream` untuk `data_parkir.dat`. |
| **MVC & Event-Driven GUI** | Pemisahan `model`, `view` (`SmartParkView` + `styles.css`), dan `controller` (`ParkirController`) dengan JavaFX. |

---

## Riwayat Pengembangan

1. **Inisialisasi Proyek & CLI Awal** — Setup proyek Maven (`pom.xml`), struktur dasar `SmartPark.java`, menu `Scanner`, inheritance `Motor`/`Mobil`, dan setter.
2. **Integrasi JavaFX & File Handling** — Pembuatan GUI JavaFX awal beserta penyimpanan log dan serialisasi data.
3. **Refactoring Model & Layanan** — Penambahan `LayananParkir` (interface), `ParkirException`, `Kendaraan` (abstract), tarif dinamis, serta pemindahan `ParkirService` ke package `model` dengan `HashMap`, overloading, dan `finally`.
4. **Pembaruan UI Glassmorphism & MVC** — Penambahan `styles.css` tema glassmorphism navy, pemisahan penuh `SmartParkView` dan `ParkirController`, fitur pengaturan tarif, struk/tiket, dan log interaktif.

---

## Cara Menjalankan Proyek

### Prasyarat
- **JDK 26** (sesuai konfigurasi `maven.compiler.release` di `pom.xml`)
- **Apache Maven** atau **Apache NetBeans IDE**
- Koneksi internet saat build pertama untuk mengunduh dependensi `org.openjfx:javafx-controls:25.0.1`

### 1. Menjalankan Aplikasi GUI JavaFX (Rekomendasi)
```bash
mvn javafx:run
```

### 2. Menjalankan Aplikasi Versi CLI (`Scanner`)
```bash
mvn compile exec:java
```

### 3. Melalui Apache NetBeans
1. Buka proyek `SmartPark` di NetBeans (`File -> Open Project...`).
2. Jalankan target Maven JavaFX (`javafx:run`) atau klik **Run Project** sesuai konfigurasi goal pada NetBeans.

> **Catatan:** File `data_parkir.dat` dan `log_parkir.txt` akan dibuat secara otomatis di direktori kerja saat aplikasi dijalankan dan dikecualikan dari pelacakan Git melalui `.gitignore`.
