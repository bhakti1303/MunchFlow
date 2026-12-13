package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
        "jdbc:mysql://localhost:3306/munchflow_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    // Credentials are NOT written in the code. Set them as environment variables:
    //   DB_USER and DB_PASSWORD
    private static final String USER = System.getenv("DB_USER");
    private static final String PASSWORD = System.getenv("DB_PASSWORD");

    public static Connection getConnection() throws SQLException {
        if (USER == null) {
            throw new SQLException("DB_USER environment variable is not set. "
                    + "Set DB_USER and DB_PASSWORD before running MunchFlow (see README).");
        }
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found! Is lib/mysql-connector-j on the classpath?", e);
        }
    }
}
