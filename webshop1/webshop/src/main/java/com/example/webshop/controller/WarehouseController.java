package com.example.webshop.controller;

import com.example.webshop.dao.OrderDao;
import com.example.webshop.dao.OrderDaoJdbc;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet(name="WarehouseController", urlPatterns={"/warehouse/orders","/warehouse/pack","/warehouse/ship"})
public class WarehouseController extends HttpServlet {

    private final OrderDao orderDao = new OrderDaoJdbc();


    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String status = req.getParameter("status");
        if (status == null || status.isBlank()) status = "CREATED";
        try {
            req.setAttribute("list", orderDao.listByStatus(status));
            req.setAttribute("status", status);
            req.getRequestDispatcher("/WEB-INF/views/warehouse/orders.jsp").forward(req, resp);
        } catch (SQLException e) { throw new ServletException(e); }
    }


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String idStr = req.getParameter("id");
        if (idStr == null) { resp.sendError(400); return; }
        Long orderId = Long.valueOf(idStr);

        String path = req.getServletPath();
        String newStatus;
        if (path.endsWith("/pack"))      newStatus = "PACKED";
        else if (path.endsWith("/ship")) newStatus = "SHIPPED";
        else { resp.sendError(404); return; }

        try (var c = com.example.webshop.util.Db.get()) {
            c.setAutoCommit(false);
            try {
                new OrderDaoJdbc().updateStatus(c, orderId, newStatus);
                c.commit();
                String back = "PACKED".equals(newStatus) ? "CREATED" : "PACKED";
                resp.sendRedirect(req.getContextPath()+"/warehouse/orders?status="+back);
            } catch (Exception e) {
                c.rollback(); throw e;
            } finally { c.setAutoCommit(true); }
        } catch (Exception e) { throw new ServletException(e); }
    }
}
