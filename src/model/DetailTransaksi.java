package model;

// MODEL: satu baris barang pada transaksi yang sudah tersimpan
public class DetailTransaksi {
    private final int id;
    private final int transaksiId;
    private final String namaProduk;
    private final long harga;
    private final int qty;

    public DetailTransaksi(int id, int transaksiId, String namaProduk, long harga, int qty) {
        this.id = id;
        this.transaksiId = transaksiId;
        this.namaProduk = namaProduk;
        this.harga = harga;
        this.qty = qty;
    }

    public DetailTransaksi(String namaProduk, long harga, int qty) {
        this(0, 0, namaProduk, harga, qty);
    }

    public int getId() { return id; }
    public int getTransaksiId() { return transaksiId; }
    public String getNamaProduk() { return namaProduk; }
    public long getHarga() { return harga; }
    public int getQty() { return qty; }
    public long getSubtotal() { return harga * qty; }
}
