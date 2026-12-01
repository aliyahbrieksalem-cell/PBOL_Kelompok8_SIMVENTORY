-- =========================================================
-- SIMVENTORY
-- Database Schema
-- =========================================================

-- TABLE: barang
CREATE TABLE IF NOT EXISTS barang (
    id_barang INT NOT NULL AUTO_INCREMENT,
    kode_barang VARCHAR(30) NOT NULL,
    nama_barang VARCHAR(100) NOT NULL,
    kategori VARCHAR(50) DEFAULT NULL,
    stok INT NOT NULL DEFAULT 0,
    satuan VARCHAR(20) DEFAULT NULL,
    harga DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    PRIMARY KEY (id_barang),
    UNIQUE KEY kode_barang (kode_barang)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- TABLE: gudang
CREATE TABLE IF NOT EXISTS gudang (
    id_gudang INT NOT NULL AUTO_INCREMENT,
    nama_gudang VARCHAR(100) NOT NULL,
    lokasi TEXT,
    PRIMARY KEY (id_gudang)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- TABLE: supplier
CREATE TABLE IF NOT EXISTS supplier (
    id_supplier INT NOT NULL AUTO_INCREMENT,
    nama_supplier VARCHAR(100) NOT NULL,
    alamat TEXT,
    telepon VARCHAR(20) DEFAULT NULL,
    email VARCHAR(100) DEFAULT NULL,
    PRIMARY KEY (id_supplier)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- TABLE: users
CREATE TABLE IF NOT EXISTS users (
    id_user INT NOT NULL AUTO_INCREMENT,
    nama VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('Admin','Petugas') NOT NULL,
    aktif TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id_user),
    UNIQUE KEY username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- TABLE: barang_masuk
CREATE TABLE IF NOT EXISTS barang_masuk (
    id_masuk INT NOT NULL AUTO_INCREMENT,
    id_barang INT NOT NULL,
    id_supplier INT NOT NULL,
    id_gudang INT NOT NULL,
    id_user INT NOT NULL,
    jumlah INT NOT NULL,
    tanggal DATETIME DEFAULT CURRENT_TIMESTAMP,
    keterangan TEXT DEFAULT NULL,
    PRIMARY KEY (id_masuk),
    FOREIGN KEY (id_barang) REFERENCES barang(id_barang),
    FOREIGN KEY (id_supplier) REFERENCES supplier(id_supplier),
    FOREIGN KEY (id_gudang) REFERENCES gudang(id_gudang),
    FOREIGN KEY (id_user) REFERENCES users(id_user)
);

-- TABLE: barang_keluar
CREATE TABLE IF NOT EXISTS barang_keluar (
    id_keluar INT NOT NULL AUTO_INCREMENT,
    id_barang INT NOT NULL,
    id_gudang INT NOT NULL,
    id_user INT NOT NULL,
    jumlah INT NOT NULL,
    tanggal DATETIME DEFAULT CURRENT_TIMESTAMP,
    keterangan TEXT DEFAULT NULL,
    PRIMARY KEY (id_keluar),
    KEY id_barang (id_barang),
    KEY id_gudang (id_gudang),
    KEY id_user (id_user),
    CONSTRAINT barang_keluar_ibfk_1
        FOREIGN KEY (id_barang)
        REFERENCES barang (id_barang),
    CONSTRAINT barang_keluar_ibfk_2
        FOREIGN KEY (id_gudang)
        REFERENCES gudang (id_gudang),
    CONSTRAINT barang_keluar_ibfk_3
        FOREIGN KEY (id_user)
        REFERENCES users (id_user)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;