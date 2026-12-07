package parkirunila.model;

import java.util.List;

/** Aturan validasi input. Semua method melempar {@link ValidasiException} jika input salah. */
public final class ValidasiParkir {

    /** Panjang minimal nama pemilik. */
    public static final int NAMA_MIN = 3;
    /** Panjang maksimal nama pemilik. */
    public static final int NAMA_MAKS = 50;
    /** Pola plat: 1-2 huruf, 1-4 angka, 1-3 huruf, dipisah spasi. */
    public static final String POLA_PLAT = "^[A-Z]{1,2} \\d{1,4} [A-Z]{1,3}$";
    /** Pola nama: huruf, spasi, titik, dan apostrof saja (tanpa angka). */
    public static final String POLA_NAMA = "^[A-Za-z .']{" + NAMA_MIN + "," + NAMA_MAKS + "}$";
    /** Daftar lokasi parkir yang valid. */
    public static final List<String> DAFTAR_LOKASI = List.of(
            "Rektorat", "Perpustakaan", "FMIPA", "FEB", "FISIP", "FT", "FH", "FP", "FKIP");
    /** Daftar jenis kendaraan yang valid. */
    public static final List<String> DAFTAR_JENIS = List.of(Motor.JENIS, Mobil.JENIS);

    private ValidasiParkir() {
    }

    /**
     * Merapikan plat: huruf besar dan satu spasi antar bagian.
     *
     * @param plat plat mentah, boleh null
     * @return plat rapi, atau string kosong jika null
     */
    public static String rapikanPlat(String plat) {
        if (plat == null) {
            return "";
        }
        return String.join(" ", plat.trim().toUpperCase().split("\\s+"));
    }

    /**
     * Memvalidasi plat nomor dan mengembalikannya dalam bentuk rapi.
     *
     * @param plat plat nomor input pengguna
     * @return plat yang sudah dirapikan
     * @throws ValidasiException jika kosong atau formatnya salah
     */
    public static String validasiPlat(String plat) {
        String rapi = rapikanPlat(plat);
        if (rapi.isEmpty()) {
            throw new ValidasiException("Plat nomor tidak boleh kosong.");
        }
        if (!rapi.matches(POLA_PLAT)) {
            throw new ValidasiException("Format plat tidak valid. Contoh: BE 1234 AB");
        }
        return rapi;
    }

    /**
     * Memvalidasi nama pemilik.
     *
     * @param nama nama input pengguna
     * @return nama tanpa spasi di tepi
     * @throws ValidasiException jika mengandung angka atau panjangnya tidak sesuai
     */
    public static String validasiNama(String nama) {
        String rapi = nama == null ? "" : nama.trim();
        if (!rapi.matches(POLA_NAMA)) {
            throw new ValidasiException(
                    "Nama pemilik hanya boleh huruf, spasi, titik, apostrof ("
                            + NAMA_MIN + "-" + NAMA_MAKS + " karakter), tanpa angka.");
        }
        return rapi;
    }

    /**
     * Memvalidasi lokasi parkir.
     *
     * @param lokasi lokasi input pengguna
     * @return lokasi yang valid
     * @throws ValidasiException jika tidak ada di {@link #DAFTAR_LOKASI}
     */
    public static String validasiLokasi(String lokasi) {
        if (!DAFTAR_LOKASI.contains(lokasi)) {
            throw new ValidasiException("Lokasi tidak dikenal.");
        }
        return lokasi;
    }

    /**
     * Memvalidasi jenis kendaraan.
     *
     * @param jenis jenis input pengguna
     * @return jenis yang valid
     * @throws ValidasiException jika bukan Motor atau Mobil
     */
    public static String validasiJenis(String jenis) {
        if (!DAFTAR_JENIS.contains(jenis)) {
            throw new ValidasiException("Jenis kendaraan harus Motor atau Mobil.");
        }
        return jenis;
    }
}
