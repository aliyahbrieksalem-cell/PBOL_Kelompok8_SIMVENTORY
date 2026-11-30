package masterdata;

import database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Supplier {
    private int idSupplier;
    private String namaSupplier;
    private String alamat;
    private String telepon;
    private String email;

    public Supplier() {}

    public Supplier(int idSupplier, String namaSupplier, String alamat, String telepon, String email) {
        this.idSupplier = idSupplier;
        this.namaSupplier = namaSupplier;
        this.alamat = alamat;
        this.telepon = telepon;
        this.email = email;
    }

    public int getIdSupplier() { return idSupplier; }
    public void setIdSupplier(int idSupplier) { this.idSupplier = idSupplier; }

    public String getNamaSupplier() { return namaSupplier; }
    public void setNamaSupplier(String namaSupplier) { this.namaSupplier = namaSupplier; }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    public String getTelepon() { return telepon; }
    public void setTelepon(String telepon) { this.telepon = telepon; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    private static void validasi(Supplier s) {
        if (s.getNamaSupplier() == null || s.getNamaSupplier().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama supplier tidak boleh kosong.");
        }
        if (s.getAlamat() == null || s.getAlamat().trim().isEmpty()) {
            throw new IllegalArgumentException("Alamat supplier tidak boleh kosong.");
        }
        if (s.getTelepon() == null || s.getTelepon().trim().length() < 8) {
            throw new IllegalArgumentException("Nomor telepon minimal 8 digit.");
        }
        if (s.getEmail() == null || !s.getEmail().contains("@")) {
            throw new IllegalArgumentException("Format email supplier tidak valid.");
        }
    }

    public static void insert(Supplier s) throws SQLException {
        validasi(s);
        String sql = "INSERT INTO supplier (nama_supplier, alamat, telepon, email) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getNamaSupplier().trim());
            ps.setString(2, s.getAlamat().trim());
            ps.setString(3, s.getTelepon().trim());
            ps.setString(4, s.getEmail().trim());
            ps.executeUpdate();
        }
    }

    public static void update(Supplier s) throws SQLException {
        if (s.getIdSupplier() <= 0) {
            throw new IllegalArgumentException("Pilih data supplier pada tabel terlebih dahulu.");
        }
        validasi(s);
        String sql = "UPDATE supplier SET nama_supplier = ?, alamat = ?, telepon = ?, email = ? WHERE id_supplier = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getNamaSupplier().trim());
            ps.setString(2, s.getAlamat().trim());
            ps.setString(3, s.getTelepon().trim());
            ps.setString(4, s.getEmail().trim());
            ps.setInt(5, s.getIdSupplier());
            ps.executeUpdate();
        }
    }

    public static void delete(int idSupplier) throws SQLException {
        if (idSupplier <= 0) {
            throw new IllegalArgumentException("Pilih data supplier yang akan dihapus.");
        }
        String sql = "DELETE FROM supplier WHERE id_supplier = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSupplier);
            ps.executeUpdate();
        }
    }

    public static List<Supplier> search(String keyword) throws SQLException {
        List<Supplier> list = new ArrayList<>();
        String sql = "SELECT * FROM supplier WHERE nama_supplier LIKE ? OR alamat LIKE ? OR telepon LIKE ? OR email LIKE ? ORDER BY id_supplier DESC";
        String pola = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);
            ps.setString(4, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Supplier(
                            rs.getInt("id_supplier"),
                            rs.getString("nama_supplier"),
                            rs.getString("alamat"),
                            rs.getString("telepon"),
                            rs.getString("email")
                    ));
                }
            }
        }
        return list;
    }
}