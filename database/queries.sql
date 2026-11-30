-- =========================================================
-- SIMVENTORY
-- SQL CRUD, JOIN, SEARCH, SORTING & AGGREGATE TESTING
-- =========================================================


-- ---------------------------------------------------------
-- A. SELECT / MENAMPILKAN DATA
-- ---------------------------------------------------------

-- 1. Menampilkan seluruh barang
SELECT * FROM barang;

-- 2. Menampilkan seluruh gudang
SELECT * FROM gudang;

-- 3. Menampilkan seluruh supplier
SELECT * FROM supplier;

-- 4. Menampilkan seluruh users
SELECT * FROM users;

-- 5. Menampilkan transaksi barang masuk
SELECT * FROM barang_masuk;

-- 6. Menampilkan transaksi barang keluar
SELECT * FROM barang_keluar;


-- ---------------------------------------------------------
-- B. INSERT / MENAMBAHKAN DATA
-- ---------------------------------------------------------

-- Contoh menambahkan barang baru
-- Jalankan jika ingin menguji INSERT

-- INSERT INTO barang
-- (kode_barang, nama_barang, kategori, stok, satuan, harga)
-- VALUES
-- ('BRG011', 'Scanner', 'Elektronik', 5, 'Unit', 1200000.00);


-- Contoh menambahkan transaksi barang keluar
-- Pastikan ID barang, gudang, dan user tersedia

-- INSERT INTO barang_keluar
-- (id_barang, id_gudang, id_user, jumlah, tanggal, keterangan)
-- VALUES
-- (1, 1, 2, 1, NOW(), 'Contoh pengeluaran barang');


-- ---------------------------------------------------------
-- C. UPDATE / MENGUBAH DATA
-- ---------------------------------------------------------

-- Contoh mengubah harga barang
-- UPDATE barang
-- SET harga = 8000000.00
-- WHERE kode_barang = 'BRG001';


-- Contoh mengubah keterangan transaksi barang keluar
-- UPDATE barang_keluar
-- SET keterangan = 'Pengeluaran barang untuk kebutuhan kantor'
-- WHERE id_keluar = 1;


-- ---------------------------------------------------------
-- D. DELETE / MENGHAPUS DATA
-- ---------------------------------------------------------

-- Contoh menghapus barang berdasarkan kode
-- Pastikan barang tidak terhubung dengan transaksi
-- dan data yang akan dihapus benar!

-- DELETE FROM barang
-- WHERE kode_barang = 'BRG011';


-- Contoh menghapus transaksi barang keluar
-- DELETE FROM barang_keluar
-- WHERE id_keluar = 1;


-- ---------------------------------------------------------
-- E. JOIN / RELASI TABEL
-- ---------------------------------------------------------

-- 1. JOIN barang masuk dengan supplier dan users
SELECT
    bm.id_masuk,
    s.nama_supplier,
    u.nama AS nama_petugas,
    bm.tanggal
FROM barang_masuk bm
JOIN supplier s
    ON bm.id_supplier = s.id_supplier
JOIN users u
    ON bm.id_user = u.id_user;


-- 2. JOIN barang keluar dengan barang, gudang, dan users
SELECT
    bk.id_keluar,
    b.kode_barang,
    b.nama_barang,
    g.nama_gudang,
    u.nama AS nama_petugas,
    bk.jumlah,
    bk.tanggal,
    bk.keterangan
FROM barang_keluar bk
JOIN barang b
    ON bk.id_barang = b.id_barang
JOIN gudang g
    ON bk.id_gudang = g.id_gudang
JOIN users u
    ON bk.id_user = u.id_user;


-- 3. JOIN barang dengan informasi kategori
SELECT
    id_barang,
    kode_barang,
    nama_barang,
    kategori,
    stok,
    satuan,
    harga
FROM barang;


-- ---------------------------------------------------------
-- F. SEARCH / PENCARIAN
-- ---------------------------------------------------------

-- Mencari barang berdasarkan nama
SELECT *
FROM barang
WHERE nama_barang LIKE '%Laptop%';


-- Mencari supplier berdasarkan nama
SELECT *
FROM supplier
WHERE nama_supplier LIKE '%Teknologi%';


-- Mencari transaksi barang keluar berdasarkan keterangan
SELECT *
FROM barang_keluar
WHERE keterangan LIKE '%operasional%';


-- ---------------------------------------------------------
-- G. SORTING / PENGURUTAN
-- ---------------------------------------------------------

-- Mengurutkan barang berdasarkan harga tertinggi
SELECT *
FROM barang
ORDER BY harga DESC;


-- Mengurutkan barang berdasarkan stok terendah
SELECT *
FROM barang
ORDER BY stok ASC;


-- Mengurutkan transaksi barang keluar berdasarkan tanggal terbaru
SELECT *
FROM barang_keluar
ORDER BY tanggal DESC;


-- ---------------------------------------------------------
-- H. AGGREGATE / PERHITUNGAN
-- ---------------------------------------------------------

-- 1. Menghitung total jenis barang
SELECT COUNT(*) AS total_jenis_barang
FROM barang;


-- 2. Menghitung total stok seluruh barang
SELECT SUM(stok) AS total_stok
FROM barang;


-- 3. Menghitung rata-rata harga barang
SELECT AVG(harga) AS rata_rata_harga
FROM barang;


-- 4. Menghitung total transaksi barang masuk
SELECT COUNT(*) AS total_transaksi_barang_masuk
FROM barang_masuk;


-- 5. Menghitung total transaksi barang keluar
SELECT COUNT(*) AS total_transaksi_barang_keluar
FROM barang_keluar;


-- 6. Menghitung total barang yang keluar
SELECT SUM(jumlah) AS total_barang_keluar
FROM barang_keluar;


-- 7. Menghitung jumlah transaksi barang keluar
-- berdasarkan masing-masing gudang
SELECT
    g.nama_gudang,
    COUNT(bk.id_keluar) AS total_transaksi
FROM gudang g
LEFT JOIN barang_keluar bk
    ON g.id_gudang = bk.id_gudang
GROUP BY g.id_gudang, g.nama_gudang;


-- ---------------------------------------------------------
-- I. VERIFIKASI DATA MASTER DAN TRANSAKSI
-- ---------------------------------------------------------

-- Menghitung jumlah data setiap tabel
SELECT 'barang' AS nama_tabel, COUNT(*) AS total_data
FROM barang

UNION ALL

SELECT 'gudang', COUNT(*)
FROM gudang

UNION ALL

SELECT 'supplier', COUNT(*)
FROM supplier

UNION ALL

SELECT 'users', COUNT(*)
FROM users

UNION ALL

SELECT 'barang_masuk', COUNT(*)
FROM barang_masuk

UNION ALL

SELECT 'barang_keluar', COUNT(*)
FROM barang_keluar;


-- ---------------------------------------------------------
-- J. VERIFIKASI FOREIGN KEY
-- ---------------------------------------------------------

SELECT
    TABLE_NAME,
    COLUMN_NAME,
    CONSTRAINT_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'simventory'
AND REFERENCED_TABLE_NAME IS NOT NULL
ORDER BY TABLE_NAME;


-- ---------------------------------------------------------
-- SQL TESTING SELESAI
-- ---------------------------------------------------------