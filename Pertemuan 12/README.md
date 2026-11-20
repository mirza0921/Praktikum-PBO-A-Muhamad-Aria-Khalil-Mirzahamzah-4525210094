# LAPORAN PRAKTIKUM PEMROGRAMAN BERBASIS OBJEK
| Informasi | Keterangan |
| :--- | :--- |
| **Nama** | Muhamad Aria Khalil Mirzahamzah |
| **NPM** | 4525210094 |
| **Kelas** | A |
| **Mata Kuliah** | Pemrograman Berbasis Objek (PBO) |
| **Materi** | Strategy Pattern, Repository Pattern, dan Dependency Injection pada Sistem Perpustakaan (Pertemuan 12) |

---

## 1. Tujuan

Praktikum ini bertujuan untuk:

1. Memisahkan aturan perhitungan denda ke dalam keluarga kelas melalui **Strategy Pattern**, sehingga jenis anggota baru dapat ditambahkan tanpa mengubah `LibraryService`.
2. Memisahkan akses data buku ke dalam sebuah antarmuka melalui **Repository Pattern**, sehingga logika bisnis tidak bergantung pada cara data disimpan.
3. Menyuntikkan dependensi (`BookRepository` dan `AturanDenda`) lewat constructor, bukan membuatnya sendiri di dalam service.
4. Menerapkan pola yang sama di Java dan PHP, lalu membandingkan keduanya.

---

## 2. Lingkungan Pengembangan

| Komponen | Java | PHP |
|----------|------|-----|
| Bahasa | Java 21 (`maven.compiler.release` 21) | PHP 8.3 atau lebih baru (`"php": "^8.3"`) |
| Build / dependensi | Maven, `exec-maven-plugin` 3.5.0 | Composer |
| Framework test | JUnit Jupiter 5.11.3 | PHPUnit ^12.5 |
| Library tambahan | Datafaker 2.1.0 (belum dipakai, lihat bagian 10) | nesbot/carbon ^3.0 (belum dipakai, lihat bagian 10) |
| Titik masuk | `id.ac.univpancasila.perpustakaan.Main` | `main.php` |

---

## 3. Struktur Folder

```
Pertemuan 12/
├── java/
│   ├── pom.xml
│   ├── struktur.txt                  <- panduan struktur folder Maven
│   ├── laporan_buku.txt              <- hasil ekspor dari Main
│   ├── src/main/java/id/ac/univpancasila/perpustakaan/
│   │   ├── model/                    (Buku, Anggota, Jurusan)
│   │   ├── denda/                    (AturanDenda, AturanDendaFactory, DendaMahasiswa,
│   │   │                              DendaDosen, DendaBebas, DendaAlumni)
│   │   ├── repository/               (BookRepository, InMemoryBookRepository, Repository<T>)
│   │   ├── exception/                (PerpustakaanException + 4 turunannya, skenario-uji.md)
│   │   ├── service/                  (LibraryService, LibraryServiceKotor, PerpustakaanService)
│   │   └── util/Main.java
│   └── src/test/java/test/id/ac/univpancasila/perpustakaan/
│       ├── repository/RepositoryTest.java
│       └── service/LibraryServiceTest.java
└── php/
    ├── composer.json
    ├── composer.lock
    ├── main.php                      <- titik masuk program
    ├── STRUKTUR.md                   <- panduan autoload PSR-4
    ├── TODO-composer.md
    ├── src/
    │   ├── Model/                    (Buku, Anggota, Jurusan, Mahasiswa)
    │   ├── denda/                    (AturanDenda, AturanDendaFactory, Denda*)
    │   ├── repository/               (BookRepository, InMemoryBookRepository, KoleksiBuku)
    │   ├── exception/                (PerpustakaanException + 4 turunannya)
    │   └── Service/                  (LibraryService, PerpustakaanService)
    └── tests/
        ├── Repository/KoleksiBukuTest.php
        └── service/LibraryServiceTest.php
```

Pada Java, setiap berkas harus memiliki baris `package` yang sama dengan jalur foldernya. Pada PHP, pemetaan `"Perpustakaan\\": "src/"` di `composer.json` membuat Composer menemukan kelas secara otomatis, sehingga `require_once` manual tidak diperlukan lagi.

---

## 4. Konsep Utama Pertemuan 12

### 4.1 Strategy Pattern (Aturan Denda)

Denda keterlambatan berbeda untuk setiap jenis anggota. Alih-alih menulis `if` bertingkat di dalam service, setiap aturan dibuat sebagai kelas tersendiri yang mengimplementasikan antarmuka yang sama.

| Kelas | Tarif | Keterangan |
|-------|-------|------------|
| `DendaMahasiswa` | Rp1.000 per hari | Aturan default pada `Main` |
| `DendaDosen` | Rp500 per hari | |
| `DendaBebas` | Rp0 | Untuk anggota kehormatan |
| `DendaAlumni` | Rp750 per hari | Ditambahkan tanpa mengubah `LibraryService` (Open-Closed Principle) |

Antarmuka `AturanDenda` hanya memiliki dua method, yaitu `hitung(int)` dan `nama()`. `LibraryService` cukup memanggil `aturanDenda.hitung(...)` tanpa tahu jenis anggota yang sedang dihitung.

### 4.2 Factory (AturanDendaFactory)

`AturanDendaFactory.untuk("mahasiswa")` memilih implementasi yang sesuai berdasarkan string. Input yang tidak dikenal akan melempar `IllegalArgumentException`. Di Java, nilai `null` juga ditolak secara eksplisit.

### 4.3 Repository Pattern (BookRepository)

`BookRepository` mendefinisikan empat operasi: `simpan`, `cariByIsbn`, `cariSemua`, dan `kurangiStok`. `InMemoryBookRepository` adalah implementasi yang menyimpan data di memori, sehingga cocok untuk latihan dan pengujian. Karena `LibraryService` hanya mengenal kontrak `BookRepository`, penyimpanan dapat diganti ke basis data tanpa mengubah logika peminjaman.

Di Java, `cariByIsbn` mengembalikan `Optional<Buku>`. Di PHP, method yang sama mengembalikan `?Buku` dengan nilai `null`. Keduanya menandakan bahwa buku mungkin tidak ditemukan.

### 4.4 Dependency Injection lewat Constructor

`LibraryService` menerima `BookRepository` dan `AturanDenda` melalui constructor. Dengan begitu, pengujian dapat memberikan repository palsu, dan `Main` memutuskan implementasi mana yang dipakai.

Java:
```java
BookRepository repo = new InMemoryBookRepository();
AturanDenda aturanDenda = AturanDendaFactory.untuk("mahasiswa");
LibraryService libService = new LibraryService(repo, aturanDenda);
```

PHP:
```php
$repo = new InMemoryBookRepository();
$aturanDenda = AturanDendaFactory::untuk('mahasiswa');
$s = new LibraryService($repo, $aturanDenda);
```

### 4.5 Exception Domain (Unchecked)

Semua exception domain turun dari `PerpustakaanException`. Keputusan untuk menurunkannya dari `RuntimeException` (unchecked) dijelaskan di `skenario-uji.md`, dengan alasan bahwa kegagalan seperti anggota tidak terdaftar atau stok habis adalah permintaan yang tidak sesuai aturan, bukan keadaan luar yang wajar.

| Exception | Data yang dibawa | Kondisi |
|-----------|------------------|---------|
| `AnggotaTidakDitemukanException` | `idAnggota` | ID anggota belum terdaftar |
| `BukuTidakDitemukanException` | `isbn` | ISBN tidak ada di katalog |
| `BukuSedangDipinjamException` | `isbn`, `judul` | Stok buku sudah 0 |
| `BatasPinjamTerlampauiException` | `idAnggota`, `batas` | Anggota sudah meminjam 3 buku |

Exception membawa data penyebabnya sehingga pemanggil dapat mengambil `getIsbn()` atau `getIdAnggota()`, tidak perlu menguraikan teks pesan.

---

## 5. Urutan Validasi pada `pinjam()`

Method `pinjam()` memeriksa kondisi secara berurutan dan berhenti pada kegagalan pertama:

1. Anggota terdaftar? Jika tidak, `AnggotaTidakDitemukanException`.
2. Buku ada di katalog? Jika tidak, `BukuTidakDitemukanException`.
3. Stok lebih dari 0? Jika tidak, `BukuSedangDipinjamException`.
4. Pinjaman anggota kurang dari 3? Jika tidak, `BatasPinjamTerlampauiException`.
5. Jika semua lolos, stok dikurangi dan jumlah pinjaman anggota bertambah.

Urutan ini sama di Java dan PHP. Skenario lengkapnya tercantum di `skenario-uji.md`.

---

## 6. Cara Menjalankan

### Java

```bash
cd java
mvn clean compile        
mvn test                   
mvn exec:java            
```

### PHP

```bash
cd php
composer install          
php main.php               
vendor\bin\phpunit tests  
```

---

## 7. Tampilan Output Program

Berikut tampilan hasil menjalankan program utama pada masing-masing bahasa.

**Output program Java:**

![Output program Java](SSOutputJava.png)
![Output program Java](SSOutputJava(1).png)
![Output program Java](SSOutputJava(2).png)
![Output program Java](SSOutputJava(3).png)
![Output program Java](SSOutputJava(4).png)


**Output program PHP:**

![Output program PHP](SSOutputPHP.png)
![Output program PHP](SSOutputPHP(1).png)


---

## 8. Pengujian

### Java

Perintah yang dijalankan:

```powershell
cd java
mvn test
```

Hasil:

![Hasil mvn test Java](SSTestJava.png)

Total: **12 test**, yaitu `RepositoryTest` (9 test) dan `LibraryServiceTest` (3 test).

### PHP

`KoleksiBukuTest` berisi **10 test**: penyimpanan dan pencarian, `cariByIsbn` yang mengembalikan `null`, koleksi kosong, `filter`, `jumlahkan`, `map`, `kelompokkan`, penimpaan ISBN yang sama, serta dua test exception (`testExceptionPinjamBukuTidakAda` dan `testExceptionPinjamAnggotaTidakTerdaftar`).

Perintah yang dijalankan:

```powershell
cd php
./vendor/bin/phpunit tests
```


![Hasil phpunit PHP](SSTestPHP.png)

---

## 9. Perbandingan Java dan PHP

Konsep Strategy, Factory, dan Repository sama di kedua bahasa. Yang berbeda hanya sintaksnya.

| Konsep | Java | PHP |
|--------|------|-----|
| Antarmuka strategi | `interface AturanDenda` | `interface AturanDenda` dengan tipe return `float` |
| Konstanta tarif | `private static final double` | `private const float` (typed class constant, PHP 8.3) |
| Pencarian yang mungkin kosong | `Optional<Buku>` | `?Buku` |
| Properti dari constructor | Ditulis manual | Constructor property promotion (`private readonly`) |
| Pemilihan implementasi | `switch` | `match` |
| Koleksi tak-berubah | `List.copyOf(...)` | Tidak ada padanan langsung; `array_values` dipakai |
| Exception unchecked | `extends RuntimeException` | `extends \Exception` (semua exception PHP bersifat unchecked) |

Perbedaan yang paling terasa adalah pada koleksi. Java memiliki `List.copyOf` yang menghasilkan list tak-berubah, sedangkan PHP mengembalikan salinan array biasa. Karena array PHP dikembalikan by-value, pemanggil tidak bisa mengubah data internal, tetapi objek `Buku` di dalamnya tetap berbagi referensi.

---

## 10. Catatan dan Perbaikan yang Disarankan

1. **Berkas `Main.java` berada di folder yang tidak sesuai package.** Berkas ada di `util/`, tetapi package-nya `id.ac.univpancasila.perpustakaan`. Pindahkan ke folder `perpustakaan/` agar sesuai dengan aturan di `struktur.txt`.

2. **Test Java berada di folder yang tidak sesuai package.** `RepositoryTest.java` dan `LibraryServiceTest.java` berada di `src/test/java/test/id/...`, padahal package-nya `id.ac.univpancasila.perpustakaan.*`. Pindahkan ke `src/test/java/id/ac/univpancasila/perpustakaan/` agar konsisten.

3. **Test exception `pinjam()` sebaiknya dipindah ke `LibraryServiceTest`.** `exceptionPinjamBukuTidakAda` dan `exceptionPinjamAnggotaTidakAda` menguji `LibraryService`, tetapi berada di `RepositoryTest`.

4. **Validasi argumen di Java memakai `IllegalAccessError`.** Di `Buku`, `Anggota`, dan `Jurusan`, kesalahan seperti eksemplar negatif atau mahasiswa `null` sebaiknya memakai `IllegalArgumentException`, sama seperti di `LibraryService` dan di versi PHP.

5. **Penolakan duplikat di `Jurusan.daftarkan()` belum diimplementasikan.** Komentar TODO meminta method menolak mahasiswa yang sudah terdaftar, tetapi kode Java maupun PHP masih menambahkannya begitu saja.

6. **`PerpustakaanService.pinjamBuku()` tidak berhenti saat ID kosong.** Pesan peringatan ditampilkan, tetapi tanpa `continue`, program tetap meminta ISBN dan memanggil `pinjam()` dengan ID kosong. Tambahkan `continue;` setelah pesan peringatan.

7. **Dependensi yang belum dipakai.** `pom.xml` memuat Datafaker 2.1.0 dengan komentar "dipakai di service/DataSeeder.java", tetapi berkas tersebut tidak ada. `composer.json` memuat `nesbot/carbon`, tetapi belum dipakai untuk menghitung tanggal jatuh tempo, sebagaimana disarankan di `TODO-composer.md`.

8. **Typo kecil di Java.** Pola tanggal `"dd-MM-yyy"` di `Anggota.java` seharusnya `"dd-MM-yyyy"`.

9. **Komentar TODO yang sudah selesai.** Kedua berkas test dan beberapa berkas sumber masih memuat komentar seperti `// TODO 1` dan `// SELESAI (TODO 1): ...`. Hapus komentar tersebut sebelum pengumpulan.

---

## 11. Kesimpulan

Aturan denda dipisahkan menjadi strategi yang dapat dipertukarkan, akses data disembunyikan di balik `BookRepository`, dan `LibraryService` menerima dependensinya dari luar. Akibatnya, menambahkan jenis anggota baru seperti `DendaAlumni` cukup dengan membuat kelas baru tanpa menyunting service.

