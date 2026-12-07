package parkirunila.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Menguji aturan validasi plat, nama, lokasi, dan jenis. */
class ValidasiParkirTest {

    @Test
    void platBenarDirapikanJadiHurufBesarDanSatuSpasi() {
        String hasil = ValidasiParkir.validasiPlat("  be   4521  ab ");
        assertEquals("BE 4521 AB", hasil);
    }

    @Test
    void platTanpaHurufBelakangDitolak() {
        assertThrows(IllegalArgumentException.class, () -> ValidasiParkir.validasiPlat("BE 4572"));
    }

    @Test
    void kesalahanInputMelemparValidasiException() {
        assertThrows(ValidasiException.class, () -> ValidasiParkir.validasiPlat("XYZ"));
        assertThrows(ValidasiException.class, () -> ValidasiParkir.validasiNama("A1"));
    }

    @Test
    void platKosongAtauNullDitolak() {
        assertThrows(IllegalArgumentException.class, () -> ValidasiParkir.validasiPlat("   "));
        assertThrows(IllegalArgumentException.class, () -> ValidasiParkir.validasiPlat(null));
    }

    @Test
    void platBatasPanjangDiterimaDanLebihDitolak() {
        assertEquals("AB 1 C", ValidasiParkir.validasiPlat("ab 1 c"));
        assertEquals("AB 1234 CDE", ValidasiParkir.validasiPlat("AB 1234 CDE"));
        assertThrows(IllegalArgumentException.class, () -> ValidasiParkir.validasiPlat("AB 12345 CD"));
        assertThrows(IllegalArgumentException.class, () -> ValidasiParkir.validasiPlat("AB 1234 CDEF"));
    }

    @Test
    void namaDenganAngkaDitolak() {
        assertThrows(IllegalArgumentException.class, () -> ValidasiParkir.validasiNama("Andi123"));
    }

    @Test
    void namaBatasPanjangMinimalTiga() {
        assertEquals("Ani", ValidasiParkir.validasiNama(" Ani "));
        assertThrows(IllegalArgumentException.class, () -> ValidasiParkir.validasiNama("Al"));
    }

    @Test
    void namaBolehTitikDanApostrof() {
        assertEquals("M. Rafli O'Neil", ValidasiParkir.validasiNama("M. Rafli O'Neil"));
    }

    @Test
    void lokasiDanJenisTidakDikenalDitolak() {
        assertEquals("FMIPA", ValidasiParkir.validasiLokasi("FMIPA"));
        assertThrows(IllegalArgumentException.class, () -> ValidasiParkir.validasiLokasi("Kantin"));
        assertEquals("Motor", ValidasiParkir.validasiJenis("Motor"));
        assertThrows(IllegalArgumentException.class, () -> ValidasiParkir.validasiJenis("Truk"));
    }
}
