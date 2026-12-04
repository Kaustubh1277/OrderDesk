package com.orderdesk;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;

public class DBConnection {
    private static final String SERVER_URL = "jdbc:mysql://127.0.0.1:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DATABASE_URL = "jdbc:mysql://127.0.0.1:3306/orderdesk_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "Kaustubh@123";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC driver was not found on the classpath.");
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DATABASE_URL, USER, PASSWORD);
    }

    public static void initializeDatabase() {
        try (Connection serverConn = DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
             Statement stmt = serverConn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS orderdesk_db;");
            System.out.println("Database 'orderdesk_db' checked/created successfully.");
        } catch (SQLException e) {
            System.err.println("Failed to connect to MySQL Server or create database. Check your credentials and server status.");
            e.printStackTrace();
            return;
        }

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS menu (" +
                    "item_id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "item_name VARCHAR(100) NOT NULL, " +
                    "category VARCHAR(50), " +
                    "price DECIMAL(10,2), " +
                    "available BOOLEAN DEFAULT TRUE" +
                    ");");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS restaurant_table (" +
                    "table_id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "capacity INT, " +
                    "status VARCHAR(20) DEFAULT 'FREE'" +
                    ");");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS orders (" +
                    "order_id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "table_id INT, " +
                    "status VARCHAR(20), " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "FOREIGN KEY (table_id) REFERENCES restaurant_table(table_id) ON DELETE CASCADE" +
                    ");");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS order_items (" +
                    "order_item_id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "order_id INT, " +
                    "item_id INT, " +
                    "quantity INT, " +
                    "unit_price DECIMAL(10,2), " +
                    "FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE, " +
                    "FOREIGN KEY (item_id) REFERENCES menu(item_id) ON DELETE CASCADE" +
                    ");");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS bills (" +
                    "bill_id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "order_id INT UNIQUE, " +
                    "subtotal DECIMAL(10,2), " +
                    "tax_amount DECIMAL(10,2), " +
                    "total_amount DECIMAL(10,2), " +
                    "payment_status VARCHAR(20), " +
                    "generated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "paid_at TIMESTAMP NULL, " +
                    "FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE" +
                    ");");

            System.out.println("All 5 database tables checked/created successfully.");
            insertSampleData(conn);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void insertSampleData(Connection conn) {
        try (Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM menu");
            if (rs.next() && rs.getInt(1) == 0) {
                String[] menuQueries = {
                    "INSERT INTO menu (item_name, category, price, available) VALUES ('Veg Burger', 'Fast Food', 150.00, true)",
                    "INSERT INTO menu (item_name, category, price, available) VALUES ('Cheese Pizza', 'Fast Food', 350.00, true)",
                    "INSERT INTO menu (item_name, category, price, available) VALUES ('French Fries', 'Starter', 100.00, true)",
                    "INSERT INTO menu (item_name, category, price, available) VALUES ('Paneer Sandwich', 'Fast Food', 180.00, true)",
                    "INSERT INTO menu (item_name, category, price, available) VALUES ('Cold Coffee', 'Beverages', 120.00, true)",
                    "INSERT INTO menu (item_name, category, price, available) VALUES ('Masala Dosa', 'Main Course', 140.00, true)",
                    "INSERT INTO menu (item_name, category, price, available) VALUES ('Veg Biryani', 'Main Course', 220.00, true)"
                };
                for (String q : menuQueries) {
                    stmt.executeUpdate(q);
                }
                System.out.println("Sample food items inserted.");
            }
            rs.close();

            rs = stmt.executeQuery("SELECT COUNT(*) FROM restaurant_table");
            if (rs.next() && rs.getInt(1) == 0) {
                for (int i = 1; i <= 10; i++) {
                    int capacity = (i <= 4) ? 2 : (i <= 8 ? 4 : 6);
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO restaurant_table (capacity, status) VALUES (?, 'FREE')")) {
                        ps.setInt(1, capacity);
                        ps.executeUpdate();
                    }
                }
                System.out.println("Sample restaurant tables inserted.");
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
