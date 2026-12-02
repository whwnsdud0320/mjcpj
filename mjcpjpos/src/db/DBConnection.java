package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/mjcpos?user=root";
    private static final String USER = "root";
    private static final String PASS = "0423";

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("JDBC 드라이버 로드 실패", e);
        } catch (SQLException e) {
            throw new IllegalStateException("DB 연결 실패", e);
        }
    }
}