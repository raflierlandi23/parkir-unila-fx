package parkirunila.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import parkirunila.model.CatatanParkir;
import parkirunila.model.ParkirModel;
import parkirunila.model.PenyimpananCsv;

/** Menguji controller memakai tampilan palsu (tanpa JavaFX). */
class ParkirControllerTest {

    /** Tampilan palsu yang merekam apa yang diminta controller. */
    private static class TampilanPalsu implements TampilanParkir {
        List<CatatanParkir> tabel = new ArrayList<>();
        String info = "";
        String pesan = "";
        boolean pesanGalat;
        boolean setuju = true;
        Optional<DataForm> form = Optional.empty();
        Optional<Integer> idTerpilih = Optional.empty();
        String kataKunci = "";
        String kolomCari = ParkirModel.SEMUA_KOLOM;
        int sisaMotor;
        int sisaMobil;
        int parkir;

        @Override public void setPenangan(PenanganAksi penangan) { }
        @Override public void tampilkanTabel(List<CatatanParkir> data) { tabel = new ArrayList<>(data); }
        @Override public void setRingkasan(int motor, int mobil, int sedangParkir) {
            sisaMotor = motor;
            sisaMobil = mobil;
            parkir = sedangParkir;
        }
        @Override public void setInfo(String teks) { info = teks; }
        @Override public void tampilkanPesan(String judul, String isi, boolean galat) {
            pesan = isi;
            pesanGalat = galat;
        }
        @Override public boolean konfirmasi(String pertanyaan) { return setuju; }
        @Override public Optional<DataForm> mintaDataForm() { return form; }
        @Override public String getKataKunci() { return kataKunci; }
        @Override public String getKolomCari() { return kolomCari; }
        @Override public Optional<Integer> getIdTerpilih() { return idTerpilih; }
    }

    private Path folder;
    private TampilanPalsu tampilan;
    private ParkirController controller;

    @BeforeEach
    void siapkan() throws IOException {
        folder = Files.createTempDirectory("parkir-ctrl");
        ParkirModel model = new ParkirModel(
                new PenyimpananCsv(folder.resolve("data_parkir.csv")), Clock.systemDefaultZone());
        tampilan = new TampilanPalsu();
        controller = new ParkirController(model, tampilan);
        controller.mulai();
    }

    @AfterEach
    void bersihkan() throws IOException {
        try (var isi = Files.walk(folder)) {
            isi.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
        }
    }

    private void tambahContoh(String plat, String nama) {
        tampilan.form = Optional.of(new DataForm(plat, "Motor", nama, "FMIPA"));
        controller.onTambah();
    }

    @Test
    void mulaiMenampilkanTabelKosongDanSlotPenuh() {
        assertTrue(tampilan.tabel.isEmpty());
        assertEquals(100, tampilan.sisaMotor);
        assertEquals(30, tampilan.sisaMobil);
        assertEquals(0, tampilan.parkir);
    }

    @Test
    void tambahValidMenampilkanDataDanInfo() {
        tambahContoh("BE 4521 AB", "Andi Pratama");
        assertEquals(1, tampilan.tabel.size());
        assertEquals(99, tampilan.sisaMotor);
        assertTrue(tampilan.info.contains("BE 4521 AB"));
        assertEquals("", tampilan.pesan);
    }

    @Test
    void tambahInputSalahMenampilkanPeringatanBukanCrash() {
        tambahContoh("BE 4572", "Andi Pratama");
        assertTrue(tampilan.tabel.isEmpty());
        assertTrue(tampilan.pesan.contains("Format plat"));
        assertFalse(tampilan.pesanGalat);
    }

    @Test
    void tambahDibatalkanTidakMengubahApaPun() {
        tampilan.form = Optional.empty();
        controller.onTambah();
        assertTrue(tampilan.tabel.isEmpty());
        assertEquals("", tampilan.pesan);
    }

    @Test
    void keluarTanpaBarisTerpilihMenampilkanPeringatan() {
        controller.onKeluar();
        assertTrue(tampilan.pesan.contains("Pilih"));
    }

    @Test
    void keluarMengubahStatusDanMenambahSisaSlot() {
        tambahContoh("BE 4521 AB", "Andi Pratama");
        tampilan.idTerpilih = Optional.of(1);
        controller.onKeluar();
        assertEquals("Keluar", tampilan.tabel.get(0).getStatus());
        assertEquals(100, tampilan.sisaMotor);
    }

    @Test
    void hapusButuhKonfirmasi() {
        tambahContoh("BE 4521 AB", "Andi Pratama");
        tampilan.idTerpilih = Optional.of(1);
        tampilan.setuju = false;
        controller.onHapus();
        assertEquals(1, tampilan.tabel.size());
        tampilan.setuju = true;
        controller.onHapus();
        assertTrue(tampilan.tabel.isEmpty());
    }

    @Test
    void cariMenyaringTabelDanResetMengembalikan() {
        tambahContoh("BE 4521 AB", "Andi Pratama");
        tambahContoh("BE 1188 CD", "Siti Rahma");
        tampilan.kataKunci = "siti";
        controller.onCari();
        assertEquals(1, tampilan.tabel.size());
        assertTrue(tampilan.info.contains("1 dari 2"));
        controller.onReset();
        assertEquals(2, tampilan.tabel.size());
    }

}
