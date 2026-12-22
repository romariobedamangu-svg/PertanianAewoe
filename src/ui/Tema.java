package ui;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

// Tema "kasir": terang, bersih, warna indigo. Dipakai semua halaman.
public final class Tema {
    private Tema() {}

    // ---------- Palet warna ----------
    public static final Color BG         = new Color(0xF3F8F1);
    public static final Color PANEL      = new Color(0xFFFFFF);
    public static final Color CARD       = new Color(0xFFFFFF);
    public static final Color CARD_ALT   = new Color(0xF6FAF4);
    public static final Color FIELD      = new Color(0xF9FCF8);
    public static final Color GARIS      = new Color(0xD8E6D3);
    public static final Color TEKS       = new Color(0x1C2B1E);
    public static final Color TEKS_REDUP = new Color(0x637563);
    public static final Color UTAMA      = new Color(0x2E7D32);
    public static final Color UTAMA_GELAP = new Color(0x1B5E20);
    public static final Color HIJAU      = new Color(0x16A34A);
    public static final Color MERAH      = new Color(0xE5484D);
    public static final Color BIRU       = new Color(0x3B82F6);
    public static final Color KUNING     = new Color(0xF59E0B);
    public static final Color UNGU       = new Color(0x8B5CF6);
    public static final Color PILIH      = new Color(0xDDF0D8);

    // ---------- Font ----------
    private static final String FAM_UI = pilih("Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue",
            "Roboto", "Ubuntu", "Open Sans", "SansSerif");

    private static String pilih(String... kandidat) {
        Set<String> ada = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String k : kandidat) if (ada.contains(k)) return k;
        return kandidat[kandidat.length - 1];
    }

    public static Font ui(int gaya, float ukuran) { return new Font(FAM_UI, gaya, 12).deriveFont(ukuran); }

    public static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
    }

    public static Graphics2D halus(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    // ---------- Pasang tema ke seluruh aplikasi ----------
    public static void pasang() {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) { }
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", PANEL);
        UIManager.put("OptionPane.messageForeground", TEKS);
        UIManager.put("OptionPane.messageFont", ui(Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", ui(Font.BOLD, 12));
        UIManager.put("Label.foreground", TEKS);
        UIManager.put("Label.font", ui(Font.PLAIN, 13));
        UIManager.put("Button.background", CARD_ALT);
        UIManager.put("Button.foreground", TEKS);
        UIManager.put("Button.font", ui(Font.BOLD, 12));
        UIManager.put("TextField.background", FIELD);
        UIManager.put("TextField.foreground", TEKS);
        UIManager.put("TextField.caretForeground", UTAMA);
        UIManager.put("PasswordField.background", FIELD);
        UIManager.put("PasswordField.foreground", TEKS);
        UIManager.put("ComboBox.background", FIELD);
        UIManager.put("ComboBox.foreground", TEKS);
        UIManager.put("ComboBox.selectionBackground", PILIH);
        UIManager.put("ComboBox.selectionForeground", TEKS);
        UIManager.put("List.background", FIELD);
        UIManager.put("List.foreground", TEKS);
        UIManager.put("List.selectionBackground", PILIH);
        UIManager.put("List.selectionForeground", TEKS);
        UIManager.put("ToolTip.background", CARD_ALT);
        UIManager.put("ToolTip.foreground", TEKS);
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(GARIS));
    }

    // ---------- Label ----------
    public static JLabel label(String teks, Font font, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(font);
        l.setForeground(warna);
        return l;
    }

    // ---------- Tombol (method overloading: 3 versi) ----------
    public static Tombol tombol(String teks) { return tombol(teks, UTAMA); }
    public static Tombol tombol(String teks, Color warna) { return new Tombol(teks, warna, false); }
    public static Tombol tombol(String teks, Color warna, boolean garis) { return new Tombol(teks, warna, garis); }

    public static class Tombol extends JButton {
        private final Color warna;
        private final boolean garis;
        private boolean hover, tekan;

        Tombol(String teks, Color warna, boolean garis) {
            super(teks);
            this.warna = warna;
            this.garis = garis;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setFont(ui(Font.BOLD, 13));
            setForeground(garis ? warna : Color.WHITE);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(8, 18, 8, 18));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e)  { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)   { hover = false; tekan = false; repaint(); }
                @Override public void mousePressed(MouseEvent e)  { tekan = true; repaint(); }
                @Override public void mouseReleased(MouseEvent e) { tekan = false; repaint(); }
            });
        }

        @Override public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width + 6, Math.max(d.height, 36));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = halus(g);
            RoundRectangle2D bentuk = new RoundRectangle2D.Double(0.75, 0.75, getWidth() - 1.5, getHeight() - 1.5, 12, 12);
            if (!isEnabled()) {
                g2.setColor(GARIS);
                g2.fill(bentuk);
                setForeground(TEKS_REDUP);
            } else if (garis) {
                g2.setColor(alpha(warna, tekan ? 50 : hover ? 26 : 0));
                g2.fill(bentuk);
                g2.setColor(warna);
                g2.setStroke(new BasicStroke(1.4f));
                g2.draw(bentuk);
                setForeground(warna);
            } else {
                g2.setColor(tekan ? warna.darker() : hover ? warna.brighter() : warna);
                g2.fill(bentuk);
                setForeground(Color.WHITE);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ---------- Kartu (panel putih membulat dengan garis aksen di atas) ----------
    public static class Kartu extends JPanel {
        private final Color aksen;

        public Kartu(LayoutManager tata) { this(tata, null); }

        public Kartu(LayoutManager tata, Color aksen) {
            super(tata);
            this.aksen = aksen;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = halus(g);
            int w = getWidth(), h = getHeight();
            g2.setColor(new Color(40, 40, 120, 14));                                   // bayangan tipis
            g2.fill(new RoundRectangle2D.Double(1, 3, w - 2, h - 4, 16, 16));
            RoundRectangle2D bentuk = new RoundRectangle2D.Double(0.5, 0.5, w - 2, h - 4, 16, 16);
            g2.setColor(CARD);
            g2.fill(bentuk);
            if (aksen != null) {
                Shape lama = g2.getClip();
                g2.clip(bentuk);
                g2.setPaint(new GradientPaint(0, 0, aksen, w, 0, alpha(aksen, 60)));
                g2.fillRect(0, 0, w, 4);
                g2.setClip(lama);
            }
            g2.setColor(GARIS);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(bentuk);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ---------- Latar bergaya toko: gradien lembut + pola tanda plus + cahaya ----------
    public static class Latar extends JPanel {
        public Latar(LayoutManager tata) { super(tata); setOpaque(true); setBackground(BG); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = halus(g);
            int w = getWidth(), h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, new Color(0xDCEFD5), w, h, new Color(0xFBFEF9)));
            g2.fillRect(0, 0, w, h);
            g2.setColor(alpha(UTAMA, 30));
            g2.setStroke(new BasicStroke(2f));
            for (int x = 28; x < w; x += 56) {
                for (int y = 28; y < h; y += 56) {
                    g2.drawLine(x - 4, y, x + 4, y);
                    g2.drawLine(x, y - 4, x, y + 4);
                }
            }
            g2.setPaint(new RadialGradientPaint(w * 0.5f, h * 0.55f, Math.max(w, h) * 0.5f,
                    new float[]{0f, 1f}, new Color[]{new Color(255, 255, 255, 190), new Color(255, 255, 255, 0)}));
            g2.fillRect(0, 0, w, h);
            g2.dispose();
        }
    }

    // ---------- Border membulat untuk field ----------
    static class BorderBulat extends AbstractBorder {
        private final Color warna;
        private final int radius, pad;
        BorderBulat(Color warna, int radius, int pad) { this.warna = warna; this.radius = radius; this.pad = pad; }

        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = halus(g);
            g2.setColor(warna);
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(pad, pad + 5, pad, pad + 5); }
    }

    public static <T extends JTextComponent> T field(T f) {
        f.setOpaque(true);
        f.setBackground(FIELD);
        f.setForeground(TEKS);
        f.setCaretColor(UTAMA);
        f.setSelectionColor(new Color(0xBFE3B8));
        f.setSelectedTextColor(TEKS);
        f.setFont(ui(Font.PLAIN, 13));
        Border biasa = new BorderBulat(GARIS, 8, 7), fokus = new BorderBulat(UTAMA, 8, 7);
        f.setBorder(biasa);
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { f.setBorder(fokus); }
            @Override public void focusLost(FocusEvent e)   { f.setBorder(biasa); }
        });
        return f;
    }

    public static void saatBerubah(JTextComponent f, Runnable aksi) {
        f.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { aksi.run(); }
            @Override public void removeUpdate(DocumentEvent e)  { aksi.run(); }
            @Override public void changedUpdate(DocumentEvent e) { aksi.run(); }
        });
    }

    // ---------- ComboBox terang ----------
    static class ComboUI extends BasicComboBoxUI {
        @Override protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override public void paint(Graphics g) {
                    Graphics2D g2 = halus(g);
                    g2.setColor(FIELD);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.setColor(UTAMA);
                    int cx = getWidth() / 2, cy = getHeight() / 2;
                    g2.fillPolygon(new int[]{cx - 5, cx + 5, cx}, new int[]{cy - 2, cy - 2, cy + 3}, 3);
                    g2.dispose();
                }
            };
            b.setBorder(BorderFactory.createEmptyBorder());
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            return b;
        }
        @Override public void paintCurrentValueBackground(Graphics g, Rectangle r, boolean fokus) {
            g.setColor(FIELD);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
    }

    public static JComboBox<String> combo(String[] isi) {
        JComboBox<String> cb = new JComboBox<>(isi);
        cb.setUI(new ComboUI());
        cb.setFont(ui(Font.PLAIN, 13));
        cb.setBackground(FIELD);
        cb.setForeground(TEKS);
        cb.setBorder(new BorderBulat(GARIS, 8, 3));
        cb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean foc) {
                super.getListCellRendererComponent(l, v, i, sel, foc);
                setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                setBackground(i >= 0 && sel ? PILIH : FIELD);
                setForeground(TEKS);
                setFont(ui(Font.PLAIN, 13));
                return this;
            }
        });
        return cb;
    }

    // ---------- Tabel terang ----------
    static class SelRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            String teks = v == null ? "" : v instanceof Long l ? util.Rupiah.format(l) : String.valueOf(v);
            super.getTableCellRendererComponent(t, teks, sel, false, r, c);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            setBackground(sel ? PILIH : (r % 2 == 0 ? CARD : CARD_ALT));
            Color fg = TEKS;
            switch (teks) {
                case "Tersedia", "Umum" -> fg = HIJAU;
                case "Menipis"          -> fg = new Color(0xB45309);
                case "Habis"            -> fg = MERAH;
                case "Member"           -> fg = UNGU;
                case "Tunai"            -> fg = HIJAU;
                case "QRIS"             -> fg = BIRU;
                case "Debit"            -> fg = new Color(0xB45309);
                default -> { }
            }
            boolean status = !fg.equals(TEKS);
            boolean angka = v instanceof Integer, uang = v instanceof Long;
            setForeground(fg);
            setHorizontalAlignment(angka ? CENTER : uang ? RIGHT : LEFT);
            setFont(ui(status || angka || uang ? Font.BOLD : Font.PLAIN, 13));
            return this;
        }
    }

    public static JScrollPane tabel(JTable t) {
        t.setRowHeight(34);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setBackground(CARD);
        t.setForeground(TEKS);
        t.setFont(ui(Font.PLAIN, 13));
        t.setSelectionBackground(PILIH);
        t.setSelectionForeground(TEKS);
        t.setFillsViewportHeight(true);
        t.setDefaultRenderer(Object.class, new SelRenderer());
        t.setDefaultRenderer(Integer.class, new SelRenderer());
        t.setDefaultRenderer(Long.class, new SelRenderer());

        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 36));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tb, String.valueOf(v).toUpperCase(), false, false, r, c);
                setOpaque(true);
                setBackground(new Color(0xE8F3E4));
                setForeground(UTAMA_GELAP);
                setFont(ui(Font.BOLD, 11));
                setHorizontalAlignment(tb.getColumnClass(c) == Integer.class ? CENTER : tb.getColumnClass(c) == Long.class ? RIGHT : LEFT);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                return this;
            }
        });
        JScrollPane sp = scroll(t);
        sp.setColumnHeaderView(h);
        return sp;
    }

    // mengatur lebar kolom tertentu (kolom pendek seperti ID, No, Status)
    public static void lebar(JTable t, int kolom, int px) {
        TableColumn tc = t.getColumnModel().getColumn(kolom);
        tc.setMinWidth(px / 2);
        tc.setPreferredWidth(px);
        tc.setMaxWidth(px * 2);
    }

    static class ScrollUI extends BasicScrollBarUI {
        @Override protected void configureScrollBarColors() { thumbColor = new Color(0xB5D3AE); trackColor = CARD; }
        @Override protected JButton createDecreaseButton(int o) { return nol(); }
        @Override protected JButton createIncreaseButton(int o) { return nol(); }
        private JButton nol() { JButton b = new JButton(); b.setPreferredSize(new Dimension(0, 0)); return b; }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(CARD);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = halus(g);
            g2.setColor(thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }
    }

    public static JScrollPane scroll(Component isi) {
        JScrollPane sp = new JScrollPane(isi);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setBackground(CARD);
        sp.getViewport().setBackground(CARD);
        sp.getVerticalScrollBar().setUI(new ScrollUI());
        sp.getHorizontalScrollBar().setUI(new ScrollUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
        JPanel pojok = new JPanel();
        pojok.setBackground(new Color(0xE8F3E4));
        sp.setCorner(JScrollPane.UPPER_RIGHT_CORNER, pojok);
        return sp;
    }
}
