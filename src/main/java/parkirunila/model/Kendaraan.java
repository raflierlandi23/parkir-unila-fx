package parkirunila.model;

/**
 * Kendaraan yang parkir di kampus. Kelas abstrak: jenis dan kapasitas
 * ditentukan oleh subkelas {@link Motor} dan {@link Mobil} (polimorfisme).
 */
public abstract class Kendaraan {

    private final String platNomor;

    /**
     * Membuat kendaraan dengan plat nomor tertentu.
     *
     * @param platNomor plat nomor yang sudah dirapikan
     */
    protected Kendaraan(String platNomor) {
        this.platNomor = platNomor;
    }

    /**
     * Mengambil plat nomor kendaraan.
     *
     * @return plat nomor
     */
    public String getPlatNomor() {
        return platNomor;
    }

    /**
     * Mengambil nama jenis kendaraan.
     *
     * @return "Motor" atau "Mobil"
     */
    public abstract String getJenis();

    /**
     * Mengambil jumlah slot parkir untuk jenis kendaraan ini.
     *
     * @return kapasitas slot
     */
    public abstract int getKapasitas();

    /**
     * Membuat kendaraan sesuai nama jenisnya (factory method).
     *
     * @param jenis     "Motor" atau "Mobil"
     * @param platNomor plat nomor kendaraan
     * @return objek {@link Motor} atau {@link Mobil}
     * @throws ValidasiException jika jenis tidak dikenal
     */
    public static Kendaraan buat(String jenis, String platNomor) {
        if (Motor.JENIS.equals(jenis)) {
            return new Motor(platNomor);
        }
        if (Mobil.JENIS.equals(jenis)) {
            return new Mobil(platNomor);
        }
        throw new ValidasiException("Jenis kendaraan harus Motor atau Mobil.");
    }

    /**
     * Mengambil kapasitas slot berdasarkan nama jenis.
     *
     * @param jenis "Motor" atau "Mobil"
     * @return kapasitas slot jenis tersebut
     * @throws ValidasiException jika jenis tidak dikenal
     */
    public static int kapasitasJenis(String jenis) {
        return buat(jenis, "").getKapasitas();
    }
}
