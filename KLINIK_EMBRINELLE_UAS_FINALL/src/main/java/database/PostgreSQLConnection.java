package main.java.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// utk membuat koneksi ke database PostgreSQL
public class PostgreSQLConnection {
    // alamat database dan akun yg dipakai utk terhubung
    private static final String URL = "jdbc:postgresql://localhost:1126/Project_UAS_Sem3";
    private static final String USER = "Britney";
    private static final String PASSWORD = "Brit565656.,";

    // membuka koneksi baru ke database, error kalau driver PostgreSQL belum ada di folder lib
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL Driver jar missing from lib/ folder", e);
        }

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // pesan error untuk ditampilkan
    public static String getFriendlyMessage(SQLException e) {
        String state = e.getSQLState();
        if ("23505".equals(state)) {
            return "Data sudah ada (No. Pasien, kode CS, atau username tidak boleh kembar).";
        }
        if ("23503".equals(state)) {
            return "Data ini masih dipakai di data pemeriksaan, jadi tidak bisa dihapus.";
        }
        if (state != null && state.startsWith("08")) {
            return "Tidak bisa terhubung ke database. Pastikan PostgreSQL jalan dan sql/schema.sql sudah dieksekusi.";
        }
        return e.getMessage();
    }

        public static String getFriendlyMessage(Exception e) {
        if (e instanceof SQLException) {
            return getFriendlyMessage((SQLException) e);
        }

        return e.getMessage() != null
                ? e.getMessage()
                : "Terjadi kesalahan pada sistem.";
    }
}
