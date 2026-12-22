package ui;

import model.Kasir;
import util.BisaDifilter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.regex.Pattern;

public class PetugasPanel extends HalamanPanel implements BisaDifilter {
    private final JTextField txtNama = Tema.field(new JTextField());
    private final JTextField txtHp = Tema.field(new JTextField());
    private final JTextField txtAlamat = Tema.field(new JTextField());
    private final JTextField txtShift = Tema.field(new JTextField());
    private final JTextField txtCari = Tema.field(new JTextField());
    private final DefaultTableModel model = modelTabel("ID", "Nama", "Alamat", "No. HP", "Shift");
    private final JTable tabel = new JTable(model);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    private int idTerpilih = -1;

    public PetugasPanel() {
        setLayout(new BorderLayout(0, 14));
        add(judul("Data Kasir", "petugas yang melayani transaksi"), BorderLayout.NORTH);

        Tema.Kartu form = new Tema.Kartu(new GridBagLayout(), Tema.HIJAU);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 10, 12);
        c.gridy = 0; c.gridx = 0; form.add(kolom("Nama kasir", txtNama), c);
        c.gridx = 1; form.add(kolom("No. HP", txtHp), c);
        c.gridx = 2; c.insets = new Insets(0, 0, 10, 0); form.add(kolom("Shift", txtShift), c);
        c.gridy = 1; c.gridx = 0; c.gridwidth = 3; form.add(kolom("Alamat", txtAlamat), c);

        JButton btnTambah = Tema.tombol("Tambah", Tema.UTAMA);
        JButton btnUbah = Tema.tombol("Ubah", Tema.BIRU);
        JButton btnHapus = Tema.tombol("Hapus", Tema.MERAH);
        JButton btnReset = Tema.tombol("Reset", Tema.TEKS_REDUP, true);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(btnReset); tombol.add(btnHapus); tombol.add(btnUbah); tombol.add(btnTambah);
        c.gridy = 2; c.insets = new Insets(0, 0, 0, 0);
        form.add(tombol, c);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowSorter(sorter);
        Tema.lebar(tabel, 0, 50);
        Tema.Kartu kTabel = new Tema.Kartu(new BorderLayout(0, 10));
        kTabel.add(barisCari("Daftar Kasir", txtCari), BorderLayout.NORTH);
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
                peringatan("Pilih kasir di tabel dulu.");
                return;
            }
            String nama = txtNama.getText().trim(), shift = txtShift.getText().trim();
            if (nama.isEmpty() || shift.isEmpty()) {
                peringatan("Nama dan shift wajib diisi.");
                return;
            }
            if (ubah) kasirDao.ubah(new Kasir(idTerpilih, nama, txtAlamat.getText().trim(), txtHp.getText().trim(), shift));
            else kasirDao.tambah(new Kasir(nama, txtAlamat.getText().trim(), txtHp.getText().trim(), shift));
            reset();
            refresh();
        } catch (Exception ex) {
            error("Gagal: " + ex.getMessage());
        }
    }

    private void hapus() {
        if (idTerpilih < 0) {
            peringatan("Pilih kasir di tabel dulu.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Hapus kasir ini?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            kasirDao.hapus(idTerpilih);
            reset();
            refresh();
        } catch (SQLIntegrityConstraintViolationException ex) {
            peringatan("Kasir ini sudah punya transaksi, jadi tidak bisa dihapus.");
        } catch (Exception ex) {
            error("Gagal: " + ex.getMessage());
        }
    }

    private void reset() {
        idTerpilih = -1;
        txtNama.setText("");
        txtHp.setText("");
        txtAlamat.setText("");
        txtShift.setText("");
        tabel.clearSelection();
    }

    private void isiFormDariTabel() {
        int r = tabel.getSelectedRow();
        if (r < 0) return;
        r = tabel.convertRowIndexToModel(r);   // wajib: tabel punya sorter/filter
        idTerpilih = (int) model.getValueAt(r, 0);
        txtNama.setText(String.valueOf(model.getValueAt(r, 1)));
        txtAlamat.setText(String.valueOf(model.getValueAt(r, 2)));
        txtHp.setText(String.valueOf(model.getValueAt(r, 3)));
        txtShift.setText(String.valueOf(model.getValueAt(r, 4)));
    }

    @Override
    public void refresh() {
        try {
            muat(kasirDao.semua());
        } catch (Exception ex) {
            error("Gagal memuat data: " + ex.getMessage());
        }
    }

    public void muat(List<Kasir> data) {
        model.setRowCount(0);
        for (Kasir k : data)
            model.addRow(new Object[]{k.getId(), k.getNama(), k.getAlamat(), k.getNoHp(), k.getShift()});
    }
}
