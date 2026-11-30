package user;

import database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object): seluruh query tabel users ditempatkan di sini,
 * bukan ditulis langsung di tombol atau tampilan Swing.
 */
public class UserDAO {

    /** Mengembalikan User jika username/password cocok dan akun masih aktif. */
    public User login(String username, String password) throws SQLException {
        String sql = "SELECT id_user, username, password, nama, role, aktif " +
                     "FROM users WHERE username = ? AND password = ? AND aktif = 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapUser(rs);
            }
        }
        return null;
    }
  
   /** Mengambil semua akun, termasuk akun nonaktif (untuk halaman admin). */ 
    public List<User> getAll() throws SQLException {
        List<User> users = new ArrayList<User>();
        String sql = "SELECT id_user, username, password, nama, role, aktif " +
                     "FROM users ORDER BY id_user ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) users.add(mapUser(rs));
        }
        return users;
    }

    public User getById(int idUser) throws SQLException {
        String sql = "SELECT id_user, username, password, nama, role, aktif " +
                     "FROM users WHERE id_user = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapUser(rs);
            }
        }
        return null;
    }

    public boolean usernameSudahDipakai(String username) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    /** Menambahkan akun baru. Password mengikuti format demo pada sample_data.sql. */
    public void tambah(User user) throws SQLException {
        String sql = "INSERT INTO users(username, password, nama, role, aktif) " +
                     "VALUES (?, ?, ?, ?, 1)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername().trim());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getNama().trim());
            ps.setString(4, user.getRole());
            ps.executeUpdate();
        }
    }

    /** Mengubah nama, role, dan status aktif akun. */
    public void ubah(User user) throws SQLException {
        String sql = "UPDATE users SET nama = ?, role = ?, aktif = ? WHERE id_user = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getNama().trim());
            ps.setString(2, user.getRole());
            ps.setBoolean(3, user.isAktif());
            ps.setInt(4, user.getIdUser());
            ps.executeUpdate();
        }
    }

    /** Menonaktifkan akun tanpa menghapus riwayat/relasi datanya. */
    public void nonaktifkan(int idUser) throws SQLException {
        String sql = "UPDATE users SET aktif = 0 WHERE id_user = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            ps.executeUpdate();
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        return new User(
            rs.getInt("id_user"), rs.getString("username"),
            rs.getString("password"), rs.getString("nama"),
            rs.getString("role"), rs.getBoolean("aktif")
        );
    }
}
