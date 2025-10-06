package com.example.webshop.service;

import com.example.webshop.dao.CategoryDao;
import com.example.webshop.dao.CategoryDaoJdbc;
import com.example.webshop.model.Category;

import java.sql.SQLException;
import java.util.List;


public class CategoryService {

    /** DAO-objekt för databasåtkomst. */
    private final CategoryDao dao = new CategoryDaoJdbc();

    public List<Category> list() throws SQLException { return dao.findAll(); }

    public Category get(Long id) throws SQLException { return dao.findById(id); }

    public Long create(String name) throws SQLException {
        Category c = new Category();
        c.setName(name);
        return dao.create(c);
    }


    public void update(Long id, String name) throws SQLException {
        Category c = new Category();
        c.setId(id);
        c.setName(name);
        dao.update(c);
    }


    public void delete(Long id) throws SQLException { dao.delete(id); }
}
