package ui;

import javax.swing.Timer;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

// Gambar pertanian beranimasi (Java2D, tanpa file gambar)
public class Gambar extends JComponent {
    public enum Jenis { SAWAH, PETANI, PADI }

    private final Jenis jenis;
    private int fase = 0;
    private final Timer timer = new Timer(40, e -> { fase++; repaint(); });

    public Gambar(Jenis jenis, int ukuran) { this(jenis, ukuran, ukuran); }

    public Gambar(Jenis jenis, int lebar, int tinggi) {
        this.jenis = jenis;
        setOpaque(false);
        setPreferredSize(new Dimension(lebar, tinggi));
        setMinimumSize(new Dimension(Math.min(lebar, tinggi), tinggi));
    }

    @Override public void addNotify()    { super.addNotify(); timer.start(); }
    @Override public void removeNotify() { timer.stop(); super.removeNotify(); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        if (jenis == Jenis.SAWAH) sawah(g2, w, h);
        else {
            int s = Math.min(w, h);
            g2.translate((w - s) / 2.0, (h - s) / 2.0);
            g2.scale(s / 100.0, s / 100.0);
            if (jenis == Jenis.PETANI) petani(g2, 50, 96, 1);
            else for (int i = 0; i < 5; i++) padi(g2, 18 + i * 16, 96, 3.2, i);
        }
        g2.dispose();
    }

    private static void isi(Graphics2D g, int rgb, Shape s) { g.setColor(new Color(rgb)); g.fill(s); }

    private void sawah(Graphics2D g, int w, int h) {
        g.clip(new RoundRectangle2D.Double(0, 0, w, h, 20, 20));
        g.setPaint(new GradientPaint(0, 0, new Color(0x8FD3F4), 0, h * .55f, new Color(0xFFF3C4)));
        g.fillRect(0, 0, w, h);
        double u = h / 100.0;
        isi(g, 0xFFC93C, new Ellipse2D.Double(w * .78, 8 * u, 22 * u, 22 * u));      // matahari
        for (int i = 0; i < 3; i++) {                                               // awan
            double x = (fase * .4 + i * w / 3.0) % (w + 60 * u) - 40 * u, y = (10 + i * 6) * u;
            isi(g, 0xFFFFFF, new Ellipse2D.Double(x, y, 30 * u, 10 * u));
            isi(g, 0xFFFFFF, new Ellipse2D.Double(x + 7 * u, y - 4 * u, 16 * u, 12 * u));
        }
        gunung(g, w * .28, w * .34, h, 18 * u, 0x6C9A8B);
        gunung(g, w * .68, w * .40, h, 27 * u, 0x83AE9C);
        int[] petak = {0x9CCC65, 0x7CB342, 0xAED581, 0x689F38};                     // petak sawah
        for (int i = 0; i < 4; i++)
            isi(g, petak[i], new Rectangle2D.Double(0, (52 + i * 12) * u, w, 13 * u));
        g.setColor(new Color(0x8D6E63));                                            // pematang
        g.setStroke(new BasicStroke((float) (1.5 * u)));
        for (int i = -2; i <= 2; i++) g.draw(new Line2D.Double(w / 2.0 + i * w * .08, 52 * u, w / 2.0 + i * w * .35, h));
        for (int baris = 0; baris < 3; baris++)                                     // tanaman padi
            for (double x = 6 * u; x < w; x += 17 * u)
                padi(g, x + baris * 6 * u, (70 + baris * 15) * u, u * (.7 + baris * .25), (int) x);
        petani(g, w * .24, 92 * u, u * .55);
        petani(g, w * .70, 80 * u, u * .38);
    }

    private static void gunung(Graphics2D g, double cx, double r, int h, double puncak, int rgb) {
        Path2D p = new Path2D.Double();
        p.moveTo(cx - r, h * .56); p.lineTo(cx, puncak); p.lineTo(cx + r, h * .56); p.closePath();
        isi(g, rgb, p);
    }

    private void padi(Graphics2D g, double x, double y, double k, int geser) {
        double ayun = Math.sin(fase * .08 + geser) * 2 * k;
        for (int i = -2; i <= 2; i++) {
            double ux = x + i * 3 * k + ayun, uy = y - (15 - Math.abs(i) * 2) * k;
            g.setColor(new Color(0x33691E));
            g.setStroke(new BasicStroke((float) k, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new QuadCurve2D.Double(x, y, x, uy, ux, uy));
            isi(g, 0xF9C74F, new Ellipse2D.Double(ux - 1.5 * k, uy - k, 3 * k, 5 * k));   // bulir
        }
    }

    // petani bercaping; (x, y) = titik kaki, tinggi asli sekitar 85
    private void petani(Graphics2D g0, double x, double y, double k) {
        Graphics2D g = (Graphics2D) g0.create();
        g.translate(x, y); g.scale(k, k);
        isi(g, 0x4E342E, new RoundRectangle2D.Double(-12, -28, 9, 28, 5, 5));    // kaki
        isi(g, 0x4E342E, new RoundRectangle2D.Double(3, -28, 9, 28, 5, 5));
        isi(g, 0xD84315, new RoundRectangle2D.Double(-16, -58, 32, 34, 14, 14)); // baju
        isi(g, 0xE0A878, new Ellipse2D.Double(-11, -77, 22, 22));                // wajah
        isi(g, 0x3E2723, new Ellipse2D.Double(-6, -68, 3, 3));
        isi(g, 0x3E2723, new Ellipse2D.Double(3, -68, 3, 3));
        g.setStroke(new BasicStroke(1.5f));
        g.draw(new Arc2D.Double(-5, -68, 10, 8, 200, 140, Arc2D.OPEN));          // senyum
        Path2D caping = new Path2D.Double();
        caping.moveTo(-26, -69); caping.lineTo(0, -88); caping.lineTo(26, -69); caping.closePath();
        isi(g, 0xD4A752, caping);
        g.rotate(Math.sin(fase * .1) * .12, 14, -48);                            // tangan & cangkul
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0x8D6E63)); g.draw(new Line2D.Double(32, -66, 20, -6));
        isi(g, 0x546E7A, new Rectangle2D.Double(10, -9, 14, 7));
        g.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0xE0A878)); g.draw(new Line2D.Double(12, -50, 27, -42));
        g.dispose();
    }
}
