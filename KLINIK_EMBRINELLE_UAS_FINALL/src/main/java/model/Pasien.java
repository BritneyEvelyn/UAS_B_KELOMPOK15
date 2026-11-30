package main.java.model;

import java.time.LocalDate;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

// untuk data pasien, turunan dari Person (ditambah no. pasien, NIK, jenis kelamin, tanggal lahir, telepon, dan alamat)
public class Pasien extends Person {

    // atribut khusus pasien (memakai JavaFX property)
    private final StringProperty noPasien = new SimpleStringProperty();
    private final StringProperty nik = new SimpleStringProperty();
    private final StringProperty jenisKelamin = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> tanggalLahir = new SimpleObjectProperty<>();
    private final StringProperty telepon = new SimpleStringProperty();
    private final StringProperty alamat = new SimpleStringProperty();

    // constructor utk mengisi data pasien, role otomatis diisi "Pasien"
    public Pasien(int id, String nama, String noPasien, String nik,
            String jenisKelamin, LocalDate tanggalLahir,
            String telepon, String alamat) {

        super(id, nama, "Pasien");

        setNoPasien(noPasien);
        setNik(nik);
        setJenisKelamin(jenisKelamin);
        setTanggalLahir(tanggalLahir);
        setTelepon(telepon);
        setAlamat(alamat);
    }

    // No. Pasien
    public StringProperty noPasienProperty() {
        return noPasien;
    }

    public String getNoPasien() {
        return noPasien.get();
    }

    public void setNoPasien(String value) {
        noPasien.set(value);
    }

    // NIK
    public StringProperty nikProperty() {
        return nik;
    }

    public String getNik() {
        return nik.get();
    }

    public void setNik(String value) {
        nik.set(value);
    }

    // Jenis Kelamin
    public StringProperty jenisKelaminProperty() {
        return jenisKelamin;
    }

    public String getJenisKelamin() {
        return jenisKelamin.get();
    }

    public void setJenisKelamin(String value) {
        jenisKelamin.set(value);
    }

    // Tanggal Lahir
    public ObjectProperty<LocalDate> tanggalLahirProperty() {
        return tanggalLahir;
    }

    public LocalDate getTanggalLahir() {
        return tanggalLahir.get();
    }

    public void setTanggalLahir(LocalDate value) {
        tanggalLahir.set(value);
    }

    // Telepon
    public StringProperty teleponProperty() {
        return telepon;
    }

    public String getTelepon() {
        return telepon.get();
    }

    public void setTelepon(String value) {
        telepon.set(value);
    }

    // Alamat
    public StringProperty alamatProperty() {
        return alamat;
    }

    public String getAlamat() {
        return alamat.get();
    }

    public void setAlamat(String value) {
        alamat.set(value);
    }

    // data pasien dianggap valid kalau semua kolom terisi (tanggal lahir juga tidak boleh kosong)
    @Override
    public boolean validate() {
        return terisi(getNama())
                && terisi(getNoPasien())
                && terisi(getNik())
                && terisi(getJenisKelamin())
                && getTanggalLahir() != null
                && terisi(getTelepon())
                && terisi(getAlamat());
    }

    // teks yg tampil saat objek ditampilkan: nama dan no. pasien
    @Override
    public String toString() {
        return getNama() + " (" + getNoPasien() + ")";
    }
}