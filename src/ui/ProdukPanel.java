package ui;

import model.Produk;
import util.BisaDifilter;
import util.Rupiah;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.regex.Pattern;

public class ProdukPanel extends HalamanPanel implements BisaDifilter {
    private final JTextField txtKode = Tema.field(new JTextField());
    private final JTextField txtNama = Tema.field(new JTextField());
    private final JTextField txtKategori = Tema.field(new JTextField());
    private final JTextField txtHarga = Tema.field(new JTextField());
    private final JTextField txtStok = Tema.field(new JTextField());
    private final JTextField txtCari = Tema.field(new JTextField());
    private final DefaultTableModel model = modelTabel("ID", "Kode", "Nama Produk", "Kategori", "Harga", "Stok", "Status");
    private final JTable tabel = new JTable(model);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    private int idTerpilih = -1;

    public ProdukPanel() {
        setLayout(new BorderLayout(0, 14));
        add(judul("Data Produk", "kelola barang, harga, dan stok"), BorderLayout.NORTH);

        // --- form input
        Tema.Kartu form = new Tema.Kartu(new GridBagLayout(), Tema.UTAMA);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 10, 12);
        c.gridy = 0; c.gridx = 0; form.add(kolom("Kode produk", txtKode), c);
        c.gridx = 1; c.gridwidth = 2; form.add(kolom("Nama produk", txtNama), c);
        c.gridx = 3; c.gridwidth = 1; c.insets = new Insets(0, 0, 10, 0); form.add(kolom("Kategori", txtKategori), c);
        c.gridy = 1; c.gridx = 0; c.insets = new Insets(0, 0, 10, 12); form.add(kolom("Harga (Rp)", txtHarga), c);
        c.gridx = 1; form.add(kolom("Stok", txtStok), c);

        JButton btnTambah = Tema.tombol("Tambah", Tema.UTAMA);
        JButton btnUbah = Tema.tombol("Ubah", Tema.BIRU);
        JButton btnHapus = Tema.tombol("Hapus", Tema.MERAH);
        JButton btnReset = Tema.tombol("Reset", Tema.TEKS_REDUP, true);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(btnReset); tombol.add(btnHapus); tombol.add(btnUbah); tombol.add(btnTambah);
        c.gridy = 2; c.gridx = 0; c.gridwidth = 4; c.insets = new Insets(0, 0, 0, 0);
        form.add(tombol, c);

        // --- tabel + kotak cari
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowSorter(sorter);
        Tema.lebar(tabel, 0, 50);
        Tema.lebar(tabel, 1, 90);
        Tema.lebar(tabel, 5, 70);
        Tema.lebar(tabel, 6, 100);
        Tema.Kartu kTabel = new Tema.Kartu(new BorderLayout(0, 10));
        kTabel.add(barisCari("Daftar Produk", txtCari), BorderLayout.NORTH);
        kTabel.add(Tema.tabel(tabel), BorderLayout.CENTER);

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setOpaque(false);
        isi.add(form, BorderLayout.NORTH);
        isi.add(kTabel, BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);

        btnTambah.addActionListener(e -> simpan(false));
        btnUbah.addActionListener(e -> simpan(true));
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> reset());
        Tema.saatBerubah(txtCari, () -> filter(txtCari.getText()));
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiFormDariTabel();
        });
    }

    @Override
    public void filter(String kriteria) {
        sorter.setRowFilter(kriteria == null || kriteria.isBlank() ? null
                : RowFilter.regexFilter("(?i)" + Pattern.quote(kriteria.trim())));
    }

    private void simpan(boolean ubah) {
        try {
            if (ubah && idTerpilih < 0) {
                peringatan("Pilih produk di tabel dulu.");
                return;
            }
            String nama = txtNama.getText().trim();
            if (nama.isEmpty()) {
                peringatan("Nama produk wajib diisi.");
                return;
            }
            String kode = txtKode.getText().trim();
            if (kode.isEmpty()) kode = produkDao.kodeBerikutnya();
            String kategori = txtKategori.getText().trim();
            long harga = Rupiah.baca(txtHarga.getText());
            int stok = (int) Math.min(Integer.MAX_VALUE, Rupiah.baca(txtStok.getText()));
            if (txtHarga.getText().trim().isEmpty() || harga <= 0) {
                peringatan("Harga wajib diisi dengan angka lebih dari 0.");
                return;
            }
            if (ubah) produkDao.ubah(new Produk(idTerpilih, kode, nama, kategori, harga, stok));   // constructor 6 parameter
            else produkDao.tambah(new Produk(kode, nama, kategori, harga, stok));                    // constructor 5 parameter (overloading)
            reset();
            refresh();
        } catch (SQLIntegrityConstraintViolationException ex) {
            peringatan("Kode produk sudah dipakai produk lain.");
        } catch (NumberFormatException ex) {
            peringatan("Harga atau stok terlalu besar.");
        } catch (Exception ex) {
            error("Gagal: " + ex.getMessage());
        }
    }

    private void hapus() {
        if (idTerpilih < 0) {
            peringatan("Pilih produk di tabel dulu.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Hapus produk ini?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            produkDao.hapus(idTerpilih);
            reset();
            refresh();
        } catch (SQLIntegrityConstraintViolationException ex) {
            peringatan("Produk ini sudah pernah terjual, jadi tidak bisa dihapus.\nUbah stoknya menjadi 0 jika sudah tidak dijual.");
        } catch (Exception ex) {
            error("Gagal: " + ex.getMessage());
        }
    }

    private void reset() {
        idTerpilih = -1;
        txtNama.setText("");
        txtKategori.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        tabel.clearSelection();
        isiKode();
    }

    private void isiKode() {
        try {
            txtKode.setText(produkDao.kodeBerikutnya());
        } catch (Exception ex) {
            txtKode.setText("");
        }
    }

    private void isiFormDariTabel() {
        int r = tabel.getSelectedRow();
        if (r < 0) return;
        r = tabel.convertRowIndexToModel(r);   // wajib: tabel punya sorter/filter
        idTerpilih = (int) model.getValueAt(r, 0);
        txtKode.setText(String.valueOf(model.getValueAt(r, 1)));
        txtNama.setText(String.valueOf(model.getValueAt(r, 2)));
        txtKategori.setText(String.valueOf(model.getValueAt(r, 3)));
        txtHarga.setText(String.valueOf(model.getValueAt(r, 4)));
        txtStok.setText(String.valueOf(model.getValueAt(r, 5)));
    }

    @Override
    public void refresh() {
        try {
            muat(produkDao.semua());
            if (idTerpilih < 0) isiKode();
        } catch (Exception ex) {
            error("Gagal memuat data: " + ex.getMessage());
        }
    }

    public void muat(List<Produk> data) {
        model.setRowCount(0);
        for (Produk p : data)
            model.addRow(new Object[]{p.getId(), p.getKode(), p.getNama(), p.getKategori(), p.getHarga(), p.getStok(), p.statusStok()});
    }
}
