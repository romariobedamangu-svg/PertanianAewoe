package model;

import java.time.LocalDateTime;

// MODEL: satu nota penjualan
public class Transaksi {
    public static final String TUNAI = "Tunai";
    public static final String QRIS = "QRIS";
    public static final String DEBIT = "Debit";
    public static final String[] DAFTAR_METODE = {TUNAI, QRIS, DEBIT};

    private final int id;
    private String noNota;
    private final LocalDateTime waktu;
    private final int pelangganId;      // 0 = pelanggan umum (tanpa data)
    private final int kasirId;
    private final long subtotal;
    private final long diskon;
    private final long total;
    private final long bayar;
    private final long kembali;
    private final String metode;

    // data tambahan hasil JOIN (hanya untuk tampilan)
    private String namaPelanggan = "Umum";
    private String namaKasir = "";
    private int jumlahItem;

    public Transaksi(int id, String noNota, LocalDateTime waktu, int pelangganId, int kasirId,
                     long subtotal, long diskon, long total, long bayar, long kembali, String metode) {
        this.id = id;
        this.noNota = noNota == null ? "" : noNota;
        this.waktu = waktu;
        this.pelangganId = pelangganId;
        this.kasirId = kasirId;
        this.subtotal = subtotal;
        this.diskon = diskon;
        this.total = total;
        this.bayar = bayar;
        this.kembali = kembali;
        this.metode = metode;
    }

    // overloading: transaksi baru (id & nota diberikan database/DAO); kembalian dihitung otomatis
    public Transaksi(int pelangganId, int kasirId, long subtotal, long diskon, long bayar, String metode) {
        this(0, "", LocalDateTime.now(), pelangganId, kasirId, subtotal, diskon,
                subtotal - diskon, bayar, bayar - (subtotal - diskon), metode);
    }

    public void setTampilan(String namaPelanggan, String namaKasir, int jumlahItem) {
        this.namaPelanggan = namaPelanggan == null ? "Umum" : namaPelanggan;
        this.namaKasir = namaKasir == null ? "" : namaKasir;
        this.jumlahItem = jumlahItem;
    }

    public void setNoNota(String noNota) { this.noNota = noNota; }

    public int getId() { return id; }
    public String getNoNota() { return noNota; }
    public LocalDateTime getWaktu() { return waktu; }
    public int getPelangganId() { return pelangganId; }
    public int getKasirId() { return kasirId; }
    public long getSubtotal() { return subtotal; }
    public long getDiskon() { return diskon; }
    public long getTotal() { return total; }
    public long getBayar() { return bayar; }
    public long getKembali() { return kembali; }
    public String getMetode() { return metode; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public String getNamaKasir() { return namaKasir; }
    public int getJumlahItem() { return jumlahItem; }

    @Override
    public String toString() { return noNota + " | " + namaPelanggan + " | " + total; }
}
