package parkirunila.controller;

import java.util.List;
import java.util.Optional;
import parkirunila.model.CatatanParkir;

/**
 * Kontrak View. Controller hanya mengenal interface ini, bukan JavaFX,
 * sehingga controller bisa diuji dengan tampilan palsu.
 */
public interface TampilanParkir {

    /**
     * Mendaftarkan penangan aksi pengguna.
     *
     * @param penangan objek yang menerima aksi
     */
    void setPenangan(PenanganAksi penangan);

    /**
     * Menampilkan data pada tabel.
     *
     * @param data baris yang ditampilkan
     */
    void tampilkanTabel(List<CatatanParkir> data);

    /**
     * Menampilkan kartu ringkasan.
     *
     * @param sisaMotor  sisa slot motor
     * @param sisaMobil  sisa slot mobil
     * @param sedangParkir jumlah kendaraan sedang parkir
     */
    void setRingkasan(int sisaMotor, int sisaMobil, int sedangParkir);

    /**
     * Menampilkan teks info di bawah tabel.
     *
     * @param teks pesan info
     */
    void setInfo(String teks);

    /**
     * Menampilkan kotak pesan.
     *
     * @param judul judul kotak
     * @param isi   isi pesan
     * @param galat true untuk pesan kesalahan, false untuk peringatan
     */
    void tampilkanPesan(String judul, String isi, boolean galat);

    /**
     * Meminta konfirmasi pengguna.
     *
     * @param pertanyaan pertanyaan konfirmasi
     * @return true jika pengguna setuju
     */
    boolean konfirmasi(String pertanyaan);

    /**
     * Menampilkan form tambah kendaraan.
     *
     * @return isi form, atau kosong jika dibatalkan
     */
    Optional<DataForm> mintaDataForm();

    /**
     * Mengambil kata kunci pencarian.
     *
     * @return teks kata kunci
     */
    String getKataKunci();

    /**
     * Mengambil kolom pencarian yang dipilih.
     *
     * @return nama kolom atau "Semua"
     */
    String getKolomCari();

    /**
     * Mengambil id baris yang dipilih.
     *
     * @return id, atau kosong jika tidak ada yang dipilih
     */
    Optional<Integer> getIdTerpilih();
}
