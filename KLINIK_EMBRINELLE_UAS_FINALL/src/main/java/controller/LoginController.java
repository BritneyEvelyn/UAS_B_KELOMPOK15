package main.java.controller;

import java.io.IOException;
import java.sql.SQLException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import main.java.database.PersonDAO;
import main.java.database.PostgreSQLConnection;
import main.java.model.CustomerService;
import main.java.model.Pasien;

// controller utk mengatur pilihan jenis login, dan proses login Customer Service dan Pasien
public class LoginController {
    // menghubungkan komponen yg ada di file FXML dengan controllernya
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField noPasienField;
    @FXML private Label messageLabel;

    // objek untuk mencari dan mengambil data pengguna dari database
    private final PersonDAO personDAO = new PersonDAO();

    // membuka halaman login CS saat tombol "Customer Service" ditekan di halaman pilihan
    @FXML private void pilihLoginCS(ActionEvent event) {
        bukaHalaman(event, "/main/resources/login_cs.fxml");
    }

    // membuka halaman login Pasien saat tombol "Pasien" ditekan di halaman pilihan
    @FXML private void pilihLoginPasien(ActionEvent event) {
        bukaHalaman(event, "/main/resources/login_pasien.fxml");
    }

    // kembali ke halaman pilihan jenis login (CS atau Pasien)
    @FXML private void kembaliKePilihan(ActionEvent event) {
        bukaHalaman(event, "/main/resources/login_form.fxml");
    }

    // mengganti isi jendela yg lagi tampil dengan halaman login yg dipilih
    private void bukaHalaman(ActionEvent event, String resource) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(resource));
            Scene scene = ((Node) event.getSource()).getScene();
            scene.setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // proses login CS menggunakan username dan password
    @FXML private void handleLoginCS() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        // memeriksa apakah username dan password sudah diisi
        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Username dan password wajib diisi.");
            return;
        }
        try {
            // mencari akun CS di database sesuai username dan password yg diinput
            CustomerService cs = personDAO.findCS(username, password);
            
            // memeriksa kecocokan akun dan status aktif CS
            if (cs == null) {
                messageLabel.setText("Username atau password salah.");
                return;
            }
            if (!"Aktif".equalsIgnoreCase(String.valueOf(cs.getStatus()).trim())) {
                messageLabel.setText("Akun CS ini sedang tidak aktif.");
                return;
            }
            openCSDashboard(cs);
        } catch (SQLException e) {
            // menampilkan pesan error kalau database bermasalah
            messageLabel.setText(PostgreSQLConnection.getFriendlyMessage(e));
        }
    }

    // proses login Pasien memakai nomor pasien
    @FXML private void handleLoginPasien() {
        String nomor = noPasienField.getText().trim();
        // memeriksa apakah nomor pasien sudah diisi
        if (nomor.isEmpty()) {
            messageLabel.setText("Nomor Pasien wajib diisi.");
            return;
        }
        try {
            // mencari pasien di database berdasarkan nomor pasien
            Pasien pasien = personDAO.findPasienByNoPasien(nomor);
            // memeriksa apakah nomor pasien ditemukan di database
            if (pasien == null) {
                messageLabel.setText("Nomor Pasien tidak ditemukan.");
                return;
            }
            openPasienDashboard(pasien);
        } catch (SQLException e) {
            messageLabel.setText(PostgreSQLConnection.getFriendlyMessage(e));
        }
    }
    
    // membuka dashboard CS setelah login berhasil
    private void openCSDashboard(CustomerService cs) {
        try {
            // memuat tampilan dashboard CS dari file FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main/resources/main_window.fxml"));
            Parent root = loader.load();
            // mengirimkan data CS yg berhasil login ke dashboard
            DashboardController controller = loader.getController();
            controller.initializeCS(cs);
            setStage(root, "Embrinelle Clinic - Customer Service");
        } catch (IOException e) {
            e.printStackTrace();
            messageLabel.setText("Halaman utama CS gagal dibuka.");
        }
    }

    // membuka dashboard Pasien setelah nomor pasien-nya berhasil ditemukan
    private void openPasienDashboard(Pasien pasien) {
        try {
            // memuat tampilan dashboard pasien dari file FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main/resources/patient_window.fxml"));
            Parent root = loader.load();
            // mengirimkan data Pasien ke dashboard pasien
            PatientDashboardController controller = loader.getController();
            controller.initialize(pasien);
            setStage(root, "Embrinelle Clinic - Pasien");
        } catch (IOException e) {
            e.printStackTrace();
            messageLabel.setText("Halaman pasien gagal dibuka.");
        }
    }

    // mengatur judul dan tampilan layar setelah berhasil login
    private void setStage(Parent root, String title) {
        // mengambil jendela yg lagi tampil, lalu isinya diganti dgn halaman baru
        Stage stage = (Stage) messageLabel.getScene().getWindow();
        stage.setTitle(title);
        stage.setScene(new Scene(root, 900, 740));
    }
}
