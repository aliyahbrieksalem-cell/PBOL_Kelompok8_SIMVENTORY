package transaksi;

import database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Subclass transaksi untuk pencatatan barang masuk sekaligus operasi JDBC/DAO
public class BarangMasuk extends Transaksi {

    private int idSupplier;
    private String namaSupplier;

    public BarangMasuk() {
        super();
    }

    public BarangMasuk(int idMasuk, int idBarang, int idSupplier, int idGudang, int idUser,
                       int jumlah, LocalDateTime tanggal, String keterangan) {
        super(idMasuk, idBarang, idGudang, idUser, jumlah, tanggal, keterangan);
        this.idSupplier = idSupplier;
    }

    public BarangMasuk(int idBarang, int idSupplier, int idGudang, int idUser,
                       int jumlah, LocalDateTime tanggal, String keterangan) {
        super(idBarang, idGudang, idUser, jumlah, tanggal, keterangan);
        this.idSupplier = idSupplier;
    }

    public int getIdSupplier() {
        return idSupplier;
    }

    public void setIdSupplier(int idSupplier) {
        this.idSupplier = idSupplier;
    }

    public String getNamaSupplier() {
        return namaSupplier;
    }

    public void setNamaSupplier(String namaSupplier) {
        this.namaSupplier = namaSupplier;
    }

    @Override
    public String getJenisTransaksi() {
        return "MASUK";
    }

    @Override
    public int hitungPerubahanStok() {
        return getJumlah();
    }

    // Simpan transaksi barang masuk dan tambah stok barang secara atomik
    public static boolean simpan(BarangMasuk bm) throws SQLException {
        if (bm == null) {
            throw new IllegalArgumentException("Data barang masuk tidak boleh null.");
        }
        if (bm.getJumlah() <= 0) {
            throw new IllegalArgumentException("Jumlah barang masuk harus lebih dari 0.");
        }

        String sqlInsert =
                "INSERT INTO barang_masuk (id_barang, id_supplier, id_gudang, id_user, jumlah, tanggal, keterangan) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlUpdateStok = "UPDATE barang SET stok = stok + ? WHERE id_barang = ?";

        try (Connection conn = DBConnection.getConnection()) {
            boolean autoCommitAwal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement psInsert = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psUpdate = conn.prepareStatement(sqlUpdateStok)) {

                LocalDateTime tgl = (bm.getTanggal() != null) ? bm.getTanggal() : LocalDateTime.now();

                psInsert.setInt(1, bm.getIdBarang());
                psInsert.setInt(2, bm.getIdSupplier());
                psInsert.setInt(3, bm.getIdGudang());
                psInsert.setInt(4, bm.getIdUser());
                psInsert.setInt(5, bm.getJumlah());
                psInsert.setTimestamp(6, Timestamp.valueOf(tgl));
                if (bm.getKeterangan() != null && !bm.getKeterangan().isBlank()) {
                    psInsert.setString(7, bm.getKeterangan().trim());
                } else {
                    psInsert.setNull(7, Types.VARCHAR);
                }

                if (psInsert.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }

                try (ResultSet keys = psInsert.getGeneratedKeys()) {
                    if (keys.next()) {
                        bm.setIdTransaksi(keys.getInt(1));
                    }
                }

                psUpdate.setInt(1, bm.getJumlah());
                psUpdate.setInt(2, bm.getIdBarang());
                if (psUpdate.executeUpdate() == 0) {
                    conn.rollback();
                    throw new SQLException("Barang dengan ID " + bm.getIdBarang() + " tidak ditemukan.");
                }

                conn.commit();
                return true;
            } catch (SQLException | RuntimeException ex) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
                throw ex;
            } finally {
                try {
                    conn.setAutoCommit(autoCommitAwal);
                } catch (SQLException ignored) {
                }
            }
        }
    }

    // Ambil seluruh riwayat barang masuk dengan JOIN ke barang, supplier, gudang, dan users
    public static List<BarangMasuk> getAll() throws SQLException {
        List<BarangMasuk> daftar = new ArrayList<>();
        String sql =
                "SELECT bm.id_masuk, bm.id_barang, b.nama_barang, " +
                "bm.id_supplier, s.nama_supplier, " +
                "bm.id_gudang, g.nama_gudang, " +
                "bm.id_user, u.nama AS nama_user, " +
                "bm.jumlah, bm.tanggal, bm.keterangan " +
                "FROM barang_masuk bm " +
                "JOIN barang b ON bm.id_barang = b.id_barang " +
                "JOIN supplier s ON bm.id_supplier = s.id_supplier " +
                "JOIN gudang g ON bm.id_gudang = g.id_gudang " +
                "JOIN users u ON bm.id_user = u.id_user " +
                "ORDER BY bm.tanggal DESC, bm.id_masuk DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("tanggal");
                LocalDateTime tanggal = (ts != null) ? ts.toLocalDateTime() : null;

                BarangMasuk bm = new BarangMasuk(
                        rs.getInt("id_masuk"),
                        rs.getInt("id_barang"),
                        rs.getInt("id_supplier"),
                        rs.getInt("id_gudang"),
                        rs.getInt("id_user"),
                        rs.getInt("jumlah"),
                        tanggal,
                        rs.getString("keterangan")
                );
                bm.setNamaBarang(rs.getString("nama_barang"));
                bm.setNamaSupplier(rs.getString("nama_supplier"));
                bm.setNamaGudang(rs.getString("nama_gudang"));
                bm.setNamaUser(rs.getString("nama_user"));
                daftar.add(bm);
            }
        }
        return daftar;
    }

    // Helper query untuk mengisi item dropdown ComboBox pada form transaksi
    public static List<String[]> getDaftarBarang() throws SQLException {
        String sql = "SELECT id_barang, kode_barang, nama_barang, stok, satuan " +
                     "FROM barang ORDER BY nama_barang ASC";
        return queryDaftar(sql, rs -> {
            String satuan = rs.getString("satuan");
            String infoSatuan = (satuan != null && !satuan.isBlank()) ? " " + satuan : "";
            String label = rs.getString("kode_barang") + " - " + rs.getString("nama_barang") +
                           " (Stok: " + rs.getInt("stok") + infoSatuan + ")";
            return new String[]{String.valueOf(rs.getInt("id_barang")), label};
        });
    }

    public static List<String[]> getDaftarSupplier() throws SQLException {
        String sql = "SELECT id_supplier, nama_supplier FROM supplier ORDER BY nama_supplier ASC";
        return queryDaftar(sql, rs -> new String[]{
            String.valueOf(rs.getInt("id_supplier")),
            rs.getString("nama_supplier")
        });
    }

    public static List<String[]> getDaftarGudang() throws SQLException {
        String sql = "SELECT id_gudang, nama_gudang FROM gudang ORDER BY nama_gudang ASC";
        return queryDaftar(sql, rs -> new String[]{
            String.valueOf(rs.getInt("id_gudang")),
            rs.getString("nama_gudang")
        });
    }

    private static List<String[]> queryDaftar(String sql, RowMapper mapper) throws SQLException {
        List<String[]> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapper.map(rs));
            }
        }
        return list;
    }

    @FunctionalInterface
    private interface RowMapper {
        String[] map(ResultSet rs) throws SQLException;
    }
}
