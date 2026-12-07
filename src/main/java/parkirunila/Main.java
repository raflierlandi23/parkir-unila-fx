package parkirunila;

import javafx.application.Application;

/** Pintu masuk program. Dipisah dari {@link ParkirApp} agar bisa dijalankan dari classpath. */
public class Main {

    private Main() {
    }

    /**
     * Menjalankan aplikasi JavaFX.
     *
     * @param args argumen baris perintah (tidak dipakai)
     */
    public static void main(String[] args) {
        Application.launch(ParkirApp.class, args);
    }
}
