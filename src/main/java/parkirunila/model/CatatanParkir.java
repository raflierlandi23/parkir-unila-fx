package parkirunila.model;

/** Satu baris catatan parkir: kendaraan, pemilik, lokasi, jam masuk, dan status. */
public class CatatanParkir {

    /** Status kendaraan yang sedang parkir. */
    public static final String STATUS_PARKIR = "Parkir";
    /** Status kendaraan yang sudah keluar. */
    public static final String STATUS_KELUAR = "Keluar";

    private final int id;
    private final Kendaraan kendaraan;
    private final String pemilik;
    private final String lokasi;
    private final String jamMasuk;
    private String status;

    /**
     * Membuat catatan parkir.
     *
     * @param id        nomor unik catatan
     * @param kendaraan kendaraan yang parkir
     * @param pemilik   nama pemilik
     * @param lokasi    lokasi parkir
     * @param jamMasuk  jam masuk berformat yyyy-MM-dd HH:mm
     * @param status    {@link #STATUS_PARKIR} atau {@link #STATUS_KELUAR}
     */
    public CatatanParkir(int id, Kendaraan kendaraan, String pemilik,
                         String lokasi, String jamMasuk, String status) {
        this.id = id;
        this.kendaraan = kendaraan;
        this.pemilik = pemilik;
        this.lokasi = lokasi;
        this.jamMasuk = jamMasuk;
        this.status = status;
    }

    /**
     * Mengambil nomor unik catatan.
     *
     * @return id catatan
     */
    public int getId() {
        return id;
    }

    /**
     * Mengambil objek kendaraan.
     *
     * @return kendaraan
     */
    public Kendaraan getKendaraan() {
        return kendaraan;
    }

    /**
     * Mengambil plat nomor kendaraan.
     *
     * @return plat nomor
     */
    public String getPlat() {
        return kendaraan.getPlatNomor();
    }

    /**
     * Mengambil jenis kendaraan.
     *
     * @return "Motor" atau "Mobil"
     */
    public String getJenis() {
        return kendaraan.getJenis();
    }

    /**
     * Mengambil nama pemilik.
     *
     * @return nama pemilik
     */
    public String getPemilik() {
        return pemilik;
    }

    /**
     * Mengambil lokasi parkir.
     *
     * @return lokasi
     */
    public String getLokasi() {
        return lokasi;
    }

    /**
     * Mengambil jam masuk.
     *
     * @return jam masuk berformat yyyy-MM-dd HH:mm
     */
    public String getJamMasuk() {
        return jamMasuk;
    }

    /**
     * Mengambil status saat ini.
     *
     * @return "Parkir" atau "Keluar"
     */
    public String getStatus() {
        return status;
    }

    /**
     * Mengecek apakah kendaraan masih parkir.
     *
     * @return true jika statusnya Parkir
     */
    public boolean isParkir() {
        return STATUS_PARKIR.equals(status);
    }

    /** Mengubah status menjadi Keluar. */
    public void tandaiKeluar() {
        status = STATUS_KELUAR;
    }
}
