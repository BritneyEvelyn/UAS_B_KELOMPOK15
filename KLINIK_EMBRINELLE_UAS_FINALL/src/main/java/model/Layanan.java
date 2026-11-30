package main.java.model;

import java.text.NumberFormat;
import java.util.Locale;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

// model data layanan pemeriksaan (jenis pemeriksaan dan harganya)
public class Layanan {
    private int id;
    private final StringProperty jenisPemeriksaan = new SimpleStringProperty();
    private final IntegerProperty harga = new SimpleIntegerProperty();

    // constructor utk mengisi data layanan
    public Layanan(int id, String jenisPemeriksaan, int harga) {
        setId(id);
        setJenisPemeriksaan(jenisPemeriksaan);
        setHarga(harga);
    }

    // ID
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    // Jenis Pemeriksaan
    public StringProperty jenisPemeriksaanProperty() { return jenisPemeriksaan; }
    public String getJenisPemeriksaan() { return jenisPemeriksaan.get(); }
    public void setJenisPemeriksaan(String value) { jenisPemeriksaan.set(value); }

    // Harga
    public IntegerProperty hargaProperty() { return harga; }
    public int getHarga() { return harga.get(); }
    public void setHarga(int value) { harga.set(value); }

    // Format angka rupiah
    public static String rupiah(int value) {
        return NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(value);
    }

    // teks yg tampil saat layanan ditampilkan, yaitu jenis pemeriksaannya
    @Override
    public String toString() {
        return getJenisPemeriksaan();
    }
}
