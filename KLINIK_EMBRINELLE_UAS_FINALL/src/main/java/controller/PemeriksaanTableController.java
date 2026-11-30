package main.java.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import main.java.database.LayananDAO;
import main.java.database.PemeriksaanDAO;
import main.java.database.PersonDAO;
import main.java.database.PostgreSQLConnection;
import main.java.model.CustomerService;
import main.java.model.Layanan;
import main.java.model.Pasien;
import main.java.model.Pemeriksaan;
import main.java.view.KuitansiView;

// controller untuk mengatur pendaftaran dan pengelolaan pemeriksaan, serta perhitungan pembayaran, menampilkan kuitansi, dll.
public class PemeriksaanTableController implements Embrinelle {

    // format tanggal yg dipakai di tabel
    private static final DateTimeFormatter TGL_FORMAT = 
                DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID"));
    
    // menghubungkan komponen yg ada di file FXML dengan controllernya
    @FXML private Label csNameLabel;
    @FXML private ComboBox<Pasien> pasienCombo;
    @FXML private ComboBox<Layanan> serviceCombo;
    @FXML private TextField requestField;
    @FXML private TextField scheduleField;
    @FXML private TextField referrerField;
    @FXML private ComboBox<String> paymentCombo;
    @FXML private TableView<Pemeriksaan> pemeriksaanTable; 
    @FXML private TableColumn<Pemeriksaan, String> kuitansiColumn;
    @FXML private TableColumn<Pemeriksaan, String> pasienColumn;
    @FXML private TableColumn<Pemeriksaan, String> csColumn;
    @FXML private TableColumn<Pemeriksaan, String> layananColumn;
    @FXML private TableColumn<Pemeriksaan, String> metodeColumn;
    @FXML private TableColumn<Pemeriksaan, String> dibayarColumn;
    @FXML private TableColumn<Pemeriksaan, String> tanggalColumn;

    // objek utk mengakses database, serta menyimpan CS yg lagi login dan pemeriksaan yg sedang diproses
    private final PersonDAO personDAO = new PersonDAO();
    private final LayananDAO layananDAO = new LayananDAO();
    private final PemeriksaanDAO pemeriksaanDAO = new PemeriksaanDAO();
    private CustomerService currentCS;
    private Pemeriksaan current;

    // menyiapkan komponen tampilan dan data awal saat halaman dibuka
    @FXML
    public void initialize() {
        csNameLabel.setText("CS yang mengelola: menunggu data akun");

        // mengisi pilihan metode pembayaran, defaultnya "Tunai"
        paymentCombo.setItems(
                FXCollections.observableArrayList(
                        "Tunai", "BCA", "QRIS"
                )
        );

        paymentCombo.setValue("Tunai");

        // mengatur data yg ditampilkan di setiap kolom tabel
        kuitansiColumn.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getNoKuitansi()
                )
        );

        pasienColumn.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getPasien().getNama()
                )
        );

        csColumn.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getCustomerService().getNama()
                )
        );

        layananColumn.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getLayanan().getJenisPemeriksaan()
                )
        );

        metodeColumn.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getMetodePembayaran()
                )
        );

        dibayarColumn.setCellValueFactory(c ->
                new SimpleStringProperty(
                        "Rp " + Layanan.rupiah(
                                c.getValue().getBiayaDibayar()
                        )
                )
        );

        tanggalColumn.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getTglWaktu().format(TGL_FORMAT)
                )
        );

        pemeriksaanTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS
        );

        // mengisi pilihan pasien dan layanan, lalu menampilkan data pemeriksaan di tabel
        loadComboData();
        refreshTable();
    }

    // pemanggilan DashboardController dengan akun CS yang lagi login
    public void setCurrentCS(CustomerService cs) {
        this.currentCS = cs;

        csNameLabel.setText(
                cs == null
                        ? "CS yang mengelola: tidak tersedia"
                        : "CS yang mengelola: "
                                + cs.getNama()
                                + " (" + cs.getKodeCS() + ")"
        );

        // Muat ulang tabel: hanya pemeriksaan milik CS yang login.
        refreshTable();
    }

    // mengambil daftar pasien dan layanan dari database utk pilihan di form
    private void loadComboData() {
        try {
            pasienCombo.setItems(
                    FXCollections.observableArrayList(
                            personDAO.getAllPasien()
                    )
            );

            serviceCombo.setItems(
                    FXCollections.observableArrayList(
                            layananDAO.getAllLayanan()
                    )
            );

            // layanan pertama dipilih otomatis sebagai pilihan awal
            if (!serviceCombo.getItems().isEmpty()) {
                serviceCombo.setValue(
                        serviceCombo.getItems().get(0)
                );
            }

        } catch (Exception e) {
            showError(
                    "Gagal memuat data formulir",
                    friendlyMessage(e)
            );
        }
    }

    // ambil ulang semua data pemeriksaan dari database dan masukin ke tabel
    private void refreshTable() {
        try {
            pemeriksaanTable.setItems(
                    FXCollections.observableArrayList(
                            currentCS == null
                                    ? new java.util.ArrayList<Pemeriksaan>()
                                    : pemeriksaanDAO.getPemeriksaanByCs(currentCS.getId())
                    )
            );

        } catch (Exception e) {
            showError(
                    "Database Error",
                    friendlyMessage(e)
            );
        }
    }

    // CS mendaftarkan pemeriksaan untuk pasien.
    // CS otomatis diambil dari akun yang sedang login.
    @FXML
    private void handleSubmit() {

        // memastikan ada akun CS yg lagi login
        if (currentCS == null) {
            showError(
                    "Akun CS tidak ditemukan",
                    "Silakan logout dan login kembali menggunakan akun CS."
            );
            return;
        }

        // memeriksa apakah semua kolom form sudah diisi
        if (pasienCombo.getValue() == null
                || serviceCombo.getValue() == null
                || paymentCombo.getValue() == null
                || requestField.getText().isBlank()
                || scheduleField.getText().isBlank()
                || referrerField.getText().isBlank()) {

            showInfo(
                    "Lengkapi pasien, layanan, permintaan hasil, "
                            + "jadwal hasil, perujuk, dan metode pembayaran."
            );
            return;
        }

        Pasien pasien = pasienCombo.getValue();
        Layanan layanan = serviceCombo.getValue();

        // total biaya diambil dari harga layanan, diskon dihitung dari metode pembayaran (BCA dapat diskon 8%)
        int total = layanan.getHarga();
        int diskon = Pemeriksaan.hitungDiskon(
                paymentCombo.getValue(),
                total
        );

        // membuat data pemeriksaan baru dgn nomor kuitansi otomatis dan waktu saat ini
        Pemeriksaan p = new Pemeriksaan(
                0,
                pasien,
                currentCS,
                layanan,
                requestField.getText().trim(),
                scheduleField.getText().trim(),
                referrerField.getText().trim(),
                paymentCombo.getValue(),
                total,
                diskon,
                total - diskon,
                Pemeriksaan.buatNoKuitansi(pasien),
                LocalDateTime.now()
        );

        try {
            // menyimpan ke database, lalu tabel diperbarui dan form dikosongkan
            pemeriksaanDAO.savePemeriksaan(p);

            current = p;

            refreshTable();
            clearForm();

            showInfo(
                    "Data pemeriksaan berhasil disimpan. "
                            + "CS pengelola: " + currentCS.getNama()
            );

        } catch (Exception e) {
            showError(
                    "Pendaftaran gagal",
                    friendlyMessage(e)
            );
        }
    }

    // mengubah data pemeriksaan yg dipilih lewat dialog form, CS yg login menjadi pengelola datanya
    @FXML
    private void handleUpdate() {

        Pemeriksaan selected = pemeriksaanTable
                .getSelectionModel()
                .getSelectedItem();

        // memeriksa apakah pengguna sudah memilih data pemeriksaan
        if (selected == null) {
            showInfo(
                    "Pilih satu pemeriksaan di tabel untuk diperbarui."
            );
            return;
        }

        // memastikan ada akun CS yg lagi login
        if (currentCS == null) {
            showError(
                    "Akun CS tidak ditemukan",
                    "Silakan login kembali menggunakan akun CS."
            );
            return;
        }

        try {
            // menyiapkan komponen input utk dialog, nilainya diisi dgn data pemeriksaan yg dipilih
            ComboBox<Layanan> service = new ComboBox<>(
                    FXCollections.observableArrayList(
                            layananDAO.getAllLayanan()
                    )
            );

            service.setMaxWidth(Double.MAX_VALUE);

            // memilih layanan yg sama dgn layanan pemeriksaan sebelumnya
            for (Layanan item : service.getItems()) {
                if (item.getId() == selected.getLayanan().getId()) {
                    service.setValue(item);
                    break;
                }
            }

            TextField request = new TextField(
                    selected.getPermintaanHasil()
            );

            TextField schedule = new TextField(
                    selected.getJadwalHasil()
            );

            TextField referrer = new TextField(
                    selected.getPerujuk()
            );

            ComboBox<String> payment = new ComboBox<>(
                    FXCollections.observableArrayList(
                            "Tunai", "BCA", "QRIS"
                    )
            );

            payment.setMaxWidth(Double.MAX_VALUE);
            payment.setValue(selected.getMetodePembayaran());

            // menyusun label dan komponen input ke dalam form
            GridPane form = new GridPane();
            form.setHgap(12);
            form.setVgap(12);
            form.setPadding(new Insets(12));

            form.addRow(
                    0,
                    new Label("Pasien"),
                    new Label(selected.getPasien().getNama())
            );

            form.addRow(
                    1,
                    new Label("CS Pengelola"),
                    new Label(currentCS.getNama())
            );

            form.addRow(2, new Label("Layanan"), service);
            form.addRow(3, new Label("Permintaan Hasil"), request);
            form.addRow(4, new Label("Jadwal Hasil"), schedule);
            form.addRow(5, new Label("Perujuk"), referrer);
            form.addRow(6, new Label("Metode Pembayaran"), payment);

            // membuat dialog dgn tombol "Simpan Perubahan" dan "Cancel"
            Dialog<ButtonType> dialog = new Dialog<>();

            dialog.setTitle("Update Pemeriksaan");
            dialog.setHeaderText(
                    "Perbarui data pemeriksaan pasien"
            );

            dialog.getDialogPane().setContent(form);

            ButtonType updateButton = new ButtonType(
                    "Simpan Perubahan",
                    ButtonType.OK.getButtonData()
            );

            dialog.getDialogPane().getButtonTypes().addAll(
                    updateButton,
                    ButtonType.CANCEL
            );

            // kalau pengguna tidak menekan tombol simpan, proses dibatalkan
            if (!dialog.showAndWait()
                    .orElse(ButtonType.CANCEL)
                    .equals(updateButton)) {
                return;
            }

            // memeriksa apakah semua kolom sudah diisi
            if (service.getValue() == null
                    || payment.getValue() == null
                    || request.getText().isBlank()
                    || schedule.getText().isBlank()
                    || referrer.getText().isBlank()) {

                showInfo("Semua kolom harus diisi.");
                return;
            }

            Layanan layanan = service.getValue();

            // menghitung ulang total biaya dan diskon
            int total = layanan.getHarga();
            int diskon = Pemeriksaan.hitungDiskon(
                paymentCombo.getValue(),
                total
        );

            // membuat data pemeriksaan hasil perubahan, ID, pasien, no. kuitansi, dan tanggalnya tetap memakai data lama
            Pemeriksaan updated = new Pemeriksaan(
                    selected.getId(),
                    selected.getPasien(),
                    currentCS,
                    layanan,
                    request.getText().trim(),
                    schedule.getText().trim(),
                    referrer.getText().trim(),
                    payment.getValue(),
                    total,
                    diskon,
                    total - diskon,
                    selected.getNoKuitansi(),
                    selected.getTglWaktu()
            );

            // menyimpan perubahan ke database
            pemeriksaanDAO.updatePemeriksaan(updated);

            refreshTable();

            showInfo(
                    "Data berhasil diperbarui. CS pengelola: "
                            + currentCS.getNama()
            );

        } catch (Exception e) {
            showError(
                    "Update Error",
                    friendlyMessage(e)
            );
        }
    }

    // menghapus data pemeriksaan yg dipilih setelah pengguna memberikan konfirmasi
    @FXML
    private void handleDelete() {

        Pemeriksaan selected = pemeriksaanTable
                .getSelectionModel()
                .getSelectedItem();

        // memeriksa apakah pengguna sudah memilih data pemeriksaan
        if (selected == null) {
            showInfo(
                    "Pilih satu pemeriksaan di tabel untuk dihapus."
            );
            return;
        }

        // menampilkan dialog konfirmasi (Yes/No) sebelum data dihapus
        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Hapus pendaftaran "
                        + selected.getNoKuitansi()
                        + " milik "
                        + selected.getPasien().getNama()
                        + "?",
                ButtonType.YES,
                ButtonType.NO
        );

        confirmation.setHeaderText("Konfirmasi Hapus");

        if (confirmation.showAndWait()
                .orElse(ButtonType.NO) == ButtonType.YES) {

            try {
                pemeriksaanDAO.deletePemeriksaan(
                        selected.getId()
                );

                refreshTable();

                showInfo(
                        "Data pemeriksaan berhasil dihapus dari database."
                );

            } catch (Exception e) {
                showError(
                        "Delete Error",
                        friendlyMessage(e)
                );
            }
        }
    }

    // menampilkan data pemeriksaan yg dipilih dalam dialog (hanya bisa dibaca, tidak bisa diedit)
    @FXML
    private void viewExaminationResult() {

        Pemeriksaan selected = pemeriksaanTable
                .getSelectionModel()
                .getSelectedItem();

        // memeriksa apakah pengguna sudah memilih data pemeriksaan
        if (selected == null) {
            showInfo(
                    "Pilih satu pemeriksaan terlebih dahulu."
            );
            return;
        }

        TextArea result = new TextArea(
                dataPemeriksaan(selected)
        );

        result.setEditable(false);
        result.setWrapText(true);
        result.setPrefColumnCount(58);
        result.setPrefRowCount(16);

        Dialog<Void> dialog = new Dialog<>();

        dialog.setTitle("Hasil Pemeriksaan");
        dialog.setHeaderText("Data pemeriksaan tersimpan");
        dialog.getDialogPane().setContent(result);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        dialog.showAndWait();
    }

    // mengosongkan form setelah data tersimpan, pilihan layanan dan pembayaran kembali ke nilai awal
    private void clearForm() {
        requestField.clear();
        scheduleField.clear();
        referrerField.clear();

        paymentCombo.setValue("Tunai");

        if (!serviceCombo.getItems().isEmpty()) {
            serviceCombo.setValue(
                    serviceCombo.getItems().get(0)
            );
        }

        if (!pasienCombo.getItems().isEmpty()) {
            pasienCombo.getSelectionModel().clearSelection();
        }
    }

    // menampilkan kuitansi dari pemeriksaan yg sedang diproses (hanya jika ada)
    @Override
    public void cetakKuitansi() {
        if (current != null) {
            KuitansiView.show(current, pemeriksaanTable.getScene() == null
                    ? null : pemeriksaanTable.getScene().getWindow());
        }
    }

    // mengambil nama CS dari data pemeriksaan
    private String namaCS(Pemeriksaan p) {
        return p.getCustomerService().getNama();
    }

    // menyusun teks data pemeriksaan lengkap utk ditampilkan di dialog
    private String dataPemeriksaan(Pemeriksaan p) {
        return "DATA PEMERIKSAAN\n"
                + "Nama Pasien = " + p.getPasien().getNama() + "\n"
                + "No Registrasi = " + p.getPasien().getNoPasien() + "\n"
                + "Jenis Pemeriksaan = "
                + p.getLayanan().getJenisPemeriksaan() + "\n"
                + "Permintaan Hasil = " + p.getPermintaanHasil() + "\n"
                + "Jadwal Hasil = " + p.getJadwalHasil() + "\n"
                + "Perujuk = " + p.getPerujuk() + "\n"
                + "Customer Service = " + namaCS(p) + "\n"
                + "Total Biaya = Rp "
                + Layanan.rupiah(p.getTotalBiaya()) + "\n"
                + "Diskon = Rp "
                + Layanan.rupiah(p.getDiskon()) + "\n"
                + "Biaya Dibayar = Rp "
                + Layanan.rupiah(p.getBiayaDibayar()) + "\n"
                + "Metode Pembayaran = "
                + p.getMetodePembayaran() + "\n";
    }

    // mengubah error jadi pesan yg lebih mudah dipahami (kalau SQLException, pesannya diambil dari PostgreSQLConnection)
    private String friendlyMessage(Exception e) {
        return e instanceof java.sql.SQLException
                ? PostgreSQLConnection.getFriendlyMessage(
                        (java.sql.SQLException) e
                )
                : e.getMessage();
    }

    // menampilkan pesan informasi ke pengguna
    private void showInfo(String message) {
        Alert alert = new Alert(
                Alert.AlertType.INFORMATION,
                message
        );

        alert.setHeaderText(null);
        alert.showAndWait();
    }

    // menampilkan pesan error ke pengguna
    private void showError(String title, String message) {
        Alert alert = new Alert(
                Alert.AlertType.ERROR,
                message
        );

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}