package com.example.webshop.service;

import com.example.webshop.dao.CategoryDao;
import com.example.webshop.dao.CategoryDaoJdbc;
import com.example.webshop.error.WebshopException;
import com.example.webshop.model.Category;

import java.sql.SQLException;
import java.util.List;


public class CategoryService {

    /** DAO-objekt för databasåtkomst. */
    private final CategoryDao dao = new CategoryDaoJdbc();

    public List<Category> list() throws SQLException { return dao.findAll(); }

    public Category get(Long id) throws SQLException { return dao.findById(id); }

    public Long create(String name) {
        String n = name == null ? null : name.trim();
        if (n == null || n.isEmpty())
            throw new WebshopException.Validation("Kategorinamn krävs.");
        Category c = new Category();
        c.setName(n);
        return dao.create(c);
    }


    public void update(Long id, String name) {
        String n = name == null ? null : name.trim();
        if (n == null || n.isEmpty())
            throw new WebshopException.Validation("Kategorinamn krävs.");
        Category c = new Category();
        c.setId(id);
        c.setName(n);
        dao.update(c);
    }


    public void delete(Long id) throws SQLException { dao.delete(id); }
}
