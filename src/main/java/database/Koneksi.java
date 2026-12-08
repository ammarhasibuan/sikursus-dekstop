
package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Koneksi {

    private static final String URL =
        "jdbc:mysql://localhost:3306/db_sikursus_tugas"
        + "?useSSL=false&serverTimezone=Asia/Jakarta";

    private static final String USER = "root";

    // Sesuaikan dengan password MySQL kamu
    private static final String PASSWORD = "";

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection conn = DriverManager.getConnection(
                URL, USER, PASSWORD
            );

            System.out.println("Koneksi database berhasil!");
            return conn;

        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("Koneksi database gagal!");
            System.out.println(e.getMessage());
            return null;
        }
    }
}
