
package database;

import java.sql.Connection;

public class TestKoneksi {

    public static void main(String[] args) {

        Connection conn = Koneksi.getConnection();

        if (conn != null) {
            System.out.println("DATABASE SIKURSUS TUGAS TERHUBUNG!");

            try {
                conn.close();
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }

        } else {
            System.out.println("DATABASE BELUM TERHUBUNG!");
        }
    }
}
