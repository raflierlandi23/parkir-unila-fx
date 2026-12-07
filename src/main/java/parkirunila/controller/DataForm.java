package parkirunila.controller;

/**
 * Isi form tambah kendaraan, apa adanya dari pengguna (belum divalidasi).
 *
 * @param plat    plat nomor
 * @param jenis   jenis kendaraan
 * @param pemilik nama pemilik
 * @param lokasi  lokasi parkir
 */
public record DataForm(String plat, String jenis, String pemilik, String lokasi) {
}
