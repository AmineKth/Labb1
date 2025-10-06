package com.example.webshop.service;

import com.example.webshop.dao.*;
import com.example.webshop.model.*;

import java.sql.SQLException;
import java.util.List;

public class ProductService {

    private final ProductDao productDao = new ProductDaoJdbc();

    private final CategoryDao categoryDao = new CategoryDaoJdbc();

    public List<Product> listActive() throws SQLException { return productDao.findAllActive(); }


    public Product get(Long id) throws SQLException { return productDao.findById(id); }


    public List<Product> listAll() throws SQLException { return productDao.findAll(); }

    public List<Category> categories() throws SQLException { return categoryDao.findAll(); }


    public Long create(Product p) throws SQLException { return productDao.create(p); }


    public void update(Product p) throws SQLException { productDao.update(p); }

    public void delete(Long id) throws SQLException { productDao.delete(id); }
}
