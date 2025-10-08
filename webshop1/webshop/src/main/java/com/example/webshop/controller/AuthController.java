package com.example.webshop.controller;

import com.example.webshop.error.WebshopException;
import com.example.webshop.model.User;
import com.example.webshop.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet(name = "AuthController", urlPatterns = {"/login","/logout"})
public class AuthController extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath(); // "/login" or "/logout"
        if ("/login".equals(path)) {
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        } else if ("/logout".equals(path)) {
            HttpSession s = req.getSession(false);
            if (s != null) s.invalidate();
            resp.sendRedirect(req.getContextPath() + "/home");
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        try {
            User user = authService.login(username, password);
            if (user == null) {
                req.setAttribute("error", "Användarnamn eller lösenord är felaktigt.");
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
                return;
            }

            HttpSession s = req.getSession(true);
            s.setAttribute("user", user);
            s.setAttribute("userId", user.getId());     // för OrderController
            s.setAttribute("roles", user.getRoles());    // för RoleFilter

            boolean isAdmin = user.getRoles() != null && user.getRoles().contains("ADMIN");
            boolean isWarehouse = user.getRoles() != null && user.getRoles().contains("WAREHOUSE");
            s.setAttribute("isAdmin", isAdmin);
            s.setAttribute("isWarehouse", isWarehouse);

            // Valfritt: minska session fixation
            // if (req.isRequestedSessionIdValid()) { req.changeSessionId(); }

            resp.sendRedirect(req.getContextPath() + "/home");
        } catch (WebshopException e) {
            resp.setStatus(e.status());
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}