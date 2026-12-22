package dao;

import config.Koneksi;
import model.DetailTransaksi;
import model.ItemKeranjang;
import model.Transaksi;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

// Transaksi + detail + pengurangan stok disimpan bersamaan dalam satu transaksi database
public class TransaksiDAO {

    // Menyimpan nota, detailnya, dan mengurangi stok. Mengembalikan nomor nota.
    public String simpan(Transaksi t, List<ItemKeranjang> items) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                String nota = notaBerikutnya(c, t.getWaktu().toLocalDate());
                int idBaru;
                String sql = "INSERT INTO transaksi (no_nota, waktu, pelanggan_id, kasir_id, subtotal, diskon, " +
                        "total, bayar, kembali, metode) VALUES (?,?,?,?,?,?,?,?,?,?)";
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, nota);
                    ps.setTimestamp(2, Timestamp.valueOf(t.getWaktu()));
                    if (t.getPelangganId() > 0) ps.setInt(3, t.getPelangganId());
                    else ps.setNull(3, Types.INTEGER);
                    ps.setInt(4, t.getKasirId());
                    ps.setLong(5, t.getSubtotal());
                    ps.setLong(6, t.getDiskon());
                    ps.setLong(7, t.getTotal());
                    ps.setLong(8, t.getBayar());
                    ps.setLong(9, t.getKembali());
                    ps.setString(10, t.getMetode());
                    ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) {
                        k.next();
                        idBaru = k.getInt(1);
                    }
                }
                for (ItemKeranjang it : items) {
                    // stok hanya berkurang jika masih cukup (aman dari dua kasir yang menjual barang yang sama)
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE produk SET stok = stok - ? WHERE id=? AND stok >= ?")) {
                        ps.setInt(1, it.getQty());
                        ps.setInt(2, it.getProduk().getId());
                        ps.setInt(3, it.getQty());
                        if (ps.executeUpdate() == 0)
                            throw new SQLException("Stok \"" + it.getProduk().getNama() + "\" tidak cukup.");
                    }
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO detail_transaksi (transaksi_id, produk_id, harga, qty, subtotal) VALUES (?,?,?,?,?)")) {
                        ps.setInt(1, idBaru);
                        ps.setInt(2, it.getProduk().getId());
                        ps.setLong(3, it.getProduk().getHarga());
                        ps.setInt(4, it.getQty());
                        ps.setLong(5, it.subtotal());
                        ps.executeUpdate();
                    }
                }
                c.commit();
                return nota;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // Nota otomatis: INV-20261211-0001 (nomor urut per hari)
    private String notaBerikutnya(Connection c, LocalDate tanggal) throws SQLException {
        String awalan = "INV-" + tanggal.format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COALESCE(MAX(CAST(SUBSTRING(no_nota, ?) AS UNSIGNED)),0)+1 FROM transaksi WHERE no_nota LIKE ?")) {
            ps.setInt(1, awalan.length() + 1);
            ps.setString(2, awalan + "%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return awalan + String.format("%04d", rs.getInt(1));
            }
        }
    }

    // Membatalkan nota: stok dikembalikan, detail ikut terhapus (ON DELETE CASCADE)
    public void batalkan(int id) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE produk p JOIN detail_transaksi d ON d.produk_id = p.id " +
                        "SET p.stok = p.stok + d.qty WHERE d.transaksi_id=?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM transaksi WHERE id=?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<Transaksi> semua() throws SQLException {
        List<Transaksi> list = new ArrayList<>();
        String sql = "SELECT t.*, p.nama AS nama_pelanggan, k.nama AS nama_kasir, " +
                "(SELECT COALESCE(SUM(d.qty),0) FROM detail_transaksi d WHERE d.transaksi_id = t.id) AS jml " +
                "FROM transaksi t " +
                "LEFT JOIN pelanggan p ON p.id = t.pelanggan_id " +
                "JOIN kasir k ON k.id = t.kasir_id " +
                "ORDER BY t.waktu DESC, t.id DESC";
        try (Connection c = Koneksi.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Transaksi t = new Transaksi(rs.getInt("id"), rs.getString("no_nota"),
                        rs.getTimestamp("waktu").toLocalDateTime(), rs.getInt("pelanggan_id"), rs.getInt("kasir_id"),
                        rs.getLong("subtotal"), rs.getLong("diskon"), rs.getLong("total"),
                        rs.getLong("bayar"), rs.getLong("kembali"), rs.getString("metode"));
                t.setTampilan(rs.getString("nama_pelanggan"), rs.getString("nama_kasir"), rs.getInt("jml"));
                list.add(t);
            }
        }
        return list;
    }

    public List<DetailTransaksi> detail(int transaksiId) throws SQLException {
        List<DetailTransaksi> list = new ArrayList<>();
        String sql = "SELECT d.*, p.nama FROM detail_transaksi d JOIN produk p ON p.id = d.produk_id " +
                "WHERE d.transaksi_id=? ORDER BY d.id";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, transaksiId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    list.add(new DetailTransaksi(rs.getInt("id"), rs.getInt("transaksi_id"), rs.getString("nama"),
                            rs.getLong("harga"), rs.getInt("qty")));
            }
        }
        return list;
    }

    // produk terlaris (jumlah terjual), terbanyak dulu
    public Map<String, Long> terlaris(int batas) throws SQLException {
        Map<String, Long> peta = new LinkedHashMap<>();
        String sql = "SELECT p.nama, SUM(d.qty) AS jml FROM detail_transaksi d JOIN produk p ON p.id = d.produk_id " +
                "GROUP BY p.id, p.nama ORDER BY jml DESC, p.nama LIMIT ?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) peta.put(rs.getString("nama"), rs.getLong("jml"));
            }
        }
        return peta;
    }
}
