package com.example.sales.dao;

import com.example.sales.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcProductRepository {

    private final String url =
            "jdbc:mysql://localhost:3306/salesdb?useSSL=false&serverTimezone=UTC";
    private final String user = "root";
    private final String password = ""; // đổi mật khẩu MySQL ở đây

    public JdbcProductRepository() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Không tìm thấy driver MySQL", e);
        }
    }

    public void saveAll(List<Product> products) throws SQLException {
        String sql = "INSERT INTO product(id, name, price, quantity) " +
                "VALUES (?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "name = VALUES(name), " +
                "price = VALUES(price), " +
                "quantity = VALUES(quantity)";

        try (Connection con = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (Product p : products) {
                ps.setInt(1, p.getId());
                ps.setString(2, p.getName());
                ps.setDouble(3, p.getPrice());
                ps.setInt(4, p.getQuantity());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public List<Product> findAll() throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT id, name, price, quantity FROM product";

        try (Connection con = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Product p = new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("quantity")
                );
                list.add(p);
            }
        }
        return list;
    }
}
