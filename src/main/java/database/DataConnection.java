package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataConnection {
    private DataConnection instance;

    private static final String connectURL = "jdbc:mysql://localhost/rk_hospital_db";
    private static final String username = "root";
    private static final String password = "123456789";

    public DataConnection() {

    }

    public DataConnection getInstance() {
        if (instance == null){
            instance = new DataConnection();
        }
        return null;
    }

    public static Connection getConnection(){
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(connectURL, username, password);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return conn;
    }
}
