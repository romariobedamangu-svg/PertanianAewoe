package ui;

import model.Produk;
import model.Transaksi;
import util.Analisis;
import util.Rupiah;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class BerandaPanel extends HalamanPanel {
    private final JLabel sapa = Tema.label(" ", Tema.ui(Font.BOLD, 26), Tema.TEKS);
    private final JLabel lblOmzet = new JLabel("-"), lblTransaksi = new JLabel("-"),
            lblProduk = new JLabel("-"), lblMenipis = new JLabel("-");
    private final JTextArea stok = new JTextArea();
    private final DefaultTableModel mTransaksi = modelTabel("Nota", "Jam", "Pelanggan", "Metode", "Total");
    private final GrafikBatang grafik = new GrafikBatang();

    public BerandaPanel() {
        setLayout(new BorderLayout(0, 14));

        // --- atas: sapaan + 4 kartu statistik
        JPanel sapaan = new JPanel();
        sapaan.setOpaque(false);
        sapaan.setLayout(new BoxLayout(sapaan, BoxLayout.Y_AXIS));
        sapaan.add(sapa);
        sapaan.add(Tema.label("ringkasan penjualan Pertanian Aewoe hari ini", Tema.ui(Font.PLAIN, 13), Tema.TEKS_REDUP));

        JPanel kartu = new JPanel(new GridLayout(1, 4, 14, 0));
        kartu.setOpaque(false);
        kartu.add(kartuStat("Omzet Hari Ini", lblOmzet, Tema.UTAMA, "total penjualan hari ini"));
        kartu.add(kartuStat("Transaksi Hari Ini", lblTransaksi, Tema.HIJAU, "nota tercatat"));
        kartu.add(kartuStat("Jenis Produk", lblProduk, Tema.BIRU, "tersedia di toko"));
        kartu.add(kartuStat("Stok Menipis", lblMenipis, Tema.KUNING, "produk stok <= 5"));

        JPanel atas = new JPanel(new BorderLayout(0, 14));
        atas.setOpaque(false);
        JPanel kepala = new JPanel(new BorderLayout(0, 10));
        kepala.setOpaque(false);
        kepala.add(new Gambar(Gambar.Jenis.SAWAH, 600, 130), BorderLayout.NORTH);
        kepala.add(sapaan, BorderLayout.SOUTH);
        atas.add(kepala, BorderLayout.NORTH);
        atas.add(kartu, BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);

        // --- tengah: transaksi terakhir | stok menipis + produk terlaris
        JTable tabel = new JTable(mTransaksi);
        Tema.lebar(tabel, 1, 70);
        Tema.lebar(tabel, 3, 90);
        Tema.Kartu kiri = new Tema.Kartu(new BorderLayout(0, 10));
        kiri.add(judulKartu("Transaksi Hari Ini"), BorderLayout.NORTH);
        kiri.add(Tema.tabel(tabel), BorderLayout.CENTER);

        JPanel kanan = new JPanel(new GridLayout(2, 1, 0, 14));
        kanan.setOpaque(false);
        kanan.add(kartuStok());
        Tema.Kartu kGrafik = new Tema.Kartu(new BorderLayout(0, 10));
        kGrafik.add(judulKartu("Produk Terlaris"), BorderLayout.NORTH);
        grafik.setKosong("Belum ada penjualan");
        kGrafik.add(grafik, BorderLayout.CENTER);
        kanan.add(kGrafik);

        JPanel tengah = new JPanel(new GridBagLayout());
        tengah.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.gridx = 0; c.weightx = 0.56; c.insets = new Insets(0, 0, 0, 14);
        tengah.add(kiri, c);
        c.gridx = 1; c.weightx = 0.44; c.insets = new Insets(0, 0, 0, 0);
        tengah.add(kanan, c);
        add(tengah, BorderLayout.CENTER);
    }

    private JPanel kartuStat(String judul, JLabel nilai, Color warna, String hint) {
        Tema.Kartu k = new Tema.Kartu(new BorderLayout(0, 4), warna);
        k.add(Tema.label(judul, Tema.ui(Font.BOLD, 12), Tema.TEKS_REDUP), BorderLayout.NORTH);
        nilai.setFont(Tema.ui(Font.BOLD, 28));
        nilai.setForeground(warna);
        k.add(nilai, BorderLayout.CENTER);
        k.add(Tema.label(hint, Tema.ui(Font.PLAIN, 12), Tema.TEKS_REDUP), BorderLayout.SOUTH);
        return k;
    }

    private JPanel kartuStok() {
        Tema.Kartu k = new Tema.Kartu(new BorderLayout(14, 0), Tema.UTAMA);
        k.add(new Gambar(Gambar.Jenis.PADI, 100), BorderLayout.WEST);

        stok.setEditable(false);
        stok.setOpaque(false);
        stok.setLineWrap(true);
        stok.setWrapStyleWord(true);
        stok.setFont(Tema.ui(Font.PLAIN, 13));
        stok.setForeground(Tema.TEKS);

        JPanel isi = new JPanel(new BorderLayout(0, 6));
        isi.setOpaque(false);
        isi.add(judulKartu("Perlu Restok"), BorderLayout.NORTH);
        isi.add(stok, BorderLayout.CENTER);
        k.add(isi, BorderLayout.CENTER);
        return k;
    }

    @Override
    public void refresh() {
        try {
            tampilkan(produkDao.semua(), transaksiDao.semua(), transaksiDao.terlaris(6));
        } catch (Exception ex) {
            error("Gagal memuat data: " + ex.getMessage());
        }
    }

    private static String salam() {
        int jam = LocalTime.now().getHour();
        if (jam < 11) return "Selamat pagi";
        if (jam < 15) return "Selamat siang";
        if (jam < 18) return "Selamat sore";
        return "Selamat malam";
    }

    // Menampilkan data ke layar (dipisah dari pengambilan data agar mudah diuji)
    public void tampilkan(List<Produk> produk, List<Transaksi> transaksi, Map<String, Long> terlaris) {
        LocalDate hariIni = LocalDate.now();
        sapa.setText(salam() + "!");

        List<Produk> menipis = Analisis.stokMenipis(produk, 5);
        lblOmzet.setText(Rupiah.format(Analisis.omzet(transaksi, hariIni)));
        lblTransaksi.setText(String.valueOf(Analisis.jumlahTransaksi(transaksi, hariIni)));
        lblProduk.setText(String.valueOf(produk.size()));
        lblMenipis.setText(String.valueOf(menipis.size()));

        mTransaksi.setRowCount(0);
        DateTimeFormatter jam = DateTimeFormatter.ofPattern("HH:mm");
        int n = 0;
        for (Transaksi t : transaksi) {
            if (!hariIni.equals(t.getWaktu().toLocalDate())) continue;
            mTransaksi.addRow(new Object[]{t.getNoNota(), t.getWaktu().format(jam), t.getNamaPelanggan(), t.getMetode(), t.getTotal()});
            if (++n == 8) break;
        }

        StringBuilder sb = new StringBuilder();
        for (Produk p : menipis.subList(0, Math.min(5, menipis.size())))
            sb.append(p.getNama()).append("  -  sisa ").append(p.getStok()).append('\n');
        stok.setText(menipis.isEmpty() ? "Semua stok aman." : sb.toString().trim());

        grafik.setData(terlaris, v -> v + " terjual");
    }
}
