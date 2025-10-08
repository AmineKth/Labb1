package com.example.webshop.controller;

import com.example.webshop.error.WebshopException;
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
                if (c == null) {
                    throw new WebshopException.NotFound("Kategorin kunde inte hittas.");
                }
                req.setAttribute("cat", c);
                req.getRequestDispatcher("/WEB-INF/views/admin/category_form.jsp").forward(req, resp);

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
                String idStr = req.getParameter("id");
                String name = req.getParameter("name");
                String trimmed = name == null ? null : name.trim();
                if (trimmed == null || trimmed.isEmpty()) {
                    throw new WebshopException.Validation("Kategorinamn krävs.");
                }

                if (idStr == null || idStr.isBlank()) {
                    service.create(trimmed);
                } else {
                    service.update(Long.valueOf(idStr), trimmed);
                }
                resp.sendRedirect(req.getContextPath() + "/admin/categories");

            } else if ("/delete".equals(path)) {
                Long id = Long.valueOf(req.getParameter("id"));
                service.delete(id);
                resp.sendRedirect(req.getContextPath() + "/admin/categories");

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
}
