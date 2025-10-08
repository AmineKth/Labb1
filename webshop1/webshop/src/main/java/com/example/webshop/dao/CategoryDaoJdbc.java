package com.example.webshop.dao;

import com.example.webshop.error.WebshopException;
import com.example.webshop.model.Category;
import com.example.webshop.util.Db;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDaoJdbc implements CategoryDao {


    @Override
    public List<Category> findAll() {
        String sql = "SELECT id, name FROM categories ORDER BY name";
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Category> list = new ArrayList<>();
            while (rs.next()) {
                Category x = new Category();
                x.setId(rs.getLong("id"));
                x.setName(rs.getString("name"));
                list.add(x);
            }
            return list;

        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte lista kategorier.", e);
        }
    }


    @Override
    public Category findById(Long id) {
        String sql = "SELECT id, name FROM categories WHERE id=?";
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Category x = new Category();
                x.setId(rs.getLong("id"));
                x.setName(rs.getString("name"));
                return x;
            }

        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte hämta kategori.", e);
        }
    }


    @Override
    public Long create(Category c) {
        String sql = "INSERT INTO categories(name) VALUES (?)";
        try (Connection cx = Db.get();
             PreparedStatement ps = cx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getName());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
            throw new WebshopException.Conflict("Kategori-ID genererades inte.");

        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte skapa kategori.", e);
        }
    }


    @Override
    public void update(Category c) {
        String sql = "UPDATE categories SET name=? WHERE id=?";
        try (Connection cx = Db.get();
             PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setLong(2, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte uppdatera kategori.", e);
        }
    }


    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM categories WHERE id=?";
        try (Connection cx = Db.get();
             PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte ta bort kategori.", e);
        }
    }
}
