package main.java.controller;

import java.time.format.DateTimeFormatter;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import main.java.database.PemeriksaanDAO;
import main.java.database.PostgreSQLConnection;
import main.java.model.Layanan;
import main.java.model.Pasien;
import main.java.model.Pemeriksaan;
import main.java.view.KuitansiView;

// controller utk mengatur halaman riwayat pemeriksaan milik pasien yg lagi login
public class RiwayatPasienController {

    // menghubungkan komponen yg ada di file FXML dengan controllernya
    @FXML private TableView<Pemeriksaan> table;
    @FXML private TableColumn<Pemeriksaan, String> kuitansiColumn;
    @FXML private TableColumn<Pemeriksaan, String> serviceColumn;
    @FXML private TableColumn<Pemeriksaan, String> dateColumn;
    @FXML private TableColumn<Pemeriksaan, String> paidColumn;

    // objek utk mengambil data pemeriksaan dari database
    private final PemeriksaanDAO dao = new PemeriksaanDAO();

    @FXML
    public void initialize() {
        // mengatur data yg ditampilkan di setiap kolom tabel
        kuitansiColumn.setCellValueFactory(c ->
            new SimpleStringProperty(c.getValue().getNoKuitansi()));

        serviceColumn.setCellValueFactory(c ->
            new SimpleStringProperty(
                c.getValue().getLayanan().getJenisPemeriksaan()));

        // tanggal ditampilkan dgn format dd MMM yyyy HH:mm
        dateColumn.setCellValueFactory(c ->
            new SimpleStringProperty(
                c.getValue().getTglWaktu().format(
                    DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm"))));

        // biaya yg dibayar ditampilkan dgn awalan "Rp"
        paidColumn.setCellValueFactory(c ->
            new SimpleStringProperty(
                "Rp " + Layanan.rupiah(c.getValue().getBiayaDibayar())));

        table.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }

    // dipanggil dari dashboard pasien utk mengisi tabel dgn riwayat pemeriksaan milik pasien tsb
    public void setPasien(Pasien pasien) {
        try {
            // hanya mengambil pemeriksaan milik pasien yg login (berdasarkan ID pasien)
            table.setItems(
                FXCollections.observableArrayList(
                    dao.getPemeriksaanPasien(pasien.getId())
                )
            );
        } catch (Exception e) {
            showError(
                PostgreSQLConnection.getFriendlyMessage(e));
        }
    }

    // membuka jendela kuitansi dari transaksi yg dipilih di tabel
    @FXML
    private void showKuitansi() {
        Pemeriksaan selected = table.getSelectionModel().getSelectedItem();
        // memeriksa apakah pengguna sudah memilih transaksi
        if (selected == null) {
            showError("Pilih transaksi terlebih dahulu.");
            return;
        }
        KuitansiView.show(selected, table.getScene() == null ? null : table.getScene().getWindow());
    }

    // menampilkan pesan peringatan ke pengguna
    private void showError(String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, message);
        a.setHeaderText(null);
        a.showAndWait();
    }
}