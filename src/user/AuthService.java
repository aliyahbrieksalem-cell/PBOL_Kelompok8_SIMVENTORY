package user;

import java.sql.SQLException;

/** Aturan bisnis login: validasi input dan pengecekan akun. */
public class AuthService {
    private final UserDAO userDAO = new UserDAO();

    public User login(String username, String password) throws AuthException {
        if (username.isEmpty() || password.isEmpty()) {
            throw new AuthException("Username dan password wajib diisi.");
        }
        try {
            User user = userDAO.login(username, password);
            if (user == null) {
                throw new AuthException(
                    "Login gagal. Periksa username/password atau status akun.");
            }
            return user;
        } catch (SQLException ex) {
            throw new AuthException(
                "Tidak dapat terhubung ke database. Pastikan MySQL aktif.\n\nDetail: "
                + ex.getMessage(), ex);
        }
    }
}