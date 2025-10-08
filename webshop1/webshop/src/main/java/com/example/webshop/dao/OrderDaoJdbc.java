package com.example.webshop.dao;

import com.example.webshop.error.WebshopException;
import com.example.webshop.model.Order;
import com.example.webshop.model.OrderItem;
import com.example.webshop.util.Db;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDaoJdbc implements OrderDao {


    @Override
    public Long createOrder(Connection tx, Order order) {
        String sql = "INSERT INTO orders(user_id, status, total) VALUES(?, ?, ?)";
        try (PreparedStatement ps = tx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, order.getUserId());
            ps.setString(2, order.getStatus());
            ps.setBigDecimal(3, order.getTotal());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
            throw new WebshopException.Conflict("Order-ID kunde inte genereras.");
        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte skapa order.", e);
        }
    }


    @Override
    public void addItem(Connection tx, Long orderId, OrderItem item) {
        if (orderId == null) throw new WebshopException.Validation("Order-ID krävs.");
        if (item == null)    throw new WebshopException.Validation("Orderrad krävs.");
        if (item.getProductId() == null) throw new WebshopException.Validation("Produkt-ID krävs.");
        if (item.getQuantity() <= 0)     throw new WebshopException.Validation("Kvantitet måste vara > 0.");
        if (item.getUnitPrice() == null || item.getUnitPrice().signum() < 0)
            throw new WebshopException.Validation("Ogiltigt radpris.");

        String sql = "INSERT INTO order_items(order_id, product_id, quantity, unit_price) VALUES(?, ?, ?, ?)";
        try (PreparedStatement ps = tx.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            ps.setLong(2, item.getProductId());
            ps.setInt(3, item.getQuantity());
            ps.setBigDecimal(4, item.getUnitPrice());
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new WebshopException.Conflict("Orderrad kunde inte skapas.");
            }
        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte lägga till orderrad.", e);
        }

    }
    @Override
    public void updateStatus(Connection tx, Long orderId, String status) {
        if (orderId == null) throw new WebshopException.Validation("Order-ID krävs.");
        if (status == null || status.isBlank())
            throw new WebshopException.Validation("Orderstatus krävs.");

        switch (status) {
            case "CREATED", "PACKED", "SHIPPED" -> {}
            default -> throw new WebshopException.Validation("Ogiltig orderstatus: " + status);
        }

        String sql = "UPDATE orders SET status=? WHERE id=?";
        try (PreparedStatement ps = tx.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, orderId);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new WebshopException.NotFound("Ordern kunde inte hittas: " + orderId);
            }
        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte uppdatera orderstatus.", e);
        }
    }

    @Override
    public List<Order> listByUser(Long userId) {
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
        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte lista orders by user.", e);
        }
    }



    @Override
    public List<Order> listByStatus(String status) {
        String sql = "SELECT id, user_id, status, total, created_at FROM orders WHERE status=? ORDER BY id";
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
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
        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte lista orders by status.", e);
        }
    }
}
