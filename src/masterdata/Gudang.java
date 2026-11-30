package masterdata;

import database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Gudang {
    private int idGudang;
    private String namaGudang;
    private String lokasi;

    public Gudang() {}

    public Gudang(int idGudang, String namaGudang, String lokasi) {
        this.idGudang = idGudang;
        this.namaGudang = namaGudang;
        this.lokasi = lokasi;
    }

    public int getIdGudang() { return idGudang; }
    public void setIdGudang(int idGudang) { this.idGudang = idGudang; }

    public String getNamaGudang() { return namaGudang; }
    public void setNamaGudang(String namaGudang) { this.namaGudang = namaGudang; }

    public String getLokasi() { return lokasi; }
    public void setLokasi(String lokasi) { this.lokasi = lokasi; }

    private static void validasi(Gudang g) {
        if (g.getNamaGudang() == null || g.getNamaGudang().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama gudang tidak boleh kosong.");
        }
        if (g.getLokasi() == null || g.getLokasi().trim().isEmpty()) {
            throw new IllegalArgumentException("Lokasi gudang tidak boleh kosong.");
        }
    }

    public static void insert(Gudang g) throws SQLException {
        validasi(g);
        String sql = "INSERT INTO gudang (nama_gudang, lokasi) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, g.getNamaGudang().trim());
            ps.setString(2, g.getLokasi().trim());
            ps.executeUpdate();
        }
    }

    public static void update(Gudang g) throws SQLException {
        if (g.getIdGudang() <= 0) {
            throw new IllegalArgumentException("Pilih data gudang pada tabel terlebih dahulu.");
        }
        validasi(g);
        String sql = "UPDATE gudang SET nama_gudang = ?, lokasi = ? WHERE id_gudang = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, g.getNamaGudang().trim());
            ps.setString(2, g.getLokasi().trim());
            ps.setInt(3, g.getIdGudang());
            ps.executeUpdate();
        }
    }

    public static void delete(int idGudang) throws SQLException {
        if (idGudang <= 0) {
            throw new IllegalArgumentException("Pilih data gudang yang akan dihapus.");
        }
        String sql = "DELETE FROM gudang WHERE id_gudang = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idGudang);
            ps.executeUpdate();
        }
    }

    public static List<Gudang> search(String keyword) throws SQLException {
        List<Gudang> list = new ArrayList<>();
        String sql = "SELECT * FROM gudang WHERE nama_gudang LIKE ? OR lokasi LIKE ? ORDER BY id_gudang DESC";
        String pola = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Gudang(
                            rs.getInt("id_gudang"),
                            rs.getString("nama_gudang"),
                            rs.getString("lokasi")
                    ));
                }
            }
        }
        return list;
    }
}