package com.example.webshop.service;

import com.example.webshop.dao.OrderDao;
import com.example.webshop.dao.OrderDaoJdbc;
import com.example.webshop.dao.ProductDao;
import com.example.webshop.dao.ProductDaoJdbc;
import com.example.webshop.error.WebshopException;
import com.example.webshop.model.Order;
import com.example.webshop.model.OrderItem;
import com.example.webshop.model.Product;
import com.example.webshop.util.Db;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;

public class OrderService {

    private final OrderDao orderDao = new OrderDaoJdbc();
    private final ProductDao productDao = new ProductDaoJdbc();
    private final CartService cartService = new CartService();

    public Long placeOrder(Long userId, List<CartService.CartItem> cart) {
        if (cart == null || cart.isEmpty())
            throw new WebshopException.Validation("Kundvagnen är tom.");

        try (Connection tx = Db.get()) {
            tx.setAutoCommit(false);
            try {
                BigDecimal totalFromDb = BigDecimal.ZERO;

                for (CartService.CartItem ci : cart) {
                    Long productId = ci.product().getId();
                    int qty = ci.qty();

                    Product p = productDao.findById(productId);
                    if (p == null || !p.isActive())
                        throw new WebshopException.NotFound("Produkten hittades inte: " + productId);
                    if (qty <= 0)
                        throw new WebshopException.Validation("Ogiltig kvantitet för produkt: " + p.getName());
                    if (p.getStock() < qty)
                        throw new WebshopException.Validation("Otillräckligt lager: " + p.getName());

                    totalFromDb = totalFromDb.add(p.getPrice().multiply(BigDecimal.valueOf(qty)));
                }

                Order order = new Order();
                order.setUserId(userId);
                order.setStatus("CREATED");
                order.setTotal(totalFromDb);

                Long orderId = orderDao.createOrder(tx, order);

                for (CartService.CartItem ci : cart) {
                    Long productId = ci.product().getId();
                    int qty = ci.qty();

                    Product p = productDao.findById(productId);
                    if (p == null || !p.isActive())
                        throw new WebshopException.NotFound("Produkten hittades inte: " + productId);

                    OrderItem it = new OrderItem();
                    it.setOrderId(orderId);
                    it.setProductId(productId);
                    it.setQuantity(qty);
                    it.setUnitPrice(p.getPrice());
                    orderDao.addItem(tx, orderId, it);

                    productDao.updateStock(tx, productId, -qty);
                }

                tx.commit();
                return orderId;

            } catch (RuntimeException re) {
                tx.rollback();
                throw re;
            } catch (Exception ex) {
                tx.rollback();
                throw new WebshopException.DataAccess("Okänt fel vid beställning.", ex);
            } finally {
                tx.setAutoCommit(true);
            }
        } catch (WebshopException e) {
            throw e;
        } catch (Exception e) {
            throw new WebshopException.DataAccess("Kunde inte öppna transaktion.", e);
        }
    }
}