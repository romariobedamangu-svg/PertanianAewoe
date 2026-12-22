package util;

import model.DetailTransaksi;
import model.Transaksi;

import java.time.format.DateTimeFormatter;
import java.util.List;

// Menyusun teks struk (huruf monospasi, lebar 38 karakter)
public final class Struk {
    private Struk() {}

    private static final int LEBAR = 38;
    private static final String GARIS = "-".repeat(LEBAR);

    public static String buat(Transaksi t, List<DetailTransaksi> detail) {
        StringBuilder sb = new StringBuilder();
        sb.append(tengah("PERTANIAN AEWOE")).append('\n');
        sb.append(tengah("Denpasar, Bali")).append('\n');
        sb.append(GARIS).append('\n');
        sb.append(baris("Nota", t.getNoNota())).append('\n');
        sb.append(baris("Waktu", t.getWaktu().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")))).append('\n');
        sb.append(baris("Kasir", t.getNamaKasir())).append('\n');
        sb.append(baris("Pelanggan", t.getNamaPelanggan())).append('\n');
        sb.append(GARIS).append('\n');
        for (DetailTransaksi d : detail) {
            sb.append(d.getNamaProduk()).append('\n');
            sb.append(baris("  " + d.getQty() + " x " + Rupiah.angka(d.getHarga()), Rupiah.angka(d.getSubtotal()))).append('\n');
        }
        sb.append(GARIS).append('\n');
        sb.append(baris("Subtotal", Rupiah.format(t.getSubtotal()))).append('\n');
        if (t.getDiskon() > 0) sb.append(baris("Diskon member", "-" + Rupiah.format(t.getDiskon()))).append('\n');
        sb.append(baris("TOTAL", Rupiah.format(t.getTotal()))).append('\n');
        sb.append(baris("Bayar (" + t.getMetode() + ")", Rupiah.format(t.getBayar()))).append('\n');
        sb.append(baris("Kembali", Rupiah.format(t.getKembali()))).append('\n');
        sb.append(GARIS).append('\n');
        sb.append(tengah("Terima kasih, selamat bertani!")).append('\n');
        return sb.toString();
    }

    private static String baris(String kiri, String kanan) {
        int spasi = Math.max(1, LEBAR - kiri.length() - kanan.length());
        return kiri + " ".repeat(spasi) + kanan;
    }

    private static String tengah(String teks) {
        return " ".repeat(Math.max(0, (LEBAR - teks.length()) / 2)) + teks;
    }
}
