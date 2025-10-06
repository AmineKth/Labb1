package com.example.webshop.dao;

import com.example.webshop.model.Order;
import com.example.webshop.model.OrderItem;
import com.example.webshop.util.Db;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDaoJdbc implements OrderDao {


    @Override
    public Long createOrder(Connection tx, Order order) throws SQLException {
        String sql = "INSERT INTO orders(user_id, status, total) VALUES(?, ?, ?)";
        try (PreparedStatement ps = tx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, order.getUserId());
            ps.setString(2, order.getStatus());
            ps.setBigDecimal(3, order.getTotal());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("Order-ID kunde inte genereras");
    }


    @Override
    public void addItem(Connection tx, Long orderId, OrderItem item) throws SQLException {
        String sql = "INSERT INTO order_items(order_id, product_id, quantity, unit_price) VALUES(?, ?, ?, ?)";
        try (PreparedStatement ps = tx.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            ps.setLong(2, item.getProductId());
            ps.setInt(3, item.getQuantity());
            ps.setBigDecimal(4, item.getUnitPrice());
            ps.executeUpdate();
        }
    }

    @Override
    public void updateStatus(Connection tx, Long orderId, String status) throws SQLException {
        String sql = "UPDATE orders SET status=? WHERE id=?";
        try (PreparedStatement ps = tx.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, orderId);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Order> listByUser(Long userId) throws SQLException {
        String sql = "SELECT id, user_id, status, total, created_at FROM orders WHERE user_id=? ORDER BY id DESC";
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Order> list = new ArrayList<>();
                while (rs.next()) {
                    Order o = new Order();
                    o.setId(rs.getLong("id"));
                    o.setUserId(rs.getLong("user_id"));
                    o.setStatus(rs.getString("status"));
                    o.setTotal(rs.getBigDecimal("total"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) o.setCreatedAt(ts.toInstant());
                    list.add(o);
                }
                return list;
            }
        }
    }


    @Override
    public List<Order> listByStatus(String status) throws SQLException {
        String sql = "SELECT id, user_id, status, total, created_at FROM orders WHERE status=? ORDER BY id";
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                List<Order> list = new ArrayList<>();
                while (rs.next()) {
                    Order o = new Order();
                    o.setId(rs.getLong("id"));
                    o.setUserId(rs.getLong("user_id"));
                    o.setStatus(rs.getString("status"));
                    o.setTotal(rs.getBigDecimal("total"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) o.setCreatedAt(ts.toInstant());
                    list.add(o);
                }
                return list;
            }
        }
    }
}
