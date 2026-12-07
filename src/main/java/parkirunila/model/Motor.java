package parkirunila.model;

/** Kendaraan roda dua. */
public class Motor extends Kendaraan {

    /** Nama jenis untuk motor. */
    public static final String JENIS = "Motor";
    /** Jumlah slot parkir motor. */
    public static final int KAPASITAS = 100;

    /**
     * Membuat motor.
     *
     * @param platNomor plat nomor motor
     */
    public Motor(String platNomor) {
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
