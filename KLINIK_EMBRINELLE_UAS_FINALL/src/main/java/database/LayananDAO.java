package main.java.database;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import main.java.model.Layanan;

// utk mengambil data layanan dari database
public class LayananDAO {

    // mengambil semua data layanan, diurutkan berdasarkan ID
    public List<Layanan> getAllLayanan() throws SQLException {
        List<Layanan> layananList = new ArrayList<>();
        String sql = "SELECT id, jenis_pemeriksaan, harga FROM layanan ORDER BY id";

        try (Connection conn = PostgreSQLConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            // setiap baris hasilnya diubah menjadi objek Layanan
            while (rs.next()) {
                layananList.add(new Layanan(rs.getInt("id"),
                    rs.getString("jenis_pemeriksaan"), rs.getInt("harga")));
            }
        }
        return layananList;
    }
}
