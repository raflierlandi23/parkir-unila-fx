package parkirunila.controller;

/** Daftar aksi yang bisa dipicu pengguna dari tampilan. Diimplementasikan oleh controller. */
public interface PenanganAksi {

    /** Pengguna menekan tombol tambah kendaraan. */
    void onTambah();

    /** Pengguna menekan tombol keluar untuk baris terpilih. */
    void onKeluar();

    /** Pengguna menekan tombol hapus untuk baris terpilih. */
    void onHapus();

    /** Pengguna menekan tombol cari. */
    void onCari();

    /** Pengguna menekan tombol reset pencarian. */
    void onReset();
}
