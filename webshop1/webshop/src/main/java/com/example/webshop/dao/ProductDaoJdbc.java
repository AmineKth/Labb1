package com.example.webshop.dao;

import com.example.webshop.error.WebshopException;
import com.example.webshop.model.Product;
import com.example.webshop.util.Db;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDaoJdbc implements ProductDao {

    /**
     * Hämtar endast aktiva (säljbara) produkter i stigande ID-ordning.
     *
     * @return lista av aktiva {@link Product}
     * @throws SQLException vid JDBC-fel
     */
    @Override
    public List<Product> findAllActive() {
        String sql = "SELECT id, category_id, name, description, price, stock, active " +
                "FROM products WHERE active = TRUE ORDER BY id";
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Product> list = new ArrayList<>();
            while (rs.next()) {
                Product p = new Product();
                p.setId(rs.getLong("id"));
                p.setCategoryId((Long) rs.getObject("category_id")); // kan vara null
                p.setName(rs.getString("name"));
                p.setDescription(rs.getString("description"));
                p.setPrice(rs.getBigDecimal("price"));
                p.setStock(rs.getInt("stock"));
                p.setActive(rs.getBoolean("active"));
                list.add(p);
            }
            return list;

        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte lista aktiva produkter.", e);
        }
    }

    @Override
    public Product findById(Long id) {
        String sql = "SELECT id, category_id, name, description, price, stock, active " +
                "FROM products WHERE id=?";
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Product p = new Product();
                p.setId(rs.getLong("id"));
                p.setCategoryId((Long) rs.getObject("category_id"));
                p.setName(rs.getString("name"));
                p.setDescription(rs.getString("description"));
                p.setPrice(rs.getBigDecimal("price"));
                p.setStock(rs.getInt("stock"));
                p.setActive(rs.getBoolean("active"));
                return p;
            }

        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte hämta produkt.", e);
        }
    }


    @Override
    public void updateStock(Connection tx, Long productId, int delta) {
        String sql = "UPDATE products SET stock = stock + ? WHERE id = ? AND (stock + ?) >= 0";
        try (PreparedStatement ps = tx.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setLong(2, productId);
            ps.setInt(3, delta);
            int updated = ps.executeUpdate();
            if (updated == 0)
                throw new WebshopException.Conflict("Lagret kunde inte uppdateras (otillräckligt lager).");
        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Fel vid uppdatering av lagret.", e);
        }
    }


    @Override
    public List<Product> findAll() {
        String sql = "SELECT id, category_id, name, description, price, stock, active FROM products ORDER BY id DESC";
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Product> list = new ArrayList<>();
            while (rs.next()) {
                Product p = map(rs);
                list.add(p);
            }
            return list;

        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte lista produkter.", e);
        }
    }


    @Override
    public Long create(Product p) {
        String sql = "INSERT INTO products(category_id,name,description,price,stock,active) VALUES(?,?,?,?,?,?)";
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (p.getCategoryId()==null) ps.setNull(1, Types.BIGINT); else ps.setLong(1, p.getCategoryId());
            ps.setString(2, p.getName());
            ps.setString(3, p.getDescription());
            ps.setBigDecimal(4, p.getPrice());
            ps.setInt(5, p.getStock());
            ps.setBoolean(6, p.isActive());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
            throw new WebshopException.Conflict("Produkt-ID genererades inte.");

        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte skapa produkt.", e);
        }
    }


    @Override
    public void update(Product p) {
        String sql = "UPDATE products SET category_id=?, name=?, description=?, price=?, stock=?, active=? WHERE id=?";
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (p.getCategoryId()==null) ps.setNull(1, Types.BIGINT); else ps.setLong(1, p.getCategoryId());
            ps.setString(2, p.getName());
            ps.setString(3, p.getDescription());
            ps.setBigDecimal(4, p.getPrice());
            ps.setInt(5, p.getStock());
            ps.setBoolean(6, p.isActive());
            ps.setLong(7, p.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte uppdatera produkt.", e);
        }
    }

    @Override
    public void delete(Long id) {
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement("DELETE FROM products WHERE id=?")) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte ta bort produkt.", e);
        }
    }

    private Product map(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getLong("id"));
        p.setCategoryId((Long) rs.getObject("category_id"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setPrice(rs.getBigDecimal("price"));
        p.setStock(rs.getInt("stock"));
        p.setActive(rs.getBoolean("active"));
        return p;
    }
}