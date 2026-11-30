package main.java.controller;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import main.java.model.CustomerService;

// controller utk mengatur dashboard CS
public class DashboardController {

    // menghubungkan komponen yg ada di file FXML dengan controllernya
    @FXML private StackPane contentPane;
    @FXML private Label loggedUser;
    @FXML private Button pasienButton;
    @FXML private Button pemeriksaanButton;
    @FXML private Button transaksiButton;
    @FXML private Label sidebarRole;

    // menyimpan data CS yg sedang login
    private CustomerService loggedCS;

    // mengatur informasi pengguna dan tampilan awal dashboard setelah login
    public void initializeCS(CustomerService cs) {
        loggedCS = cs;
        // menampilkan nama CS yg login dan perannya di sidebar
        loggedUser.setText("Halo, " + cs.getNama());
        sidebarRole.setText("CUSTOMER SERVICE");
        // halaman pertama yg tampil setelah login adalah data pasien
        showPasien();
    }

    // menampilkan halaman data pasien dan menandai tombol yg dipilih
    @FXML
    private void showPasien() {
        loadPage("/main/resources/pasien_table.fxml");
        markSelected(pasienButton);
    }

    // menampilkan halaman data pemeriksaan dan menandai tombol yg dipilih
    @FXML
    private void showPemeriksaan() {
        loadPage("/main/resources/pemeriksaan_table.fxml");
        markSelected(pemeriksaanButton);
    }

    // menampilkan halaman riwayat transaksi dan menandai tombol yg dipilih
    @FXML
    private void showTransaksi() {
        loadPage("/main/resources/riwayat_transaksi.fxml");
        markSelected(transaksiButton);
    }

    // mengembalikan pengguna ke halaman login saat tombol log-out ditekan
    @FXML
    private void handleLogout() {
        try {
            // memuat ulang halaman login
            Parent root = FXMLLoader.load(
                getClass().getResource(
                    "/main/resources/login_form.fxml"
                )
            );

            // mengambil jendela dashboard yg lagi digunakan
            Stage stage = (Stage) contentPane.getScene().getWindow();

            // mengatur ulang judul dan tampilan jendela ke halaman login
            stage.setTitle("Embrinelle Clinic");
            stage.setScene(
                new Scene(root, 900, 740)
            );

        } catch (IOException e) {
            // menampilkan pesan error kalau halaman login gagal dibuka
            showError(
                "Logout Error",
                "Gagal kembali ke halaman login."
            );
        }
    }

    // memuat halaman FXML sesuai menu yg dipilih ke dalam contentPane
    private void loadPage(String resource) {
        try {
            // menyiapkan loader utk memuat file FXML halaman yg dipilih
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource(resource)
            );

            // memuat isi halaman dari file FXML
            Node page = loader.load();

            // mengirimkan data CS yg lagi login ke halaman pemeriksaan
            if (resource.endsWith("pemeriksaan_table.fxml")) {
                ((PemeriksaanTableController)
                    loader.getController()).setCurrentCS(loggedCS);
            } else if (resource.endsWith("riwayat_transaksi.fxml")) {
                ((RiwayatTransaksiController)
                    loader.getController()).setCurrentCS(loggedCS);
            }

            // membungkus halaman dgn ScrollPane agar bisa di-scroll
            ScrollPane scrollPane = new ScrollPane(page);

            scrollPane.setFitToWidth(true);
            scrollPane.setFitToHeight(false);
            scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
            );
            scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
            );
            scrollPane.setPannable(true);
            scrollPane.getStyleClass().add("page-scroll");

            // menampilkan halaman yg sudah dimuat di dashboard
            contentPane.getChildren().setAll(scrollPane);

        } catch (IOException e) {
            e.printStackTrace();

            // menampilkan pesan jika halamannya gagal dimuat
            showError(
                "Page Error",
                "Halaman tidak dapat dimuat: " + resource
            );
        }
    }

    // mengatur tampilan tombol menu agar tombol yg dipilih punya tanda khusus
    private void markSelected(Button selected) {

        // menghapus tanda pilihan dari semua tombol menu
        for (Button button : new Button[]{
            pasienButton,
            pemeriksaanButton,
            transaksiButton
        }) {
            button.getStyleClass().remove(
                "nav-button-selected"
            );
        }

        // memberikan tanda pada tombol menu yg sedang dipilih
        if (selected != null) {
            selected.getStyleClass().add(
                "nav-button-selected"
            );
        }
    }

    // menampilkan pesan error ke pengguna
    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
