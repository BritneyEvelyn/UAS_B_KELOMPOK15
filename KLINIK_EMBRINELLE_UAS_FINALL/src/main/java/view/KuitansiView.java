package main.java.view;

import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import main.java.controller.Embrinelle;
import main.java.model.Layanan;
import main.java.model.Pemeriksaan;

// menampilkan kuitansi (gabungan invoice dan kuitansi) yang digunakan oleh halaman CS dan pasien
public final class KuitansiView {

    // format tanggal yg dipakai di kuitansi
    private static final DateTimeFormatter FORMAT_TANGGAL =
        DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID"));

    // constructor private supaya class ini tidak dibuat objeknya, cukup dipakai lewat method static
    private KuitansiView() { }

    // menampilkan layar kuitansi utk pemeriksaan yg dipilih, owner adalah layar induknya
    public static void show(Pemeriksaan p, Window owner) {
        // kalau datanya tidak ada, layar kuitansi tidak ditampilkan
        if (p == null) return;

        // membuat layar baru utk kuitansi, layar lain tidak bisa dipakai sebelum ini ditutup
        Stage stage = new Stage();
        stage.setTitle("Kuitansi — Klinik " + Embrinelle.NAMA_KLINIK);
        stage.initModality(Modality.APPLICATION_MODAL);
        if (owner != null) stage.initOwner(owner);

        // bagian atas: judul kuitansi, nomor kuitansi, dan tanggal
        Label title = new Label("KUITANSI");
        title.setStyle("-fx-font-size: 25px; -fx-font-weight: bold; -fx-text-fill: #202b3c;");

        String tanggal = p.getTglWaktu() == null ? "-" : p.getTglWaktu().format(FORMAT_TANGGAL);
        Label number = new Label("No. Kuitansi: " + safe(p.getNoKuitansi()));
        Label date = new Label("Tanggal: " + tanggal);
        String small = "-fx-font-size: 12px; -fx-text-fill: #555555;";
        number.setStyle(small);
        date.setStyle(small);

        VBox numberInfo = new VBox(4, number, date);
        numberInfo.setAlignment(Pos.CENTER_RIGHT);
        Region headerSpace = new Region();
        HBox.setHgrow(headerSpace, javafx.scene.layout.Priority.ALWAYS);
        HBox header = new HBox(12, title, headerSpace, numberInfo);
        header.setAlignment(Pos.CENTER_LEFT);

        // informasi pembayaran: nama pasien, pembuat kuitansi (CS), dan no. registrasi
        String patientName = p.getPasien() == null ? "-" : safe(p.getPasien().getNama());
        String patientNo = p.getPasien() == null ? "-" : safe(p.getPasien().getNoPasien());
        String csName = p.getCustomerService() == null ? "-" : safe(p.getCustomerService().getNama());
        Label billedTo = new Label("Diterima dari: " + patientName);
        Label createdBy = new Label("Kuitansi dibuat oleh: " + csName);
        Label registration = new Label("No. Registrasi: " + patientNo);
        billedTo.setStyle(small);
        createdBy.setStyle(small);
        registration.setStyle(small);
        VBox billing = new VBox(4, billedTo, createdBy, registration);

        // bagian rincian layanan: nama layanan, biaya, dan diskon
        Label section = new Label("RINCIAN LAYANAN");
        section.setMaxWidth(Double.MAX_VALUE);
        section.setPadding(new Insets(10, 12, 10, 12));
        section.setStyle("-fx-background-color: #eaf1f7; -fx-text-fill: #334b68; -fx-font-size: 11px; -fx-font-weight: bold;");

        String service = p.getLayanan() == null ? "-" : safe(p.getLayanan().getJenisPemeriksaan());
        Label serviceName = new Label(service);
        Label cost = new Label("Biaya layanan: Rp " + Layanan.rupiah(p.getTotalBiaya()));
        Label discount = new Label("Diskon: Rp " + Layanan.rupiah(p.getDiskon()));
        serviceName.setStyle(small);
        cost.setStyle(small);
        discount.setStyle(small);
        VBox details = new VBox(5, serviceName, cost, discount);
        details.setPadding(new Insets(10, 12, 8, 12));

        // baris total yg harus dibayar
        Label totalTitle = new Label("TOTAL DIBAYAR");
        Label total = new Label("Rp " + Layanan.rupiah(p.getBiayaDibayar()));
        String totalStyle = "-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #344d70;";
        totalTitle.setStyle(totalStyle);
        total.setStyle(totalStyle);
        HBox totalRow = new HBox(14, totalTitle, total);
        totalRow.setAlignment(Pos.CENTER_RIGHT);
        totalRow.setPadding(new Insets(8, 0, 0, 0));

        // bagian bawah: metode pembayaran dan tombol Close
        Label payment = new Label("Metode pembayaran: " + safe(p.getMetodePembayaran()));
        payment.setStyle("-fx-font-size: 11px; -fx-text-fill: #777777;");
        Button close = new Button("Close");
        close.setStyle("-fx-background-color: #f4f4f4; -fx-border-color: #c8c8c8; -fx-text-fill: #555555; -fx-font-size: 11px;");
        close.setOnAction(e -> stage.close());
        Region footerSpace = new Region();
        HBox.setHgrow(footerSpace, javafx.scene.layout.Priority.ALWAYS);
        HBox footer = new HBox(10, payment, footerSpace, close);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(8, 0, 0, 0));

        // menyusun semua bagian ke dalam satu tampilan, lalu menampilkan layarnya
        VBox content = new VBox(17, header, billing, section, details, totalRow, footer);
        content.setPadding(new Insets(25));
        content.setStyle("-fx-background-color: white;");
        stage.setScene(new Scene(content, 680, 470));
        stage.setMinWidth(680);
        stage.setMinHeight(470);
        stage.setResizable(false);
        stage.showAndWait();
    }

    // mengganti teks kosong atau null dgn tanda "-" supaya tampilan tetap rapi
    private static String safe(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }
}
