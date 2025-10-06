package com.example.webshop.service;

import com.example.webshop.dao.UserDao;
import com.example.webshop.dao.UserDaoJdbc;
import com.example.webshop.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;

public class AuthService {

    /** DAO-lager för åtkomst till användardata. */
    private final UserDao userDao = new UserDaoJdbc();


    public User login(String username, String plainPassword) throws SQLException {
        User u = userDao.findByUsername(username);
        if (u == null || !u.isActive()) return null;
        if (!BCrypt.checkpw(plainPassword, u.getPasswordHash())) return null;
        return u;
    }
}
