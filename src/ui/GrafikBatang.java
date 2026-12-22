package ui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

// Grafik batang horizontal sederhana (mis. produk terlaris)
public class GrafikBatang extends JComponent {
    private static final Color[] WARNA = {Tema.UTAMA, Tema.BIRU, Tema.HIJAU, Tema.KUNING, Tema.UNGU, Tema.MERAH};
    private List<Map.Entry<String, Long>> data = new ArrayList<>();
    private Function<Long, String> format = v -> String.valueOf(v);
    private String kosong = "Belum ada data";

    public void setKosong(String teks) { kosong = teks; }

    public void setData(Map<String, Long> peta, Function<Long, String> format) {
        this.format = format;
        data = new ArrayList<>(peta.entrySet());
        data.sort(Map.Entry.<String, Long>comparingByValue().reversed());   // terbanyak dulu
        if (data.size() > 6) data = new ArrayList<>(data.subList(0, 6));
        repaint();
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.halus(g);
        int w = getWidth(), h = getHeight();
        if (data.isEmpty()) {
            g2.setFont(Tema.ui(Font.PLAIN, 13));
            g2.setColor(Tema.TEKS_REDUP);
            g2.drawString(kosong, (w - g2.getFontMetrics().stringWidth(kosong)) / 2, h / 2);
            g2.dispose();
            return;
        }
        long maks = Math.max(1, data.get(0).getValue());
        int baris = Math.min(36, h / data.size());
        int kiri = 130, kanan = 90, tebal = Math.max(8, baris - 18);
        for (int i = 0; i < data.size(); i++) {
            Map.Entry<String, Long> e = data.get(i);
            int y = i * baris + (baris - tebal) / 2;
            g2.setFont(Tema.ui(Font.PLAIN, 12));
            g2.setColor(Tema.TEKS);
            String nama = e.getKey();
            while (nama.length() > 3 && g2.getFontMetrics().stringWidth(nama) > kiri - 8) nama = nama.substring(0, nama.length() - 2);
            if (!nama.equals(e.getKey())) nama += "…";
            g2.drawString(nama, 0, y + tebal - 1);
            int lebarTrack = Math.max(10, w - kiri - kanan);
            g2.setColor(new Color(0xE8EAF8));
            g2.fillRoundRect(kiri, y, lebarTrack, tebal, tebal, tebal);
            int isi = (int) Math.max(tebal, lebarTrack * ((double) e.getValue() / maks));
            Color warna = WARNA[i % WARNA.length];
            g2.setPaint(new GradientPaint(kiri, 0, warna, kiri + isi, 0, Tema.alpha(warna, 170)));
            g2.fillRoundRect(kiri, y, isi, tebal, tebal, tebal);
            g2.setFont(Tema.ui(Font.BOLD, 12));
            g2.setColor(Tema.TEKS_REDUP);
            String v = format.apply(e.getValue());
            g2.drawString(v, w - g2.getFontMetrics().stringWidth(v), y + tebal - 1);
        }
        g2.dispose();
    }
}
