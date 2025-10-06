package com.example.webshop.controller;

import com.example.webshop.model.Product;
import com.example.webshop.service.ProductService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
@WebServlet(name = "AdminProductController",
        urlPatterns = {"/admin/products", "/admin/products/*"})
public class AdminProductController extends HttpServlet {

    private final ProductService service = new ProductService();


    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo(); // null, /new, /edit
        try {
            if (path == null) {
                req.setAttribute("list", service.listAll());
                req.getRequestDispatcher("/WEB-INF/views/admin/products.jsp").forward(req, resp);
            } else if ("/new".equals(path)) {
                req.setAttribute("cats", service.categories());
                req.getRequestDispatcher("/WEB-INF/views/admin/product_form.jsp").forward(req, resp);
            } else if ("/edit".equals(path)) {
                Long id = Long.valueOf(req.getParameter("id"));
                req.setAttribute("p", service.get(id));
                req.setAttribute("cats", service.categories());
                req.getRequestDispatcher("/WEB-INF/views/admin/product_form.jsp").forward(req, resp);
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
                String desc = req.getParameter("description");
                String priceStr = req.getParameter("price");
                String stockStr = req.getParameter("stock");
                String activeStr = req.getParameter("active");
                String catStr = req.getParameter("categoryId");

                Product p = new Product();
                if (idStr != null && !idStr.isBlank()) p.setId(Long.valueOf(idStr));
                p.setName(name);
                p.setDescription(desc);
                p.setPrice(new BigDecimal(priceStr));
                p.setStock(Integer.parseInt(stockStr));
                p.setActive("on".equalsIgnoreCase(activeStr) || "true".equalsIgnoreCase(activeStr));
                if (catStr == null || catStr.isBlank()) p.setCategoryId(null);
                else p.setCategoryId(Long.valueOf(catStr));

                if (p.getId() == null) service.create(p); else service.update(p);
                resp.sendRedirect(req.getContextPath() + "/admin/products");

            } else if ("/delete".equals(path)) {
                Long id = Long.valueOf(req.getParameter("id"));
                service.delete(id);
                resp.sendRedirect(req.getContextPath() + "/admin/products");
            } else {
                resp.sendError(404);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
