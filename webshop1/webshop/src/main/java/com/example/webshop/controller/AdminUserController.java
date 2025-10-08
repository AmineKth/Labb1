package com.example.webshop.controller;

import com.example.webshop.error.WebshopException;
import com.example.webshop.model.User;
import com.example.webshop.service.UserService;
import com.example.webshop.util.Util;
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
                req.setAttribute("allRoles", service.listAllRoles());
                req.getRequestDispatcher("/WEB-INF/views/admin/user_form.jsp").forward(req, resp);

            } else if ("/edit".equals(path)) {
                Long id = Long.valueOf(req.getParameter("id"));
                User u = service.get(id);
                if (u == null) throw new WebshopException.NotFound("Användaren kunde inte hittas.");
                req.setAttribute("u", u);
                req.setAttribute("userRoles", service.getRoles(id));
                req.setAttribute("allRoles", service.listAllRoles());
                req.getRequestDispatcher("/WEB-INF/views/admin/user_form.jsp").forward(req, resp);

            } else {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }

        } catch (WebshopException e) {
            resp.setStatus(e.status());
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo(); // /save, /delete
        try {
            if ("/save".equals(path)) {
                String idStr    = Util.trim(req.getParameter("id"));
                String username = Util.trim(req.getParameter("username"));
                String fullName = Util.trim(req.getParameter("fullName"));
                String email    = Util.trim(req.getParameter("email"));
                String password = req.getParameter("password"); // create'de zorunlu, update'de opsiyonel
                boolean active  = "on".equalsIgnoreCase(req.getParameter("active"))
                        || "true".equalsIgnoreCase(req.getParameter("active"));
                String[] rolesArr = req.getParameterValues("roles");
                List<String> roles = (rolesArr == null) ? List.of() : Arrays.asList(rolesArr);

                if (username == null || username.isEmpty())
                    throw new WebshopException.Validation("Användarnamn krävs.");
                if (fullName == null || fullName.isEmpty())
                    throw new WebshopException.Validation("Fullständigt namn krävs.");
                if (email == null || email.isEmpty() || !email.contains("@"))
                    throw new WebshopException.Validation("Ogiltig e-postadress.");

                User u = new User();
                if (idStr != null && !idStr.isBlank()) u.setId(Long.valueOf(idStr));
                u.setUsername(username);
                u.setFullName(fullName);
                u.setEmail(email);
                u.setActive(active);

                if (u.getId() == null) {
                    if (password == null || password.isBlank())
                        throw new WebshopException.Validation("Lösenord krävs.");
                    service.create(u, password, roles);
                } else {
                    service.update(u, password, roles);
                }

                resp.sendRedirect(req.getContextPath() + "/admin/users");

            } else if ("/delete".equals(path)) {
                Long id = Long.valueOf(req.getParameter("id"));
                service.delete(id);
                resp.sendRedirect(req.getContextPath() + "/admin/users");

            } else {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }

        } catch (WebshopException.Validation ve) {
            req.setAttribute("error", ve.getMessage());
            req.setAttribute("allRoles", service.listAllRoles());

            User sticky = new User();
            String idStr = Util.trim(req.getParameter("id"));
            if (idStr != null && !idStr.isBlank()) sticky.setId(Long.valueOf(idStr));
            sticky.setUsername(Util.trim(req.getParameter("username")));
            sticky.setFullName(Util.trim(req.getParameter("fullName")));
            sticky.setEmail(Util.trim(req.getParameter("email")));
            sticky.setActive("on".equalsIgnoreCase(req.getParameter("active")) || "true".equalsIgnoreCase(req.getParameter("active")));
            req.setAttribute("u", sticky);

            String[] rolesArr = req.getParameterValues("roles");
            req.setAttribute("userRoles", (rolesArr == null) ? List.of() : Arrays.asList(rolesArr));

            req.getRequestDispatcher("/WEB-INF/views/admin/user_form.jsp").forward(req, resp);

        } catch (WebshopException e) {
            resp.setStatus(e.status());
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
