package masterdata;

import database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Barang {
    private int idBarang;
    private String kodeBarang;
    private String namaBarang;
    private String kategori;
    private int stok;
    private String satuan;
    private double harga;

    public Barang() {}

    public Barang(int idBarang, String kodeBarang, String namaBarang, String kategori, int stok, String satuan, double harga) {
        this.idBarang = idBarang;
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.kategori = kategori;
        this.stok = stok;
        this.satuan = satuan;
        this.harga = harga;
    }

    public int getIdBarang() { return idBarang; }
    public void setIdBarang(int idBarang) { this.idBarang = idBarang; }

    public String getKodeBarang() { return kodeBarang; }
    public void setKodeBarang(String kodeBarang) { this.kodeBarang = kodeBarang; }

    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String namaBarang) { this.namaBarang = namaBarang; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }

    public String getSatuan() { return satuan; }
    public void setSatuan(String satuan) { this.satuan = satuan; }

    public double getHarga() { return harga; }
    public void setHarga(double harga) { this.harga = harga; }

    private static void validasi(Barang b) {
        if (b.getKodeBarang() == null || b.getKodeBarang().trim().isEmpty()) {
            throw new IllegalArgumentException("Kode barang tidak boleh kosong.");
        }
        if (b.getNamaBarang() == null || b.getNamaBarang().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama barang tidak boleh kosong.");
        }
        if (b.getStok() < 0) {
            throw new IllegalArgumentException("Stok barang tidak boleh negatif.");
        }
        if (b.getHarga() <= 0) {
            throw new IllegalArgumentException("Harga barang harus lebih dari 0.");
        }
    }

    public static void insert(Barang b) throws SQLException {
        validasi(b);
        String sql = "INSERT INTO barang (kode_barang, nama_barang, kategori, stok, satuan, harga) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getKodeBarang().trim().toUpperCase());
            ps.setString(2, b.getNamaBarang().trim());
            ps.setString(3, b.getKategori());
            ps.setInt(4, b.getStok());
            ps.setString(5, b.getSatuan());
            ps.setDouble(6, b.getHarga());
            ps.executeUpdate();
        }
    }

    public static void update(Barang b) throws SQLException {
        if (b.getIdBarang() <= 0) {
            throw new IllegalArgumentException("Pilih data barang pada tabel terlebih dahulu.");
        }
        validasi(b);
        String sql = "UPDATE barang SET kode_barang = ?, nama_barang = ?, kategori = ?, stok = ?, satuan = ?, harga = ? WHERE id_barang = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getKodeBarang().trim().toUpperCase());
            ps.setString(2, b.getNamaBarang().trim());
            ps.setString(3, b.getKategori());
            ps.setInt(4, b.getStok());
            ps.setString(5, b.getSatuan());
            ps.setDouble(6, b.getHarga());
            ps.setInt(7, b.getIdBarang());
            ps.executeUpdate();
        }
    }

    public static void delete(int idBarang) throws SQLException {
        if (idBarang <= 0) {
            throw new IllegalArgumentException("Pilih data barang yang akan dihapus.");
        }
        String sql = "DELETE FROM barang WHERE id_barang = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBarang);
            ps.executeUpdate();
        }
    }

    public static List<Barang> search(String keyword) throws SQLException {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT * FROM barang WHERE kode_barang LIKE ? OR nama_barang LIKE ? OR kategori LIKE ? ORDER BY id_barang DESC";
        String pola = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Barang(
                            rs.getInt("id_barang"),
                            rs.getString("kode_barang"),
                            rs.getString("nama_barang"),
                            rs.getString("kategori"),
                            rs.getInt("stok"),
                            rs.getString("satuan"),
                            rs.getDouble("harga")
                    ));
                }
            }
        }
        return list;
    }
}