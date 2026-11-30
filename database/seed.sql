-- =========================================================
-- SIMVENTORY
-- Seed Data / Data Awal
-- =========================================================

-- ---------------------------------------------------------
-- 1. DATA BARANG (10 DATA)
-- ---------------------------------------------------------

INSERT IGNORE INTO barang
(id_barang, kode_barang, nama_barang, kategori, stok, satuan, harga)
VALUES
(1, 'BRG001', 'Laptop', 'Elektronik', 20, 'Unit', 7500000.00),
(2, 'BRG002', 'Mouse', 'Aksesoris', 50, 'Unit', 150000.00),
(3, 'BRG003', 'Keyboard', 'Aksesoris', 30, 'Unit', 250000.00),
(4, 'BRG004', 'Monitor', 'Elektronik', 10, 'Unit', 1500000.00),
(5, 'BRG005', 'Printer', 'Elektronik', 8, 'Unit', 2200000.00),
(6, 'BRG006', 'Flashdisk 32GB', 'Penyimpanan', 40, 'Unit', 85000.00),
(7, 'BRG007', 'Harddisk External', 'Penyimpanan', 15, 'Unit', 950000.00),
(8, 'BRG008', 'Webcam', 'Aksesoris', 12, 'Unit', 350000.00),
(9, 'BRG009', 'Headset', 'Aksesoris', 25, 'Unit', 275000.00),
(10, 'BRG010', 'Router WiFi', 'Jaringan', 10, 'Unit', 450000.00);


-- ---------------------------------------------------------
-- 2. DATA GUDANG (10 DATA)
-- ---------------------------------------------------------

INSERT IGNORE INTO gudang
(id_gudang, nama_gudang, lokasi)
VALUES
(1, 'Gudang Utama', 'Medan'),
(2, 'Gudang Cadangan', 'Medan'),
(3, 'Gudang Elektronik', 'Binjai'),
(4, 'Gudang Aksesoris', 'Deli Serdang'),
(5, 'Gudang IT 1', 'Pematang Siantar'),
(6, 'Gudang IT 2', 'Tebing Tinggi'),
(7, 'Gudang Distribusi', 'Sibolga'),
(8, 'Gudang Regional', 'Kisaran'),
(9, 'Gudang Penyimpanan', 'Langkat'),
(10, 'Gudang Operasional', 'Tanjung Balai');


-- ---------------------------------------------------------
-- 3. DATA SUPPLIER (10 DATA)
-- ---------------------------------------------------------

INSERT IGNORE INTO supplier
(id_supplier, nama_supplier, alamat, telepon, email)
VALUES
(1, 'PT Sumber Teknologi', 'Medan', '081234567890', 'sumber@example.com'),
(2, 'CV Aksesoris Digital', 'Medan', '081234567891', 'aksesoris@example.com'),
(3, 'PT Perangkat Nusantara', 'Medan', '081234567892', 'perangkat@example.com'),
(4, 'CV Mitra Komputer', 'Binjai', '081234567893', 'mitra@example.com'),
(5, 'PT Digital Sejahtera', 'Deli Serdang', '081234567894', 'digital@example.com'),
(6, 'CV Teknologi Mandiri', 'Pematang Siantar', '081234567895', 'teknologi@example.com'),
(7, 'PT Hardware Indonesia', 'Tebing Tinggi', '081234567896', 'hardware@example.com'),
(8, 'CV Data Solusi', 'Sibolga', '081234567897', 'data@example.com'),
(9, 'PT Jaringan Global', 'Kisaran', '081234567898', 'jaringan@example.com'),
(10, 'CV Sistem Informatika', 'Langkat', '081234567899', 'sistem@example.com');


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
(id_masuk, id_barang, id_supplier, id_gudang, id_user,
 jumlah, tanggal, keterangan)
VALUES
(1, 1, 1, 1, 1, 5, '2026-11-30 09:00:00',
 'Penerimaan laptop dari supplier'),

(2, 2, 2, 4, 2, 10, '2026-11-30 10:00:00',
 'Penerimaan mouse dari supplier'),

(3, 3, 3, 2, 2, 8, '2026-11-30 11:00:00',
 'Penerimaan keyboard dari supplier');

-- ---------------------------------------------------------
-- 6. DATA BARANG KELUAR
-- ---------------------------------------------------------

INSERT IGNORE INTO barang_keluar
(id_keluar, id_barang, id_gudang, id_user, jumlah, tanggal, keterangan)
VALUES
(1, 1, 1, 2, 2, '2026-11-30 13:00:00', 'Pengeluaran laptop untuk operasional'),
(2, 2, 1, 2, 5, '2026-11-30 13:30:00', 'Pengeluaran mouse untuk staf'),
(3, 3, 2, 2, 3, '2026-11-30 14:00:00', 'Pengeluaran keyboard untuk kantor'),
(4, 4, 3, 1, 1, '2026-11-30 14:30:00', 'Pengeluaran monitor untuk administrasi'),
(5, 5, 4, 2, 1, '2026-11-30 15:00:00', 'Pengeluaran printer untuk kantor'),
(6, 6, 5, 2, 4, '2026-11-30 15:30:00', 'Pengeluaran flashdisk untuk staf'),
(7, 7, 6, 1, 1, '2026-11-30 16:00:00', 'Pengeluaran harddisk untuk backup'),
(8, 8, 7, 2, 1, '2026-11-30 16:30:00', 'Pengeluaran webcam untuk rapat'),
(9, 9, 8, 2, 2, '2026-11-30 17:00:00', 'Pengeluaran headset untuk staf'),
(10, 10, 9, 1, 1, '2026-11-30 17:30:00', 'Pengeluaran router untuk jaringan');


-- ---------------------------------------------------------
-- SEED DATA SELESAI
-- ---------------------------------------------------------