# LAPORAN PRAKTIKUM PEMROGRAMAN BERBASIS OBJEK

| Informasi Praktikan | Keterangan |
|---|---|
| **Nama** | Muhamad Aria Khalil Mirzahamzah |
| **NPM** | 4525210094 |
| **Kelas** | A |
| **Mata Kuliah** | Pemrograman Berbasis Objek (PBO) |
| **Pertemuan** | [13] - [Menelusuri dan Memodifikasi Aplikasi Laravel 13] |
| **Tanggal** | [28-11-2026] |

## Pertemuan 13 - Menelusuri dan Memodifikasi Aplikasi Laravel

Studi kasus yang digunakan adalah **Sistem Perpustakaan** versi Laravel (`PerpustakaanUnivPancasilaApp`). Tujuan praktikum ini adalah menelusuri di mana letak konsep OOP di dalam kerangka kerja Laravel, kemudian menambahkan satu fitur kecil yang menyentuh seluruh lapisan aplikasi.

| Lapisan | Berkas | Konsep OOP |
|---|---|---|
| Route | `routes/api.php` | Memetakan URL ke method Controller |
| Controller | `BukuController`, `PeminjamanBukuController` | Menerima *dependency* lewat parameter method (Form Request) |
| Form Request | `StoreBukuRequest`, `UpdateBukuRequest` | Pewarisan dari `FormRequest`, enkapsulasi aturan validasi |
| Model | `Buku` | Pewarisan dari `Model`, `$fillable`, `$casts`, relasi objek, query scope |
| Enum | `KondisiBuku` | Enum bertipe string dengan method |
| Exception | `BukuTidakBolehDipinjamException` | Pewarisan dari `Exception`, method `render()` |
| Migration | `tambah_kolom_bahasa...`, `tambah_kolom_kondisi...` | Perubahan skema basis data yang bisa dibatalkan (`up` dan `down`) |

> **Catatan:** PHP pada perangkat ini berversi 8.2, sehingga installer memasang Laravel 12.x. Laravel 13 sendiri membutuhkan PHP ^8.3. Aplikasi tetap berjalan normal, hanya saja versi kerangka kerjanya berbeda dari judul modul.

---

# Bagian 1 — Menjalankan Proyek

## Instalasi dan konfigurasi

Perintah yang dijalankan:

```bash
laravel new PerpustakaanUnivPancasilaApp
cd PerpustakaanUnivPancasilaApp
composer install
cp .env.example .env
php artisan key:generate
php artisan migrate --seed
php artisan serve
```

Pada saat `laravel new`, pertanyaan tentang starter kit dijawab **no**, dan frontend stack dipilih **Blade**.

![Pertanyaan starter kit pada laravel new](starter/img/instalasi-starter-kit.png)

Dependensi diinstal menggunakan `composer install`.

![Hasil composer install](starter/img/instalasi-composer-install.png)

<!-- TODO screenshot: hasil `php artisan migrate --seed` (semua migrasi DONE) -> img/instalasi-migrate-seed.png -->

Server pengembangan dijalankan dengan `php artisan serve` dan dapat diakses di `http://127.0.0.1:8000`.

![Hasil php artisan serve](starter/img/instalasi-artisan-serve.png)

**Checkpoint:** `GET /api/buku/get` menampilkan daftar buku dalam bentuk JSON dengan status 200 OK.

![GET daftar buku](starter/img/api-get-daftar-buku.png)

## Pengujian API Buku

| Aksi | Method dan URL | Hasil yang diharapkan |
|---|---|---|
| Daftar buku | `GET /api/buku/get` | 200, daftar buku |
| Tambah buku | `POST /api/buku/create` | 201 bila valid, 422 bila tidak |
| Ubah buku | `PATCH /api/buku/update/{id}` | 200 bila valid, 422 bila tidak |
| Hapus buku | `DELETE /api/buku/delete/{id}` | 200 |

> Tambahkan header `Accept: application/json` saat melakukan pengujian. Tanpa header tersebut, error validasi dan 404 akan dikembalikan sebagai halaman HTML, bukan JSON.

**Tambah buku.** Data yang tidak valid ditolak dengan status 422, yaitu ketika ISBN sudah dipakai dan judul dikosongkan.

![POST buku gagal validasi](starter/img/api-post-gagal.png)

Data yang valid berhasil disimpan dengan status 201 Created.

![POST buku berhasil](starter/img/api-post-berhasil.png)

**Ubah buku.** Body yang kosong ditolak, karena `isbn`, `nama_penulis`, dan `jumlah_eksamplar` wajib diisi.

![PATCH buku gagal validasi](starter/img/api-patch-gagal.png)

Data lengkap berhasil memperbarui buku.

![PATCH buku berhasil](starter/img/api-patch-berhasil.png)

**Hapus buku.**

![DELETE buku berhasil](starter/img/api-delete-berhasil.png)

---

# Bagian 2 — Menelusuri Alur Satu Permintaan HTTP

Permintaan yang ditelusuri adalah `GET /api/buku/get/{isbn}`.

## File routes/api.php

### Sebelum

Daftar route yang ada diperoleh dari `php artisan route:list`. Belum ada route untuk mengambil **satu** buku berdasarkan ISBN, padahal method `show` sudah tersedia di `BukuController`.

![Daftar route sebelum ditambah](starter/img/sebelum-route-list.png)

**Yang diminta:**

- Menelusuri `GET /api/buku/{isbn}` dari `routes/api.php` hingga respons JSON dikembalikan, sehingga route detail buku harus ditambahkan terlebih dahulu.

**Kondisi kode awal:** hanya tersedia `GET /api/buku/get` untuk menampilkan semua buku. Method `show` mencari buku dengan `findOrFail($id)`, tetapi belum memiliki route.

### Setelah

<!-- TODO screenshot: routes/api.php setelah menambah baris route show -> img/sesudah-api-routes.png -->

**Penjelasan kode:**

1. **Route baru.** Baris `Route::get('/buku/get/{isbn}', [BukuController::class, 'show']);` memetakan URL ke method `show`. Awalan `/api` ditambahkan otomatis oleh Laravel untuk semua route di berkas ini.
2. **Mengikuti konvensi proyek.** Route lain menggunakan akhiran `/get`, `/create`, `/update/{id}`, dan `/delete/{id}`, sehingga detail buku juga menggunakan pola `/buku/get/{isbn}`.
3. **Tidak bentrok.** `/buku/get` dan `/buku/get/{isbn}` memiliki jumlah segmen yang berbeda, sehingga Laravel dapat membedakan keduanya.

## Urutan alur permintaan

| No | Tahap | Berkas | Yang terjadi |
|---|---|---|---|
| 1 | Titik masuk | `public/index.php` | Semua permintaan masuk melalui berkas ini dan menjalankan aplikasi. |
| 2 | Bootstrap | `bootstrap/app.php` | Aplikasi dirakit: route, middleware, dan penanganan exception didaftarkan. |
| 3 | Pencocokan route | `routes/api.php` | URL `/api/buku/get/{isbn}` cocok dengan route `show`. |
| 4 | Middleware | grup `api` | Permintaan melewati middleware grup API. |
| 5 | Controller | `BukuController@show` | Parameter `{isbn}` dikirim sebagai argumen `$isbn`. |
| 6 | Model dan SQL | `Buku` | `Buku::where('isbn', $isbn)->firstOrFail()` diterjemahkan oleh Eloquent menjadi SQL. |
| 7 | Respons | `BukuController@show` | Hasil dibungkus `response()->json(...)` lalu dikirim kembali ke klien. |

Jika ISBN tidak ditemukan, `firstOrFail()` melempar `ModelNotFoundException`, kemudian Laravel mengubahnya menjadi respons 404.

## Query log

Dijalankan melalui `php artisan tinker`:

```php
\DB::enableQueryLog();
App\Models\Buku::where("isbn", "978-602-03-2478-4")->first();
App\Models\Buku::berbahasa("id")->get();
\DB::getQueryLog();
```

SQL yang dihasilkan oleh Eloquent:

```sql
select * from "buku" where "isbn" = ? limit 1      -- bindings: ["978-602-03-2478-4"]
select * from "buku" where "bahasa" = ?            -- bindings: ["id"]
```

(Pada MySQL, nama tabel dan kolom ditulis dengan tanda backtick, bukan tanda kutip ganda.)

<!-- TODO screenshot: hasil `php artisan tinker` query log -> img/query-log.png -->

---

# Bagian 3 — Menambahkan Fitur: Kolom Bahasa

## File database/migrations/2026_11_28_100000_tambah_kolom_bahasa_ke_tabel_buku.php

### Sebelum

Berkas ini baru dibuat. Tabel `buku` belum memiliki kolom `bahasa`.

**Yang diminta:**

- Membuat migration baru untuk menambahkan kolom bahasa.

### Setelah

<!-- TODO screenshot: isi migration bahasa -> img//sesudah-migration-bahasa.png -->

**Penjelasan kode:**

1. **`up()`.** Baris `$table->string('bahasa', 5)->default('id')->after('title');` menambahkan kolom tersebut setelah kolom `title`.
2. **Nilai bawaan `id`.** Buku yang sudah ada otomatis dianggap berbahasa Indonesia, sehingga migrasi tidak gagal pada tabel yang sudah berisi data.
3. **`down()`.** `dropColumn('bahasa')` membatalkan perubahan apabila migrasi di-*rollback*.

## File app/Models/Buku.php

### Sebelum

<!-- TODO screenshot: Buku.php sebelum diubah -> img//sebelum-model-buku.png -->

**Yang diminta:**

- Menambahkan `bahasa` ke `$fillable` pada Model.
- Menambahkan satu query scope: `scopeBerbahasa($query, $bahasa)`.

**Kondisi kode awal:** `$fillable` hanya berisi `isbn`, `nama_penulis`, `title`, dan `jumlah_eksamplar`, serta model belum memiliki scope.

### Setelah

<!-- TODO screenshot: Buku.php setelah diubah (bagian 1) -> img//sesudah-model-buku-1.png -->
<!-- TODO screenshot: Buku.php setelah diubah (bagian 2) -> img//sesudah-model-buku-2.png -->

**Penjelasan kode:**

1. **`Buku extends Model`.** Kelas ini mewarisi `Illuminate\Database\Eloquent\Model`. Seluruh kemampuan Eloquent, seperti `create`, `find`, dan `where`, diwarisi dari kelas induk tersebut.
2. **`$fillable`.** Daftar kolom yang boleh diisi melalui *mass assignment*. Kolom `bahasa` dan `kondisi` ditambahkan ke daftar ini. Kolom yang tidak terdaftar akan diabaikan saat `Buku::create(...)` dijalankan, sehingga bahasa tidak tersimpan jika lupa dimasukkan ke `$fillable`.
3. **`$casts`.** Kolom `kondisi` otomatis diubah menjadi objek enum `KondisiBuku`, dan `jumlah_eksamplar` dikonversi menjadi `integer`.
4. **`scopeBerbahasa()`.** Isinya `return $query->where('bahasa', $bahasa);`. Scope ini dipanggil sebagai `Buku::berbahasa('id')` tanpa awalan `scope`.
5. **Relasi objek.** Method `peminjaman()` mengembalikan `hasMany(PeminjamanBuku::class, 'id_buku')`, yang berarti satu buku dapat memiliki banyak riwayat peminjaman.

## File app/Http/Requests/StoreBukuRequest.php dan UpdateBukuRequest.php

### Sebelum

Berkas ini baru dibuat. Sebelumnya, validasi ditulis langsung di dalam `BukuController`.

**Yang diminta:**

- Menambahkan aturan validasi pada Form Request.

### Setelah

<!-- TODO screenshot: StoreBukuRequest.php -> img//sesudah-store-buku-request.png -->
<!-- TODO screenshot: UpdateBukuRequest.php -> img//sesudah-update-buku-request.png -->

**Penjelasan kode:**

1. **`extends FormRequest`.** Laravel menjalankan `rules()` **sebelum** method Controller dipanggil. Jika validasi gagal, respons 422 dikirim secara otomatis dan Controller tidak dijalankan.
2. **Aturan `bahasa`.** Berisi `required`, `string`, `alpha`, `size:2`, dan `lowercase`, yang berarti kode bahasa terdiri dari 2 huruf kecil, misalnya `id` atau `en`.
3. **`Rule::enum(KondisiBuku::class)`.** Kolom `kondisi` hanya menerima nilai yang ada di enum, yaitu `baik`, `rusak`, dan `hilang`.
4. **Aturan unik ISBN pada update.** `Rule::unique('buku', 'isbn')->ignore($this->route('id'))` mengabaikan buku yang sedang diubah, sehingga ISBN miliknya sendiri tidak dianggap duplikat.
5. **`sometimes`.** Pada proses update, `title`, `bahasa`, dan `kondisi` hanya divalidasi apabila dikirim.

## File app/Http/Controllers/BukuController.php

### Sebelum

<!-- TODO screenshot: BukuController.php sebelum diubah -> img//sebelum-buku-controller.png -->

**Yang diminta:**

- Memastikan `bahasa` muncul pada respons API.
- Controller menggunakan Form Request, bukan `Request` biasa.

**Kondisi kode awal:** validasi ditulis langsung di dalam method, `show` mencari berdasarkan id, dan `index` selalu mengembalikan seluruh buku.

### Setelah

<!-- TODO screenshot: BukuController.php setelah diubah (bagian 1) -> img//sesudah-buku-controller-1.png -->
<!-- TODO screenshot: BukuController.php setelah diubah (bagian 2) -> img//sesudah-buku-controller-2.png -->

**Penjelasan kode:**

1. **`store(StoreBukuRequest $request)`.** Type hint pada parameter membuat Laravel membangun objek Form Request dan memvalidasinya lebih dulu (*dependency injection*). Isi method hanya `Buku::create($request->validated())`.
2. **`validated()`.** Hanya berisi kolom yang lolos validasi, sehingga `bahasa` otomatis ikut tersimpan dan muncul pada respons.
3. **`index()` dengan scope.** `->when($request->query('bahasa'), fn ($query, $bahasa) => $query->berbahasa($bahasa))` menyaring daftar buku hanya apabila parameter `?bahasa=` diisi.
4. **`show($isbn)`.** `Buku::where('isbn', $isbn)->firstOrFail()` mencari buku berdasarkan ISBN, bukan id.
5. **`update(UpdateBukuRequest ...)`.** Menggunakan Form Request yang berbeda dari `store`, karena aturan unik ISBN pada update harus mengabaikan buku yang sedang diubah.

## Hasil pengujian fitur bahasa

<!-- TODO screenshot: POST /api/buku/create TANPA bahasa -> 422 "The bahasa field is required." -> img//uji-bahasa-ditolak.png -->
<!-- TODO screenshot: POST /api/buku/create DENGAN "bahasa":"id" -> 201 dan bahasa muncul di respons -> img//uji-bahasa-berhasil.png -->
<!-- TODO screenshot: GET /api/buku/get?bahasa=en -> hanya buku berbahasa en -> img//uji-filter-bahasa.png -->

**Checkpoint:** POST tanpa kolom `bahasa` ditolak dengan pesan validasi, sedangkan POST yang menyertakan `bahasa` berhasil dan nilainya muncul pada respons.

---

# Bagian 4 — Custom Exception dengan render()

## File app/Enums/KondisiBuku.php

### Sebelum

Berkas ini baru dibuat. Tabel `buku` belum memiliki kolom kondisi, padahal modul meminta fitur "buku berstatus rusak".

### Setelah

<!-- TODO screenshot: KondisiBuku.php -> img//sesudah-enum-kondisi-buku.png -->

**Penjelasan kode:**

1. **`enum KondisiBuku: string`.** Enum bertipe string dengan tiga nilai: `Baik`, `Rusak`, dan `Hilang`.
2. **`bolehDipinjam()`.** Enum dapat memiliki method. `return $this === self::Baik;` menempatkan aturan "hanya buku berkondisi baik yang boleh dipinjam" di satu tempat, sehingga tidak tersebar di Controller.
3. **Migration `tambah_kolom_kondisi_ke_tabel_buku`.** Menambahkan kolom `kondisi` dengan nilai bawaan `baik`.

## File app/Exceptions/BukuTidakBolehDipinjamException.php

### Sebelum

Berkas ini baru dibuat.

**Yang diminta:**

- Membuat `BukuTidakBolehDipinjamException` yang menyimpan `isbn` dan `alasan`.
- Melengkapi `render()` agar mengembalikan HTTP 422 beserta data penyebabnya.

### Setelah

<!-- TODO screenshot: BukuTidakBolehDipinjamException.php -> img//sesudah-exception.png -->

**Penjelasan kode:**

1. **`extends Exception`.** Kelas ini mewarisi `Exception` bawaan PHP.
2. **Constructor promotion.** `public readonly string $isbn` dan `public readonly string $alasan` menyimpan data penyebab. Kata kunci `readonly` menjaga nilainya agar tidak berubah setelah exception dibuat.
3. **`parent::__construct(...)`.** Mengisi pesan exception untuk keperluan log.
4. **`render(Request $request)`.** Mengembalikan `response()->json([...], 422)` yang berisi `status`, `message`, serta `data` dengan `isbn` dan `alasan`.
5. **Siapa yang memanggil `render()`?** Laravel, bukan kode kita. Saat exception dilempar dan tidak ditangkap, penangan exception Laravel memeriksa apakah kelasnya memiliki method `render()`, lalu menggunakannya untuk membuat respons.

## File app/Http/Controllers/PeminjamanBukuController.php

### Sebelum

<!-- TODO screenshot: PeminjamanBukuController@store sebelum diubah -> img//sebelum-peminjaman-controller.png -->

### Setelah

<!-- TODO screenshot: PeminjamanBukuController@store setelah diubah -> img//sesudah-peminjaman-controller.png -->

**Penjelasan kode:**

1. Setelah buku ditemukan dengan `Buku::findOrFail(...)`, method memeriksa `$buku->kondisi->bolehDipinjam()`.
2. Jika hasilnya `false`, method melempar `BukuTidakBolehDipinjamException($buku->isbn, "Kondisi buku: {$buku->kondisi->value}")`.
3. Pemeriksaan ini dilakukan **sebelum** stok dikurangi, sehingga tidak ada data peminjaman atau perubahan stok yang tersimpan.

## Hasil pengujian

<!-- TODO screenshot: PATCH /api/buku/update/1 dengan body {"isbn":"978-602-0001-01","nama_penulis":"Budi Santoso","jumlah_eksamplar":10,"kondisi":"rusak"} -> 200 -> img//uji-buku-dirusak.png -->
<!-- TODO screenshot: POST /api/pinjam-buku/create dengan body {"id_anggota":1,"id_buku":1,"tanggal_pinjam":"2026-11-28"} -> 422 berisi isbn dan alasan -> img//uji-exception-422.png -->

**Checkpoint:** meminjam buku yang berstatus rusak menghasilkan respons 422 dengan `isbn` dan `alasan` pada badan respons.

---

# Bagian 5 — Service Container dan Perbandingan

<!-- TODO Langkah 6: buka Service Provider, buat InMemoryBookRepository, ganti binding, catat hasilnya (screenshot binding sebelum dan sesudah) -->
<!-- TODO Langkah 7: bandingkan LibraryService (sesi 12) dengan PeminjamanService/Controller di Laravel, minimal 3 kemiripan dan 2 perbedaan -->

---

## SS Hasil keseluruhan (Terminal)

### Daftar route

<!-- TODO screenshot: `php artisan route:list --path=api` setelah route detail ditambah -> img//sesudah-route-list.png -->

### Pengujian otomatis

```
php artisan test
```

<!-- TODO screenshot: `php artisan test` semua PASS -> img/hasil-php-artisan-test.png -->

**Kesimpulan:**

1. **Alur permintaan.** Sebuah permintaan HTTP melewati `public/index.php`, route, middleware, Controller, dan Model (Eloquent, yang menghasilkan SQL), lalu kembali sebagai respons JSON.
2. **Form Request** memisahkan validasi dari Controller. Controller hanya berjalan apabila data sudah valid, dan Laravel yang membuat serta menjalankan Form Request melalui *dependency injection*.
3. **Model** mewarisi `Model` dan menggunakan `$fillable` untuk membatasi kolom yang boleh diisi secara massal, `$casts` untuk mengubah tipe data (termasuk enum), serta query scope untuk membungkus kondisi query yang dipakai berulang.
4. **Enum dan custom exception.** Aturan bisnis ("buku rusak tidak boleh dipinjam") disimpan di enum, dan kegagalannya dinyatakan sebagai exception yang tahu cara menjadi respons 422 melalui `render()`, tanpa `try-catch` di Controller.
