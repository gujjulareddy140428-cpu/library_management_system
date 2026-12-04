package com.library.servlet;

import com.library.dao.UserDao;
import com.library.model.User;
import com.library.util.Text;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

public class LoginServlet extends BaseServlet {

    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            redirect(request, response, "/dashboard");
            return;
        }
        request.getRequestDispatcher("/WEB-INF/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = Text.clean(request.getParameter("username"));
        String password = request.getParameter("password");
        if (password == null) {
            password = "";
        }

        try {
            User user = userDao.findByUsername(username);
            if (user == null || !password.equals(user.getPassword())) {
                request.setAttribute("error", "Wrong username or password.");
                request.setAttribute("username", username);
                request.getRequestDispatcher("/WEB-INF/login.jsp").forward(request, response);
                return;
            }

            HttpSession old = request.getSession(false);
            if (old != null) {
                old.invalidate();
            }
            user.setPassword(null);
            HttpSession session = request.getSession(true);
            session.setAttribute("user", user);
            redirect(request, response, "/dashboard");
        } catch (SQLException ex) {
            request.setAttribute("error",
                    "Could not reach MySQL. Start MySQL in XAMPP and import database/library.sql in phpMyAdmin. "
                    + ex.getMessage());
            request.setAttribute("username", username);
            request.getRequestDispatcher("/WEB-INF/login.jsp").forward(request, response);
        }
    }
}
