package databaseMngt;

import java.io.IOException;
import java.sql.*;

public final class DatabaseConnection {

    private static final String URL = System.getenv("RAIL_DB_URL"); // SID XE
    private static final String USER = System.getenv("RAIL_DB_USER");
    private static final String PASSWORD = System.getenv("RAIL_DB_PASSWORD");

    private static Connection databaseConnection;

    private DatabaseConnection() throws SQLException, IOException {
        databaseConnection = DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static synchronized Connection getConnection() throws SQLException, IOException {
        if (databaseConnection == null || databaseConnection.isClosed()) {
            new DatabaseConnection();
        }
        return databaseConnection;
    }

    public static synchronized void closeConnection() throws SQLException {
        if (databaseConnection != null && !databaseConnection.isClosed()) {
            databaseConnection.close();
        }
        databaseConnection = null;
    }
}
