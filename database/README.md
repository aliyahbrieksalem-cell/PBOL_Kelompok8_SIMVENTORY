# Simventory Database

## 1. Informasi Database

- Project: Simventory
- Mata Kuliah: PBOL
- DBMS: MySQL
- Database Name: simventory
- Database Engineer: Database Engineer Team

## 2. Daftar Tabel

| Table | Description |
|---|---|
| barang | Menyimpan informasi barang dan stok |
| barang_masuk | Menyimpan transaksi barang masuk |
| gudang | Menyimpan informasi gudang |
| supplier | Menyimpan informasi supplier |
| users | Menyimpan akun pengguna aplikasi |

## 3. Relasi Database

- barang_masuk.id_supplier references supplier.id_supplier
- barang_masuk.id_user references users.id_user

## 4. Database Files

| File | Description |
|---|---|
| schema.sql | Membuat struktur database |
| seed.sql | Mengisi data awal |
| queries.sql | Query CRUD, JOIN dan testing |

## 5. Database Setup

1. Create database named simventory.
2. Import schema.sql.
3. Import seed.sql.
4. Verify the tables in phpMyAdmin.

## 6. Database Connection

Database connection uses Java JDBC and MySQL Connector/J.

Configuration is managed through the project's environment file.

## 7. Notes

The database schema is subject to updates based on
application requirements and team integration.
