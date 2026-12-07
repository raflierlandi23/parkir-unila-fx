# Sistem Manajemen Parkir Kampus UNILA (Java, JavaFX, MVC)

Aplikasi desktop untuk mencatat kendaraan masuk dan keluar area kampus Universitas Lampung.
Tema Smart Mobility. Parkir kampus gratis, jadi tidak ada tarif atau pendapatan.

Dibuat oleh Muhammad Rafli Erlandi, NPM 2557052001, Sistem Informasi, kelas SI-B.
Proyek akhir Pemrograman Berorientasi Objek (UAP).

## Fitur

- Tabel data parkir dengan tombol Tambah, Keluar, dan Hapus, serta menu File dan Bantuan.
- Kartu ringkasan: sisa slot motor, sisa slot mobil, dan jumlah kendaraan sedang parkir.
- Pencarian kata kunci (linear search) pada semua kolom atau satu kolom.
- Data disimpan ke file CSV (`data/data_parkir.csv`), dibuat otomatis saat pertama dijalankan. Tabel awal kosong.
- Validasi ketat:
  - Plat nomor harus berformat `BE 1234 AB` (huruf, angka, huruf belakang wajib).
  - Nama pemilik hanya huruf, spasi, titik, apostrof (tanpa angka).
  - Plat yang masih parkir tidak boleh dicatat dua kali. Slot penuh ditolak (100 motor, 30 mobil).

## Struktur MVC

| Lapisan | Paket | Isi |
|---|---|---|
| Model | `parkirunila.model` | `Kendaraan` (abstrak), `Motor`, `Mobil`, `CatatanParkir`, `ValidasiParkir`, `PenyimpananCsv`, `AlgoritmaData`, `ParkirModel`, `ValidasiException`, `AturanParkirException` |
| View | `parkirunila.view` | `ParkirView` (JavaFX, tanpa logika bisnis) |
| Controller | `parkirunila.controller` | `ParkirController`, interface `TampilanParkir` dan `PenanganAksi`, record `DataForm` |

Alur: View meneruskan aksi pengguna ke Controller, Controller memanggil Model, lalu menyuruh View menampilkan hasilnya.
Controller hanya mengenal interface `TampilanParkir`, bukan JavaFX, sehingga bisa diuji dengan tampilan palsu.

```
pom.xml
src/main/java/parkirunila/
    Main.java, ParkirApp.java
    model/        logika dan data
    view/         tampilan JavaFX
    controller/   penghubung
src/test/java/parkirunila/
    model/        ValidasiParkirTest, AlgoritmaDataTest, PenyimpananCsvTest, ParkirModelTest
    controller/   ParkirControllerTest
```

## Prasyarat

- JDK 17 atau lebih baru
- Maven 3.9 atau lebih baru (JavaFX dan JUnit 5 diunduh otomatis oleh Maven)

## Cara menjalankan program

```
mvn javafx:run
```

Atau buka folder proyek di IDE (NetBeans, IntelliJ, VS Code), lalu jalankan `parkirunila.Main`.

## Cara menjalankan pengujian

```
mvn test
```

Ada 36 unit test JUnit 5 (pola Arrange-Act-Assert) yang mencakup skenario normal, kasus batas, dan exception pada Model dan Controller.

## Penerapan materi Pertemuan 15

- Code quality: penamaan bermakna, konstanta bernama (tanpa magic number), satu tanggung jawab per kelas.
- Refactoring: validasi dipisah ke `ValidasiParkir`, pencarian ke `AlgoritmaData`, method pendek hasil Extract Method.
- Dokumentasi: Javadoc (`@param`, `@return`, `@throws`) pada setiap kelas dan method publik.
- Penanganan error: `ValidasiException`, `AturanParkirException`, dan `IOException` ditangkap di Controller lalu ditampilkan sebagai pesan, tidak ada catch kosong.

## Code review internal

- Kebenaran logika: kasus batas (plat kosong, nama 2 huruf, slot penuh, id tidak ada, keluar dua kali) sudah diuji.
- Kejelasan dan code smell: cek baris terpilih di Controller dijadikan satu method (`denganBarisTerpilih`), tidak ada kode duplikat.
- Penanganan error: tidak ada blok catch kosong.
- Pengujian dan dokumentasi: setiap method publik punya Javadoc dan logika utamanya punya unit test.

## Kesesuaian dengan materi modul PBO

| Pertemuan | Materi | Penerapan pada proyek |
|---|---|---|
| 3 | Class, object, constructor | `CatatanParkir`, `Motor`, `Mobil` dibuat dengan constructor dan `new` |
| 4 | Encapsulation, getter, this, static, overloading | Field `private` dengan getter; `this` di constructor; static: konstanta dan `Kendaraan.buat`, `kapasitasJenis`; overloading `ParkirModel.cari(kata)` dan `cari(kata, kolom)` |
| 6 | Inheritance (extends, super, override) | `Motor` dan `Mobil` extends `Kendaraan`, memanggil `super(platNomor)`, meng-override `getJenis()` dan `getKapasitas()` |
| 7 | Polymorphism | Overloading (compile-time) dan overriding (runtime); `Kendaraan.buat` mengembalikan tipe `Kendaraan` yang objek aslinya `Motor` atau `Mobil` |
| 9 | Abstract class dan interface | `Kendaraan` abstrak dengan abstract method; interface `TampilanParkir` dan `PenanganAksi` di-implements oleh `ParkirView` dan `ParkirController` |
| 10 | Exception, collection | `throw`, `throws`, try-catch; custom exception `ValidasiException` dan `AturanParkirException`; `ArrayList` untuk data, `LinkedHashMap` untuk kolom tabel |
| 11 | Relasi antar-objek, file I/O | Is-A (pewarisan); Has-A: `CatatanParkir` memiliki `Kendaraan`, `ParkirModel` memiliki daftar `CatatanParkir`; data disimpan ke file CSV |
| 12, 13 | JavaFX, form, validasi, Alert | `Stage`, `Scene`, `BorderPane`, `GridPane`, `TableView`, `ComboBox`; event `setOnAction`; validasi input; `Alert` |
| 14 | MVC pendekatan Pure Java | Model, View, Controller terpisah; `Main` merakit View, menghubungkan Controller, lalu memasang View ke Scene |
