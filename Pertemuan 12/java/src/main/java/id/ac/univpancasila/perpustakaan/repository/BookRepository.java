package id.ac.univpancasila.perpustakaan.repository;

import id.ac.univpancasila.perpustakaan.model.Buku;

import java.util.List;
import java.util.Optional;

/**
 * Sesi 12 — REPOSITORY PATTERN.
 *
 * Interface ini menyembunyikan CARA data disimpan dari logika bisnis
 * yang memakainya. LibraryService cukup tahu kontraknya.
 */
public interface BookRepository {

    // TODO 1: rancang tanda tangan method yang dibutuhkan LibraryService (sudah dirancang: simpan, cariByIsbn, cariSemua, kurangiStok)
    /** Menyimpan buku baru ke penyimpanan. */
    void simpan(Buku buku);

    /** Mencari buku berdasarkan ISBN; mengembalikan Optional kosong jika tidak ada. */
    Optional<Buku> cariByIsbn(String isbn);

    /** Mengambil seluruh buku yang tersimpan. */
    List<Buku> cariSemua();

    /** Mengurangi stok buku saat dipinjam. */
    void kurangiStok(Buku buku);
}