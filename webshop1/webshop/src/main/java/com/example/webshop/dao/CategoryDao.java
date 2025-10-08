package com.example.webshop.dao;

import com.example.webshop.model.Category;
import java.sql.SQLException;
import java.util.List;

public interface CategoryDao {
    List<Category> findAll();
    Category findById(Long id);
    Long create(Category c);
    void update(Category c);
    void delete(Long id);
}
