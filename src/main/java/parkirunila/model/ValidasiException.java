package parkirunila.model;

/** Exception khusus untuk input atau data yang tidak valid (custom exception, Pertemuan 10). */
public class ValidasiException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    /**
     * Membuat exception dengan pesan untuk pengguna.
     *
     * @param pesan penjelasan kesalahan
     */
    public ValidasiException(String pesan) {
        super(pesan);
    }
}
