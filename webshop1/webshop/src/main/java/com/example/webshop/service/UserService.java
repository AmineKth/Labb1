package com.example.webshop.service;

import com.example.webshop.dao.UserDao;
import com.example.webshop.dao.UserDaoJdbc;
import com.example.webshop.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;
import java.util.List;

public class UserService {
    private final UserDao userDao = new UserDaoJdbc();

    public List<User> listAll() throws SQLException { return userDao.findAll(); }


    public User get(Long id) throws SQLException { return userDao.findById(id); }

    public List<String> listAllRoles() throws SQLException { return userDao.listAllRoles(); }


    public List<String> getRoles(Long userId) throws SQLException { return userDao.getRoles(userId); }


    public Long create(User u, String plainPassword, List<String> roles) throws SQLException {
        if (plainPassword == null || plainPassword.isBlank())
            throw new SQLException("Lösenord krävs");
        String hash = BCrypt.hashpw(plainPassword, BCrypt.gensalt());
        u.setPasswordHash(hash);
        Long id = userDao.create(u);
        userDao.setRoles(id, roles);
        return id;
    }


    public void update(User u, String newPlainPassword, List<String> roles) throws SQLException {
        if (newPlainPassword != null && !newPlainPassword.isBlank()) {
            String hash = BCrypt.hashpw(newPlainPassword, BCrypt.gensalt());
            u.setPasswordHash(hash);
        }
        userDao.update(u);          // om passwordHash är null uppdateras inte lösenordet
        userDao.setRoles(u.getId(), roles);
    }


    public void delete(Long id) throws SQLException { userDao.delete(id); }
}
