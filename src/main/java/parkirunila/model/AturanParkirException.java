package parkirunila.model;

/** Exception khusus untuk pelanggaran aturan parkir: plat dobel, slot penuh, atau sudah keluar. */
public class AturanParkirException extends IllegalStateException {

    private static final long serialVersionUID = 1L;

    /**
     * Membuat exception dengan pesan untuk pengguna.
     *
     * @param pesan penjelasan pelanggaran aturan
     */
    public AturanParkirException(String pesan) {
        super(pesan);
    }
}
