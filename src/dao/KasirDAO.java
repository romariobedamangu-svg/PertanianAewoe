package dao;

import config.Koneksi;
import model.Kasir;

import java.sql.*;
import java.util.*;

public class KasirDAO implements Repository<Kasir> {

    @Override
    public void tambah(Kasir k) throws SQLException {
        String sql = "INSERT INTO kasir (nama, alamat, no_hp, shift) VALUES (?,?,?,?)";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getNama());
            ps.setString(2, k.getAlamat());
            ps.setString(3, k.getNoHp());
            ps.setString(4, k.getShift());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Kasir k) throws SQLException {
        String sql = "UPDATE kasir SET nama=?, alamat=?, no_hp=?, shift=? WHERE id=?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getNama());
            ps.setString(2, k.getAlamat());
            ps.setString(3, k.getNoHp());
            ps.setString(4, k.getShift());
            ps.setInt(5, k.getId());
            ps.executeUpdate();
        }
    }

    // kasir yang sudah punya transaksi tidak bisa dihapus (ON DELETE RESTRICT)
    @Override
    public void hapus(int id) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM kasir WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Kasir> semua() throws SQLException {
        List<Kasir> list = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM kasir ORDER BY nama")) {
            while (rs.next()) {
                list.add(new Kasir(rs.getInt("id"), rs.getString("nama"), rs.getString("alamat"),
                        rs.getString("no_hp"), rs.getString("shift")));
            }
        }
        return list;
    }
}
