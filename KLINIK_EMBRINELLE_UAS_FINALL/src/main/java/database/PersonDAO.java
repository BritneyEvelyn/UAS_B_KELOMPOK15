package main.java.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import main.java.model.CustomerService;
import main.java.model.Pasien;
import main.java.model.Person;

// utk mengakses data person (pasien dan CS) di database, yaitu ambil, simpan, ubah, hapus, dan cek login
public class PersonDAO {

    // query dasar utk mengambil data pasien (gabungan tabel klinik_person dan klinik_pasien)
    private static final String SELECT_PASIEN =
            "SELECT p.id, p.nama, ps.no_pasien, ps.nik, " +
            "ps.jenis_kelamin, ps.tanggal_lahir, ps.telepon, " +
            "ps.alamat " +
            "FROM klinik_person p " +
            "JOIN klinik_pasien ps ON p.id = ps.pasien_id ";

    // query dasar utk mengambil data CS (gabungan tabel klinik_person dan klinik_cs)
    private static final String SELECT_CS =
            "SELECT p.id, p.nama, c.kode_cs, c.username, " +
            "c.password, c.telepon, c.status " +
            "FROM klinik_person p " +
            "JOIN klinik_cs c ON p.id = c.cs_id ";

    // mengubah satu baris hasil query menjadi objek Pasien
    private Pasien mapPasien(ResultSet rs) throws SQLException {
        return new Pasien(
                rs.getInt("id"),
                rs.getString("nama"),
                rs.getString("no_pasien"),
                rs.getString("nik"),
                rs.getString("jenis_kelamin"),
                rs.getObject("tanggal_lahir", LocalDate.class),
                rs.getString("telepon"),
                rs.getString("alamat")
        );
    }

    // mengubah satu baris hasil query menjadi objek CustomerService
    private CustomerService mapCS(ResultSet rs) throws SQLException {
        return new CustomerService(
                rs.getInt("id"),
                rs.getString("nama"),
                rs.getString("kode_cs"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("telepon"),
                rs.getString("status")
        );
    }

    // mencari pasien berdasarkan nomor pasien, hasilnya null kalau tidak ditemukan
    public Pasien findPasienByNoPasien(String noPasien) throws SQLException {
        String sql = SELECT_PASIEN + "WHERE ps.no_pasien = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, noPasien.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? mapPasien(rs) : null;
            }
        }
    }

    // mencari CS berdasarkan username lalu mencocokkan passwordnya, hasilnya null kalau tidak cocok
    public CustomerService findCS(String username, String password)
            throws SQLException {

        String sql = SELECT_CS + "WHERE TRIM(c.username) = ?";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    CustomerService cs = mapCS(rs);
                    String storedPassword = cs.getPassword();

                    // memeriksa password yg diinput dgn password yg tersimpan di database
                    if (!PasswordUtil.verify(password, storedPassword)) {
                        return null;
                    }

                    // kalau password di database masih format lama, diubah jadi hash BCrypt setelah login berhasil
                    upgradeLegacyPassword(
                            conn, "klinik_cs", "cs_id",
                            cs.getId(), storedPassword, password
                    );

                    return cs;
                }
            }
        }

        return null;
    }

    // mengganti password lama (yg belum BCrypt) di database dgn hash BCrypt yg baru
    private void upgradeLegacyPassword(
            Connection conn,
            String table,
            String idColumn,
            int id,
            String storedPassword,
            String rawPassword
    ) throws SQLException {

        if (PasswordUtil.isHashed(storedPassword)) {
            return;
        }

        String sql = "UPDATE " + table +
                " SET password = ? WHERE " + idColumn + " = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, PasswordUtil.hash(rawPassword));
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
        }
    }

    // mengambil semua data pasien, diurutkan berdasarkan nomor pasien
    public List<Pasien> getAllPasien() throws SQLException {
        List<Pasien> personList = new ArrayList<>();

        String sql = SELECT_PASIEN + "ORDER BY ps.no_pasien";

        try (Connection conn = PostgreSQLConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                personList.add(mapPasien(rs));
            }
        }

        return personList;
    }

    // mengambil semua data CS, diurutkan berdasarkan kode CS
    public List<CustomerService> getAllCS() throws SQLException {
        List<CustomerService> personList = new ArrayList<>();

        String sql = SELECT_CS + "ORDER BY c.kode_cs";

        try (Connection conn = PostgreSQLConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                personList.add(mapCS(rs));
            }
        }

        return personList;
    }

    // menyimpan person baru: masuk ke tabel klinik_person dulu, lalu ke tabel pasien atau CS sesuai jenisnya
    public void savePerson(Person person) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            // auto-commit dimatikan agar semua proses simpan dianggap satu kesatuan (berhasil semua atau dibatalkan semua)
            conn.setAutoCommit(false);

            try {
                // insert ke klinik_person dulu utk mendapatkan ID person yg baru
                String query =
                        "INSERT INTO klinik_person (nama, role) VALUES (?, ?)";

                try (PreparedStatement pstmt = conn.prepareStatement(
                        query, Statement.RETURN_GENERATED_KEYS)) {

                    pstmt.setString(1, person.getNama());
                    pstmt.setString(2, person.getRole());
                    pstmt.executeUpdate();

                    try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {

                        if (!generatedKeys.next()) {
                            throw new SQLException("ID person gagal dibuat.");
                        }

                        // ID person yg baru dibuat dipakai utk data di tabel pasien atau CS
                        int personId = generatedKeys.getInt(1);

                        // data detail disimpan sesuai jenis person-nya: Pasien atau Customer Service
                        if (person instanceof Pasien) {
                            Pasien p = (Pasien) person;

                            String subSql =
                                    "INSERT INTO klinik_pasien " +
                                    "(pasien_id, no_pasien, nik, " +
                                    "jenis_kelamin, tanggal_lahir, telepon, " +
                                    "alamat) " +
                                    "VALUES (?, ?, ?, ?, ?, ?, ?)";

                            try (PreparedStatement subStmt =
                                         conn.prepareStatement(subSql)) {

                                subStmt.setInt(1, personId);
                                subStmt.setString(2, p.getNoPasien());
                                subStmt.setString(3, p.getNik());
                                subStmt.setString(4, p.getJenisKelamin());
                                subStmt.setObject(5, p.getTanggalLahir());
                                subStmt.setString(6, p.getTelepon());
                                subStmt.setString(7, p.getAlamat());

                                subStmt.executeUpdate();
                            }

                        } else if (person instanceof CustomerService) {
                            // utk CS, password di-hash dulu (kalau belum berbentuk hash) sebelum disimpan
                            CustomerService c = (CustomerService) person;

                            String subSql =
                                    "INSERT INTO klinik_cs " +
                                    "(cs_id, kode_cs, username, password, " +
                                    "telepon, status) " +
                                    "VALUES (?, ?, ?, ?, ?, ?)";

                            try (PreparedStatement subStmt =
                                         conn.prepareStatement(subSql)) {

                                subStmt.setInt(1, personId);
                                subStmt.setString(2, c.getKodeCS());
                                subStmt.setString(3, c.getUsername());
                                subStmt.setString(
                                        4, PasswordUtil.hashIfNeeded(c.getPassword())
                                );
                                subStmt.setString(5, c.getTelepon());
                                subStmt.setString(6, c.getStatus());

                                subStmt.executeUpdate();
                            }
                        }
                    }
                }
                // semua proses berhasil, perubahan disimpan permanen
                conn.commit();
            } catch (SQLException e) {
                // kalau ada yg gagal, semua perubahan dibatalkan
                conn.rollback();
                throw e;
            }
        }
    }

    // mengubah data person
    public void updatePerson(Person person, int id) throws SQLException {

        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                String sql =
                        "UPDATE klinik_person SET nama = ? WHERE id = ?";

                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, person.getNama());
                    pstmt.setInt(2, id);
                    pstmt.executeUpdate();
                }

                if (person instanceof Pasien) {
                    Pasien p = (Pasien) person;

                    String subSql =
                            "UPDATE klinik_pasien SET " +
                            "no_pasien = ?, nik = ?, jenis_kelamin = ?, " +
                            "tanggal_lahir = ?, telepon = ?, alamat = ? " +
                            "WHERE pasien_id = ?";

                    try (PreparedStatement subStmt =
                                 conn.prepareStatement(subSql)) {

                        subStmt.setString(1, p.getNoPasien());
                        subStmt.setString(2, p.getNik());
                        subStmt.setString(3, p.getJenisKelamin());
                        subStmt.setObject(4, p.getTanggalLahir());
                        subStmt.setString(5, p.getTelepon());
                        subStmt.setString(6, p.getAlamat());
                        subStmt.setInt(7, id);

                        subStmt.executeUpdate();
                    }

                } else if (person instanceof CustomerService) {
                    // password di-hash kalau belum berbentuk hash
                    CustomerService c = (CustomerService) person;

                    String subSql =
                            "UPDATE klinik_cs SET kode_cs = ?, username = ?, " +
                            "password = ?, telepon = ?, status = ? " +
                            "WHERE cs_id = ?";

                    try (PreparedStatement subStmt =
                                 conn.prepareStatement(subSql)) {

                        subStmt.setString(1, c.getKodeCS());
                        subStmt.setString(2, c.getUsername());
                        subStmt.setString(
                                3, PasswordUtil.hashIfNeeded(c.getPassword())
                        );
                        subStmt.setString(4, c.getTelepon());
                        subStmt.setString(5, c.getStatus());
                        subStmt.setInt(6, id);

                        subStmt.executeUpdate();
                    }
                }
                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // menghapus data person berdasarkan ID (bisa gagal kalau datanya masih dipakai di data pemeriksaan)
    public void deletePerson(int id) throws SQLException {
        String sql = "DELETE FROM klinik_person WHERE id = ?";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}