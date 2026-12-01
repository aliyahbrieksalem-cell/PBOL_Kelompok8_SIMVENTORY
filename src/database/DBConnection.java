package database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class DBConnection {

    private static final Properties dbProps = loadProperties();
    private static final Map<String, String> env = loadEnv();

    private static Properties loadProperties() {
        Properties props = new Properties();
        Path path = Path.of("db.properties");
        if (!Files.exists(path)) {
            path = Path.of("..", "db.properties");
        }
        if (Files.exists(path)) {
            try (InputStream in = Files.newInputStream(path)) {
                props.load(in);
            } catch (IOException ignored) {
            }
        }
        return props;
    }

    private static Map<String, String> loadEnv() {
        Map<String, String> map = new HashMap<>();
        Path path = Path.of(".env");
        if (!Files.exists(path)) {
            path = Path.of("..", ".env");
        }
        if (!Files.exists(path)) {
            return map;
        }
        try {
            for (String line : Files.readAllLines(path)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#") || !trimmed.contains("=")) {
                    continue;
                }
                int idx = trimmed.indexOf('=');
                String key = trimmed.substring(0, idx).trim();
                String val = trimmed.substring(idx + 1).trim();
                if ((val.startsWith("\"") && val.endsWith("\"")) || (val.startsWith("'") && val.endsWith("'"))) {
                    val = val.substring(1, val.length() - 1);
                }
                map.put(key, val);
            }
        } catch (IOException ignored) {
        }
        return map;
    }

    private static String getEnv(String key, String defaultValue) {
        if (env.containsKey(key)) {
            String val = env.get(key);
            if (!val.isEmpty() || "DB_PASSWORD".equals(key)) {
                return val;
            }
        }
        String sys = System.getenv(key);
        return (sys != null && !sys.isEmpty()) ? sys : defaultValue;
    }

    public static Connection getConnection() throws SQLException {
        String url;
        String user;
        String password;

        if (dbProps.containsKey("db.url")) {
            url = dbProps.getProperty("db.url").trim();
            user = dbProps.getProperty("db.user", "root").trim();
            password = dbProps.getProperty("db.password", "");
        } else {
            String host = getEnv("DB_HOST", "127.0.0.1");
            String port = getEnv("DB_PORT", "3306");
            String db = getEnv("DB_DATABASE", "simventory");
            user = getEnv("DB_USERNAME", "root");
            password = getEnv("DB_PASSWORD", "");
            url = "jdbc:mysql://" + host + ":" + port + "/" + db + "?serverTimezone=Asia/Jakarta";
        }

        // Pastikan driver MySQL JDBC sudah tersedia di classpath
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            String pesan = "Driver MySQL JDBC (mysql-connector-j) tidak ditemukan di classpath.";
            System.err.println("[DBConnection] " + pesan);
            throw new SQLException(pesan, ex);
        }

        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException ex) {
            String pesan = "Gagal koneksi ke database MySQL (" + url + ", user='" + user + "'): " + ex.getMessage();
            System.err.println("[DBConnection] " + pesan);
            throw new SQLException(pesan, ex.getSQLState(), ex.getErrorCode(), ex);
        }
    }
}