package com.example.webshop.service;

import com.example.webshop.dao.OrderDao;
import com.example.webshop.dao.OrderDaoJdbc;
import com.example.webshop.dao.ProductDao;
import com.example.webshop.dao.ProductDaoJdbc;
import com.example.webshop.model.Order;
import com.example.webshop.model.OrderItem;
import com.example.webshop.model.Product;
import com.example.webshop.util.Db;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class OrderService {

    private final OrderDao orderDao = new OrderDaoJdbc();
    private final ProductDao productDao = new ProductDaoJdbc();
    private final CartService cartService = new CartService();


    public Long placeOrder(Long userId, List<CartService.CartItem> cart) throws SQLException {
        if (cart == null || cart.isEmpty()) throw new SQLException("Kundvagnen är tom");

        try (Connection tx = Db.get()) {
            tx.setAutoCommit(false);
            try {
                // 1) kontrollera lager och aktiv status (senaste data)
                for (CartService.CartItem ci : cart) {
                    Product p = productDao.findById(ci.getProduct().getId());
                    if (p == null || !p.isActive())
                        throw new SQLException("Produkten hittades inte: " + ci.getProduct().getId());
                    if (p.getStock() < ci.getQty())
                        throw new SQLException("Otillräckligt lager: " + p.getName());
                }

                // 2) skapa orderhuvud
                BigDecimal total = cartService.calcTotal(cart);
                Order order = new Order();
                order.setUserId(userId);
                order.setStatus("CREATED");
                order.setTotal(total);
                Long orderId = orderDao.createOrder(tx, order);

                // 3) orderrader + lagerminskning
                for (CartService.CartItem ci : cart) {
                    OrderItem it = new OrderItem();
                    it.setOrderId(orderId);
                    it.setProductId(ci.getProduct().getId());
                    it.setQuantity(ci.getQty());
                    it.setUnitPrice(ci.getProduct().getPrice());
                    orderDao.addItem(tx, orderId, it);

                    // lager: negativ delta → minska
                    productDao.updateStock(tx, ci.getProduct().getId(), -ci.getQty());
                }

                tx.commit();
                return orderId;

            } catch (Exception e) {
                tx.rollback();
                if (e instanceof SQLException) throw (SQLException) e;
                throw new SQLException(e);
            } finally {
                tx.setAutoCommit(true);
            }
        }
    }
}
