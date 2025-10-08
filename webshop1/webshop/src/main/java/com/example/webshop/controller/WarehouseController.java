package com.example.webshop.controller;

import com.example.webshop.dao.OrderDao;
import com.example.webshop.dao.OrderDaoJdbc;
import com.example.webshop.error.WebshopException;
import com.example.webshop.util.Db;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

@WebServlet(name="WarehouseController", urlPatterns={"/warehouse/orders","/warehouse/pack","/warehouse/ship"})
public class WarehouseController extends HttpServlet {

    private final OrderDao orderDao = new OrderDaoJdbc();


    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String status = req.getParameter("status");
        if (status == null || status.isBlank()) status = "CREATED";
        if (!status.equals("CREATED") && !status.equals("PACKED") && !status.equals("SHIPPED")) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Ogiltig status.");
            return;
        }
        try {
            req.setAttribute("list", orderDao.listByStatus(status));
            req.setAttribute("status", status);
            req.getRequestDispatcher("/WEB-INF/views/warehouse/orders.jsp").forward(req, resp);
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

        String idStr = req.getParameter("id");
        if (idStr == null) { resp.sendError(HttpServletResponse.SC_BAD_REQUEST); return; }

        final Long orderId;
        try {
            orderId = Long.valueOf(idStr);
        } catch (NumberFormatException nfe) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Ogiltigt order-id.");
            return;
        }

        String path = req.getServletPath();
        final String newStatus;
        if (path.endsWith("/pack"))       newStatus = "PACKED";
        else if (path.endsWith("/ship"))  newStatus = "SHIPPED";
        else { resp.sendError(HttpServletResponse.SC_NOT_FOUND); return; }

        try (Connection c = Db.get()) {
            c.setAutoCommit(false);
            try {
                orderDao.updateStatus(c, orderId, newStatus);
                c.commit();
                String back = "PACKED".equals(newStatus) ? "CREATED" : "PACKED";
                resp.sendRedirect(req.getContextPath() + "/warehouse/orders?status=" + back);
            } catch (WebshopException e) {
                c.rollback();
                resp.setStatus(e.status());
                req.setAttribute("error", e.getMessage());
                req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
            } catch (Exception e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
