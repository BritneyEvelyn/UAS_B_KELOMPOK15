package main.java.controller;

// interface yg isinya identitas klinik dan method utk menampilkan kuitansi transaksi
public interface Embrinelle {
    // nama klinik yg dipakai pada kuitansi
    String NAMA_KLINIK = "Embrinelle";

    // method utk menampilkan kuitansi pembayaran, isinya ditentukan class yg meng-implement interface ini
    void cetakKuitansi();
}
