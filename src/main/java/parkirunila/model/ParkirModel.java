package parkirunila.model;

import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Model: data dan logika bisnis parkir kampus (tambah, keluar, hapus, cari).
 * Tidak mengenal tampilan; setiap perubahan langsung disimpan lewat {@link PenyimpananCsv}.
 */
public class ParkirModel {

    /** Nama pilihan "semua kolom" untuk pencarian. */
    public static final String SEMUA_KOLOM = "Semua";

    private static final int ID_AWAL = 1;
    private static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final Map<String, Function<CatatanParkir, String>> KOLOM_TEKS = buatKolomTeks();

    private final PenyimpananCsv penyimpanan;
    private final Clock jam;
    private final List<CatatanParkir> data = new ArrayList<>();

    /**
     * Membuat model.
     *
     * @param penyimpanan tempat data disimpan
     * @param jam         sumber waktu (bisa diganti saat pengujian)
     */
    public ParkirModel(PenyimpananCsv penyimpanan, Clock jam) {
        this.penyimpanan = penyimpanan;
        this.jam = jam;
    }

    private static Map<String, Function<CatatanParkir, String>> buatKolomTeks() {
        Map<String, Function<CatatanParkir, String>> peta = new LinkedHashMap<>();
        peta.put("ID", c -> String.valueOf(c.getId()));
        peta.put("Plat Nomor", CatatanParkir::getPlat);
        peta.put("Jenis", CatatanParkir::getJenis);
        peta.put("Pemilik", CatatanParkir::getPemilik);
        peta.put("Lokasi", CatatanParkir::getLokasi);
        peta.put("Jam Masuk", CatatanParkir::getJamMasuk);
        peta.put("Status", CatatanParkir::getStatus);
        return Collections.unmodifiableMap(peta);
    }

    /**
     * Mengambil peta nama kolom ke fungsi pengambil teksnya.
     *
     * @return peta berurutan sesuai urutan kolom tabel
     */
    public static Map<String, Function<CatatanParkir, String>> kolomTeks() {
        return KOLOM_TEKS;
    }

    /**
     * Memuat data dari file.
     *
     * @throws IOException jika file tidak bisa dibaca
     */
    public void muat() throws IOException {
        data.clear();
        data.addAll(penyimpanan.muat());
    }

    /**
     * Mengambil seluruh data.
     *
     * @return daftar yang tidak bisa diubah dari luar
     */
    public List<CatatanParkir> semua() {
        return Collections.unmodifiableList(data);
    }

    /**
     * Mencatat kendaraan masuk.
     *
     * @param plat    plat nomor
     * @param jenis   Motor atau Mobil
     * @param pemilik nama pemilik
     * @param lokasi  lokasi parkir
     * @return catatan baru yang tersimpan
     * @throws IOException               jika gagal menyimpan file
     * @throws ValidasiException         jika input tidak valid
     * @throws AturanParkirException     jika plat masih parkir atau slot penuh
     */
    public CatatanParkir tambah(String plat, String jenis, String pemilik, String lokasi)
            throws IOException {
        String platRapi = ValidasiParkir.validasiPlat(plat);
        String jenisValid = ValidasiParkir.validasiJenis(jenis);
        String namaValid = ValidasiParkir.validasiNama(pemilik);
        String lokasiValid = ValidasiParkir.validasiLokasi(lokasi);
        pastikanBelumParkir(platRapi);
        pastikanSlotTersedia(jenisValid);
        CatatanParkir baru = new CatatanParkir(idBerikutnya(), Kendaraan.buat(jenisValid, platRapi),
                namaValid, lokasiValid, sekarang(), CatatanParkir.STATUS_PARKIR);
        data.add(baru);
        penyimpanan.simpan(data);
        return baru;
    }

    /**
     * Menandai kendaraan keluar.
     *
     * @param id nomor catatan
     * @throws IOException           jika gagal menyimpan file
     * @throws ValidasiException     jika id tidak ditemukan
     * @throws AturanParkirException jika kendaraan sudah keluar
     */
    public void keluarkan(int id) throws IOException {
        CatatanParkir catatan = cariId(id);
        if (!catatan.isParkir()) {
            throw new AturanParkirException("Kendaraan ini sudah keluar.");
        }
        catatan.tandaiKeluar();
        penyimpanan.simpan(data);
    }

    /**
     * Menghapus satu catatan.
     *
     * @param id nomor catatan
     * @throws IOException       jika gagal menyimpan file
     * @throws ValidasiException jika id tidak ditemukan
     */
    public void hapus(int id) throws IOException {
        data.remove(cariId(id));
        penyimpanan.simpan(data);
    }

    /**
     * Mencari data dengan linear search.
     *
     * @param kata  kata kunci
     * @param kolom nama kolom, atau {@link #SEMUA_KOLOM}
     * @return daftar yang cocok
     * @throws ValidasiException jika nama kolom tidak dikenal
     */
    public List<CatatanParkir> cari(String kata, String kolom) {
        return AlgoritmaData.linearSearch(data, kata, pengambilTeks(kolom));
    }

    /**
     * Mencari di semua kolom (overloading dari {@link #cari(String, String)}).
     *
     * @param kata kata kunci
     * @return daftar yang cocok
     */
    public List<CatatanParkir> cari(String kata) {
        return cari(kata, SEMUA_KOLOM);
    }

    /**
     * Menghitung sisa slot parkir.
     *
     * @param jenis Motor atau Mobil
     * @return kapasitas dikurangi kendaraan yang sedang parkir
     * @throws ValidasiException jika jenis tidak dikenal
     */
    public int sisaSlot(String jenis) {
        long terpakai = data.stream().filter(c -> c.isParkir() && c.getJenis().equals(jenis)).count();
        return Kendaraan.kapasitasJenis(jenis) - (int) terpakai;
    }

    /**
     * Menghitung kendaraan yang sedang parkir.
     *
     * @return jumlah catatan berstatus Parkir
     */
    public int jumlahParkir() {
        return (int) data.stream().filter(CatatanParkir::isParkir).count();
    }

    private String sekarang() {
        return LocalDateTime.now(jam).format(FORMAT_JAM);
    }

    private int idBerikutnya() {
        return data.stream().mapToInt(CatatanParkir::getId).max().orElse(ID_AWAL - 1) + 1;
    }

    private CatatanParkir cariId(int id) {
        return data.stream().filter(c -> c.getId() == id).findFirst()
                .orElseThrow(() -> new ValidasiException("Data dengan id " + id + " tidak ditemukan."));
    }

    private void pastikanBelumParkir(String plat) {
        boolean masihParkir = data.stream().anyMatch(c -> c.isParkir() && c.getPlat().equals(plat));
        if (masihParkir) {
            throw new AturanParkirException("Plat " + plat + " masih tercatat parkir.");
        }
    }

    private void pastikanSlotTersedia(String jenis) {
        if (sisaSlot(jenis) <= 0) {
            throw new AturanParkirException("Slot parkir " + jenis + " penuh.");
        }
    }

    private Function<CatatanParkir, String> pengambilTeks(String kolom) {
        if (SEMUA_KOLOM.equals(kolom)) {
            return c -> String.join(" ", KOLOM_TEKS.values().stream().map(f -> f.apply(c)).toList());
        }
        Function<CatatanParkir, String> fungsi = KOLOM_TEKS.get(kolom);
        if (fungsi == null) {
            throw new ValidasiException("Kolom tidak dikenal: " + kolom);
        }
        return fungsi;
    }
}
