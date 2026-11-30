package main.java.controller;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import main.java.model.Pasien;

// controller utk mengatur halaman dashboard pasien
public class PatientDashboardController {
    // menghubungkan komponen yg ada di file FXML dengan controllernya
    @FXML private StackPane contentPane;
    @FXML private Label loggedUser;

    // menyimpan data pasien yg sedang login
    private Pasien pasien;

    // mengatur informasi pasien dan menampilkan halaman riwayat saat dashboard-nya dibuka
    public void initialize(Pasien pasien) {
        this.pasien = pasien;
        loggedUser.setText("Pasien: " + pasien.getNama() + " (" + pasien.getNoPasien() + ")");
        showRiwayat();
    }

    // menampilkan halaman riwayat pasien di dashboard
    @FXML private void showRiwayat() {
        try {
            // memuat halaman riwayat pasien dari file FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main/resources/riwayat_pasien.fxml"));
            Parent page = loader.load();
            // mengirim data pasien yg login ke halaman riwayat, supaya yg tampil hanya riwayat miliknya
            ((RiwayatPasienController) loader.getController()).setPasien(pasien);
            // menampilkan halaman riwayat di dashboard
            contentPane.getChildren().setAll(page);
        } catch (IOException e) { e.printStackTrace(); }
    }

    // mengakhiri sesi pasien dan kembali ke halaman login (log-out)
    @FXML private void logout() {
        try {
            // memuat halaman login
            Parent root = FXMLLoader.load(getClass().getResource("/main/resources/login_form.fxml"));
            Stage stage = (Stage) contentPane.getScene().getWindow();
            // mengganti tampilan ke halaman login dan mengatur ulang judul jendela
            stage.setScene(new Scene(root, 900, 740));
            stage.setTitle("Embrinelle Clinic");
        } catch (IOException e) { e.printStackTrace(); }
    }
}
