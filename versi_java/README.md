# CineTix (Java, Text UI) — versi selaras dengan versi PHP

Versi Java ini ditulis ulang supaya **class, atribut, method, dan relasinya sama persis dengan versi PHP**
(dan dengan class diagram). Datanya juga disimpan di **SQLite dengan skema yang sama** seperti versi PHP,
sehingga ERD berlaku untuk keduanya.

## Struktur

```
CineTix-Java/
├── .vscode/            settings.json (src, bin, lib) + launch.json (Run CineTix)
├── lib/                sqlite-jdbc-3.54.1.0.jar  (driver database SQLite)
├── src/
│   ├── Main.java                   lapisan tampilan / menu teks  (setara halaman .php)
│   ├── CineTix.java                service utama                 (= classes/CineTix.php)
│   ├── Database.java               koneksi, skema, data awal     (= classes/Database.php)
│   ├── StatusKursi.java, StatusPesanan.java                       (= classes/Enums.php)
│   ├── Pengguna.java (abstract), Pelanggan.java, Admin.java, Kasir.java
│   ├── Film.java, Jadwal.java
│   ├── Studio.java (abstract), StudioReguler.java, StudioPremium.java, Kursi.java
│   ├── Pemesanan.java, Tiket.java
│   └── Pembayaran.java (abstract), PembayaranTunai.java, PembayaranEWallet.java, PembayaranTransfer.java
├── run.bat / run.sh    jalankan tanpa VS Code
└── cinetix.sqlite      dibuat otomatis saat pertama kali dijalankan
```

## Menjalankan di VS Code

1. Install **JDK 17+** dan extension **Extension Pack for Java**.
2. **File → Open Folder…** → pilih folder `CineTix-Java` (bukan `src`).
3. Buka `src/Main.java` → klik **Run** di atas `main`, atau tekan **F5** → **Run CineTix**.
4. Program berjalan di terminal VS Code. Database `cinetix.sqlite` dibuat otomatis beserta data awal.

Tanpa VS Code: klik ganda `run.bat` (Windows) atau jalankan `./run.sh` (Mac/Linux).
Untuk mengulang data dari awal, hapus file `cinetix.sqlite`.

## Akun bawaan (sama dengan versi PHP)

| Peran     | Email             | Password |
|-----------|-------------------|----------|
| Admin     | admin@cinetix.com | admin123 |
| Kasir     | kasir@cinetix.com | kasir123 |
| Pelanggan | budi@mail.com     | budi123  |

## Padanan tipe PHP ↔ Java

Class diagram memakai nama tipe versi PHP. Padanannya di Java:

| Diagram / PHP     | Java                         | Keterangan |
|-------------------|------------------------------|------------|
| `string`          | `String`                     | termasuk tanggal (`yyyy-MM-dd`), jam (`HH:mm`), waktu (`yyyy-MM-dd HH:mm:ss`) |
| `float`           | `double`                     | `float` PHP = bilangan 64-bit, sama dengan `double` Java |
| `int`, `bool`     | `int`, `boolean`             | |
| `Film[]`, `Kursi[]`, dst. | `List<Film>`, `List<Kursi>` | koleksi objek |
| `array` (asosiatif) | `Map<String, Object>`      | hasil `lihatLaporan()`, `verifikasiPembayaran()`, `getFlash()` |
| `PDO`             | `java.sql.Connection`        | koneksi database |
| `$_SESSION`       | `Main.SESSION`               | penyimpan user login & pesan flash |
| halaman `.php`    | method menu di `Main.java`   | bukan bagian dari class diagram |

Getter/setter tidak digambar di class diagram (konvensi umum), tetapi tersedia dengan nama yang sama di PHP dan Java.
