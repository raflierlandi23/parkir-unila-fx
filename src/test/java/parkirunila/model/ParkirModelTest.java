package parkirunila.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Menguji logika bisnis ParkirModel. */
class ParkirModelTest {

    private static final Clock JAM_TETAP =
            Clock.fixed(Instant.parse("2026-12-07T01:00:00Z"), ZoneId.of("Asia/Jakarta"));

    private Path folder;
    private Path berkas;
    private ParkirModel model;

    @BeforeEach
    void siapkan() throws IOException {
        folder = Files.createTempDirectory("parkir-model");
        berkas = folder.resolve("data_parkir.csv");
        model = buatModel();
        model.muat();
        model.tambah("BE 4521 AB", "Motor", "Andi Pratama", "FMIPA");
        model.tambah("BE 1188 CD", "Mobil", "Siti Rahma", "Rektorat");
        model.tambah("BE 7734 EF", "Motor", "Budi Santoso", "Perpustakaan");
    }

    @AfterEach
    void bersihkan() throws IOException {
        try (var isi = Files.walk(folder)) {
            isi.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
        }
    }

    private ParkirModel buatModel() {
        return new ParkirModel(new PenyimpananCsv(berkas), JAM_TETAP);
    }

    @Test
    void tambahMenaikkanIdDanMencatatJamMasuk() throws IOException {
        CatatanParkir baru = model.tambah("BE 9999 ZZ", "Mobil", "Dewi Lestari", "FEB");
        assertEquals(4, baru.getId());
        assertEquals("2026-12-07 08:00", baru.getJamMasuk());
        assertEquals(CatatanParkir.STATUS_PARKIR, baru.getStatus());
    }

    @Test
    void dataTersimpanDanBisaDimuatModelBaru() throws IOException {
        ParkirModel lain = buatModel();
        lain.muat();
        assertEquals(3, lain.semua().size());
    }

    @Test
    void platYangMasihParkirTidakBolehDobel() {
        assertThrows(AturanParkirException.class,
                () -> model.tambah("be 4521 ab", "Motor", "Orang Lain", "FT"));
    }

    @Test
    void platBolehMasukLagiSetelahKeluar() throws IOException {
        model.keluarkan(1);
        CatatanParkir baru = model.tambah("BE 4521 AB", "Motor", "Andi Pratama", "FMIPA");
        assertTrue(baru.isParkir());
    }

    @Test
    void inputSalahMelemparIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> model.tambah("BE 4572", "Motor", "Andi", "FT"));
        assertThrows(IllegalArgumentException.class, () -> model.tambah("BE 1 A", "Motor", "Andi1", "FT"));
        assertThrows(IllegalArgumentException.class, () -> model.tambah("BE 1 A", "Truk", "Andi", "FT"));
        assertThrows(IllegalArgumentException.class, () -> model.tambah("BE 1 A", "Motor", "Andi", "Kantin"));
    }

    @Test
    void slotMobilPenuhMelemparIllegalStateException() throws IOException {
        for (int i = 2; i <= Mobil.KAPASITAS; i++) {
            model.tambah("BE " + i + " AB", "Mobil", "Pemilik Mobil", "FT");
        }
        assertEquals(0, model.sisaSlot("Mobil"));
        assertThrows(IllegalStateException.class,
                () -> model.tambah("BE 5000 ZZ", "Mobil", "Pemilik Baru", "FT"));
    }

    @Test
    void sisaSlotDanJumlahParkirBerubahSaatKeluar() throws IOException {
        assertEquals(Motor.KAPASITAS - 2, model.sisaSlot("Motor"));
        assertEquals(3, model.jumlahParkir());
        model.keluarkan(1);
        assertEquals(Motor.KAPASITAS - 1, model.sisaSlot("Motor"));
        assertEquals(2, model.jumlahParkir());
    }

    @Test
    void keluarkanDuaKaliGagalDanIdTidakAdaDitolak() throws IOException {
        model.keluarkan(2);
        assertThrows(IllegalStateException.class, () -> model.keluarkan(2));
        assertThrows(IllegalArgumentException.class, () -> model.keluarkan(99));
    }

    @Test
    void hapusMenguranginDataDanIdTidakAdaDitolak() throws IOException {
        model.hapus(1);
        assertEquals(2, model.semua().size());
        assertThrows(IllegalArgumentException.class, () -> model.hapus(1));
    }

    @Test
    void cariPerKolomDanSemuaKolom() {
        assertEquals(1, model.cari("fmipa", ParkirModel.SEMUA_KOLOM).size());
        assertEquals(1, model.cari("siti", "Pemilik").size());
        assertEquals(0, model.cari("siti", "Lokasi").size());
        assertThrows(IllegalArgumentException.class, () -> model.cari("a", "Warna"));
    }

    @Test
    void overloadingCariMemakaiSemuaKolom() {
        assertEquals(1, model.cari("fmipa").size());
        assertEquals(0, model.cari("tidak ada").size());
    }

}
