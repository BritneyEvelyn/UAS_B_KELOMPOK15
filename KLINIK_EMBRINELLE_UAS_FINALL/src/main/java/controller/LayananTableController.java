package main.java.controller;

import java.sql.SQLException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import main.java.database.*;
import main.java.model.*;

// controller utk mengatur tampilan tabel layanan pemeriksaan
public class LayananTableController {

    // menghubungkan komponen yg ada di file FXML dengan controllernya
    @FXML private TableView<Layanan> layananTable;
    @FXML private TableColumn<Layanan, String> jenisColumn;
    @FXML private TableColumn<Layanan, String> hargaColumn;

    // objek utk mengambil data layanan dari database
    private final LayananDAO layananDAO = new LayananDAO();

    @FXML
    public void initialize() {
        // mengatur data yg ditampilkan di setiap kolom tabel
        jenisColumn.setCellValueFactory(new PropertyValueFactory<>("jenisPemeriksaan"));
        // harga ditampilkan dgn awalan "Rp" dan format angka rupiah
        hargaColumn.setCellValueFactory(cell ->
                new SimpleStringProperty("Rp " + Layanan.rupiah(cell.getValue().getHarga())));
        // mengatur lebar kolom agar menyesuaikan ukuran tabel
        layananTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        // mengisi tabel dgn data layanan saat halaman dibuka
        refreshTable();
    }

    // mengambil ulang data layanan dari database dan menampilkannya pada tabel
    private void refreshTable() {
        try {
            // memasukkan semua data layanan dari database ke tabel
            layananTable.setItems(FXCollections.observableArrayList(layananDAO.getAllLayanan()));
        } catch (SQLException e) {
            // menampilkan pesan error jika ada masalah saat mengambil data
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database Error");
            alert.setHeaderText(null);
            alert.setContentText(PostgreSQLConnection.getFriendlyMessage(e));
            alert.showAndWait();
        }
    }
}
