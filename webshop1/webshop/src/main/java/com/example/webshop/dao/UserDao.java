package com.example.webshop.dao;

import com.example.webshop.model.User;
import java.util.List;

public interface UserDao {
    User findByUsername(String username);
    List<String> getRoles(Long userId);

    List<User> findAll();
    User findById(Long id);
    Long create(User u);

    void update(User u);

    void delete(Long id);

    // roller som är definierade i systemet (roles-tabellen)
    List<String> listAllRoles();

    // uppdatera user_roles (användarens roller)
    void setRoles(Long userId, List<String> roles);
}
