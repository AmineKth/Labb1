package com.example.webshop.controller;

import com.example.webshop.error.WebshopException;
import com.example.webshop.model.Product;
import com.example.webshop.service.ProductService;
import com.example.webshop.util.Util;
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
            }  else if ("/edit".equals(path)) {
                Long id = Long.valueOf(req.getParameter("id"));
                Product p = service.get(id);
                if (p == null) throw new WebshopException.NotFound("Produkten kunde inte hittas.");
                req.setAttribute("p", p);
                req.setAttribute("cats", service.categories());
                req.getRequestDispatcher("/WEB-INF/views/admin/product_form.jsp").forward(req, resp);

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
                String idStr   = req.getParameter("id");
                String name    = Util.trim(req.getParameter("name"));
                String desc    = Util.trim(req.getParameter("description"));
                String priceStr= Util.trim(req.getParameter("price"));
                String stockStr= Util.trim(req.getParameter("stock"));
                String activeStr = req.getParameter("active");
                String catStr  = Util.trim(req.getParameter("categoryId"));

                if (name == null || name.isEmpty())
                    throw new WebshopException.Validation("Produktnamn krävs.");
                BigDecimal price = Util.parsePrice(priceStr);
                int stock = Util.parseStock(stockStr);

                Product p = new Product();
                if (idStr != null && !idStr.isBlank()) p.setId(Long.valueOf(idStr));
                p.setName(name);
                p.setDescription(desc);
                p.setPrice(price);
                p.setStock(stock);
                p.setActive("on".equalsIgnoreCase(activeStr) || "true".equalsIgnoreCase(activeStr));
                p.setCategoryId((catStr == null || catStr.isEmpty()) ? null : Long.valueOf(catStr));

                if (p.getId() == null) service.create(p); else service.update(p);
                resp.sendRedirect(req.getContextPath() + "/admin/products");

            } else if ("/delete".equals(path)) {
                Long id = Long.valueOf(req.getParameter("id"));
                service.delete(id);
                resp.sendRedirect(req.getContextPath() + "/admin/products");

            } else {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (WebshopException.Validation ve) {
            req.setAttribute("error", ve.getMessage());
            req.setAttribute("cats", service.categories());
            Product sticky = new Product();
            String idStr = req.getParameter("id");
            if (idStr != null && !idStr.isBlank()) sticky.setId(Long.valueOf(idStr));
            sticky.setName(Util.trim(req.getParameter("name")));
            sticky.setDescription(Util.trim(req.getParameter("description")));
            sticky.setActive("on".equalsIgnoreCase(req.getParameter("active")) || "true".equalsIgnoreCase(req.getParameter("active")));
            String catStr = Util.trim(req.getParameter("categoryId"));
            if (catStr != null && !catStr.isEmpty()) sticky.setCategoryId(Long.valueOf(catStr));
            req.setAttribute("p", sticky);
            req.getRequestDispatcher("/WEB-INF/views/admin/product_form.jsp").forward(req, resp);

        } catch (WebshopException e) {
            resp.setStatus(e.status());
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);

        } catch (Exception e) {
            throw new ServletException(e);
        }

    }
}
