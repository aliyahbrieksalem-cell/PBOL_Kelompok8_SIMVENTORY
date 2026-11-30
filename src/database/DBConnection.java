package database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class DBConnection {

    private static final Map<String, String> env = loadEnv();

    private static Map<String, String> loadEnv() {
        Map<String, String> map = new HashMap<>();
        Path path = Path.of(".env");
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
        if (env.containsKey(key) && !env.get(key).isEmpty()) {
            return env.get(key);
        }
        String sys = System.getenv(key);
        return (sys != null && !sys.isEmpty()) ? sys : defaultValue;
    }

    public static Connection getConnection() throws SQLException {
        String host = getEnv("DB_HOST", "127.0.0.1");
        String port = getEnv("DB_PORT", "3306");
        String db = getEnv("DB_DATABASE", "simventory_db");
        String user = getEnv("DB_USERNAME", "root");
        String password = getEnv("DB_PASSWORD", "");

        String url = "jdbc:mysql://" + host + ":" + port + "/" + db;
        return DriverManager.getConnection(url, user, password);
    }
}