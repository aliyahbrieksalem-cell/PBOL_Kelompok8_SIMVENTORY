
-- =========================================================
-- SIMVENTORY
-- SQL CRUD & JOIN TESTING
-- =========================================================


-- ---------------------------------------------------------
-- A. SELECT
-- ---------------------------------------------------------

-- Menampilkan seluruh barang
SELECT * FROM barang;

-- Menampilkan seluruh supplier
SELECT * FROM supplier;

-- Menampilkan seluruh gudang
SELECT * FROM gudang;

-- Menampilkan seluruh users
SELECT * FROM users;

-- Menampilkan transaksi barang masuk
SELECT * FROM barang_masuk;


-- ---------------------------------------------------------
-- B. INSERT
-- ---------------------------------------------------------

-- Contoh menambahkan barang
INSERT INTO barang
(kode_barang, nama_barang, kategori, stok, satuan, harga)
VALUES
('BRG004', 'Monitor', 'Elektronik', 10, 'Unit', 1500000.00);


-- ---------------------------------------------------------
-- C. UPDATE
-- ---------------------------------------------------------

-- Mengubah stok barang
UPDATE barang
SET stok = 25
WHERE kode_barang = 'BRG001';


-- ---------------------------------------------------------
-- D. DELETE
-- ---------------------------------------------------------

-- Menghapus barang berdasarkan kode
-- Pastikan data yang akan dihapus benar!

DELETE FROM barang
WHERE kode_barang = 'BRG004';


-- ---------------------------------------------------------
-- E. JOIN
-- ---------------------------------------------------------

-- Menampilkan transaksi beserta supplier dan user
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


-- ---------------------------------------------------------
-- F. SEARCH
-- ---------------------------------------------------------

-- Mencari barang berdasarkan nama
SELECT *
FROM barang
WHERE nama_barang LIKE '%Laptop%';


-- ---------------------------------------------------------
-- G. SORTING
-- ---------------------------------------------------------

-- Mengurutkan barang berdasarkan harga tertinggi
SELECT *
FROM barang
ORDER BY harga DESC;


-- ---------------------------------------------------------
-- H. AGGREGATE
-- ---------------------------------------------------------

-- Menghitung total jenis barang
SELECT COUNT(*) AS total_jenis_barang
FROM barang;

-- Menghitung total stok seluruh barang
SELECT SUM(stok) AS total_stok
FROM barang;

-- Menghitung rata-rata harga barang
SELECT AVG(harga) AS rata_rata_harga
FROM barang;


-- ---------------------------------------------------------
-- SQL TESTING SELESAI
-- ---------------------------------------------------------
