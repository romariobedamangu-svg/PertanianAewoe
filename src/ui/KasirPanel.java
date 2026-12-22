package ui;

import model.*;
import util.BisaDifilter;
import util.Rupiah;
import util.Struk;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

// Halaman transaksi: pilih barang -> keranjang -> bayar -> struk
public class KasirPanel extends HalamanPanel implements BisaDifilter {
    private final JTextField txtCari = Tema.field(new JTextField());
    private final JSpinner spQty = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
    private final DefaultTableModel mProduk = modelTabel("ID", "Kode", "Produk", "Harga", "Stok");
    private final JTable tProduk = new JTable(mProduk);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(mProduk);
    private final DefaultTableModel mKeranjang = modelTabel("Produk", "Harga", "Qty", "Subtotal");
    private final JTable tKeranjang = new JTable(mKeranjang);

    private final JComboBox<String> cbPelanggan = Tema.combo(new String[0]);
    private final JComboBox<String> cbKasir = Tema.combo(new String[0]);
    private final JComboBox<String> cbMetode = Tema.combo(Transaksi.DAFTAR_METODE);
    private final JTextField txtBayar = Tema.field(new JTextField());
    private final JLabel lblSubtotal = Tema.label("Rp 0", Tema.ui(Font.PLAIN, 14), Tema.TEKS);
    private final JLabel lblDiskon = Tema.label("Rp 0", Tema.ui(Font.PLAIN, 14), Tema.HIJAU);
    private final JLabel lblTotal = Tema.label("Rp 0", Tema.ui(Font.BOLD, 26), Tema.UTAMA);
    private final JLabel lblKembali = Tema.label("-", Tema.ui(Font.BOLD, 16), Tema.TEKS);

    private List<Produk> daftarProduk = new ArrayList<>();
    private List<Pelanggan> daftarPelanggan = new ArrayList<>();
    private List<Kasir> daftarKasir = new ArrayList<>();
    private final List<ItemKeranjang> keranjang = new ArrayList<>();
    private long subtotal, diskon, total;
    private boolean memuat = false;

    public KasirPanel() {
        setLayout(new BorderLayout(0, 14));
        add(judul("Transaksi Kasir", "pilih barang, masukkan ke keranjang, lalu bayar"), BorderLayout.NORTH);

        // ---------- kiri: daftar produk
        JButton btnTambah = Tema.tombol("Masukkan ke Keranjang", Tema.UTAMA);
        spQty.setFont(Tema.ui(Font.BOLD, 14));
        spQty.setPreferredSize(new Dimension(80, 36));
        JPanel bawahKiri = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bawahKiri.setOpaque(false);
        bawahKiri.add(Tema.label("Jumlah:", Tema.ui(Font.BOLD, 12), Tema.TEKS_REDUP));
        bawahKiri.add(spQty);
        bawahKiri.add(btnTambah);

        tProduk.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tProduk.setRowSorter(sorter);
        Tema.lebar(tProduk, 0, 40);
        Tema.lebar(tProduk, 1, 80);
        Tema.lebar(tProduk, 4, 70);
        Tema.Kartu kiri = new Tema.Kartu(new BorderLayout(0, 10), Tema.UTAMA);
        kiri.add(barisCari("Pilih Produk", txtCari), BorderLayout.NORTH);
        kiri.add(Tema.tabel(tProduk), BorderLayout.CENTER);
        kiri.add(bawahKiri, BorderLayout.SOUTH);

        // ---------- kanan: keranjang + pembayaran
        tKeranjang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Tema.lebar(tKeranjang, 2, 50);
        JButton btnHapusItem = Tema.tombol("Hapus Item", Tema.MERAH, true);
        JButton btnKosong = Tema.tombol("Kosongkan", Tema.TEKS_REDUP, true);
        JPanel aksiKeranjang = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksiKeranjang.setOpaque(false);
        aksiKeranjang.add(btnKosong);
        aksiKeranjang.add(btnHapusItem);
        Tema.Kartu kKeranjang = new Tema.Kartu(new BorderLayout(0, 10), Tema.KUNING);
        kKeranjang.add(judulKartu("Keranjang"), BorderLayout.NORTH);
        kKeranjang.add(Tema.tabel(tKeranjang), BorderLayout.CENTER);
        kKeranjang.add(aksiKeranjang, BorderLayout.SOUTH);

        JButton btnBayar = Tema.tombol("BAYAR & CETAK STRUK", Tema.HIJAU);
        btnBayar.setFont(Tema.ui(Font.BOLD, 14));
        btnBayar.setPreferredSize(new Dimension(100, 46));

        JPanel info = new JPanel(new GridBagLayout());
        info.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.gridy = 0; c.gridx = 0; c.insets = new Insets(0, 0, 8, 10); info.add(kolom("Pelanggan", cbPelanggan), c);
        c.gridx = 1; c.insets = new Insets(0, 0, 8, 0); info.add(kolom("Kasir", cbKasir), c);
        c.gridy = 1; c.gridx = 0; c.insets = new Insets(0, 0, 8, 10); info.add(kolom("Metode bayar", cbMetode), c);
        c.gridx = 1; c.insets = new Insets(0, 0, 8, 0); info.add(kolom("Uang diterima (Rp)", txtBayar), c);

        JPanel ringkas = new JPanel(new GridLayout(0, 2, 0, 4));
        ringkas.setOpaque(false);
        ringkas.add(Tema.label("Subtotal", Tema.ui(Font.PLAIN, 13), Tema.TEKS_REDUP));
        lblSubtotal.setHorizontalAlignment(SwingConstants.RIGHT);
        ringkas.add(lblSubtotal);
        ringkas.add(Tema.label("Diskon member", Tema.ui(Font.PLAIN, 13), Tema.TEKS_REDUP));
        lblDiskon.setHorizontalAlignment(SwingConstants.RIGHT);
        ringkas.add(lblDiskon);
        ringkas.add(Tema.label("TOTAL", Tema.ui(Font.BOLD, 13), Tema.TEKS));
        lblTotal.setHorizontalAlignment(SwingConstants.RIGHT);
        ringkas.add(lblTotal);
        ringkas.add(Tema.label("Kembalian", Tema.ui(Font.BOLD, 13), Tema.TEKS));
        lblKembali.setHorizontalAlignment(SwingConstants.RIGHT);
        ringkas.add(lblKembali);

        Tema.Kartu kBayar = new Tema.Kartu(new BorderLayout(0, 8), Tema.HIJAU);
        kBayar.add(info, BorderLayout.NORTH);
        kBayar.add(ringkas, BorderLayout.CENTER);
        kBayar.add(btnBayar, BorderLayout.SOUTH);

        JPanel kanan = new JPanel(new BorderLayout(0, 14));
        kanan.setOpaque(false);
        kanan.add(kKeranjang, BorderLayout.CENTER);
        kanan.add(kBayar, BorderLayout.SOUTH);

        JPanel tengah = new JPanel(new GridBagLayout());
        tengah.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;
        g.weighty = 1;
        g.gridx = 0; g.weightx = 0.5; g.insets = new Insets(0, 0, 0, 14);
        tengah.add(kiri, g);
        g.gridx = 1; g.weightx = 0.5; g.insets = new Insets(0, 0, 0, 0);
        tengah.add(kanan, g);
        add(tengah, BorderLayout.CENTER);

        // ---------- aksi
        btnTambah.addActionListener(e -> masukkanKeKeranjang());
        btnHapusItem.addActionListener(e -> hapusItem());
        btnKosong.addActionListener(e -> { keranjang.clear(); muatKeranjang(); });
        btnBayar.addActionListener(e -> bayar());
        Tema.saatBerubah(txtCari, () -> filter(txtCari.getText()));
        tProduk.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) masukkanKeKeranjang(); }
        });
        cbPelanggan.addActionListener(e -> { if (!memuat) hitung(); });
        cbMetode.addActionListener(e -> { if (!memuat) hitung(); });
        Tema.saatBerubah(txtBayar, this::hitungKembali);
    }

    @Override
    public void filter(String kriteria) {
        sorter.setRowFilter(kriteria == null || kriteria.isBlank() ? null
                : RowFilter.regexFilter("(?i)" + Pattern.quote(kriteria.trim())));
    }

    private Produk produkTerpilih() {
        int r = tProduk.getSelectedRow();
        if (r < 0) return null;
        int id = (int) mProduk.getValueAt(tProduk.convertRowIndexToModel(r), 0);
        for (Produk p : daftarProduk) if (p.getId() == id) return p;
        return null;
    }

    private void masukkanKeKeranjang() {
        Produk p = produkTerpilih();
        if (p == null) {
            peringatan("Pilih produk di tabel dulu.");
            return;
        }
        int qty = (int) spQty.getValue();
        ItemKeranjang ada = null;
        for (ItemKeranjang it : keranjang) if (it.getProduk().getId() == p.getId()) ada = it;
        int sudah = ada == null ? 0 : ada.getQty();
        if (sudah + qty > p.getStok()) {
            peringatan("Stok \"" + p.getNama() + "\" tidak cukup.\nStok tersedia: " + p.getStok()
                    + (sudah > 0 ? " (di keranjang sudah " + sudah + ")" : ""));
            return;
        }
        if (ada == null) keranjang.add(new ItemKeranjang(p, qty));
        else ada.setQty(sudah + qty);
        spQty.setValue(1);
        muatKeranjang();
    }

    private void hapusItem() {
        int r = tKeranjang.getSelectedRow();
        if (r < 0) {
            peringatan("Pilih item di keranjang dulu.");
            return;
        }
        keranjang.remove(r);
        muatKeranjang();
    }

    private void muatKeranjang() {
        mKeranjang.setRowCount(0);
        for (ItemKeranjang it : keranjang)
            mKeranjang.addRow(new Object[]{it.getProduk().getNama(), it.getProduk().getHarga(), it.getQty(), it.subtotal()});
        hitung();
    }

    private Pelanggan pelangganDipilih() {
        int i = cbPelanggan.getSelectedIndex();   // 0 = Umum
        return i <= 0 || i > daftarPelanggan.size() ? null : daftarPelanggan.get(i - 1);
    }

    private void hitung() {
        subtotal = 0;
        for (ItemKeranjang it : keranjang) subtotal += it.subtotal();
        Pelanggan pl = pelangganDipilih();
        diskon = pl == null ? 0 : subtotal * pl.diskonPersen() / 100;
        total = subtotal - diskon;
        lblSubtotal.setText(Rupiah.format(subtotal));
        lblDiskon.setText(diskon > 0 ? "-" + Rupiah.format(diskon) : "Rp 0");
        lblTotal.setText(Rupiah.format(total));
        boolean tunai = Transaksi.TUNAI.equals(cbMetode.getSelectedItem());
        txtBayar.setEnabled(tunai);
        if (!tunai) txtBayar.setText(String.valueOf(total));   // non-tunai: dianggap pas
        hitungKembali();
    }

    private void hitungKembali() {
        try {
            long bayar = Rupiah.baca(txtBayar.getText());
            if (txtBayar.getText().trim().isEmpty()) {
                lblKembali.setText("-");
                lblKembali.setForeground(Tema.TEKS);
            } else if (bayar < total) {
                lblKembali.setText("Kurang " + Rupiah.format(total - bayar));
                lblKembali.setForeground(Tema.MERAH);
            } else {
                lblKembali.setText(Rupiah.format(bayar - total));
                lblKembali.setForeground(Tema.HIJAU);
            }
        } catch (NumberFormatException ex) {
            lblKembali.setText("Angka tidak valid");
            lblKembali.setForeground(Tema.MERAH);
        }
    }

    private void bayar() {
        try {
            if (keranjang.isEmpty()) {
                peringatan("Keranjang masih kosong.");
                return;
            }
            int ik = cbKasir.getSelectedIndex();
            if (ik < 0) {
                peringatan("Pilih kasir dulu.\nJika kosong, tambahkan di menu Kasir.");
                return;
            }
            if (txtBayar.getText().trim().isEmpty()) {
                peringatan("Isi uang yang diterima.");
                return;
            }
            long bayar = Rupiah.baca(txtBayar.getText());
            if (bayar < total) {
                peringatan("Uang diterima kurang " + Rupiah.format(total - bayar) + ".");
                return;
            }
            Pelanggan pl = pelangganDipilih();
            Kasir ks = daftarKasir.get(ik);
            String metode = (String) cbMetode.getSelectedItem();
            Transaksi t = new Transaksi(pl == null ? 0 : pl.getId(), ks.getId(), subtotal, diskon, bayar, metode);
            String nota = transaksiDao.simpan(t, keranjang);
            t.setNoNota(nota);
            t.setTampilan(pl == null ? "Umum" : pl.getNama(), ks.getNama(), 0);

            List<DetailTransaksi> detail = new ArrayList<>();
            for (ItemKeranjang it : keranjang)
                detail.add(new DetailTransaksi(it.getProduk().getNama(), it.getProduk().getHarga(), it.getQty()));
            String struk = Struk.buat(t, detail);

            keranjang.clear();
            txtBayar.setText("");
            refresh();   // stok & daftar produk diperbarui
            StrukDialog.tampil(this, "Transaksi Berhasil - " + nota, struk, nota + ".txt");
        } catch (NumberFormatException ex) {
            peringatan("Uang diterima terlalu besar atau bukan angka.");
        } catch (Exception ex) {
            error("Gagal menyimpan transaksi: " + ex.getMessage());
            refresh();
        }
    }

    @Override
    public void refresh() {
        try {
            muat(produkDao.semua(), pelangganDao.semua(), kasirDao.semua());
        } catch (Exception ex) {
            error("Gagal memuat data: " + ex.getMessage());
        }
    }

    public void muat(List<Produk> produk, List<Pelanggan> pelanggan, List<Kasir> kasir) {
        memuat = true;
        int pilihPel = cbPelanggan.getSelectedIndex(), pilihKasir = cbKasir.getSelectedIndex();
        daftarProduk = produk;
        daftarPelanggan = pelanggan;
        daftarKasir = kasir;

        mProduk.setRowCount(0);
        for (Produk p : produk) mProduk.addRow(new Object[]{p.getId(), p.getKode(), p.getNama(), p.getHarga(), p.getStok()});

        cbPelanggan.removeAllItems();
        cbPelanggan.addItem("Umum (tanpa data)");
        for (Pelanggan p : pelanggan) cbPelanggan.addItem(p.toString());
        cbKasir.removeAllItems();
        for (Kasir k : kasir) cbKasir.addItem(k.getNama());
        if (pilihPel >= 0 && pilihPel < cbPelanggan.getItemCount()) cbPelanggan.setSelectedIndex(pilihPel);
        if (pilihKasir >= 0 && pilihKasir < cbKasir.getItemCount()) cbKasir.setSelectedIndex(pilihKasir);

        // keranjang disesuaikan dengan data terbaru (produk dihapus / stok berubah)
        keranjang.removeIf(it -> {
            for (Produk p : produk) if (p.getId() == it.getProduk().getId()) return false;
            return true;
        });
        for (int i = 0; i < keranjang.size(); i++) {
            ItemKeranjang lama = keranjang.get(i);
            for (Produk p : produk) {
                if (p.getId() == lama.getProduk().getId()) {
                    keranjang.set(i, new ItemKeranjang(p, Math.min(lama.getQty(), Math.max(1, p.getStok()))));
                    break;
                }
            }
        }
        memuat = false;
        muatKeranjang();
    }
}
