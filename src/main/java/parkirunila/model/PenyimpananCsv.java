package parkirunila.model;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Membaca dan menulis catatan parkir ke file CSV.
 * Input sudah divalidasi (tanpa koma), sehingga pemisah koma aman dipakai.
 */
public class PenyimpananCsv {

    /** Baris judul file CSV. */
    public static final String HEADER = "id,plat,jenis,pemilik,lokasi,jam_masuk,status";
    private static final String PEMISAH = ",";
    private static final int JUMLAH_KOLOM = 7;
    private static final String AKHIRAN_RUSAK = ".rusak";

    private final Path path;

    /**
     * Membuat penyimpanan untuk satu file.
     *
     * @param path lokasi file CSV
     */
    public PenyimpananCsv(Path path) {
        this.path = path;
    }

    /**
     * Membuat file CSV berisi header jika belum ada (mode create-new).
     *
     * @return true jika file baru dibuat, false jika sudah ada
     * @throws IOException jika file tidak bisa dibuat
     */
    public boolean siapkanFile() throws IOException {
        buatFolder();
        try {
            Files.writeString(path, HEADER + System.lineSeparator(), StandardOpenOption.CREATE_NEW);
            return true;
        } catch (FileAlreadyExistsException e) {
            return false;
        }
    }

    /**
     * Membaca semua catatan. File yang headernya salah atau isinya rusak
     * dipindahkan menjadi file .rusak, lalu dibuat file baru yang kosong.
     *
     * @return daftar catatan (kosong jika file baru atau rusak)
     * @throws IOException jika file tidak bisa dibaca
     */
    public List<CatatanParkir> muat() throws IOException {
        siapkanFile();
        List<String> baris = Files.readAllLines(path);
        if (baris.isEmpty() || !HEADER.equals(baris.get(0))) {
            return pindahkanFileRusak();
        }
        try {
            return uraikanBaris(baris.subList(1, baris.size()));
        } catch (IllegalArgumentException e) {
            return pindahkanFileRusak();
        }
    }

    /**
     * Menulis ulang seluruh catatan ke file (mode write).
     *
     * @param data catatan yang disimpan
     * @throws IOException jika file tidak bisa ditulis
     */
    public void simpan(List<CatatanParkir> data) throws IOException {
        buatFolder();
        List<String> baris = new ArrayList<>();
        baris.add(HEADER);
        for (CatatanParkir c : data) {
            baris.add(keBaris(c));
        }
        Files.write(path, baris);
    }

    private void buatFolder() throws IOException {
        Files.createDirectories(path.toAbsolutePath().getParent());
    }

    private List<CatatanParkir> pindahkanFileRusak() throws IOException {
        Path cadangan = path.resolveSibling(path.getFileName() + AKHIRAN_RUSAK);
        Files.move(path, cadangan, StandardCopyOption.REPLACE_EXISTING);
        siapkanFile();
        return new ArrayList<>();
    }

    private List<CatatanParkir> uraikanBaris(List<String> baris) {
        List<CatatanParkir> hasil = new ArrayList<>();
        for (String isi : baris) {
            if (!isi.isBlank()) {
                hasil.add(keCatatan(isi));
            }
        }
        return hasil;
    }

    private String keBaris(CatatanParkir c) {
        return String.join(PEMISAH, String.valueOf(c.getId()), c.getPlat(), c.getJenis(),
                c.getPemilik(), c.getLokasi(), c.getJamMasuk(), c.getStatus());
    }

    private CatatanParkir keCatatan(String baris) {
        String[] f = baris.split(PEMISAH, -1);
        if (f.length != JUMLAH_KOLOM) {
            throw new IllegalArgumentException("Jumlah kolom salah.");
        }
        Kendaraan kendaraan = Kendaraan.buat(f[2], f[1]);
        return new CatatanParkir(Integer.parseInt(f[0]), kendaraan, f[3], f[4], f[5], f[6]);
    }
}
