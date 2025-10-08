package com.example.webshop.service;

import com.example.webshop.dao.UserDao;
import com.example.webshop.dao.UserDaoJdbc;
import com.example.webshop.error.WebshopException;
import com.example.webshop.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;
import java.util.List;

public class UserService {
    private final UserDao userDao = new UserDaoJdbc();

    public List<User> listAll() { return userDao.findAll(); }


    public User get(Long id) { return userDao.findById(id); }

    public List<String> listAllRoles() { return userDao.listAllRoles(); }


    public List<String> getRoles(Long userId) { return userDao.getRoles(userId); }


    public Long create(User u, String plainPassword, List<String> roles) {
        if (plainPassword == null || plainPassword.isBlank())
            throw new WebshopException.Validation("Lösenord krävs.");
        String hash = BCrypt.hashpw(plainPassword, BCrypt.gensalt());
        u.setPasswordHash(hash);
        Long id = userDao.create(u);
        userDao.setRoles(id, roles);
        return id;
    }


    public void update(User u, String newPlainPassword, List<String> roles) {
        if (newPlainPassword != null && !newPlainPassword.isBlank()) {
            String hash = BCrypt.hashpw(newPlainPassword, BCrypt.gensalt());
            u.setPasswordHash(hash);
        }
        userDao.update(u);
        userDao.setRoles(u.getId(), roles);
    }

    public void delete(Long id) { userDao.delete(id); }
}
