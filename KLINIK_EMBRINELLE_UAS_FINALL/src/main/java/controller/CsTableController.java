package main.java.controller;

import java.sql.SQLException;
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
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import main.java.database.*;
import main.java.model.*;

// controller utk mengatur halaman tabel Customer Service (tambah, edit, hapus, cari data)
public class CsTableController {

    // menghubungkan komponen yg ada di file FXML dengan controllernya
    @FXML private TableView<CustomerService> csTable;
    @FXML private TextField searchField;
    @FXML private TableColumn<CustomerService, String> kodeColumn;
    @FXML private TableColumn<CustomerService, String> namaColumn;
    @FXML private TableColumn<CustomerService, String> usernameColumn;
    @FXML private TableColumn<CustomerService, String> teleponColumn;
    @FXML private TableColumn<CustomerService, String> statusColumn;

    // objek utk mengakses database dan menyimpan data CS yg ditampilkan pada tabel
    private final PersonDAO personDAO = new PersonDAO();
    private final ObservableList<CustomerService> csData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // menghubungkan setiap kolom tabel dengan atribut pada class CustomerService
        kodeColumn.setCellValueFactory(new PropertyValueFactory<>("kodeCS"));
        namaColumn.setCellValueFactory(new PropertyValueFactory<>("nama"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        teleponColumn.setCellValueFactory(new PropertyValueFactory<>("telepon"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        csTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        // mengatur data tabel agar dapat difilter berdasarkan nama atau username CS-nya
        FilteredList<CustomerService> filtered = new FilteredList<>(csData, row -> true);
        csTable.setItems(filtered);
        // memantau perubahan teks pencariannya dan menampilkan data yang sesuai
        searchField.textProperty().addListener((observable, oldValue, value) -> {
            String query = value == null ? "" : value.trim().toLowerCase();
            filtered.setPredicate(row -> query.isEmpty()
                    || row.getNama().toLowerCase().contains(query)
                    || row.getUsername().toLowerCase().contains(query));
        });

        refreshTable(); // mengambil data CS dari database saat halaman dibuka
    }

    // ambil ulang semua data CS dari database dan masukin ke tabel
    private void refreshTable() {
        try {
            csData.setAll(personDAO.getAllCS());
        } catch (SQLException e) {
            showError("Database Error", PostgreSQLConnection.getFriendlyMessage(e));
        }
    }

    // menambahkan data CS baru melalui dialog form
    @FXML
    private void handleSubmit() {
        // membuka form kosong utk data CS baru, lalu disimpan ke database jika pengguna menekan "ok"
        Optional<CustomerService> result = showCsDialog(null);
        result.ifPresent(cs -> {
            try {
                personDAO.savePerson(cs);
                refreshTable();
            } catch (SQLException e) {
                showError("Submit Error", PostgreSQLConnection.getFriendlyMessage(e));
            }
        });
    }

    // mengubah data CS yg dipilih pada tabel
    @FXML
    private void handleUpdate() {
        CustomerService selected = csTable.getSelectionModel().getSelectedItem();
        // memeriksa apakah pengguna sudah memilih data CS
        if (selected == null) {
            showAlert("No Selection", "Pilih satu CS di tabel untuk diubah.");
            return;
        }

        // membuka form yg sudah terisi data CS yg dipilih, lalu perubahannya disimpan ke database
        Optional<CustomerService> result = showCsDialog(selected);
        result.ifPresent(cs -> {
            try {
                personDAO.updatePerson(cs, selected.getId());
                refreshTable();
            } catch (SQLException e) {
                showError("Update Error", PostgreSQLConnection.getFriendlyMessage(e));
            }
        });
    }

    // menghapus data CS yg dipilih setelah pengguna memberikan konfirmasi
    @FXML
    private void handleDelete() {
        CustomerService selected = csTable.getSelectionModel().getSelectedItem();
        // memeriksa apakah pengguna sudah memilih data CS
        if (selected == null) {
            showAlert("No Selection", "Pilih satu CS di tabel untuk dihapus.");
            return;
        }

        // menampilkan dialog konfirmasi (Yes/No) sebelum data dihapus
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Hapus data CS " + selected.getNama() + "?", ButtonType.YES, ButtonType.NO);
        confirmation.showAndWait();

        if (confirmation.getResult() == ButtonType.YES) {
            try {
                personDAO.deletePerson(selected.getId());
                refreshTable();
            } catch (SQLException e) {
                showError("Delete Error", PostgreSQLConnection.getFriendlyMessage(e));
            }
        }
    }

    // membuat dialog form utk menambah atau mengubah data CS; jika existing bernilai null berarti form utk tambah data baru, selain itu ubah data
    private Optional<CustomerService> showCsDialog(CustomerService existing) {
        Dialog<CustomerService> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Tambah Data CS" : "Ubah Data CS");
        dialog.setHeaderText(existing == null ? "Masukkan data customer service" : "Ubah data customer service");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // membuat tampilan form memakai GridPane
        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.setPadding(new Insets(12));

        // membuat kolom input utk data CS
        TextField kode = field("ID CS");
        TextField nama = field("Nama CS");
        TextField username = field("Username");
        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        TextField telepon = field("No. Telepon");
        ComboBox<String> status = new ComboBox<>(
                FXCollections.observableArrayList("Aktif", "Tidak Aktif"));
        // status awal default-nya "Aktif"
        status.setValue("Aktif");
        status.setMaxWidth(Double.MAX_VALUE);

        // jika sedang mengubah data, form akan diisi dengan data CS yang dipilih
        if (existing != null) {
            kode.setText(existing.getKodeCS());
            nama.setText(existing.getNama());
            username.setText(existing.getUsername());
            password.setPromptText("Kosongkan jika tidak diubah");
            telepon.setText(existing.getTelepon());
            status.setValue(existing.getStatus());
        }

        // menyusun label dan komponen input ke dalam GridPane
        javafx.scene.Node[] controls = {kode, nama, username, password, telepon, status};
        String[] labels = {"ID CS", "Nama", "Username", "Password", "No. Telepon", "Status"};
        for (int i = 0; i < controls.length; i++) {
            form.add(new Label(labels[i]), 0, i);
            form.add(controls[i], 1, i);
            GridPane.setHgrow(controls[i], Priority.ALWAYS);
        }
        dialog.getDialogPane().setContent(form);

        // ambil data form ke CustomerService (saat update, password kosong tetap pakai password lama)
        java.util.function.Supplier<CustomerService> readForm = () -> new CustomerService(
                existing == null ? 0 : existing.getId(),
                nama.getText().trim(), kode.getText().trim(), username.getText().trim(),
                (existing != null && password.getText().isEmpty())
                        ? existing.getPassword() : password.getText(), telepon.getText().trim(),
                status.getValue() == null ? "" : status.getValue());

        // memeriksa kelengkapannya sebelum bisa di-submit, form dialog tidak menutup kalau data belum lengkap
        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            if (!readForm.get().validate()) {
                showAlert("Data belum lengkap", "Lengkapi semua kolom CS.");
                event.consume();
            }
        });
        // mengembalikan data form jika tombol "ok" ditekan, atau null jika "cancel"
        dialog.setResultConverter(button -> button == ButtonType.OK ? readForm.get() : null);
        return dialog.showAndWait();
    }

    // membuat TextField dengan teks petunjuk sesuai kebutuhan inputnya
    private TextField field(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        return field;
    }

    // menampilkan pesan error kalau ada kesalahan pada program
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // menampilkan pesan informasi atau peringatan ke pengguna
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
