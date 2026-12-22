package ui;

import config.Koneksi;

import javax.swing.*;
import java.awt.*;

// Halaman pembuka: sambutan + pengecekan koneksi database, lalu masuk ke aplikasi
public class SambutanFrame extends JFrame {
    private final Lencana lencana = new Lencana();
    private final JButton btnMasuk = Tema.tombol("Masuk ke Sistem");
    private final JButton btnCek = Tema.tombol("Cek Koneksi Ulang", Tema.UTAMA, true);
    private final JLabel lblDetail = Tema.label(" ", Tema.ui(Font.PLAIN, 12), Tema.TEKS_REDUP);

    public SambutanFrame() {
        super("Pertanian Aewoe - Selamat Datang");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(980, 600);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));
        add(buatHero());
        add(buatForm());
        cekKoneksi();
    }

    // ---------- sisi kiri: ilustrasi keranjang + mesin kasir + koin
    private JPanel buatHero() {
        Tema.Latar hero = new Tema.Latar(new BorderLayout(0, 10));
        hero.setBorder(BorderFactory.createEmptyBorder(32, 34, 28, 34));

        JPanel judul = new JPanel();
        judul.setOpaque(false);
        judul.setLayout(new BoxLayout(judul, BoxLayout.Y_AXIS));
        judul.add(Tema.label("PERTANIAN AEWOE", Tema.ui(Font.BOLD, 13), Tema.UTAMA_GELAP));
        judul.add(Box.createVerticalStrut(6));
        judul.add(Tema.label("Aewoe Tani", Tema.ui(Font.BOLD, 40), Tema.UTAMA_GELAP));
        judul.add(Box.createVerticalStrut(4));
        judul.add(Tema.label("Transaksi, stok, dan laporan, lebih tertata.", Tema.ui(Font.PLAIN, 14), Tema.TEKS_REDUP));
        hero.add(judul, BorderLayout.NORTH);

        JPanel gambar = new JPanel(new GridBagLayout());
        gambar.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.SOUTH;
        c.insets = new Insets(0, 4, 8, 4);
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1; c.weighty = 1;
        gambar.add(new Gambar(Gambar.Jenis.SAWAH, 420, 240), c);
        hero.add(gambar, BorderLayout.CENTER);

        JPanel fitur = new JPanel(new GridLayout(1, 3, 10, 0));
        fitur.setOpaque(false);
        fitur.add(kartuFitur("Produk", "harga & stok", Tema.UTAMA));
        fitur.add(kartuFitur("Transaksi", "keranjang & struk", Tema.BIRU));
        fitur.add(kartuFitur("Laporan", "omzet & ekspor", Tema.HIJAU));
        hero.add(fitur, BorderLayout.SOUTH);
        return hero;
    }

    private JPanel kartuFitur(String judul, String sub, Color warna) {
        Tema.Kartu k = new Tema.Kartu(new GridLayout(2, 1), warna);
        k.setBorder(BorderFactory.createEmptyBorder(12, 14, 10, 14));
        k.add(Tema.label(judul, Tema.ui(Font.BOLD, 14), Tema.TEKS));
        k.add(Tema.label(sub, Tema.ui(Font.PLAIN, 12), Tema.TEKS_REDUP));
        return k;
    }

    // ---------- sisi kanan: sambutan + status database
    private JPanel buatForm() {
        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.setBackground(Tema.PANEL);

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setPreferredSize(new Dimension(350, 400));

        btnMasuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnCek.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        lencana.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        Component[] urutan = {
                Tema.label("SELAMAT DATANG", Tema.ui(Font.BOLD, 12), Tema.UTAMA),
                Box.createVerticalStrut(6),
                Tema.label("Masuk ke Aewoe", Tema.ui(Font.BOLD, 28), Tema.TEKS),
                Tema.label("Kelola produk, pelanggan, transaksi, dan laporan.", Tema.ui(Font.PLAIN, 13), Tema.TEKS_REDUP),
                Box.createVerticalStrut(26),
                Tema.label("STATUS DATABASE", Tema.ui(Font.BOLD, 11), Tema.TEKS_REDUP),
                Box.createVerticalStrut(6),
                lencana,
                Box.createVerticalStrut(6),
                lblDetail,
                Box.createVerticalStrut(24),
                btnMasuk,
                Box.createVerticalStrut(10),
                btnCek,
                Box.createVerticalStrut(22),
                Tema.label("Pertanian Aewoe v1.0  |  PBO - Sistem Informasi", Tema.ui(Font.PLAIN, 11), Tema.TEKS_REDUP)};
        for (Component j : urutan) {
            if (j instanceof JComponent jc) jc.setAlignmentX(LEFT_ALIGNMENT);
            isi.add(j);
        }
        kanan.add(isi);

        btnMasuk.addActionListener(e -> masuk());
        btnCek.addActionListener(e -> cekKoneksi());
        getRootPane().setDefaultButton(btnMasuk);
        return kanan;
    }

    private void cekKoneksi() {
        lencana.setStatus(null, "Memeriksa koneksi...");
        btnMasuk.setEnabled(false);
        lblDetail.setText(Koneksi.getUrl() + "  (user: " + Koneksi.getUser() + ")");
        new Thread(() -> {
            String error = Koneksi.cekKoneksi();
            SwingUtilities.invokeLater(() -> {
                if (error == null) {
                    lencana.setStatus(true, "Terhubung ke pertanian_db");
                    btnMasuk.setEnabled(true);
                } else {
                    lencana.setStatus(false, "Tidak bisa terhubung");
                    lblDetail.setText("Nyalakan MySQL & import pertanian_db.sql, lalu cek ulang.");
                    btnMasuk.setEnabled(false);
                }
            });
        }).start();
    }

    private void masuk() {
        new MainFrame().setVisible(true);
        dispose();
    }

    // ---------- lencana status koneksi (hijau = ok, merah = gagal, abu = memeriksa)
    static class Lencana extends JComponent {
        private Boolean ok;
        private String teks = " ";

        Lencana() { setPreferredSize(new Dimension(300, 40)); setOpaque(false); }

        void setStatus(Boolean ok, String teks) { this.ok = ok; this.teks = teks; repaint(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.halus(g);
            int w = getWidth(), h = getHeight();
            Color warna = ok == null ? Tema.TEKS_REDUP : ok ? Tema.HIJAU : Tema.MERAH;
            g2.setColor(Tema.alpha(warna, 28));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
            g2.setColor(Tema.alpha(warna, 120));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
            g2.setColor(warna);
            g2.fillOval(14, h / 2 - 5, 10, 10);
            g2.setFont(Tema.ui(Font.BOLD, 13));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(teks, 34, (h - fm.getHeight()) / 2f + fm.getAscent());
            g2.dispose();
        }
    }
}
