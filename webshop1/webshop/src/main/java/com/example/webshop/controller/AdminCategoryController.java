package com.example.webshop.controller;

import com.example.webshop.model.Category;
import com.example.webshop.service.CategoryService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet(name = "AdminCategoryController",
        urlPatterns = {"/admin/categories", "/admin/categories/*"})
public class AdminCategoryController extends HttpServlet {

    /** Service som kapslar in affärslogik och dataåtkomst för kategorier. */
    private final CategoryService service = new CategoryService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo(); // null, /new, /edit
        try {
            if (path == null) { // lista
                List<Category> list = service.list();
                req.setAttribute("list", list);
                req.getRequestDispatcher("/WEB-INF/views/admin/categories.jsp").forward(req, resp);
            } else if ("/new".equals(path)) {
                req.getRequestDispatcher("/WEB-INF/views/admin/category_form.jsp").forward(req, resp);
            } else if ("/edit".equals(path)) {
                Long id = Long.valueOf(req.getParameter("id"));
                Category c = service.get(id);
                req.setAttribute("cat", c);
                req.getRequestDispatcher("/WEB-INF/views/admin/category_form.jsp").forward(req, resp);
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
                String name = req.getParameter("name");
                if (idStr == null || idStr.isBlank()) {
                    service.create(name);
                } else {
                    service.update(Long.valueOf(idStr), name);
                }
                resp.sendRedirect(req.getContextPath() + "/admin/categories");
            } else if ("/delete".equals(path)) {
                Long id = Long.valueOf(req.getParameter("id"));
                service.delete(id);
                resp.sendRedirect(req.getContextPath() + "/admin/categories");
            } else {
                resp.sendError(404);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
