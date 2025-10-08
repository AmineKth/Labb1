package com.example.webshop.dao;

import com.example.webshop.error.WebshopException;
import com.example.webshop.model.User;
import com.example.webshop.util.Db;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDaoJdbc implements UserDao {


    @Override
    public User findByUsername(String username) {
        String sql = "SELECT id, username, password_hash, full_name, email, active FROM users WHERE username=?";
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                User u = map(rs);
                u.setRoles(getRoles(u.getId()));
                return u;
            }
        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte hämta användare.", e);
        }
    }

    @Override
    public List<String> getRoles(Long userId) {
        String sql = "SELECT r.name FROM roles r JOIN user_roles ur ON r.id=ur.role_id WHERE ur.user_id=?";
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<String> roles = new ArrayList<>();
                while (rs.next()) roles.add(rs.getString(1));
                return roles;
            }
        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte hämta roller.", e);
        }
    }


    @Override
    public List<User> findAll() {
        String sql = "SELECT id, username, password_hash, full_name, email, active FROM users ORDER BY id";
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<User> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs).withRoles(getRoles(rs.getLong("id"))));
            return list;
        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte lista användare.", e);
        }
    }

    @Override
    public User findById(Long id) {
        String sql = "SELECT id, username, password_hash, full_name, email, active FROM users WHERE id=?";
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return map(rs).withRoles(getRoles(id));
            }
        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte hämta användaren.", e);
        }
    }

    @Override
    public Long create(User u) {
        String sql = "INSERT INTO users(username, password_hash, full_name, email, active) VALUES(?,?,?,?,?)";
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getFullName());
            ps.setString(4, u.getEmail());
            ps.setBoolean(5, u.isActive());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
            throw new WebshopException.Conflict("Användar-ID genererades inte.");
        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte skapa användare.", e);
        }
    }


    @Override
    public void update(User u) {
        boolean hasPass = u.getPasswordHash()!=null && !u.getPasswordHash().isBlank();
        String sql = hasPass
                ? "UPDATE users SET username=?, password_hash=?, full_name=?, email=?, active=? WHERE id=?"
                : "UPDATE users SET username=?, full_name=?, email=?, active=? WHERE id=?";
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            int i=1;
            ps.setString(i++, u.getUsername());
            if (hasPass) ps.setString(i++, u.getPasswordHash());
            ps.setString(i++, u.getFullName());
            ps.setString(i++, u.getEmail());
            ps.setBoolean(i++, u.isActive());
            ps.setLong(i, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte uppdatera användare.", e);
        }
    }

    @Override
    public void delete(Long id) {
        try (Connection c = Db.get()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM user_roles WHERE user_id=?")) {
                    ps.setLong(1, id);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE id=?")) {
                    ps.setLong(1, id);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (Exception e) {
                c.rollback();
                if (e instanceof WebshopException) throw (WebshopException) e;
                throw new WebshopException.DataAccess("Fel vid borttagning av användare.", e);
            } finally { c.setAutoCommit(true); }
        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte öppna transaktion för borttagning.", e);
        }
    }


    @Override
    public List<String> listAllRoles() {
        String sql = "SELECT name FROM roles ORDER BY name";
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<String> list = new ArrayList<>();
            while (rs.next()) list.add(rs.getString(1));
            return list;
        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte lista roller.", e);
        }
    }


    @Override
    public void setRoles(Long userId, List<String> roles) {
        try (Connection c = Db.get()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement del = c.prepareStatement("DELETE FROM user_roles WHERE user_id=?")) {
                    del.setLong(1, userId);
                    del.executeUpdate();
                }
                if (roles!=null && !roles.isEmpty()) {
                    String ins = """
                        INSERT INTO user_roles(user_id, role_id)
                        SELECT ?, r.id FROM roles r WHERE r.name=?
                        """;
                    try (PreparedStatement ps = c.prepareStatement(ins)) {
                        for (String r : roles) {
                            ps.setLong(1, userId);
                            ps.setString(2, r);
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                }
                c.commit();
            } catch (Exception e) {
                c.rollback();
                if (e instanceof WebshopException) throw (WebshopException) e;
                throw new WebshopException.DataAccess("Fel vid uppdatering av roller.", e);
            } finally { c.setAutoCommit(true); }
        } catch (SQLException e) {
            throw new WebshopException.DataAccess("Kunde inte öppna transaktion för roller.", e);
        }
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setActive(rs.getBoolean("active"));
        return u;
    }
}
