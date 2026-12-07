package parkirunila.controller;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import parkirunila.model.AturanParkirException;
import parkirunila.model.CatatanParkir;
import parkirunila.model.Mobil;
import parkirunila.model.Motor;
import parkirunila.model.ParkirModel;
import parkirunila.model.ValidasiException;

/**
 * Controller: menerima aksi dari View, memanggil Model, lalu memperbarui View.
 * Kesalahan input dan file ditangkap di sini dan ditampilkan sebagai pesan.
 */
public final class ParkirController implements PenanganAksi {

    private static final String JUDUL_PERINGATAN = "Peringatan";
    private static final String JUDUL_GALAT = "Kesalahan File";
    private static final String PESAN_PILIH_DATA = "Pilih satu baris pada tabel terlebih dahulu.";

    private final ParkirModel model;
    private final TampilanParkir tampilan;
    private List<CatatanParkir> tampilanSaatIni = List.of();

    /** Aksi yang boleh melempar IOException. */
    private interface AksiBerisiko {
        void jalankan() throws IOException;
    }

    /** Aksi pada satu baris terpilih, diberi id barisnya. */
    private interface AksiBaris {
        void jalankan(int id) throws IOException;
    }

    /**
     * Menghubungkan model dan tampilan.
     *
     * @param model    model data parkir
     * @param tampilan tampilan yang dikendalikan
     */
    public ParkirController(ParkirModel model, TampilanParkir tampilan) {
        this.model = model;
        this.tampilan = tampilan;
        tampilan.setPenangan(this);
    }

    /** Memuat data dari file lalu menampilkannya. */
    public void mulai() {
        jalankan(() -> {
            model.muat();
            tampilkanSemua();
        });
    }

    @Override
    public void onTambah() {
        jalankan(() -> {
            Optional<DataForm> form = tampilan.mintaDataForm();
            if (form.isPresent()) {
                simpanForm(form.get());
            }
        });
    }

    @Override
    public void onKeluar() {
        jalankan(() -> denganBarisTerpilih(id -> {
            model.keluarkan(id);
            tampilkanSemua();
            tampilan.setInfo("Kendaraan ditandai keluar.");
        }));
    }

    @Override
    public void onHapus() {
        jalankan(() -> denganBarisTerpilih(id -> {
            if (tampilan.konfirmasi("Hapus data ini?")) {
                model.hapus(id);
                tampilkanSemua();
                tampilan.setInfo("Data dihapus.");
            }
        }));
    }

    @Override
    public void onCari() {
        jalankan(() -> {
            List<CatatanParkir> hasil = model.cari(tampilan.getKataKunci(), tampilan.getKolomCari());
            tampilkanData(hasil);
            tampilan.setInfo("Ditemukan " + hasil.size() + " dari " + model.semua().size() + " data.");
        });
    }

    @Override
    public void onReset() {
        jalankan(() -> {
            tampilkanSemua();
            tampilan.setInfo("Pencarian direset.");
        });
    }

    private void simpanForm(DataForm form) throws IOException {
        CatatanParkir baru = model.tambah(form.plat(), form.jenis(), form.pemilik(), form.lokasi());
        tampilkanSemua();
        tampilan.setInfo("Kendaraan " + baru.getPlat() + " dicatat.");
    }

    private void denganBarisTerpilih(AksiBaris aksi) throws IOException {
        Optional<Integer> id = tampilan.getIdTerpilih();
        if (id.isEmpty()) {
            tampilan.tampilkanPesan(JUDUL_PERINGATAN, PESAN_PILIH_DATA, false);
            return;
        }
        aksi.jalankan(id.get());
    }

    private void tampilkanSemua() {
        tampilkanData(model.semua());
    }

    private void tampilkanData(List<CatatanParkir> data) {
        tampilanSaatIni = List.copyOf(data);
        tampilan.tampilkanTabel(tampilanSaatIni);
        tampilan.setRingkasan(model.sisaSlot(Motor.JENIS), model.sisaSlot(Mobil.JENIS), model.jumlahParkir());
    }

    private void jalankan(AksiBerisiko aksi) {
        try {
            aksi.jalankan();
        } catch (ValidasiException | AturanParkirException e) {
            tampilan.tampilkanPesan(JUDUL_PERINGATAN, e.getMessage(), false);
        } catch (IOException e) {
            tampilan.tampilkanPesan(JUDUL_GALAT, "Gagal mengakses file: " + e.getMessage(), true);
        }
    }
}
