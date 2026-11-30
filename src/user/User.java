package user;

/**
 * Model/entitas untuk tabel users pada database SIMVENTORY.
 * Menyimpan identitas pengguna yang berhasil login atau dikelola admin.
 */
public class User {
    public static final String ROLE_ADMIN = "Admin";
    public static final String ROLE_PETUGAS = "Petugas";

    private int idUser;
    private String username;
    private String password;
    private String nama;
    private String role;
    private boolean aktif;

    public User() {
        this.aktif = true;
    }

    public User(int idUser, String username, String password,
                String nama, String role) {
        this(idUser, username, password, nama, role, true);
    }

    public User(int idUser, String username, String password,
                String nama, String role, boolean aktif) {
        this.idUser = idUser;
        this.username = username;
        this.password = password;
        this.nama = nama;
        this.role = role;
        this.aktif = aktif;
    }

    public int getIdUser() { return idUser; }
    /** Alias agar tetap kompatibel dengan kode lama yang memakai getId(). */
    public int getId() { return idUser; }
    public void setIdUser(int idUser) { this.idUser = idUser; }
    public void setId(int idUser) { this.idUser = idUser; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    public boolean isAdmin() {
        return ROLE_ADMIN.equalsIgnoreCase(role);
    }

    @Override
    public String toString() {
        return nama + " (" + username + ") - " + role;
    }
}
