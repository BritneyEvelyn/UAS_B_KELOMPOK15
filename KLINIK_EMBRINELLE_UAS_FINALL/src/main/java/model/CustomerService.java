package main.java.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

// data Customer Service, turunan dari Person
public class CustomerService extends Person {
    private final StringProperty kodeCS = new SimpleStringProperty();
    private final StringProperty username = new SimpleStringProperty();
    private final StringProperty password = new SimpleStringProperty();
    private final StringProperty telepon = new SimpleStringProperty();
    private final StringProperty status = new SimpleStringProperty();

    // constructor utk mengisi data CS, role otomatis diisi "CS"
    public CustomerService(int id, String nama, String kodeCS, String username,
        String password, String telepon, String status)
    {
        super(id, nama, "CS");
        setKodeCS(kodeCS);
        setUsername(username);
        setPassword(password);
        setTelepon(telepon);
        setStatus(status);
    }

    // Kode CS
    public StringProperty kodeCSProperty() { return kodeCS; }
    public String getKodeCS() { return kodeCS.get(); }
    public void setKodeCS(String value) { kodeCS.set(value); }

    // Username
    public StringProperty usernameProperty() { return username; }
    public String getUsername() { return username.get(); }
    public void setUsername(String value) { username.set(value); }

    // Password
    public StringProperty passwordProperty() { return password; }
    public String getPassword() { return password.get(); }
    public void setPassword(String value) { password.set(value); }

    // Telepon
    public StringProperty teleponProperty() { return telepon; }
    public String getTelepon() { return telepon.get(); }
    public void setTelepon(String value) { telepon.set(value); }

    // Status
    public StringProperty statusProperty() { return status; }
    public String getStatus() { return status.get(); }
    public void setStatus(String value) { status.set(value); }

    // data CS dianggap valid kalau semua kolomnya terisi
    @Override
    public boolean validate() {
        return terisi(getNama()) && terisi(getKodeCS()) && terisi(getUsername())
            && terisi(getPassword()) && terisi(getTelepon()) && terisi(getStatus());
    }

    // teks yg tampil saat objek ditampilkan: nama dan kode CS
    @Override
    public String toString() {
        return getNama() + " (" + getKodeCS() + ")";
    }
}
