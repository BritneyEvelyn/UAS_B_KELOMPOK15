package main.java.model;

import java.time.LocalDateTime;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

// untuk menyimpan data pasien, CS, layanan, rincian biaya, kuitansi, dan waktunya
public class Pemeriksaan {

    private int id;
    private final ObjectProperty<Pasien> pasien = new SimpleObjectProperty<>();
    private final ObjectProperty<CustomerService> customerService = new SimpleObjectProperty<>();
    private final ObjectProperty<Layanan> layanan = new SimpleObjectProperty<>();
    private final StringProperty permintaanHasil = new SimpleStringProperty();
    private final StringProperty jadwalHasil = new SimpleStringProperty();
    private final StringProperty perujuk = new SimpleStringProperty();
    private final StringProperty metodePembayaran = new SimpleStringProperty();
    private final IntegerProperty totalBiaya = new SimpleIntegerProperty();
    private final IntegerProperty diskon = new SimpleIntegerProperty();
    private final IntegerProperty biayaDibayar = new SimpleIntegerProperty();
    private final StringProperty noKuitansi = new SimpleStringProperty();
    private final ObjectProperty<LocalDateTime> tglWaktu = new SimpleObjectProperty<>();

    // constructor utk mengisi semua data pemeriksaan
    public Pemeriksaan(int id, Pasien pasien, CustomerService customerService,
        Layanan layanan, String permintaanHasil, String jadwalHasil, String perujuk,
        String metodePembayaran, int totalBiaya, int diskon, int biayaDibayar,
        String noKuitansi, LocalDateTime tglWaktu)
    {
        setId(id);
        setPasien(pasien);
        setCustomerService(customerService);
        setLayanan(layanan);
        setPermintaanHasil(permintaanHasil);
        setJadwalHasil(jadwalHasil);
        setPerujuk(perujuk);
        setMetodePembayaran(metodePembayaran);
        setTotalBiaya(totalBiaya);
        setDiskon(diskon);
        setBiayaDibayar(biayaDibayar);
        setNoKuitansi(noKuitansi);
        setTglWaktu(tglWaktu);
    }

    // Aturan biaya (kalo pembayaran lewat BCA dapat diskon, metode lain tidak ada diskon)
    public static int hitungDiskon(String metodePembayaran, int totalBiaya) {
        if ("BCA".equals(metodePembayaran)) {
            return (int) (totalBiaya * 0.08);
        }
        return 0;
    }

    // buat no kuitansi utk angka dari nomor pasien
    public static String buatNoKuitansi(Pasien pasien) {
        return "INV-" + pasien.getNoPasien().replaceAll("[^A-Za-z0-9]", "") + "-" +
                LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyMMddHHmmss"));
    }

    //ID
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    // Pasien
    public ObjectProperty<Pasien> pasienProperty() { return pasien; }
    public Pasien getPasien() { return pasien.get(); }
    public void setPasien(Pasien value) { pasien.set(value); }

    // Customer Service
    public ObjectProperty<CustomerService> customerServiceProperty() { return customerService; }
    public CustomerService getCustomerService() { return customerService.get(); }
    public void setCustomerService(CustomerService value) { customerService.set(value); }

    // Layanan
    public ObjectProperty<Layanan> layananProperty() { return layanan; }
    public Layanan getLayanan() { return layanan.get(); }
    public void setLayanan(Layanan value) { layanan.set(value); }

    // Permintaan Hasil
    public StringProperty permintaanHasilProperty() { return permintaanHasil; }
    public String getPermintaanHasil() { return permintaanHasil.get(); }
    public void setPermintaanHasil(String value) { permintaanHasil.set(value); }

    // Jadwal Hasil
    public StringProperty jadwalHasilProperty() { return jadwalHasil; }
    public String getJadwalHasil() { return jadwalHasil.get(); }
    public void setJadwalHasil(String value) { jadwalHasil.set(value); }

    // Perujuk
    public StringProperty perujukProperty() { return perujuk; }
    public String getPerujuk() { return perujuk.get(); }
    public void setPerujuk(String value) { perujuk.set(value); }

    // Metode Pembayaran
    public StringProperty metodePembayaranProperty() { return metodePembayaran; }
    public String getMetodePembayaran() { return metodePembayaran.get(); }
    public void setMetodePembayaran(String value) { metodePembayaran.set(value); }

    // Total Biaya
    public IntegerProperty totalBiayaProperty() { return totalBiaya; }
    public int getTotalBiaya() { return totalBiaya.get(); }
    public void setTotalBiaya(int value) { totalBiaya.set(value); }

    // Diskon
    public IntegerProperty diskonProperty() { return diskon; }
    public int getDiskon() { return diskon.get(); }
    public void setDiskon(int value) { diskon.set(value); }

    // Biaya Dibayar
    public IntegerProperty biayaDibayarProperty() { return biayaDibayar; }
    public int getBiayaDibayar() { return biayaDibayar.get(); }
    public void setBiayaDibayar(int value) { biayaDibayar.set(value); }

    // No Kuitansi
    public StringProperty noKuitansiProperty() { return noKuitansi; }
    public String getNoKuitansi() { return noKuitansi.get(); }
    public void setNoKuitansi(String value) { noKuitansi.set(value); }

    // Tanggal & waktu pemeriksaan
    public ObjectProperty<LocalDateTime> tglWaktuProperty() { return tglWaktu; }
    public LocalDateTime getTglWaktu() { return tglWaktu.get(); }
    public void setTglWaktu(LocalDateTime value) { tglWaktu.set(value); }

    // teks yg tampil saat objek ditampilkan: no. kuitansi dan nama pasien
    @Override
    public String toString() {
        return getNoKuitansi() + " - " + getPasien().getNama();
    }
}
