package com.example.webshop.dao;

import com.example.webshop.model.Category;
import com.example.webshop.util.Db;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDaoJdbc implements CategoryDao {


    @Override
    public List<Category> findAll() throws SQLException {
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
        }
    }


    @Override
    public Category findById(Long id) throws SQLException {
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
        }
    }


    @Override
    public Long create(Category c) throws SQLException {
        String sql = "INSERT INTO categories(name) VALUES (?)";
        try (Connection cx = Db.get();
             PreparedStatement ps = cx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getName());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("Kategori-ID genererades inte");
    }


    @Override
    public void update(Category c) throws SQLException {
        String sql = "UPDATE categories SET name=? WHERE id=?";
        try (Connection cx = Db.get();
             PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setLong(2, c.getId());
            ps.executeUpdate();
        }
    }


    @Override
    public void delete(Long id) throws SQLException {
        String sql = "DELETE FROM categories WHERE id=?";
        try (Connection cx = Db.get();
             PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }
}
