package dao;

import config.Koneksi;
import model.Produk;

import java.sql.*;
import java.util.*;

public class ProdukDAO implements Repository<Produk> {

    @Override
    public void tambah(Produk p) throws SQLException {
        String sql = "INSERT INTO produk (kode, nama, kategori, harga, stok) VALUES (?,?,?,?,?)";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getKode());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getKategori());
            ps.setLong(4, p.getHarga());
            ps.setInt(5, p.getStok());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Produk p) throws SQLException {
        String sql = "UPDATE produk SET kode=?, nama=?, kategori=?, harga=?, stok=? WHERE id=?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getKode());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getKategori());
            ps.setLong(4, p.getHarga());
            ps.setInt(5, p.getStok());
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM produk WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Produk> semua() throws SQLException {
        List<Produk> list = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM produk ORDER BY nama")) {
            while (rs.next()) {
                list.add(new Produk(rs.getInt("id"), rs.getString("kode"), rs.getString("nama"),
                        rs.getString("kategori"), rs.getLong("harga"), rs.getInt("stok")));
            }
        }
        return list;
    }

    // Kode produk otomatis: PRD-001, PRD-002, ... (dilewati jika sudah dipakai)
    public String kodeBerikutnya() throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            int n;
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(id),0)+1 FROM produk")) {
                rs.next();
                n = rs.getInt(1);
            }
            while (sudahAda(c, format(n))) n++;
            return format(n);
        }
    }

    private static String format(int n) { return String.format("PRD-%03d", n); }

    private boolean sudahAda(Connection c, String kode) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM produk WHERE kode=?")) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }
}
