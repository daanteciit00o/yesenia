package mx.edu.utch.demo1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {
    private static final String URL = "jdbc:sqlite:C:/Users/52614/IdeaProjects/demo1/data/demo1.db";


    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }
}
