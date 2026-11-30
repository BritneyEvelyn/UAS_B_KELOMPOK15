package main.java.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import main.java.model.CustomerService;
import main.java.model.Layanan;
import main.java.model.Pasien;
import main.java.model.Pemeriksaan;

//  utk mengakses tabel pemeriksaan di database, yaitu ambil, simpan, ubah, dan hapus
public class PemeriksaanDAO {

    // mengambil semua data pemeriksaan beserta data pasien, CS, dan layanannya, diurutkan dari ID terbesar
    // Semua pemeriksaan (tanpa filter CS).
    public List<Pemeriksaan> getAllPemeriksaan() throws SQLException {
        return queryPemeriksaan(null);
    }

    // Hanya pemeriksaan yang dikelola CS tertentu (CS lain tidak ikut terbaca).
    public List<Pemeriksaan> getPemeriksaanByCs(int csId) throws SQLException {
        return queryPemeriksaan(csId);
    }

    private List<Pemeriksaan> queryPemeriksaan(Integer csId) throws SQLException {
        List<Pemeriksaan> list = new ArrayList<>();

        String sql = "SELECT pm.id, pm.permintaan_hasil, pm.jadwal_hasil, pm.perujuk, " +
                "pm.metode_pembayaran, pm.total_biaya, pm.diskon, pm.biaya_dibayar, " +
                "pm.no_kuitansi, pm.tgl_waktu, " +
                "pp.id AS ppid, pp.nama AS ppnama, ps.no_pasien, ps.nik, ps.jenis_kelamin, " +
                "ps.tanggal_lahir, ps.telepon AS pstelp, ps.alamat, " +
                "cp.id AS cpid, cp.nama AS cpnama, c.kode_cs, c.username, " +
                "c.telepon AS ctelp, c.status, " +
                "l.id AS lid, l.jenis_pemeriksaan, l.harga " +
                "FROM pemeriksaan pm " +
                "INNER JOIN klinik_person pp ON pm.pasien = pp.id " +
                "INNER JOIN klinik_pasien ps ON pm.pasien = ps.pasien_id " +
                "INNER JOIN klinik_person cp ON pm.cs = cp.id " +
                "INNER JOIN klinik_cs c ON pm.cs = c.cs_id " +
                "INNER JOIN layanan l ON pm.layanan = l.id " +
                (csId == null ? "" : "WHERE pm.cs = ? ") +
                "ORDER BY pm.id DESC";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (csId != null) {
                stmt.setInt(1, csId);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    // membentuk objek Pasien, CS, dan Layanan dari satu baris hasil query
                    Pasien pasien = new Pasien(
                            rs.getInt("ppid"),
                            rs.getString("ppnama"),
                            rs.getString("no_pasien"),
                            rs.getString("nik"),
                            rs.getString("jenis_kelamin"),
                            rs.getObject("tanggal_lahir", LocalDate.class),
                            rs.getString("pstelp"),
                            rs.getString("alamat")
                    );

                    // CS dibuat hanya kalau datanya ada, password dikosongkan karena tidak ikut diambil dari database
                    CustomerService cs = null;

                    if (rs.getObject("cpid") != null) {
                        cs = new CustomerService(
                                rs.getInt("cpid"),
                                rs.getString("cpnama"),
                                rs.getString("kode_cs"),
                                rs.getString("username"),
                                "",
                                rs.getString("ctelp"),
                                rs.getString("status")
                        );
                    }

                    Layanan layanan = new Layanan(
                            rs.getInt("lid"),
                            rs.getString("jenis_pemeriksaan"),
                            rs.getInt("harga")
                    );

                    // menggabungkan semuanya menjadi satu objek Pemeriksaan lalu dimasukkan ke daftar
                    list.add(new Pemeriksaan(
                            rs.getInt("id"),
                            pasien,
                            cs,
                            layanan,
                            rs.getString("permintaan_hasil"),
                            rs.getString("jadwal_hasil"),
                            rs.getString("perujuk"),
                            rs.getString("metode_pembayaran"),
                            rs.getInt("total_biaya"),
                            rs.getInt("diskon"),
                            rs.getInt("biaya_dibayar"),
                            rs.getString("no_kuitansi"),
                            rs.getObject("tgl_waktu", LocalDateTime.class)
                    ));
                }
            }
        }

        return list;
    }

    // mengambil pemeriksaan milik satu pasien, caranya ambil semua data lalu buang yg bukan milik pasien tsb
    public List<Pemeriksaan> getPemeriksaanPasien(int pasienId) throws SQLException {
        List<Pemeriksaan> list = getAllPemeriksaan();
        list.removeIf(item -> item.getPasien().getId() != pasienId);
        return list;
    }

    // Pendaftaran pemeriksaan dilakukan oleh Customer Service yang sedang login.
    public void savePemeriksaan(Pemeriksaan p) throws SQLException {
        String sql = "INSERT INTO pemeriksaan (pasien, cs, layanan, permintaan_hasil, " +
                "jadwal_hasil, perujuk, metode_pembayaran, total_biaya, diskon, " +
                "biaya_dibayar, no_kuitansi, tgl_waktu) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, p.getPasien().getId());
            stmt.setInt(2, p.getCustomerService().getId());
            stmt.setInt(3, p.getLayanan().getId());
            stmt.setString(4, p.getPermintaanHasil());
            stmt.setString(5, p.getJadwalHasil());
            stmt.setString(6, p.getPerujuk());
            stmt.setString(7, p.getMetodePembayaran());
            stmt.setInt(8, p.getTotalBiaya());
            stmt.setInt(9, p.getDiskon());
            stmt.setInt(10, p.getBiayaDibayar());
            stmt.setString(11, p.getNoKuitansi());
            stmt.setObject(12, p.getTglWaktu());

            stmt.executeUpdate();

            // ID yg dibuat database diambil lagi lalu dipasang ke objek pemeriksaan
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    p.setId(keys.getInt(1));
                }
            }
        }
    }

    // Saat CS memperbarui pemeriksaan, CS yang login menjadi pengelola.
    public void updatePemeriksaan(Pemeriksaan p) throws SQLException {
        String sql = "UPDATE pemeriksaan SET cs = ?, layanan = ?, permintaan_hasil = ?, " +
                "jadwal_hasil = ?, perujuk = ?, metode_pembayaran = ?, " +
                "total_biaya = ?, diskon = ?, biaya_dibayar = ? WHERE id = ?";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, p.getCustomerService().getId());
            stmt.setInt(2, p.getLayanan().getId());
            stmt.setString(3, p.getPermintaanHasil());
            stmt.setString(4, p.getJadwalHasil());
            stmt.setString(5, p.getPerujuk());
            stmt.setString(6, p.getMetodePembayaran());
            stmt.setInt(7, p.getTotalBiaya());
            stmt.setInt(8, p.getDiskon());
            stmt.setInt(9, p.getBiayaDibayar());
            stmt.setInt(10, p.getId());

            // kalau tidak ada baris yg berubah, berarti datanya tidak ada lagi (mungkin sudah dihapus)
            if (stmt.executeUpdate() == 0) {
                throw new SQLException(
                        "Data pemeriksaan tidak ditemukan atau sudah dihapus."
                );
            }
        }
    }

    // menghapus data pemeriksaan berdasarkan ID
    public void deletePemeriksaan(int id) throws SQLException {
        String sql = "DELETE FROM pemeriksaan WHERE id = ?";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            // kalau tidak ada baris yg terhapus, berarti datanya tidak ada lagi
            if (stmt.executeUpdate() == 0) {
                throw new SQLException(
                        "Data pemeriksaan tidak ditemukan atau sudah dihapus."
                );
            }
        }
    }
}