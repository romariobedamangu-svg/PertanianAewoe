CREATE DATABASE IF NOT EXISTS pertanian_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pertanian_db;

CREATE TABLE IF NOT EXISTS pelanggan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    alamat VARCHAR(255),
    no_hp VARCHAR(20),
    tipe ENUM('Umum','Member') NOT NULL DEFAULT 'Umum'
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS kasir (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    alamat VARCHAR(255),
    no_hp VARCHAR(20),
    shift VARCHAR(50) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS produk (
    id INT AUTO_INCREMENT PRIMARY KEY,
    kode VARCHAR(30) NOT NULL UNIQUE,
    nama VARCHAR(100) NOT NULL,
    kategori VARCHAR(50),
    harga BIGINT NOT NULL CHECK (harga >= 0),
    stok INT NOT NULL DEFAULT 0 CHECK (stok >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS transaksi (
    id INT AUTO_INCREMENT PRIMARY KEY,
    no_nota VARCHAR(30) NOT NULL UNIQUE,
    waktu DATETIME NOT NULL,
    pelanggan_id INT NULL,
    kasir_id INT NOT NULL,
    subtotal BIGINT NOT NULL,
    diskon BIGINT NOT NULL DEFAULT 0,
    total BIGINT NOT NULL,
    bayar BIGINT NOT NULL,
    kembali BIGINT NOT NULL,
    metode ENUM('Tunai','QRIS','Debit') NOT NULL DEFAULT 'Tunai',
    CONSTRAINT fk_transaksi_pelanggan FOREIGN KEY (pelanggan_id)
        REFERENCES pelanggan(id) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_transaksi_kasir FOREIGN KEY (kasir_id)
        REFERENCES kasir(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detail_transaksi (
    id INT AUTO_INCREMENT PRIMARY KEY,
    transaksi_id INT NOT NULL,
    produk_id INT NOT NULL,
    harga BIGINT NOT NULL,
    qty INT NOT NULL,
    subtotal BIGINT NOT NULL,
    CONSTRAINT fk_detail_transaksi FOREIGN KEY (transaksi_id)
        REFERENCES transaksi(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_detail_produk FOREIGN KEY (produk_id)
        REFERENCES produk(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- Data awal agar aplikasi langsung bisa dipakai.
INSERT INTO kasir (nama, alamat, no_hp, shift)
SELECT 'Budi Santoso', 'Denpasar', '081234567890', 'Pagi (08:00-15:00)'
WHERE NOT EXISTS (SELECT 1 FROM kasir WHERE nama='Budi Santoso');
INSERT INTO kasir (nama, alamat, no_hp, shift)
SELECT 'Sari Wulandari', 'Denpasar', '081298765432', 'Sore (15:00-22:00)'
WHERE NOT EXISTS (SELECT 1 FROM kasir WHERE nama='Sari Wulandari');

INSERT INTO pelanggan (nama, alamat, no_hp, tipe)
SELECT 'Made Wirawan', 'Sanur', '081311112222', 'Member'
WHERE NOT EXISTS (SELECT 1 FROM pelanggan WHERE nama='Made Wirawan');
INSERT INTO pelanggan (nama, alamat, no_hp, tipe)
SELECT 'Ayu Lestari', 'Kuta', '081322223333', 'Umum'
WHERE NOT EXISTS (SELECT 1 FROM pelanggan WHERE nama='Ayu Lestari');

INSERT INTO produk (kode, nama, kategori, harga, stok) VALUES
('PRD-001','Benih Padi Ciherang 5kg','Benih',75000,40),
('PRD-002','Benih Jagung Hibrida 1kg','Benih',95000,35),
('PRD-003','Benih Cabai Rawit','Benih',28000,60),
('PRD-004','Pupuk Urea 5kg','Pupuk',45000,50),
('PRD-005','Pupuk NPK 5kg','Pupuk',85000,45),
('PRD-006','Pupuk Kompos 10kg','Pupuk',25000,80),
('PRD-007','Insektisida 250ml','Pestisida',38000,30),
('PRD-008','Herbisida 1L','Pestisida',72000,25),
('PRD-009','Cangkul','Alat',85000,15),
('PRD-010','Sabit','Alat',40000,20),
('PRD-011','Sprayer 16L','Alat',350000,8),
('PRD-012','Sarung Tangan Kebun','Alat',12000,4)
ON DUPLICATE KEY UPDATE nama=VALUES(nama);
