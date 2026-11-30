package database;

import java.sql.Connection;

public class TestConnection {
    public static void main(String[] args) {
        try {
            Connection conn = DBConnection.getConnection();

            if (conn != null) {
                System.out.println("Koneksi database berhasil!");
                conn.close();
            }

        } catch (Exception e) {
            System.out.println("Koneksi database gagal!");
            e.printStackTrace();
        }
    }
}