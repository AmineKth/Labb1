package com.example.webshop.controller;

import com.example.webshop.error.WebshopException;
import com.example.webshop.service.CartService;
import com.example.webshop.service.OrderService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet(name = "OrderController", urlPatterns = {"/orders/*"})
public class OrderController extends HttpServlet {

    private final CartService cartService = new CartService();

    private final OrderService orderService = new OrderService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo();
        if ("/place".equals(path)) {
            handlePlace(req, resp);
            return;
        }
        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    private void handlePlace(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(true);

        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            session.setAttribute("flash", "Lütfen giriş yapın.");
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        List<CartService.CartItem> cart = cartService.getOrCreateCart(session);
        try {
            Long orderId = orderService.placeOrder(userId, cart);

            cart.clear();

            req.setAttribute("orderId", orderId);
            req.getRequestDispatcher("/WEB-INF/views/order_success.jsp").forward(req, resp);

        } catch (WebshopException.Validation ve) {
            req.setAttribute("error", ve.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/cart.jsp").forward(req, resp);

        } catch (WebshopException e) {
            resp.setStatus(e.status());
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
