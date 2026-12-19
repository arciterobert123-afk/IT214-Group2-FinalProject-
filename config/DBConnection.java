package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String url = System.getProperty(
            "db.url",
            System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/inventory_db")
        );
        String user = System.getProperty(
            "db.user",
            System.getenv().getOrDefault("DB_USER", "root")
        );
        String password = System.getProperty(
            "db.password",
            System.getenv().getOrDefault("DB_PASSWORD", "")
        );

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("MySQL JDBC driver not found.", ex);
        }
        return DriverManager.getConnection(url, user, password);
    }
}
