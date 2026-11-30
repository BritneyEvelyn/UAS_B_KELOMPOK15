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
import main.java.model.CustomerService;
import main.java.model.Layanan;
import main.java.model.Pemeriksaan;
import main.java.view.KuitansiView;

// controller utk mengatur halaman riwayat transaksi (menampilkan kuitansi dari transaksi yg dipilih)
public class RiwayatTransaksiController {

    // menghubungkan komponen yg ada di file FXML dengan controllernya
    @FXML private TableView<Pemeriksaan> table;

    @FXML private TableColumn<Pemeriksaan, String> noColumn;
    @FXML private TableColumn<Pemeriksaan, String> pasienColumn;
    @FXML private TableColumn<Pemeriksaan, String> serviceColumn;
    @FXML private TableColumn<Pemeriksaan, String> paidColumn;
    @FXML private TableColumn<Pemeriksaan, String> dateColumn;

    // objek utk mengambil data dari database dan format tanggal
    private final PemeriksaanDAO dao = new PemeriksaanDAO();
    private CustomerService currentCS;

    private static final DateTimeFormatter FORMAT_TANGGAL =
        DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    @FXML
    public void initialize() {

        // mengatur data yg ditampilkan di setiap kolom tabel
        noColumn.setCellValueFactory(c ->
            new SimpleStringProperty(
                c.getValue().getNoKuitansi()));

        pasienColumn.setCellValueFactory(c ->
            new SimpleStringProperty(
                c.getValue().getPasien().getNama()));

        serviceColumn.setCellValueFactory(c ->
            new SimpleStringProperty(
                c.getValue().getLayanan().getJenisPemeriksaan()));

        paidColumn.setCellValueFactory(c ->
            new SimpleStringProperty(
                "Rp " + Layanan.rupiah(
                    c.getValue().getBiayaDibayar())));

        dateColumn.setCellValueFactory(c ->
            new SimpleStringProperty(
                c.getValue().getTglWaktu().format(FORMAT_TANGGAL)));

        table.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        // mengambil data transaksi dari database saat halaman dibuka
        refresh();
    }

    // Dipanggil DashboardController dengan akun CS yang sedang login.
    public void setCurrentCS(CustomerService cs) {
        this.currentCS = cs;
        refresh();
    }

    // ambil ulang semua data transaksi dari database dan masukin ke tabel
    private void refresh() {
        try {
            table.setItems(
                FXCollections.observableArrayList(
                    currentCS == null
                        ? new java.util.ArrayList<Pemeriksaan>()
                        : dao.getPemeriksaanByCs(currentCS.getId())
                )
            );
        } catch (Exception e) {
            alert(
                PostgreSQLConnection.getFriendlyMessage(e)
            );
        }
    }

    // menampilkan kuitansi dari transaksi yg dipilih
    @FXML
    private void viewKuitansi() {
        Pemeriksaan p = selected();
        if (p == null) return;
        KuitansiView.show(p, table.getScene() == null ? null : table.getScene().getWindow());
    }

    // mengambil transaksi yg dipilih di tabel, kalau belum ada yg dipilih akan muncul pesan
    private Pemeriksaan selected() {

        Pemeriksaan p =
            table.getSelectionModel().getSelectedItem();

        if (p == null) {
            alert("Pilih transaksi pada tabel terlebih dahulu.");
        }

        return p;
    }

    // menampilkan pesan informasi ke pengguna
    private void alert(String message) {

        Alert a = new Alert(
            Alert.AlertType.INFORMATION,
            message
        );

        a.setHeaderText(null);
        a.showAndWait();
    }
}
