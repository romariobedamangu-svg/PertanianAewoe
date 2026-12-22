package ui;

import javax.swing.Timer;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class MainFrame extends JFrame {
    private final CardLayout card = new CardLayout();
    private final JPanel isi = new JPanel(card);
    // LinkedHashMap: urutan menu mengikuti urutan dimasukkan
    private final Map<String, HalamanPanel> halaman = new LinkedHashMap<>();
    private final Map<String, MenuButton> menu = new LinkedHashMap<>();
    private final JLabel lblJalur = Tema.label(" ", Tema.ui(Font.BOLD, 14), Tema.UTAMA_GELAP);
    private final JLabel lblJam = Tema.label(" ", Tema.ui(Font.PLAIN, 13), Tema.TEKS_REDUP);
    private final DateTimeFormatter format = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy  |  HH:mm:ss",
            Locale.forLanguageTag("id-ID"));

    public MainFrame() {
        super("Pertanian Aewoe - Sistem Kasir Pertanian Aewoe");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1240, 780);
        setMinimumSize(new Dimension(1060, 680));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        halaman.put("Beranda", new BerandaPanel());
        halaman.put("Transaksi", new KasirPanel());
        halaman.put("Produk", new ProdukPanel());
        halaman.put("Pelanggan", new PelangganPanel());
        halaman.put("Kasir", new PetugasPanel());
        halaman.put("Laporan", new LaporanPanel());

        // --- sidebar
        JPanel daftarMenu = new JPanel();
        daftarMenu.setOpaque(false);
        daftarMenu.setLayout(new BoxLayout(daftarMenu, BoxLayout.Y_AXIS));
        for (Map.Entry<String, HalamanPanel> h : halaman.entrySet()) {
            isi.add(h.getValue(), h.getKey());
            MenuButton b = new MenuButton(h.getKey());
            b.addActionListener(e -> tampil(h.getKey()));
            menu.put(h.getKey(), b);
            daftarMenu.add(b);
            daftarMenu.add(Box.createVerticalStrut(6));
        }

        JPanel logo = new JPanel(new BorderLayout(10, 0));
        logo.setOpaque(false);
        logo.add(new Gambar(Gambar.Jenis.PETANI, 52), BorderLayout.WEST);
        JPanel teksLogo = new JPanel(new GridLayout(2, 1));
        teksLogo.setOpaque(false);
        teksLogo.add(Tema.label("Aewoe", Tema.ui(Font.BOLD, 22), Tema.UTAMA_GELAP));
        teksLogo.add(Tema.label("Toko Pertanian", Tema.ui(Font.PLAIN, 12), Tema.TEKS_REDUP));
        logo.add(teksLogo, BorderLayout.CENTER);
        logo.setBorder(BorderFactory.createEmptyBorder(0, 4, 20, 0));

        // kartu kecil di bawah menu (hiasan + info)
        Tema.Kartu info = new Tema.Kartu(new BorderLayout(0, 4), Tema.HIJAU);
        info.setBorder(BorderFactory.createEmptyBorder(12, 14, 10, 14));
        info.add(new Gambar(Gambar.Jenis.PADI, 64), BorderLayout.WEST);
        JPanel teksInfo = new JPanel(new GridLayout(2, 1));
        teksInfo.setOpaque(false);
        teksInfo.add(Tema.label("Transaksi cepat,", Tema.ui(Font.BOLD, 12), Tema.TEKS));
        teksInfo.add(Tema.label("laporan akurat", Tema.ui(Font.PLAIN, 12), Tema.TEKS_REDUP));
        info.add(teksInfo, BorderLayout.CENTER);

        JButton btnKeluar = Tema.tombol("Keluar", Tema.MERAH, true);
        btnKeluar.addActionListener(e -> keluar());
        JPanel bawah = new JPanel(new BorderLayout(0, 12));
        bawah.setOpaque(false);
        bawah.add(info, BorderLayout.NORTH);
        bawah.add(btnKeluar, BorderLayout.SOUTH);

        JPanel samping = new JPanel(new BorderLayout());
        samping.setBackground(Tema.PANEL);
        samping.setPreferredSize(new Dimension(240, 0));
        samping.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.GARIS),
                BorderFactory.createEmptyBorder(20, 16, 18, 16)));
        samping.add(logo, BorderLayout.NORTH);
        samping.add(daftarMenu, BorderLayout.CENTER);
        samping.add(bawah, BorderLayout.SOUTH);

        // --- header atas: jalur halaman + tanggal & jam
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Tema.PANEL);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.GARIS),
                BorderFactory.createEmptyBorder(14, 24, 14, 24)));
        header.add(lblJalur, BorderLayout.WEST);
        header.add(lblJam, BorderLayout.EAST);

        isi.setBackground(Tema.BG);
        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setBackground(Tema.BG);
        kanan.add(header, BorderLayout.NORTH);
        kanan.add(isi, BorderLayout.CENTER);

        add(samping, BorderLayout.WEST);
        add(kanan, BorderLayout.CENTER);

        Timer jam = new Timer(1000, e -> lblJam.setText(LocalDateTime.now().format(format)));
        jam.setInitialDelay(0);
        jam.start();
        tampil("Beranda");
    }

    public void tampil(String nama) {
        halaman.get(nama).refresh();
        card.show(isi, nama);
        for (Map.Entry<String, MenuButton> m : menu.entrySet()) m.getValue().setAktif(m.getKey().equals(nama));
        lblJalur.setText("Pertanian Aewoe   \u203A   " + nama);
    }

    private void keluar() {
        if (JOptionPane.showConfirmDialog(this, "Yakin ingin keluar ke halaman sambutan?", "Keluar",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        dispose();
        new SambutanFrame().setVisible(true);
    }

    public static void main(String[] args) {
        Tema.pasang();
        SwingUtilities.invokeLater(() -> new SambutanFrame().setVisible(true));
    }

    // ---------- tombol menu sidebar
    static class MenuButton extends JButton {
        private boolean aktif, hover;

        MenuButton(String label) {
            super(label);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setPreferredSize(new Dimension(200, 46));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
            });
        }

        void setAktif(boolean a) { aktif = a; repaint(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.halus(g);
            int w = getWidth(), h = getHeight();
            if (aktif) {
                g2.setColor(Tema.PILIH);
                g2.fillRoundRect(0, 0, w, h, 14, 14);
            } else if (hover) {
                g2.setColor(new Color(0xF0F1FD));
                g2.fillRoundRect(0, 0, w, h, 14, 14);
            }
            // lencana huruf pertama
            int lencana = 28;
            g2.setColor(aktif ? Tema.UTAMA : new Color(0xE6E8FB));
            g2.fillRoundRect(10, (h - lencana) / 2, lencana, lencana, 10, 10);
            g2.setFont(Tema.ui(Font.BOLD, 13));
            g2.setColor(aktif ? Color.WHITE : Tema.UTAMA_GELAP);
            String huruf = getText().substring(0, 1);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(huruf, 10 + (lencana - fm.stringWidth(huruf)) / 2f,
                    (h - lencana) / 2f + (lencana - fm.getHeight()) / 2f + fm.getAscent());
            // teks menu
            g2.setFont(Tema.ui(aktif ? Font.BOLD : Font.PLAIN, 14));
            g2.setColor(aktif ? Tema.UTAMA_GELAP : Tema.TEKS);
            fm = g2.getFontMetrics();
            g2.drawString(getText(), 50, (h - fm.getHeight()) / 2f + fm.getAscent());
            g2.dispose();
        }
    }
}
