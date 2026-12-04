package com.library.servlet;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

public abstract class BaseServlet extends HttpServlet {

    protected void flash(HttpServletRequest request, String message, String type) {
        request.getSession().setAttribute("flash", message);
        request.getSession().setAttribute("flashType", type);
    }

    protected void redirect(HttpServletRequest request, HttpServletResponse response, String path)
            throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }

    protected String dbError(SQLException ex) {
        ex.printStackTrace();
        return "Database error: " + ex.getMessage();
    }
}
