package com.example.webshop.controller;

import com.example.webshop.dao.ProductDaoJdbc;
import com.example.webshop.error.WebshopException;
import com.example.webshop.model.Product;
import com.example.webshop.service.CartService;
import com.example.webshop.service.CartService.CartItem;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@WebServlet(name = "CartController", urlPatterns = {"/cart/*"})
public class CartController extends HttpServlet {

    /** Hanterar kundvagnens livscykel (lista i sessionen). */
    private final CartService cartService = new CartService();

    /** JDBC-baserad DAO för produktvalidering och lager-/aktivitetskontroller. */
    private final ProductDaoJdbc productDao = new ProductDaoJdbc();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo(); // /view
        if (path == null || "/view".equals(path)) {
            List<CartItem> cart = cartService.getOrCreateCart(req.getSession(true));
            req.setAttribute("total", cartService.calcTotal(cart));
            req.getRequestDispatcher("/WEB-INF/views/cart.jsp").forward(req, resp);
            return;
        }
        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo(); // /add, /update, /remove
        try {
            if ("/add".equals(path)) {
                handleAdd(req, resp);
            } else if ("/update".equals(path)) {
                handleUpdate(req, resp);
            } else if ("/remove".equals(path)) {
                handleRemove(req, resp);
            } else {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (WebshopException e) {
            req.getSession(true).setAttribute("flash", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/home");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void handleAdd(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(true);
        try {
            Long productId = Long.valueOf(req.getParameter("productId"));
            int qty = Math.max(1, Integer.parseInt(req.getParameter("qty")));

            Product p = productDao.findById(productId);
            if (p == null || !p.isActive()) {
                session.setAttribute("flash", "Produkten hittades inte.");
                resp.sendRedirect(req.getContextPath() + "/home");
                return;
            }
            if (p.getStock() < qty) {
                session.setAttribute("flash", "Otillräckligt lager.");
                resp.sendRedirect(req.getContextPath() + "/home");
                return;
            }

            List<CartItem> cart = cartService.getOrCreateCart(session);
            Optional<CartItem> ex = cart.stream()
                    .filter(ci -> ci.product().getId().equals(productId))
                    .findFirst();

            if (ex.isPresent()) {
                int newQty = ex.get().qty() + qty;
                // immutable: replace old item with a new one
                for (int i = 0; i < cart.size(); i++) {
                    if (cart.get(i).product().getId().equals(productId)) {
                        cart.set(i, new CartItem(ex.get().product(), newQty));
                        break;
                    }
                }
            } else {
                cart.add(new CartItem(p, qty));
            }

            resp.sendRedirect(req.getContextPath() + "/cart/view");

        } catch (NumberFormatException nfe) {
            session.setAttribute("flash", "Ogiltig kvantitet.");
            resp.sendRedirect(req.getContextPath() + "/home");
        }
    }

    private void handleUpdate(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(true);
        try {
            Long productId = Long.valueOf(req.getParameter("productId"));
            int qty = Math.max(0, Integer.parseInt(req.getParameter("qty")));

            List<CartItem> cart = cartService.getOrCreateCart(session);

            if (qty == 0) {
                // ta bort
                cart.removeIf(ci -> ci.product().getId().equals(productId));
            } else {
                // uppdatera (immutable → replace med ny CartItem)
                for (int i = 0; i < cart.size(); i++) {
                    CartItem ci = cart.get(i);
                    if (ci.product().getId().equals(productId)) {
                        cart.set(i, new CartItem(ci.product(), qty));
                        break;
                    }
                }
            }

            resp.sendRedirect(req.getContextPath() + "/cart/view");
        } catch (NumberFormatException nfe) {
            session.setAttribute("flash", "Ogiltig kvantitet.");
            resp.sendRedirect(req.getContextPath() + "/cart/view");
        }
    }

    private void handleRemove(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long productId = Long.valueOf(req.getParameter("productId"));
        List<CartItem> cart = cartService.getOrCreateCart(req.getSession(true));
        cart.removeIf(ci -> ci.product().getId().equals(productId));
        resp.sendRedirect(req.getContextPath() + "/cart/view");
    }
}