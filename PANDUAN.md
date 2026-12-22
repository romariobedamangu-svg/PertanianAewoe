# Pertanian Aewoe - Sistem Kasir Toko Pertanian (Java Swing + MySQL)

Aplikasi desktop OOP: data produk, pelanggan, kasir, transaksi penjualan (keranjang, diskon member, struk), dan laporan.
Database: `pertanian_db` (tabel pelanggan, kasir, produk, transaksi, detail_transaksi).

## Struktur
- `src/config`  : Koneksi (JDBC MySQL)
- `src/model`   : Orang (abstract) -> Pelanggan, Kasir; Produk; ItemKeranjang; Transaksi; DetailTransaksi
- `src/dao`     : Repository<T> (interface) + ProdukDAO, PelangganDAO, KasirDAO, TransaksiDAO
- `src/util`    : Ekspor, BisaDifilter (interface), Analisis (Collection), Rupiah, Struk
- `src/ui`      : SambutanFrame, MainFrame, Tema, Gambar, StrukDialog, dan panel tiap halaman
- `database/pertanian_db.sql` : skrip database (sudah berisi 12 produk, 2 kasir, 2 pelanggan contoh)
- `lib/`        : mysql-connector-j (JDBC driver)

## Cara menjalankan
1. Pasang JDK 17+ dan MySQL (XAMPP juga boleh). Nyalakan MySQL.
2. Import database: jalankan `database/pertanian_db.sql` (phpMyAdmin > Import, atau MySQL Workbench > Run SQL Script).
3. Cek `src/config/Koneksi.java`: user `root`, password kosong, port 3306. Ubah jika berbeda.
4. Jalankan `jalankan.bat` (Windows) atau `./jalankan.sh` (Mac/Linux).
   Atau di VS Code: buka folder PertanianAewoe, buka `src/ui/MainFrame.java`, klik Run.
5. Di halaman sambutan, pastikan status database hijau, lalu klik "Masuk ke Sistem".

## Alur pakai
Menu **Transaksi**: pilih produk (klik dua kali atau tombol "Masukkan ke Keranjang") -> pilih pelanggan
(member otomatis diskon 5%) dan kasir -> pilih metode bayar (Tunai / QRIS / Debit) -> isi uang diterima ->
**Bayar & Cetak Struk**. Stok berkurang otomatis, nomor nota dibuat otomatis (INV-yyyyMMdd-0001).

Menu lain: **Produk** (kode otomatis PRD-001, status stok Tersedia/Menipis/Habis), **Pelanggan**, **Kasir**,
**Laporan** (rekap per bulan, lihat ulang struk, batalkan nota + stok kembali, ekspor CSV).
