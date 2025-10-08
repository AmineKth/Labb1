package com.example.webshop.service;

import com.example.webshop.dao.*;
import com.example.webshop.model.*;

import java.sql.SQLException;
import java.util.List;

public class ProductService {

    private final ProductDao productDao = new ProductDaoJdbc();

    private final CategoryDao categoryDao = new CategoryDaoJdbc();

    public List<Product> listActive() { return productDao.findAllActive(); }


    public Product get(Long id) { return productDao.findById(id); }


    public List<Product> listAll() { return productDao.findAll(); }

    public List<Category> categories() { return categoryDao.findAll(); }


    public Long create(Product p) { return productDao.create(p); }


    public void update(Product p) { productDao.update(p); }

    public void delete(Long id) { productDao.delete(id); }
}
