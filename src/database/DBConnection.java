
package database;

import io.github.cdimascio.dotenv.Dotenv;
import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    private static final Dotenv dotenv = Dotenv.configure()
            .ignoreIfMissing()
            .load();

    public static Connection getConnection() throws Exception {

        String host = dotenv.get("DB_HOST", "127.0.0.1");
        String port = dotenv.get("DB_PORT", "3306");
        String db = dotenv.get("DB_DATABASE", "simventory_db");
        String user = dotenv.get("DB_USERNAME", "root");
        String password = dotenv.get("DB_PASSWORD", "");

        String url = "jdbc:mysql://" + host + ":" + port + "/" + db;

        return DriverManager.getConnection(url, user, password);
    }
}
