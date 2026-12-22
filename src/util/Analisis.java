package util;

import model.Produk;
import model.Transaksi;

import java.time.LocalDate;
import java.util.*;

// Kumpulan analisis data penjualan. Sengaja memakai berbagai Collection (List, Set, Map).
public final class Analisis {
    private Analisis() {}

    // TreeMap: tanggal otomatis terurut -> omzet per hari
    public static Map<String, Long> omzetPerHari(List<Transaksi> data) {
        Map<String, Long> peta = new TreeMap<>();
        for (Transaksi t : data) peta.merge(t.getWaktu().toLocalDate().toString(), t.getTotal(), Long::sum);
        return peta;
    }

    // HashMap: jumlah transaksi untuk tiap metode bayar
    public static Map<String, Integer> frekuensiMetode(List<Transaksi> data) {
        Map<String, Integer> peta = new HashMap<>();
        for (Transaksi t : data) peta.merge(t.getMetode(), 1, Integer::sum);
        return peta;
    }

    // HashSet: pelanggan unik (umum dihitung satu)
    public static Set<String> pelangganUnik(List<Transaksi> data) {
        Set<String> hasil = new HashSet<>();
        for (Transaksi t : data) hasil.add(t.getNamaPelanggan());
        return hasil;
    }

    // LinkedHashSet: kasir yang bertugas, urutan sesuai kemunculan
    public static Set<String> kasirBertugas(List<Transaksi> data) {
        Set<String> hasil = new LinkedHashSet<>();
        for (Transaksi t : data) hasil.add(t.getNamaKasir());
        return hasil;
    }

    // jumlah omzet pada tanggal tertentu
    public static long omzet(List<Transaksi> data, LocalDate tanggal) {
        long n = 0;
        for (Transaksi t : data) if (tanggal.equals(t.getWaktu().toLocalDate())) n += t.getTotal();
        return n;
    }

    public static long totalOmzet(List<Transaksi> data) {
        long n = 0;
        for (Transaksi t : data) n += t.getTotal();
        return n;
    }

    public static long totalDiskon(List<Transaksi> data) {
        long n = 0;
        for (Transaksi t : data) n += t.getDiskon();
        return n;
    }

    // jumlah transaksi pada tanggal tertentu
    public static int jumlahTransaksi(List<Transaksi> data, LocalDate tanggal) {
        int n = 0;
        for (Transaksi t : data) if (tanggal.equals(t.getWaktu().toLocalDate())) n++;
        return n;
    }

    // ArrayList + Collections.sort: produk dengan stok <= batas, yang paling sedikit di atas
    public static List<Produk> stokMenipis(List<Produk> data, int batas) {
        List<Produk> hasil = new ArrayList<>();
        for (Produk p : data) if (p.getStok() <= batas) hasil.add(p);
        Collections.sort(hasil, Comparator.comparingInt(Produk::getStok).thenComparing(Produk::getNama));
        return hasil;
    }

    // Collections.max pada entry Map (null jika map kosong)
    public static <K, V extends Comparable<V>> Map.Entry<K, V> maks(Map<K, V> peta) {
        return peta.isEmpty() ? null : Collections.max(peta.entrySet(), Map.Entry.comparingByValue());
    }
}
