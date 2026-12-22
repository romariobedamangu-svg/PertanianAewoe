package dao;

import config.Koneksi;
import model.Pelanggan;

import java.sql.*;
import java.util.*;

public class PelangganDAO implements Repository<Pelanggan> {

    @Override
    public void tambah(Pelanggan p) throws SQLException {
        String sql = "INSERT INTO pelanggan (nama, alamat, no_hp, tipe) VALUES (?,?,?,?)";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getAlamat());
            ps.setString(3, p.getNoHp());
            ps.setString(4, p.getTipe());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Pelanggan p) throws SQLException {
        String sql = "UPDATE pelanggan SET nama=?, alamat=?, no_hp=?, tipe=? WHERE id=?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getAlamat());
            ps.setString(3, p.getNoHp());
            ps.setString(4, p.getTipe());
            ps.setInt(5, p.getId());
            ps.executeUpdate();
        }
    }

    // transaksi lama tetap ada (pelanggan_id menjadi NULL / "Umum")
    @Override
    public void hapus(int id) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pelanggan WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Pelanggan> semua() throws SQLException {
        List<Pelanggan> list = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM pelanggan ORDER BY nama")) {
            while (rs.next()) {
                list.add(new Pelanggan(rs.getInt("id"), rs.getString("nama"), rs.getString("alamat"),
                        rs.getString("no_hp"), rs.getString("tipe")));
            }
        }
        return list;
    }
}
