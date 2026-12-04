package com.library.filter;

import com.library.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String uri = request.getRequestURI().substring(request.getContextPath().length());
        boolean asset = uri.startsWith("/css/");
        boolean open = asset || uri.equals("/login") || uri.equals("/") || uri.equals("/index.jsp");

        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        if (!open && user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Show a message once, then drop it. Don't do this for css files,
        // or the stylesheet request would eat the message before the page does.
        if (!asset && session != null && session.getAttribute("flash") != null) {
            request.setAttribute("flash", session.getAttribute("flash"));
            request.setAttribute("flashType", session.getAttribute("flashType"));
            session.removeAttribute("flash");
            session.removeAttribute("flashType");
        }
        chain.doFilter(request, response);
    }
}
