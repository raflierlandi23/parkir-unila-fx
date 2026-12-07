package parkirunila.model;

/** Kendaraan roda empat. */
public class Mobil extends Kendaraan {

    /** Nama jenis untuk mobil. */
    public static final String JENIS = "Mobil";
    /** Jumlah slot parkir mobil. */
    public static final int KAPASITAS = 30;

    /**
     * Membuat mobil.
     *
     * @param platNomor plat nomor mobil
     */
    public Mobil(String platNomor) {
        super(platNomor);
    }

    @Override
    public String getJenis() {
        return JENIS;
    }

    @Override
    public int getKapasitas() {
        return KAPASITAS;
    }
}
