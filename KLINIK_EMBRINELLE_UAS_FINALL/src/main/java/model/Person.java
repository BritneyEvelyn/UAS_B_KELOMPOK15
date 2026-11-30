package main.java.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

// class induk (abstract) utk semua jenis orang di klinik, punya id, nama, dan role
public abstract class Person {
    private int id;
    private final StringProperty nama = new SimpleStringProperty();
    private final StringProperty role = new SimpleStringProperty();

    // constructor utk mengisi id, nama, dan role
    public Person(int id, String nama, String role) {
        setId(id);
        setNama(nama);
        setRole(role);
    }

    // Abstract method
    public abstract boolean validate();

    // ID
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    // Nama
    public StringProperty namaProperty() { return nama; }
    public String getNama() { return nama.get(); }
    public void setNama(String value) { nama.set(value); }

    // Role
    public StringProperty roleProperty() { return role; }
    public String getRole() { return role.get(); }
    public void setRole(String value) { role.set(value); }

    // Validasi untuk class turunan
    protected static boolean terisi(String value) {
        return value != null && !value.trim().isEmpty();
    }

    @Override
    public String toString() {
        return getNama() + " (" + getRole() + ")";
    }
}
