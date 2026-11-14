# LAPORAN PRAKTIKUM PEMROGRAMAN BERBASIS OBJEK
| Informasi | Keterangan |
| :--- | :--- |
| **Nama** | Muhamad Aria Khalil Mirzahamzah |
| **NPM** | 4525210094 |
| **Kelas** | A |
| **Mata Kuliah** | Pemrograman Berbasis Objek (PBO) |
| **Materi** | Unit Testing dengan JUnit 5 dan PHPUnit (Pertemuan 11) |

---

## 1. Tujuan

Praktikum ini bertujuan untuk:

1. Menulis unit test pertama menggunakan JUnit 5 (Java) dan PHPUnit (PHP).
2. Menerjemahkan skenario uji dari Pertemuan 10 menjadi kasus uji yang bisa dijalankan otomatis.
3. Memastikan exception domain (`PerpustakaanException` beserta turunannya) dilempar pada kondisi yang tepat.
4. Membandingkan cara menulis dan menjalankan test di Java dan PHP.

---

## 2. Lingkungan Pengujian

| Komponen | Java | PHP |
|----------|------|-----|
| Bahasa | Java 21 (`maven.compiler.release` 21) | PHP 8.3.33 (CLI) |
| Framework test | JUnit Jupiter 5.11.3 | PHPUnit 12.5.44 |
| Build / dependensi | Maven, Surefire 3.5.2 | Composer |
| Library tambahan | Datafaker 2.1.0 | nesbot/carbon 3.x |
| Perintah | `mvn test` | `vendor\bin\phpunit tests` |

---

## 3. Struktur Berkas Uji

```
Pertemuan 11/
├── java/
│   ├── pom.xml
│   ├── src/main/java/id/ac/univpancasila/perpustakaan/
│   │   ├── exception/      (PerpustakaanException dan 4 turunannya)
│   │   ├── model/          (Buku, Anggota, Jurusan)
│   │   ├── repository/     (Repository<T>)
│   │   └── service/        (LibraryService, LibraryServiceKotor, PerpustakaanService)
│   └── src/test/java/test/id/ac/univpancasila/perpustakaan/repository/
│       └── RepositoryTest.java
└── php/
    ├── composer.json
    ├── src/                (Model, Service, exception, repository)
    └── tests/Repository/
        └── KoleksiBukuTest.php
```

Pada `composer.json`, bagian `autoload-dev` memetakan namespace `Perpustakaan\Tests\` ke folder `tests/`, sehingga PHPUnit dapat menemukan kelas test.

---

## 4. Kasus Uji Java (`RepositoryTest.java`)

Kelas `RepositoryTest` menguji kelas generik `Repository<T>` dan dua skenario exception pada `LibraryService`. Setiap method diberi anotasi `@Test`, dan `@BeforeEach` membuat repository baru sebelum setiap pengujian, sehingga tiap test berangkat dari keadaan bersih.

| No | Nama method | Yang diuji | Jenis |
|----|-------------|------------|-------|
| 1 | `simpanLaluTemukan` | Buku yang disimpan dapat ditemukan kembali dengan judul yang sama | Positif |
| 2 | `cariYangTidakAda` | Mencari ID yang tidak ada mengembalikan `Optional` kosong | Negatif |
| 3 | `hapusItem` | `hapus()` mengembalikan `true`, dan item tidak bisa dicari lagi | Positif |
| 4 | `repositoryKosong` | Repository baru berisi 0 item dan `cariSemua()` kosong | Batas |
| 5 | `koleksiTidakBocor` | Hasil `cariSemua()` tidak bisa diubah (`UnsupportedOperationException`) | Keamanan data |
| 6 | `simpanKunciSamaMenimpaData` | Menyimpan kunci yang sama menimpa data lama, jumlah tetap 1 | Batas |
| 7 | `hapusItemTidakAdaMengembalikanFalse` | Menghapus ID yang tidak ada mengembalikan `false` | Negatif |
| 8 | `exceptionPinjamBukuTidakAda` | Meminjam ISBN yang tidak terdaftar melempar `BukuTidakDitemukanException` | Exception |
| 9 | `exceptionPinjamAnggotaTidakAda` | Meminjam dengan anggota yang tidak terdaftar melempar `AnggotaTidakDitemukanException` | Exception |

Pada `RepositoryTest`, tiga pengujian pertama dan beberapa pengujian lain mengikuti pola yang sama: menyiapkan data, memanggil method, lalu memeriksa hasilnya dengan `assertTrue`, `assertEquals`, atau `assertThrows`. Pesan kedua di setiap assert ditulis sebagai penjelas. Jika assert gagal, pesan ini ikut ditampilkan di laporan kesalahan.

---

## 5. Kasus Uji PHP (`KoleksiBukuTest.php`)

Kelas `KoleksiBukuTest` mewarisi `PHPUnit\Framework\TestCase`. Method `setUp()` membuat objek `KoleksiBuku` baru sebelum setiap test.

| No | Nama method | Yang diuji | Jenis |
|----|-------------|------------|-------|
| 1 | `testItemYangDisimpanDapatDitemukanKembali` | Buku yang disimpan dapat dicari dengan ISBN dan judulnya sesuai | Positif |
| 2 | `testMencariIsbnYangTidakAdaMengembalikanNull` | `cariByIsbn()` mengembalikan `null` untuk ISBN yang tidak ada | Negatif |
| 3 | `testKoleksiBaruBerisiNolItem` | Koleksi baru berisi 0 item (`assertCount` dan `assertEmpty`) | Batas |
| 4 | `testFilterHanyaMengembalikanYangLolosPredikat` | `filter()` hanya menyertakan buku dengan stok lebih dari 0 | Fungsional |
| 5 | `testJumlahkanMenghitungTotalDenganBenar` | `jumlahkan()` menjumlahkan eksemplar (2 + 3 = 5.0) | Fungsional |
| 6 | `testSimpanBukuDenganIsbnSamaAkanMenimpaDataLama` | ISBN yang sama menimpa data lama, jumlah tetap 1 | Batas |
| 7 | `testMapMengubahBentukDataDenganBenar` | `map()` mengubah setiap buku menjadi judulnya | Fungsional |
| 8 | `testKelompokkanMemisahkanBerdasarkanPenulis` | `kelompokkan()` memisahkan buku berdasarkan penulis | Fungsional |
| 9 | `testExceptionPinjamBukuTidakAda` | Meminjam ISBN yang tidak ada melempar `BukuTidakDitemukanException` | Exception |
| 10 | `testExceptionPinjamAnggotaTidakTerdaftar` | Meminjam dengan anggota yang tidak terdaftar melempar `AnggotaTidakDitemukanException` | Exception |

Dua test exception di PHP menggunakan `$this->expectException(...)` sebelum baris yang diharapkan melempar exception. Jika exception tidak dilempar, PHPUnit menandai test sebagai gagal.

---

## 6. Hasil Pengujian Java

Perintah yang dijalankan:

```bash
cd java
mvn test
```

Hasil pada berkas laporan Surefire (`target/surefire-reports/`):

```
-------------------------------------------------------------------------------
Test set: id.ac.univpancasila.perpustakaan.repository.RepositoryTest
-------------------------------------------------------------------------------
Tests run: 9, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.234 s -- in id.ac.univpancasila.perpustakaan.repository.RepositoryTest
```

Waktu eksekusi per test, diambil dari `TEST-id.ac.univpancasila.perpustakaan.repository.RepositoryTest.xml`:

| Nama method | Waktu (detik) |
|-------------|---------------|
| `hapusItem` | 0.070 |
| `simpanKunciSamaMenimpaData` | 0.016 |
| `exceptionPinjamAnggotaTidakAda` | 0.032 |
| `exceptionPinjamBukuTidakAda` | 0.031 |
| `simpanLaluTemukan`, `cariYangTidakAda`, `koleksiTidakBocor`, `hapusItemTidakAdaMengembalikanFalse`, `repositoryKosong` | 0.000 |

Dari 9 test, seluruhnya lulus (0 failure, 0 error, 0 skipped).

**Screenshot hasil `mvn test`:**

![Hasil mvn test Java](SSTestJava.png)

![Hasil mvn test Java (lanjutan)](SSTestJava(1).png)

---

## 7. Hasil Pengujian PHP

Perintah yang dijalankan:

```powershell
cd php
vendor\bin\phpunit tests
```

Output yang diharapkan memuat baris `OK (10 tests, ... assertions)` jika semua test lulus.

**Screenshot hasil `phpunit tests`:**

![Hasil phpunit PHP](SSTestPHP.png)

---

## 8. Tampilan Output Program

Selain pengujian, berikut tampilan hasil menjalankan program utama pada masing-masing bahasa.

**Output program Java:**

![Output program Java](SSOutputJava.png)
![Output program Java](SSOutputJava(1).png)
![Output program Java](SSOutputJava(2).png)
![Output program Java](SSOutputJava(3).png)

**Output program PHP:**

![Output program PHP](SSOutputPHP.png)

![Output program PHP](SSOutputPHP(1).png)



---

## 9. Perbandingan Java dan PHP

Konsep pengujian di kedua bahasa sama. Yang berbeda hanya sintaks dan cara menandai exception.

| Konsep | Java (JUnit 5) | PHP (PHPUnit 12) |
|--------|----------------|------------------|
| Menandai method test | `@Test` | Awalan `test` pada nama method, atau atribut `#[Test]` |
| Persiapan sebelum setiap test | `@BeforeEach` | `setUp()` |
| Memeriksa kondisi benar | `assertTrue(...)` | `$this->assertTrue(...)` |
| Memeriksa nilai sama | `assertEquals(expected, actual)` | `$this->assertEquals(expected, actual)` |
| Memeriksa exception | `assertThrows(Kelas.class, () -> ...)` | `$this->expectException(Kelas::class)` lalu panggil method |
| Memeriksa koleksi kosong | `assertTrue(list.isEmpty())` | `$this->assertEmpty(...)` |
| Menjalankan test | `mvn test` | `vendor\bin\phpunit tests` |

Perbedaan utama terletak pada `assertThrows`. Di Java, lambda membungkus baris yang diuji, sehingga jelas bagian mana yang diharapkan melempar exception. Di PHP, `expectException` dipasang sebelum baris yang diuji, sehingga setiap baris setelahnya harus benar-benar melempar exception, karena baris berikutnya tidak akan dijalankan.

---

## 10. Catatan dan Perbaikan yang Disarankan

1. **Komentar TODO masih tertinggal.** Kedua berkas test masih memuat komentar seperti `// TODO 1` dan `// SELESAI (TODO 1): ...`. Hapus komentar tersebut sebelum pengumpulan agar kode lebih bersih.
2. **Lokasi `RepositoryTest.java` tidak sesuai package.** Package-nya `id.ac.univpancasila.perpustakaan.repository`, tetapi berkas berada di `src/test/java/test/id/...`. Maven tetap menjalankannya, tetapi komentar di kepala berkas menyebut lokasi `src/test/java/id/ac/univpancasila/perpustakaan/repository/`. Pindahkan berkas ke lokasi tersebut agar konsisten.
3. **Nama test Java sedikit menyesatkan.** `exceptionPinjamBukuTidakAda` berada di kelas `RepositoryTest`, tetapi yang diuji adalah `LibraryService`. Pertimbangkan memindahkannya ke kelas test khusus service.
4. **Nama berkas screenshot.** Nama `SSTestJava(1).png` memuat tanda kurung, yang bisa membuat sintaks gambar Markdown tidak terbaca di beberapa aplikasi. Jika gambar tidak tampil, ubah namanya menjadi `SSTestJava2.png` lalu perbarui path-nya di bagian 6.

---

## 11. Kesimpulan

Praktikum ini memperkenalkan unit testing di Java dan PHP. Seluruh 9 test Java lulus pada eksekusi Surefire, dengan waktu total 0.234 detik. Untuk PHP, 10 test telah disiapkan untuk memeriksa `KoleksiBuku` dan `LibraryService`, termasuk dua test yang memastikan `BukuTidakDitemukanException` dan `AnggotaTidakDitemukanException` dilempar pada kondisi yang tepat.

Dari sisi konsep, unit test membantu memastikan perubahan kode tidak merusak perilaku yang sudah ada. Dengan pengujian exception, kita juga bisa memastikan kegagalan domain dilaporkan secara spesifik, bukan hanya `false` seperti pada versi awal `pinjam()` di Pertemuan 10.

![Alt text](image.png)
![Alt text](image-1.png)
![Alt text](image-2.png)
![Alt text](image-3.png)