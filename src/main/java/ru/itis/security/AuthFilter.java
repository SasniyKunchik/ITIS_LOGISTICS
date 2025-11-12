package ru.itis.security;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ru.itis.entity.enums.UserRole;

import java.io.IOException;
import java.util.Set;

@WebFilter("/*")
public class AuthFilter implements Filter {

    private static final Set<String> CLIENT_URLS = Set.of(
            "/users/user/changePassword",
            "/users/userProfile",
            "/users/userProfile/edit",
            "/users/user/documents",
            "/documents/document/edit",
            "/documents/document/create",
            "/users/client/shipments",
            "/users/client/shipments/shipment/create",
            "/users/client/shipments/shipment/edit",
            "/api/uploadFile",
            "/shipments/shipment/documents"
    );

    private static final Set<String> DRIVER_URLS = Set.of(
            "/users/user/changePassword",
            "/users/userProfile/edit",
            "/users/userProfile",
            "/users/user/documents",
            "/documents/document/edit",
            "/documents/document/create",
            "/users/driver/routes",
            "/users/driver/routes/route/accept",
            "/api/uploadFile"
    );

    private static final Set<String> ADMIN_URLS = Set.of(
            "/admin/designShipments/assign",
            "/admin/designShipments",
            "/admin/dashboard",
            "/admin/routes/create",
            "/admin/routes",
            "/admin/shipments/documents",
            "/admin/shipments",
            "/admin/users/user/documents",
            "/admin/users"

    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String requestURI = req.getRequestURI();
        String contextPath = req.getContextPath();

        String path = requestURI;
        if (!contextPath.isEmpty() && requestURI.startsWith(contextPath)) {
            path = requestURI.substring(contextPath.length());
        }

        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        Boolean authenticated = (Boolean) (session != null ? session.getAttribute("authenticated") : null);
        if (authenticated == null) authenticated = false;

        if (!authenticated) {
            resp.sendRedirect(contextPath + "/signIn");
            return;
        }

        UserRole userRole = (UserRole) session.getAttribute("role");
        if (userRole == null) {
            resp.sendRedirect(contextPath + "/signIn");
            return;
        }

        if (path.startsWith("/files/") && userRole == UserRole.ADMIN) {
            chain.doFilter(request, response);
            return;
        }
        if (userRole == UserRole.ADMIN && ADMIN_URLS.contains(path)) {
            chain.doFilter(request, response);
            return;
        }

        if (userRole == UserRole.BUSINESS_CLIENT && CLIENT_URLS.contains(path)) {
            chain.doFilter(request, response);
            return;
        }

        if (userRole == UserRole.DRIVER && DRIVER_URLS.contains(path)) {
            chain.doFilter(request, response);
            return;
        }

        resp.sendError(HttpServletResponse.SC_FORBIDDEN, "невалидный адрес ресурса");
    }

    private boolean isPublicPath(String path) {
        if (path.equals("/signIn") || path.equals("/signUp") || path.equals("/logout")) {
            return true;
        }
        if (path.startsWith("/static/") || path.startsWith("/css/") ||
            path.startsWith("/js/") || path.startsWith("/images/")) {
            return true;
        }
        return false;
    }
}