package parkirunila.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Menguji baca tulis file CSV. */
class PenyimpananCsvTest {

    private Path folder;
    private Path berkas;
    private PenyimpananCsv penyimpanan;

    @BeforeEach
    void siapkan() throws IOException {
        folder = Files.createTempDirectory("parkir-csv");
        berkas = folder.resolve("data").resolve("data_parkir.csv");
        penyimpanan = new PenyimpananCsv(berkas);
    }

    @AfterEach
    void bersihkan() throws IOException {
        try (var isi = Files.walk(folder)) {
            isi.sorted(java.util.Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
        }
    }

    @Test
    void siapkanFileMembuatHeaderLaluKeduaKaliFalse() throws IOException {
        boolean pertama = penyimpanan.siapkanFile();
        boolean kedua = penyimpanan.siapkanFile();
        assertTrue(pertama);
        assertFalse(kedua);
        assertEquals(PenyimpananCsv.HEADER, Files.readAllLines(berkas).get(0));
    }

    @Test
    void fileTidakAdaTidakCrashDanDataKosong() throws IOException {
        List<CatatanParkir> hasil = penyimpanan.muat();
        assertTrue(hasil.isEmpty());
        assertTrue(Files.exists(berkas));
    }

    @Test
    void simpanLaluMuatUlangDataSama() throws IOException {
        CatatanParkir asli = new CatatanParkir(7, new Mobil("BE 1188 CD"), "Siti Rahma",
                "Rektorat", "2026-12-07 08:00", CatatanParkir.STATUS_PARKIR);
        penyimpanan.simpan(List.of(asli));
        List<CatatanParkir> hasil = penyimpanan.muat();
        assertEquals(1, hasil.size());
        assertEquals("BE 1188 CD", hasil.get(0).getPlat());
        assertEquals("Mobil", hasil.get(0).getJenis());
        assertEquals(7, hasil.get(0).getId());
    }

    @Test
    void headerSalahDipindahJadiRusak() throws IOException {
        penyimpanan.siapkanFile();
        Files.writeString(berkas, "kolom,salah\n1,2\n");
        List<CatatanParkir> hasil = penyimpanan.muat();
        assertTrue(hasil.isEmpty());
        assertTrue(Files.exists(berkas.resolveSibling("data_parkir.csv.rusak")));
    }

    @Test
    void barisRusakMembuatFileDipindahJadiRusak() throws IOException {
        penyimpanan.siapkanFile();
        Files.writeString(berkas, PenyimpananCsv.HEADER + "\nx,BE 1 A,Motor,Ani,FT,2026-12-07 08:00,Parkir\n");
        List<CatatanParkir> hasil = penyimpanan.muat();
        assertTrue(hasil.isEmpty());
        assertTrue(Files.exists(berkas.resolveSibling("data_parkir.csv.rusak")));
    }
}
