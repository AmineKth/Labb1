package com.example.webshop.controller;

import com.example.webshop.model.User;
import com.example.webshop.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

@WebServlet(name="AdminUserController", urlPatterns={"/admin/users","/admin/users/*"})
public class AdminUserController extends HttpServlet {

    /** Servicelager som hanterar användar- och rollfunktionalitet. */
    private final UserService service = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo(); // null, /new, /edit
        try {
            if (path == null) {
                req.setAttribute("list", service.listAll());
                req.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(req, resp);
            } else if ("/new".equals(path)) {
                req.setAttribute("allRoles", service.listAllRoles()); // ["ADMIN","WAREHOUSE","CUSTOMER",...]
                req.getRequestDispatcher("/WEB-INF/views/admin/user_form.jsp").forward(req, resp);
            } else if ("/edit".equals(path)) {
                Long id = Long.valueOf(req.getParameter("id"));
                req.setAttribute("u", service.get(id));
                req.setAttribute("userRoles", service.getRoles(id));   // användarens nuvarande roller
                req.setAttribute("allRoles", service.listAllRoles());  // alla tillgängliga roller
                req.getRequestDispatcher("/WEB-INF/views/admin/user_form.jsp").forward(req, resp);
            } else {
                resp.sendError(404);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo(); // /save, /delete
        try {
            if ("/save".equals(path)) {
                String idStr = req.getParameter("id");
                String username = req.getParameter("username");
                String fullName = req.getParameter("fullName");
                String email = req.getParameter("email");
                String password = req.getParameter("password"); // kan vara tomt vid uppdatering
                boolean active = "on".equalsIgnoreCase(req.getParameter("active")) ||
                        "true".equalsIgnoreCase(req.getParameter("active"));
                String[] rolesArr = req.getParameterValues("roles"); // flervalsfält
                List<String> roles = rolesArr == null ? List.of() : Arrays.asList(rolesArr);

                User u = new User();
                if (idStr != null && !idStr.isBlank()) u.setId(Long.valueOf(idStr));
                u.setUsername(username);
                u.setFullName(fullName);
                u.setEmail(email);
                u.setActive(active);

                if (u.getId() == null) service.create(u, password, roles);
                else service.update(u, password, roles); // lösenord uppdateras bara om det är ifyllt

                resp.sendRedirect(req.getContextPath() + "/admin/users");

            } else if ("/delete".equals(path)) {
                Long id = Long.valueOf(req.getParameter("id"));
                service.delete(id);
                resp.sendRedirect(req.getContextPath() + "/admin/users");
            } else {
                resp.sendError(404);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
