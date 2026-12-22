package config;

import java.sql.*;

public class Koneksi {
    private static final String URL  = "jdbc:mysql://localhost:3306/pertanian_db?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASS = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // Tes koneksi: mengembalikan null jika berhasil, atau pesan error jika gagal
    public static String cekKoneksi() {
        try (Connection c = getConnection()) {
            System.out.println("[OK] Koneksi ke MySQL berhasil! " + c.getCatalog());
            return null;
        } catch (SQLException e) {
            System.err.println("[GAGAL] Koneksi gagal: " + e.getMessage());
            return e.getMessage();
        }
    }

    public static String getUrl()  { return URL.substring(0, URL.indexOf('?')); }
    public static String getUser() { return USER; }
}
