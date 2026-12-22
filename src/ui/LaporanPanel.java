package ui;

import model.DetailTransaksi;
import model.Transaksi;
import util.Analisis;
import util.BisaDifilter;
import util.Ekspor;
import util.Rupiah;
import util.Struk;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

// extends (inheritance) + implements 2 interface sekaligus
public class LaporanPanel extends HalamanPanel implements Ekspor, BisaDifilter {
    private static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final JComboBox<String> cbBulan = Tema.combo(new String[]{"Semua"});
    private final DefaultTableModel model = modelTabel("Nota", "Waktu", "Pelanggan", "Kasir", "Item", "Metode", "Diskon", "Total");
    private final JTable tabel = new JTable(model);
    private final JLabel lblTotal = Tema.label("-", Tema.ui(Font.BOLD, 22), Tema.UTAMA);
    private final JLabel lblOmzet = Tema.label("-", Tema.ui(Font.BOLD, 22), Tema.HIJAU);
    private final JLabel lblDiskon = Tema.label("-", Tema.ui(Font.BOLD, 22), Tema.UNGU);
    private final JLabel lblPelanggan = Tema.label("-", Tema.ui(Font.BOLD, 22), Tema.BIRU);
    private List<Transaksi> data = new ArrayList<>();
    private List<Transaksi> tampilanSaatIni = new ArrayList<>();
    private boolean updating = false;

    public LaporanPanel() {
        setLayout(new BorderLayout(0, 14));
        add(judul("Laporan Penjualan", "rekap transaksi per bulan + ekspor CSV"), BorderLayout.NORTH);

        // --- toolbar
        JButton btnStruk = Tema.tombol("Lihat Struk", Tema.UTAMA, true);
        JButton btnBatal = Tema.tombol("Batalkan Nota", Tema.MERAH, true);
        JButton btnEkspor = Tema.tombol("Ekspor CSV", Tema.HIJAU, true);
        btnStruk.addActionListener(e -> lihatStruk());
        btnBatal.addActionListener(e -> batalkan());
        btnEkspor.addActionListener(e -> aksiEkspor());
        cbBulan.setPreferredSize(new Dimension(160, 34));
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kiri.setOpaque(false);
        kiri.add(Tema.label("Periode:", Tema.ui(Font.PLAIN, 13), Tema.TEKS_REDUP));
        kiri.add(cbBulan);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        kanan.add(btnStruk);
        kanan.add(btnBatal);
        kanan.add(btnEkspor);
        Tema.Kartu toolbar = new Tema.Kartu(new BorderLayout());
        toolbar.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        toolbar.add(kiri, BorderLayout.WEST);
        toolbar.add(kanan, BorderLayout.EAST);

        // --- tabel
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Tema.lebar(tabel, 0, 150);
        Tema.lebar(tabel, 1, 130);
        Tema.lebar(tabel, 4, 55);
        Tema.lebar(tabel, 5, 80);
        Tema.Kartu kTabel = new Tema.Kartu(new BorderLayout(0, 10));
        kTabel.add(judulKartu("Data Transaksi"), BorderLayout.NORTH);
        kTabel.add(Tema.tabel(tabel), BorderLayout.CENTER);

        // --- ringkasan
        JPanel ringkas = new JPanel(new GridLayout(1, 4, 14, 0));
        ringkas.setOpaque(false);
        ringkas.add(chip("Jumlah Transaksi", lblTotal, Tema.UTAMA));
        ringkas.add(chip("Total Omzet", lblOmzet, Tema.HIJAU));
        ringkas.add(chip("Total Diskon", lblDiskon, Tema.UNGU));
        ringkas.add(chip("Pelanggan Berbeda", lblPelanggan, Tema.BIRU));

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setOpaque(false);
        isi.add(toolbar, BorderLayout.NORTH);
        isi.add(kTabel, BorderLayout.CENTER);
        isi.add(ringkas, BorderLayout.SOUTH);
        add(isi, BorderLayout.CENTER);

        cbBulan.addActionListener(e -> { if (!updating) tampil(); });
    }

    private JPanel chip(String judul, JLabel nilai, Color warna) {
        Tema.Kartu k = new Tema.Kartu(new BorderLayout(0, 2), warna);
        k.setBorder(BorderFactory.createEmptyBorder(12, 18, 10, 18));
        k.add(Tema.label(judul, Tema.ui(Font.BOLD, 12), Tema.TEKS_REDUP), BorderLayout.NORTH);
        k.add(nilai, BorderLayout.CENTER);
        return k;
    }

    @Override
    public void refresh() {
        try {
            muat(transaksiDao.semua());
        } catch (Exception ex) {
            error("Gagal memuat data: " + ex.getMessage());
        }
    }

    public void muat(List<Transaksi> baru) {
        data = baru;
        Set<String> bulan = new TreeSet<>(Comparator.reverseOrder());   // TreeSet: terurut, tanpa duplikat
        for (Transaksi t : data) bulan.add(t.getWaktu().toLocalDate().toString().substring(0, 7));
        Object pilih = cbBulan.getSelectedItem();
        updating = true;
        cbBulan.removeAllItems();
        cbBulan.addItem("Semua");
        bulan.forEach(cbBulan::addItem);
        if (pilih != null) cbBulan.setSelectedItem(pilih);
        updating = false;
        tampil();
    }

    @Override
    public void filter(String bulan) { cbBulan.setSelectedItem(bulan); }

    private void tampil() {
        String b = (String) cbBulan.getSelectedItem();
        tampilanSaatIni = new ArrayList<>(data);
        Iterator<Transaksi> it = tampilanSaatIni.iterator();   // hapus data di luar bulan lewat Iterator
        while (it.hasNext()) {
            Transaksi t = it.next();
            if (b != null && !b.equals("Semua") && !t.getWaktu().toLocalDate().toString().startsWith(b)) it.remove();
        }
        model.setRowCount(0);
        for (Transaksi t : tampilanSaatIni)
            model.addRow(new Object[]{t.getNoNota(), t.getWaktu().format(WAKTU), t.getNamaPelanggan(), t.getNamaKasir(),
                    t.getJumlahItem(), t.getMetode(), t.getDiskon(), t.getTotal()});
        lblTotal.setText(String.valueOf(tampilanSaatIni.size()));
        lblOmzet.setText(Rupiah.format(Analisis.totalOmzet(tampilanSaatIni)));
        lblDiskon.setText(Rupiah.format(Analisis.totalDiskon(tampilanSaatIni)));
        lblPelanggan.setText(String.valueOf(Analisis.pelangganUnik(tampilanSaatIni).size()));
    }

    private Transaksi terpilih() {
        int r = tabel.getSelectedRow();
        return r < 0 || r >= tampilanSaatIni.size() ? null : tampilanSaatIni.get(r);
    }

    private void lihatStruk() {
        Transaksi t = terpilih();
        if (t == null) {
            peringatan("Pilih nota di tabel dulu.");
            return;
        }
        try {
            List<DetailTransaksi> detail = transaksiDao.detail(t.getId());
            StrukDialog.tampil(this, "Struk " + t.getNoNota(), Struk.buat(t, detail), t.getNoNota() + ".txt");
        } catch (Exception ex) {
            error("Gagal memuat struk: " + ex.getMessage());
        }
    }

    private void batalkan() {
        Transaksi t = terpilih();
        if (t == null) {
            peringatan("Pilih nota di tabel dulu.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this,
                "Batalkan nota " + t.getNoNota() + "?\nStok barang akan dikembalikan dan nota dihapus.", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            transaksiDao.batalkan(t.getId());
            refresh();
        } catch (Exception ex) {
            error("Gagal: " + ex.getMessage());
        }
    }

    private void aksiEkspor() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("laporan-kasir-" + cbBulan.getSelectedItem() + ".csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            eksporCsv(fc.getSelectedFile());
            info("Laporan tersimpan di:\n" + fc.getSelectedFile().getAbsolutePath());
        } catch (IOException ex) {
            error("Gagal menyimpan: " + ex.getMessage());
        }
    }

    private static String kutip(String teks) { return "\"" + teks.replace("\"", "\"\"") + "\""; }

    @Override
    public void eksporCsv(File tujuan) throws IOException {
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(tujuan), StandardCharsets.UTF_8))) {
            out.println("nota,waktu,pelanggan,kasir,jumlah_item,metode,subtotal,diskon,total,bayar,kembali");
            for (Transaksi t : tampilanSaatIni) {
                out.println(kutip(t.getNoNota()) + "," + t.getWaktu().format(WAKTU) + "," + kutip(t.getNamaPelanggan()) + ","
                        + kutip(t.getNamaKasir()) + "," + t.getJumlahItem() + "," + t.getMetode() + "," + t.getSubtotal() + ","
                        + t.getDiskon() + "," + t.getTotal() + "," + t.getBayar() + "," + t.getKembali());
            }
        }
    }
}
