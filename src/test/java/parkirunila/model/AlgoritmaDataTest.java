package parkirunila.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Menguji linear search. */
class AlgoritmaDataTest {

    @Test
    void linearSearchTidakMembedakanHurufBesarKecil() {
        List<String> sumber = List.of("Andi", "SITI", "budi");
        List<String> hasil = AlgoritmaData.linearSearch(sumber, "siti", s -> s);
        assertEquals(List.of("SITI"), hasil);
    }

    @Test
    void linearSearchTidakKetemuMengembalikanListKosong() {
        List<String> hasil = AlgoritmaData.linearSearch(List.of("Andi"), "xyz", s -> s);
        assertTrue(hasil.isEmpty());
    }

    @Test
    void linearSearchKataKosongMengembalikanSemua() {
        List<String> hasil = AlgoritmaData.linearSearch(List.of("a", "b"), "", s -> s);
        assertEquals(2, hasil.size());
    }

}
