package model;

// MODEL: satu baris barang di keranjang belanja (belum disimpan)
public class ItemKeranjang {
    private final Produk produk;
    private int qty;

    public ItemKeranjang(Produk produk, int qty) {
        this.produk = produk;
        this.qty = qty;
    }

    public Produk getProduk() { return produk; }
    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }
    public long subtotal() { return produk.getHarga() * qty; }
}
