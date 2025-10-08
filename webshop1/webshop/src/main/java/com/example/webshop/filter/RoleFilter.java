package com.example.webshop.filter;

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

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);

        // 1. Ingen session → omdirigera till inloggningssidan
        if (session == null || session.getAttribute("user") == null) {
            req.getSession(true).setAttribute("flash", "Vänligen logga in först.");
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // 2. Rollkontroll
        List<String> roles = (List<String>) session.getAttribute("roles");
        if (requiredRole != null) {
            if (roles == null || !roles.contains(requiredRole)) {
                // sätt felmeddelande i request
                req.setAttribute("errorTitle", "Åtkomst nekad");
                req.setAttribute("errorMessage", "Du saknar behörighet (" + requiredRole + ").");
                req.setAttribute("statusCode", 403);

                // rendera error.jsp (i /WEB-INF/views/error.jsp)
                req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
                return;
            }
        }

        // 3. Användaren har rätt roll → fortsätt kedjan
        chain.doFilter(request, response);
    }
}
