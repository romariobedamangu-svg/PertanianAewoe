package model;

// MODEL: barang yang dijual
public class Produk {
    private final int id;
    private String kode;
    private String nama;
    private String kategori;
    private long harga;
    private int stok;

    public Produk(int id, String kode, String nama, String kategori, long harga, int stok) {
        this.id = id;
        this.kode = kode == null ? "" : kode;
        setNama(nama);
        this.kategori = kategori == null ? "" : kategori;
        setHarga(harga);
        setStok(stok);
    }

    // overloading: tanpa id, untuk produk baru
    public Produk(String kode, String nama, String kategori, long harga, int stok) {
        this(0, kode, nama, kategori, harga, stok);
    }

    public int getId() { return id; }
    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public String getKategori() { return kategori; }
    public long getHarga() { return harga; }
    public int getStok() { return stok; }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama produk tidak boleh kosong");
        this.nama = nama.trim();
    }
    public void setHarga(long harga) {
        if (harga < 0) throw new IllegalArgumentException("Harga tidak boleh negatif");
        this.harga = harga;
    }
    public void setStok(int stok) {
        if (stok < 0) throw new IllegalArgumentException("Stok tidak boleh negatif");
        this.stok = stok;
    }

    public String statusStok() {
        if (stok == 0) return "Habis";
        return stok <= 5 ? "Menipis" : "Tersedia";
    }

    @Override
    public String toString() { return kode + " - " + nama; }
}
