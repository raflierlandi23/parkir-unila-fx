package parkirunila.model;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Algoritma pencarian data yang ditulis manual. */
public final class AlgoritmaData {

    private AlgoritmaData() {
    }

    /**
     * Linear search: mencari item yang teksnya memuat kata kunci (tanpa membedakan huruf besar/kecil).
     *
     * @param <T>    tipe item
     * @param sumber daftar yang dicari
     * @param kata   kata kunci; kosong berarti semua item cocok
     * @param teks   fungsi pengambil teks dari item
     * @return daftar baru berisi item yang cocok
     */
    public static <T> List<T> linearSearch(List<T> sumber, String kata, Function<T, String> teks) {
        String kunci = kata == null ? "" : kata.trim().toLowerCase();
        List<T> hasil = new ArrayList<>();
        for (T item : sumber) {
            if (teks.apply(item).toLowerCase().contains(kunci)) {
                hasil.add(item);
            }
        }
        return hasil;
    }
}
