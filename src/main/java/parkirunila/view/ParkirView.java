package parkirunila.view;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import parkirunila.controller.DataForm;
import parkirunila.controller.PenanganAksi;
import parkirunila.controller.TampilanParkir;
import parkirunila.model.CatatanParkir;
import parkirunila.model.ParkirModel;

/**
 * View: tampilan JavaFX tanpa logika bisnis. Semua aksi diteruskan ke
 * {@link PenanganAksi}; semua data datang dari controller.
 */
public class ParkirView extends BorderPane implements TampilanParkir {

    private static final double JARAK = 10;
    private static final double LEBAR_TOMBOL = 90;
    private static final String GAYA_KARTU = "-fx-padding: 12; -fx-background-radius: 6; -fx-background-color: ";
    private static final String GAYA_BARIS_KELUAR = "-fx-opacity: 0.55;";

    private final Map<String, Function<CatatanParkir, String>> kolom;
    private final List<String> daftarJenis;
    private final List<String> daftarLokasi;
    private final TableView<CatatanParkir> tabel = new TableView<>();
    private final Label kartuMotor = new Label();
    private final Label kartuMobil = new Label();
    private final Label kartuParkir = new Label();
    private final Label info = new Label("Siap.");
    private final TextField kataKunci = new TextField();
    private final ComboBox<String> kolomCari = new ComboBox<>();
    private PenanganAksi penangan;

    /**
     * Membuat tampilan utama.
     *
     * @param kolom        peta nama kolom ke fungsi pengambil teks
     * @param daftarJenis  pilihan jenis kendaraan pada form
     * @param daftarLokasi pilihan lokasi pada form
     */
    public ParkirView(Map<String, Function<CatatanParkir, String>> kolom,
                      List<String> daftarJenis, List<String> daftarLokasi) {
        this.kolom = kolom;
        this.daftarJenis = daftarJenis;
        this.daftarLokasi = daftarLokasi;
        isiPilihan();
        buatKolomTabel();
        setTop(new VBox(buatMenu(), buatKartu()));
        setCenter(buatTengah());
        setBottom(buatBawah());
    }

    private void isiPilihan() {
        kolomCari.getItems().add(ParkirModel.SEMUA_KOLOM);
        kolomCari.getItems().addAll(kolom.keySet());
        kolomCari.getSelectionModel().selectFirst();
    }

    private void buatKolomTabel() {
        for (Map.Entry<String, Function<CatatanParkir, String>> k : kolom.entrySet()) {
            TableColumn<CatatanParkir, String> kol = new TableColumn<>(k.getKey());
            kol.setCellValueFactory(sel -> new SimpleStringProperty(k.getValue().apply(sel.getValue())));
            tabel.getColumns().add(kol);
        }
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabel.setRowFactory(t -> new TableRow<CatatanParkir>() {
            @Override
            protected void updateItem(CatatanParkir item, boolean kosong) {
                super.updateItem(item, kosong);
                setStyle(!kosong && item != null && !item.isParkir() ? GAYA_BARIS_KELUAR : "");
            }
        });
    }

    private MenuBar buatMenu() {
        MenuItem keluarApp = new MenuItem("Keluar");
        keluarApp.setOnAction(e -> Platform.exit());
        MenuItem tentang = new MenuItem("Tentang");
        tentang.setOnAction(e -> tampilkanPesan("Tentang",
                "Sistem Manajemen Parkir Kampus UNILA\nSmart Mobility, parkir gratis.", false));
        return new MenuBar(new Menu("File", null, keluarApp), new Menu("Bantuan", null, tentang));
    }

    private HBox buatKartu() {
        HBox kartu = new HBox(JARAK, bungkusKartu(kartuMotor, "#3b5bdb"),
                bungkusKartu(kartuMobil, "#f08c00"), bungkusKartu(kartuParkir, "#2f9e44"));
        kartu.setPadding(new Insets(JARAK));
        return kartu;
    }

    private VBox bungkusKartu(Label isi, String warna) {
        isi.setStyle("-fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold;");
        VBox kotak = new VBox(isi);
        kotak.setStyle(GAYA_KARTU + warna + ";");
        HBox.setHgrow(kotak, Priority.ALWAYS);
        kotak.setMaxWidth(Double.MAX_VALUE);
        return kotak;
    }

    private VBox buatTengah() {
        Button cari = new Button("Cari");
        cari.setOnAction(e -> penangan.onCari());
        Button reset = new Button("Reset");
        reset.setOnAction(e -> {
            kataKunci.clear();
            penangan.onReset();
        });
        HBox barisCari = new HBox(JARAK, new Label("Pencarian (Linear Search):"), kataKunci, kolomCari, cari, reset);
        barisCari.setAlignment(Pos.CENTER_LEFT);
        VBox.setVgrow(tabel, Priority.ALWAYS);
        VBox tengah = new VBox(JARAK, barisCari, tabel);
        tengah.setPadding(new Insets(JARAK));
        return tengah;
    }

    private HBox buatBawah() {
        Button tambah = buatTombol("+ Tambah", () -> penangan.onTambah());
        Button keluar = buatTombol("Keluar", () -> penangan.onKeluar());
        Button hapus = buatTombol("Hapus", () -> penangan.onHapus());
        HBox bawah = new HBox(JARAK, tambah, keluar, hapus, info);
        bawah.setAlignment(Pos.CENTER_LEFT);
        bawah.setPadding(new Insets(JARAK));
        return bawah;
    }

    private Button buatTombol(String teks, Runnable aksi) {
        Button tombol = new Button(teks);
        tombol.setMinWidth(LEBAR_TOMBOL);
        tombol.setOnAction(e -> aksi.run());
        return tombol;
    }

    @Override
    public void setPenangan(PenanganAksi penangan) {
        this.penangan = penangan;
    }

    @Override
    public void tampilkanTabel(List<CatatanParkir> data) {
        tabel.getItems().setAll(data);
    }

    @Override
    public void setRingkasan(int sisaMotor, int sisaMobil, int sedangParkir) {
        kartuMotor.setText("Sisa slot motor: " + sisaMotor);
        kartuMobil.setText("Sisa slot mobil: " + sisaMobil);
        kartuParkir.setText("Sedang parkir: " + sedangParkir);
    }

    @Override
    public void setInfo(String teks) {
        info.setText(teks);
    }

    @Override
    public void tampilkanPesan(String judul, String isi, boolean galat) {
        Alert alert = new Alert(galat ? Alert.AlertType.ERROR : Alert.AlertType.WARNING, isi, ButtonType.OK);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    @Override
    public boolean konfirmasi(String pertanyaan) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, pertanyaan, ButtonType.OK, ButtonType.CANCEL);
        alert.setHeaderText(null);
        Optional<ButtonType> jawaban = alert.showAndWait();
        return jawaban.isPresent() && jawaban.get() == ButtonType.OK;
    }

    @Override
    public Optional<DataForm> mintaDataForm() {
        Dialog<DataForm> dialog = new Dialog<>();
        dialog.setTitle("Catat Kendaraan Masuk");
        ButtonType simpan = new ButtonType("Simpan", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(simpan, ButtonType.CANCEL);
        TextField plat = new TextField();
        plat.setPromptText("BE 1234 AB");
        TextField pemilik = new TextField();
        ComboBox<String> jenis = new ComboBox<>();
        jenis.getItems().addAll(daftarJenis);
        jenis.getSelectionModel().selectFirst();
        ComboBox<String> lokasi = new ComboBox<>();
        lokasi.getItems().addAll(daftarLokasi);
        lokasi.getSelectionModel().selectFirst();
        dialog.getDialogPane().setContent(buatGridForm(plat, jenis, pemilik, lokasi));
        dialog.setResultConverter(tombol -> tombol == simpan
                ? new DataForm(plat.getText(), jenis.getValue(), pemilik.getText(), lokasi.getValue())
                : null);
        return dialog.showAndWait();
    }

    private GridPane buatGridForm(TextField plat, ComboBox<String> jenis, TextField pemilik,
                                  ComboBox<String> lokasi) {
        GridPane grid = new GridPane();
        grid.setHgap(JARAK);
        grid.setVgap(JARAK);
        grid.setPadding(new Insets(JARAK));
        grid.addRow(0, new Label("Plat Nomor"), plat);
        grid.addRow(1, new Label("Jenis"), jenis);
        grid.addRow(2, new Label("Nama Pemilik"), pemilik);
        grid.addRow(3, new Label("Lokasi"), lokasi);
        return grid;
    }

    @Override
    public String getKataKunci() {
        return kataKunci.getText();
    }

    @Override
    public String getKolomCari() {
        return kolomCari.getValue();
    }

    @Override
    public Optional<Integer> getIdTerpilih() {
        CatatanParkir dipilih = tabel.getSelectionModel().getSelectedItem();
        return dipilih == null ? Optional.empty() : Optional.of(dipilih.getId());
    }
}
