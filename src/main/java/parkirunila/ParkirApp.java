package parkirunila;

import java.nio.file.Path;
import java.time.Clock;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import parkirunila.controller.ParkirController;
import parkirunila.model.ParkirModel;
import parkirunila.model.PenyimpananCsv;
import parkirunila.model.ValidasiParkir;
import parkirunila.view.ParkirView;

/** Aplikasi JavaFX: merakit Model, View, dan Controller. */
public class ParkirApp extends Application {

    private static final String JUDUL = "Sistem Manajemen Parkir Kampus UNILA";
    private static final double LEBAR = 1050;
    private static final double TINGGI = 720;

    @Override
    public void start(Stage panggung) {
        PenyimpananCsv penyimpanan = new PenyimpananCsv(Path.of("data", "data_parkir.csv"));
        ParkirModel model = new ParkirModel(penyimpanan, Clock.systemDefaultZone());
        ParkirView view = new ParkirView(ParkirModel.kolomTeks(),
                ValidasiParkir.DAFTAR_JENIS, ValidasiParkir.DAFTAR_LOKASI);
        new ParkirController(model, view).mulai();
        panggung.setTitle(JUDUL);
        panggung.setScene(new Scene(view, LEBAR, TINGGI));
        panggung.show();
    }
}
