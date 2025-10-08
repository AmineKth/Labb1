package com.example.webshop.dao;

import com.example.webshop.model.Order;
import com.example.webshop.model.OrderItem;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface OrderDao {
    Long createOrder(Connection tx, Order order);
    void addItem(Connection tx, Long orderId, OrderItem item);
    void updateStatus(Connection tx, Long orderId, String status);

    //  valfri visning:
    List<Order> listByUser(Long userId);
    List<Order> listByStatus(String status);

}
