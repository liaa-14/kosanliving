# SmartLiving (SmartKost)

Aplikasi desktop sederhana untuk mengelola kost: melihat kamar, mencatat pembayaran awal penghuni baru, pelunasan tagihan, dan melihat riwayat transaksi. Dibuat dengan Java dan JavaFX sebagai project akhir mata kuliah Pemrograman Berorientasi Objek (S1 Sistem Informasi, Universitas Lampung).

Dibuat oleh: Arifah Kamilah Aulia (2517052041)

## Fitur

- Melihat daftar kamar, bisa difilter Semua / Kosong / Full
- Input pembayaran awal (nama, nomor HP, jumlah bayar), sisa tagihan dihitung otomatis
- Pelunasan sisa tagihan
- Riwayat transaksi
- Data disimpan di file CSV (`data/kamar.csv` dan `data/transaksi.csv`) jadi tidak hilang waktu program ditutup
- Validasi input: kolom kosong, nomor HP (hanya angka 8-15 digit), jumlah bayar harus angka, nominal tidak boleh melebihi tagihan

## Struktur MVC

```
src/main/java/com/mycompany/smartliving
├── Launcher.java                  titik masuk program
├── model                          data dan logika bisnis
│   ├── Kamar.java
│   ├── Penghuni.java
│   ├── Transaksi.java             kelas abstract
│   ├── PembayaranAwal.java        turunan Transaksi
│   ├── Pelunasan.java             turunan Transaksi
│   ├── DataKost.java              mengelola kamar dan transaksi
│   └── PenyimpananCsv.java        baca/tulis file CSV
├── controller
│   └── KostController.java        validasi input dan penghubung View - Model
└── view
    └── SmartLivingApp.java        tampilan JavaFX (tanpa logika bisnis)

src/test/java/com/mycompany/smartliving    unit test JUnit 5
data/                                      file CSV
```

- **Model**: menyimpan data dan aturan bisnis (misalnya pembayaran tidak boleh melebihi harga sewa).
- **View**: hanya menampilkan form dan tabel, lalu meneruskan isian ke controller.
- **Controller**: memeriksa isian form (kosong, format angka, nomor HP), memanggil model, dan mengembalikan hasilnya ke view.

## Cara menjalankan

Prasyarat:

- JDK 17 atau lebih baru
- Maven 3.8+ (atau jalankan lewat IDE seperti NetBeans / IntelliJ)

Langkah:

```
git clone <link-repository-ini>
cd SmartLiving
mvn javafx:run
```

Kalau lewat IDE, jalankan kelas `Launcher` (atau `SmartLivingApp`). Jalankan dari folder utama project supaya folder `data/` terbaca.

## Cara menjalankan pengujian

```
mvn test
```

Unit test memakai JUnit 5 dan mencakup skenario normal, kasus batas (misalnya nominal sama dengan harga, nomor HP 7/8/16 digit), dan exception. Test tidak mengubah file di folder `data/` karena memakai folder sementara.

| File test | Yang diuji |
| --- | --- |
| `KamarTest` | status kamar, validasi sisa tagihan |
| `TransaksiTest` | aturan PembayaranAwal dan Pelunasan |
| `DataKostTest` | bayar awal, pelunasan, simpan dan baca CSV, baris CSV rusak |
| `KostControllerTest` | filter kamar, validasi input, exception |

## Catatan

- Kamar bawaan: 101 - 105 (dibuat otomatis kalau belum ada di CSV).
- Kalau ada baris di CSV yang formatnya salah, baris itu dilewati dan program tetap jalan.
