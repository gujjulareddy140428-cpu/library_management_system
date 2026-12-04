package com.library.servlet;

import com.library.dao.DashboardDao;
import com.library.dao.LoanDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;

public class DashboardServlet extends BaseServlet {

    private final DashboardDao dashboardDao = new DashboardDao();
    private final LoanDao loanDao = new LoanDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("counts", dashboardDao.load());
            request.setAttribute("recent", loanDao.recent(6));
        } catch (SQLException ex) {
            request.setAttribute("error", dbError(ex));
            request.setAttribute("recent", Collections.emptyList());
        }
        request.setAttribute("pageTitle", "Dashboard");
        request.setAttribute("nav", "dashboard");
        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
    }
}
