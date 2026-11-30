package main.java.controller;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import main.java.database.PersonDAO;
import main.java.database.PostgreSQLConnection;
import main.java.model.Pasien;

// controller utk mengatur tampilan dan pengelolaan data pasien
public class PasienTableController {
    // menghubungkan komponen yg ada di file FXML dengan controllernya
    @FXML private TableView<Pasien> pasienTable;
    @FXML private TextField searchField;
    @FXML private TableColumn<Pasien, String> noPasienColumn;
    @FXML private TableColumn<Pasien, String> namaColumn;
    @FXML private TableColumn<Pasien, String> nikColumn;
    @FXML private TableColumn<Pasien, String> jenisKelaminColumn;
    @FXML private TableColumn<Pasien, LocalDate> tanggalLahirColumn;
    @FXML private TableColumn<Pasien, String> teleponColumn;
    @FXML private TableColumn<Pasien, String> alamatColumn;

    // menghubungkan controller dengan database melalui PersonDAO
    private final PersonDAO personDAO = new PersonDAO();

    // menyimpan data pasien yg akan ditampilkan di tabel
    private final ObservableList<Pasien> pasienData =
            FXCollections.observableArrayList();

    // dijalankan saat halaman tabel pasien pertama kali dibuka
    @FXML
    public void initialize() {
        // mengatur data yg akan ditampilkan di setiap kolom tabel
        noPasienColumn.setCellValueFactory(
                new PropertyValueFactory<>("noPasien")
        );

        namaColumn.setCellValueFactory(
                new PropertyValueFactory<>("nama")
        );

        nikColumn.setCellValueFactory(
                new PropertyValueFactory<>("nik")
        );

        jenisKelaminColumn.setCellValueFactory(
                new PropertyValueFactory<>("jenisKelamin")
        );

        tanggalLahirColumn.setCellValueFactory(
                new PropertyValueFactory<>("tanggalLahir")
        );

        teleponColumn.setCellValueFactory(
                new PropertyValueFactory<>("telepon")
        );

        alamatColumn.setCellValueFactory(
                new PropertyValueFactory<>("alamat")
        );

        pasienTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS
        );

        // membuat daftar pasien yg bisa difilter berdasarkan kata kunci pencarian
        FilteredList<Pasien> filtered =
                new FilteredList<>(pasienData, row -> true);

        pasienTable.setItems(filtered);

        // memantau perubahan teks pencarian, data difilter berdasarkan nama, no. pasien, atau NIK
        searchField.textProperty().addListener(
                (observable, oldValue, value) -> {

                    String query = value == null
                            ? ""
                            : value.trim().toLowerCase();

                    filtered.setPredicate(row ->
                            query.isEmpty()
                            || row.getNama().toLowerCase().contains(query)
                            || row.getNoPasien().toLowerCase().contains(query)
                            || row.getNik().toLowerCase().contains(query)
                    );
                }
        );

        // mengambil data pasien dari database saat halaman dibuka
        refreshTable();
    }

    // memperbarui isi tabel dengan data terbaru dari database
    private void refreshTable() {

        try {
            pasienData.setAll(personDAO.getAllPasien());

        } catch (SQLException e) {
            showError(
                    "Database Error",
                    PostgreSQLConnection.getFriendlyMessage(e)
            );
        }
    }

    // menambahkan data pasien baru ke dalam database
    @FXML
    private void handleSubmit() {

        // membuka form kosong utk data pasien baru, lalu disimpan ke database jika pengguna menekan "ok"
        Optional<Pasien> result = showPasienDialog(null);

        result.ifPresent(pasien -> {
            try {
                personDAO.savePerson(pasien);
                refreshTable();

            } catch (SQLException e) {
                showError(
                        "Submit Error",
                        PostgreSQLConnection.getFriendlyMessage(e)
                );
            }
        });
    }

    // mengubah data pasien yg sudah dipilih dari tabel
    @FXML
    private void handleUpdate() {

        Pasien selected =
                pasienTable.getSelectionModel().getSelectedItem();

        // memeriksa apakah pengguna sudah memilih data pasien
        if (selected == null) {
            showAlert(
                    "No Selection",
                    "Pilih satu pasien di tabel untuk diubah."
            );
            return;
        }

        // membuka form yg sudah terisi data pasien yg dipilih, lalu perubahannya disimpan ke database
        Optional<Pasien> result = showPasienDialog(selected);

        result.ifPresent(pasien -> {
            try {
                personDAO.updatePerson(pasien, selected.getId());
                refreshTable();

            } catch (SQLException e) {
                showError(
                        "Update Error",
                        PostgreSQLConnection.getFriendlyMessage(e)
                );
            }
        });
    }

    // menghapus data pasien yg dipilih setelah pengguna beri konfirmasi
    @FXML
    private void handleDelete() {

        Pasien selected =
                pasienTable.getSelectionModel().getSelectedItem();

        // memeriksa apakah pengguna sudah memilih data pasien
        if (selected == null) {
            showAlert(
                    "No Selection",
                    "Pilih satu pasien di tabel untuk dihapus."
            );
            return;
        }

        // menampilkan dialog konfirmasi (Yes/No) sebelum data dihapus
        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Hapus data pasien " + selected.getNama() + "?",
                ButtonType.YES,
                ButtonType.NO
        );

        confirmation.showAndWait();

        if (confirmation.getResult() == ButtonType.YES) {

            try {
                personDAO.deletePerson(selected.getId());
                refreshTable();

            } catch (SQLException e) {
                showError(
                        "Delete Error",
                        PostgreSQLConnection.getFriendlyMessage(e)
                );
            }
        }
    }
    
    // menampilkan form utk menambah atau mengubah data pasien (jika ada data pasien sebelumnya, form otomatis terisi dgn datanya)
    private Optional<Pasien> showPasienDialog(Pasien existing) {

        Dialog<Pasien> dialog = new Dialog<>();

        dialog.setTitle(
                existing == null
                        ? "Tambah Data Pasien"
                        : "Ubah Data Pasien"
        );

        dialog.setHeaderText(
                existing == null
                        ? "Masukkan data pasien baru"
                        : "Ubah data pasien"
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK,
                ButtonType.CANCEL
        );

        GridPane form = new GridPane();

        form.setHgap(12);
        form.setVgap(10);
        form.setPadding(new Insets(12));

        // menyiapkan kolom input utk mengisi informasi pasien
        TextField noPasien = field("No. Pasien");
        TextField nama = field("Nama pasien");
        TextField nik = field("NIK");

        // pilihan jenis kelamin memakai ComboBox, tanggal lahir memakai DatePicker
        ComboBox<String> gender = new ComboBox<>(
                FXCollections.observableArrayList(
                        "Perempuan",
                        "Laki-laki"
                )
        );

        gender.setPromptText("Pilih jenis kelamin");
        gender.setMaxWidth(Double.MAX_VALUE);

        DatePicker birth = new DatePicker();
        birth.setPromptText("Tanggal lahir");
        birth.setMaxWidth(Double.MAX_VALUE);

        TextField phone = field("No. telepon");
        TextField address = field("Alamat");

        // mengisi kolom form dengan data pasien yg udah ada jika lagi update
        if (existing != null) {
            noPasien.setText(existing.getNoPasien());
            nama.setText(existing.getNama());
            nik.setText(existing.getNik());
            gender.setValue(existing.getJenisKelamin());
            birth.setValue(existing.getTanggalLahir());
            phone.setText(existing.getTelepon());
            address.setText(existing.getAlamat());
        }

        javafx.scene.Node[] controls = {
                noPasien,
                nama,
                nik,
                gender,
                birth,
                phone,
                address
        };

        String[] labels = {
                "No. Pasien",
                "Nama",
                "NIK",
                "Jenis Kelamin",
                "Tanggal Lahir",
                "No. Telepon",
                "Alamat"
        };

        // menyusun label dan kolom inputnya agar tampilannya rapi
        for (int i = 0; i < controls.length; i++) {
            form.add(new Label(labels[i]), 0, i);
            form.add(controls[i], 1, i);
            GridPane.setHgrow(controls[i], Priority.ALWAYS);
        }

        dialog.getDialogPane().setContent(form);

        // mengambil isi form dan memasukkannya ke dalam objek Pasien
        java.util.function.Supplier<Pasien> readForm = () ->
                new Pasien(
                        existing == null ? 0 : existing.getId(),
                        nama.getText().trim(),
                        noPasien.getText().trim(),
                        nik.getText().trim(),
                        gender.getValue() == null
                                ? ""
                                : gender.getValue(),
                        birth.getValue(),
                        phone.getText().trim(),
                        address.getText().trim()
                );

        Button okButton = (Button) dialog.getDialogPane()
                .lookupButton(ButtonType.OK);

        // memeriksa apakah semua kolom udah diisi sebelum datanya dilanjutkan
        okButton.addEventFilter(ActionEvent.ACTION, event -> {

            if (!readForm.get().validate()) {
                showAlert(
                        "Data belum lengkap",
                        "Lengkapi semua kolom pasien."
                );

                event.consume();
            }
        });

        // mengembalikan data pasien jika "ok" dipilih, atau membatalkan jika "cancel" dipilih
        dialog.setResultConverter(button ->
                button == ButtonType.OK
                        ? readForm.get()
                        : null
        );

        return dialog.showAndWait();
    }

    // membuat kolom input dengan teks petunjuk sesuai kebutuhannya
    private TextField field(String prompt) {

        TextField field = new TextField();
        field.setPromptText(prompt);

        return field;
    }

    // menampilkan pesan error jika ada masalah saat menjalankan program
    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    // menampilkan pesan informasi ke pengguna
    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}