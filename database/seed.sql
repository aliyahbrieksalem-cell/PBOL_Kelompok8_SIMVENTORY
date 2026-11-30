
-- =========================================================
-- SIMVENTORY
-- Seed Data / Data Awal
-- =========================================================

-- ---------------------------------------------------------
-- 1. DATA BARANG
-- ---------------------------------------------------------

INSERT IGNORE INTO barang
(id_barang, kode_barang, nama_barang, kategori, stok, satuan, harga)
VALUES
(1, 'BRG001', 'Laptop', 'Elektronik', 20, 'Unit', 7500000.00),
(2, 'BRG002', 'Mouse', 'Aksesoris', 50, 'Unit', 150000.00),
(3, 'BRG003', 'Keyboard', 'Aksesoris', 30, 'Unit', 250000.00);


-- ---------------------------------------------------------
-- 2. DATA GUDANG
-- ---------------------------------------------------------

INSERT IGNORE INTO gudang
(id_gudang, nama_gudang, lokasi)
VALUES
(1, 'Gudang Utama', 'Lokasi Gudang Utama'),
(2, 'Gudang Cadangan', 'Lokasi Gudang Cadangan');


-- ---------------------------------------------------------
-- 3. DATA SUPPLIER
-- ---------------------------------------------------------

INSERT IGNORE INTO supplier
(id_supplier, nama_supplier, alamat, telepon, email)
VALUES
(1, 'PT Sumber Teknologi', 'Medan', '081234567890', 'sumber@example.com'),
(2, 'CV Aksesoris Digital', 'Medan', '081234567891', 'aksesoris@example.com'),
(3, 'PT Perangkat Nusantara', 'Medan', '081234567892', 'perangkat@example.com');


-- ---------------------------------------------------------
-- 4. DATA USERS
-- ---------------------------------------------------------

INSERT IGNORE INTO users
(id_user, nama, username, password, role)
VALUES
(1, 'Admin Inventra', 'admin', 'hash_password', 'Admin'),
(2, 'Petugas Gudang', 'petugas', 'hash_password', 'Petugas');


-- ---------------------------------------------------------
-- 5. DATA BARANG MASUK
-- ---------------------------------------------------------

INSERT IGNORE INTO barang_masuk
(id_masuk, id_supplier, id_user, tanggal)
VALUES
(1, 1, 1, '2026-11-30 09:00:00'),
(2, 2, 2, '2026-11-30 10:00:00'),
(3, 3, 2, '2026-11-30 11:00:00');


-- ---------------------------------------------------------
-- SEED DATA SELESAI
-- ---------------------------------------------------------
