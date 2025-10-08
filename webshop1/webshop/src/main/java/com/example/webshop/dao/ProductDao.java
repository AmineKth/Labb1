package com.example.webshop.dao;

import com.example.webshop.model.Product;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface ProductDao {
    List<Product> findAllActive();
    Product findById(Long id);

    // För admin:
    List<Product> findAll();
    Long create(Product p);
    void update(Product p);
    void delete(Long id);

    void updateStock(Connection tx, Long productId, int delta);
}
