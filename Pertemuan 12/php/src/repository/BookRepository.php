<?php
declare(strict_types=1);

namespace Perpustakaan\Repository;

use Perpustakaan\Model\Buku;

/**
 * Sesi 12 — REPOSITORY PATTERN (PHP).
 */
interface BookRepository
{
    // TODO 1: rancang tanda tangan method yang dibutuhkan LibraryService (sudah dirancang: simpan, cariByIsbn, cariSemua, kurangiStok)
    /** Menyimpan buku baru ke penyimpanan. */
    public function simpan(Buku $buku): void;

    /** Mencari buku berdasarkan ISBN; mengembalikan null jika tidak ada. */
    public function cariByIsbn(string $isbn): ?Buku;

    /** @return Buku[] */
    public function cariSemua(): array;

    /** Mengurangi stok buku saat dipinjam. */
    public function kurangiStok(Buku $buku): void;
}