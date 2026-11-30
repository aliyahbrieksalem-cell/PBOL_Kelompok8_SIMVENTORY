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

// Subclass transaksi untuk pencatatan barang keluar beserta validasi stok via JDBC
public class BarangKeluar extends Transaksi {

    public BarangKeluar() {
        super();
    }

    public BarangKeluar(int idKeluar, int idBarang, int idGudang, int idUser,
                        int jumlah, LocalDateTime tanggal, String keterangan) {
        super(idKeluar, idBarang, idGudang, idUser, jumlah, tanggal, keterangan);
    }

    public BarangKeluar(int idBarang, int idGudang, int idUser,
                        int jumlah, LocalDateTime tanggal, String keterangan) {
        super(idBarang, idGudang, idUser, jumlah, tanggal, keterangan);
    }

    @Override
    public String getJenisTransaksi() {
        return "KELUAR";
    }

    @Override
    public int hitungPerubahanStok() {
        return -getJumlah();
    }

    // Ambil stok terkini dari tabel barang berdasarkan id_barang
    public static int getStokBarang(int idBarang) throws SQLException {
        String sql = "SELECT stok FROM barang WHERE id_barang = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBarang);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("stok");
                }
            }
        }
        throw new SQLException("Barang dengan ID " + idBarang + " tidak ditemukan.");
    }

    // Validasi kecukupan stok (FOR UPDATE), simpan transaksi, dan kurangi stok secara atomik
    public static boolean simpan(BarangKeluar bk) throws SQLException, IllegalStateException {
        if (bk == null) {
            throw new IllegalArgumentException("Data barang keluar tidak boleh null.");
        }
        if (bk.getJumlah() <= 0) {
            throw new IllegalArgumentException("Jumlah barang keluar harus lebih dari 0.");
        }

        String sqlCekStok = "SELECT stok FROM barang WHERE id_barang = ? FOR UPDATE";
        String sqlInsert =
                "INSERT INTO barang_keluar (id_barang, id_gudang, id_user, jumlah, tanggal, keterangan) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlUpdateStok = "UPDATE barang SET stok = stok - ? WHERE id_barang = ?";

        try (Connection conn = DBConnection.getConnection()) {
            boolean autoCommitAwal = conn.getAutoCommit();
            conn.setAutoCommit(false);
            boolean perluRollback = true;

            try (PreparedStatement psCek = conn.prepareStatement(sqlCekStok);
                 PreparedStatement psInsert = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psUpdate = conn.prepareStatement(sqlUpdateStok)) {

                // Kunci baris barang agar pengecekan dan pengurangan stok aman dari race condition
                psCek.setInt(1, bk.getIdBarang());
                try (ResultSet rs = psCek.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        perluRollback = false;
                        throw new SQLException("Barang dengan ID " + bk.getIdBarang() + " tidak ditemukan.");
                    }

                    int stokSaatIni = rs.getInt("stok");
                    if (stokSaatIni < bk.getJumlah()) {
                        conn.rollback();
                        perluRollback = false;
                        throw new IllegalStateException("Stok barang tidak mencukupi! Sisa stok: " + stokSaatIni);
                    }
                }

                LocalDateTime tgl = (bk.getTanggal() != null) ? bk.getTanggal() : LocalDateTime.now();

                psInsert.setInt(1, bk.getIdBarang());
                psInsert.setInt(2, bk.getIdGudang());
                psInsert.setInt(3, bk.getIdUser());
                psInsert.setInt(4, bk.getJumlah());
                psInsert.setTimestamp(5, Timestamp.valueOf(tgl));
                if (bk.getKeterangan() != null && !bk.getKeterangan().isBlank()) {
                    psInsert.setString(6, bk.getKeterangan().trim());
                } else {
                    psInsert.setNull(6, Types.VARCHAR);
                }

                if (psInsert.executeUpdate() == 0) {
                    conn.rollback();
                    perluRollback = false;
                    return false;
                }

                try (ResultSet keys = psInsert.getGeneratedKeys()) {
                    if (keys.next()) {
                        bk.setIdTransaksi(keys.getInt(1));
                    }
                }

                psUpdate.setInt(1, bk.getJumlah());
                psUpdate.setInt(2, bk.getIdBarang());
                if (psUpdate.executeUpdate() == 0) {
                    conn.rollback();
                    perluRollback = false;
                    throw new SQLException("Barang dengan ID " + bk.getIdBarang() + " tidak ditemukan.");
                }

                conn.commit();
                perluRollback = false;
                return true;
            } catch (SQLException | RuntimeException ex) {
                if (perluRollback) {
                    try {
                        conn.rollback();
                    } catch (SQLException rollbackEx) {
                        ex.addSuppressed(rollbackEx);
                    }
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

    // Ambil seluruh riwayat barang keluar dengan JOIN ke barang, gudang, dan users
    public static List<BarangKeluar> getAll() throws SQLException {
        List<BarangKeluar> daftar = new ArrayList<>();
        String sql =
                "SELECT bk.id_keluar, bk.id_barang, b.nama_barang, " +
                "bk.id_gudang, g.nama_gudang, " +
                "bk.id_user, u.nama AS nama_user, " +
                "bk.jumlah, bk.tanggal, bk.keterangan " +
                "FROM barang_keluar bk " +
                "JOIN barang b ON bk.id_barang = b.id_barang " +
                "JOIN gudang g ON bk.id_gudang = g.id_gudang " +
                "JOIN users u ON bk.id_user = u.id_user " +
                "ORDER BY bk.tanggal DESC, bk.id_keluar DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("tanggal");
                LocalDateTime tanggal = (ts != null) ? ts.toLocalDateTime() : null;

                BarangKeluar bk = new BarangKeluar(
                        rs.getInt("id_keluar"),
                        rs.getInt("id_barang"),
                        rs.getInt("id_gudang"),
                        rs.getInt("id_user"),
                        rs.getInt("jumlah"),
                        tanggal,
                        rs.getString("keterangan")
                );
                bk.setNamaBarang(rs.getString("nama_barang"));
                bk.setNamaGudang(rs.getString("nama_gudang"));
                bk.setNamaUser(rs.getString("nama_user"));
                daftar.add(bk);
            }
        }
        return daftar;
    }
}
