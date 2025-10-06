package com.example.webshop.filter;

import com.example.webshop.model.User;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

public class RoleFilter implements Filter {

    private String requiredRole;

    @Override
    public void init(FilterConfig filterConfig) {
        requiredRole = filterConfig.getInitParameter("role");
    }


    @Override
    @SuppressWarnings("unchecked")
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest r = (HttpServletRequest) request;
        HttpServletResponse s = (HttpServletResponse) response;
        HttpSession session = r.getSession(false);

        // 1. Ingen session → omdirigera till inloggningssidan
        if (session == null) {
            s.sendRedirect(r.getContextPath() + "/login");
            return;
        }

        // 2. Rollkontroll
        List<String> roles = (List<String>) session.getAttribute("roles");
        if (roles == null || requiredRole == null || !roles.contains(requiredRole)) {
            s.sendError(HttpServletResponse.SC_FORBIDDEN); // 403
            return;
        }

        // 3. Användaren har rätt roll → fortsätt kedjan
        chain.doFilter(request, response);
    }
}
