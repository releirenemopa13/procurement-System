package com.procuregov.controller.auth;

import com.procuregov.dao.UserDAO;
import com.procuregov.dao.impl.UserDAOImpl;
import com.procuregov.model.User;
import com.procuregov.util.PasswordHasher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class LoginServlet extends HttpServlet {
    private UserDAO userDAO;
    @Override
    public void init() { userDAO = new UserDAOImpl(); }
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            String role = (String) session.getAttribute("role");
            redirectToDashboard(role, response);
            return;
        }
        request.getRequestDispatcher("/jsp/auth/login.jsp").forward(request, response);
    }
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        HttpSession session = request.getSession();
        Boolean isLocked = (Boolean) session.getAttribute("isLocked");
        if (isLocked != null && isLocked) {
            request.setAttribute("error", "Account temporarily locked. Restart browser.");
            request.getRequestDispatcher("/jsp/auth/login.jsp").forward(request, response);
            return;
        }
        Integer failedAttempts = (Integer) session.getAttribute("failedAttempts");
        if (failedAttempts == null) failedAttempts = 0;
        String hashedPassword = PasswordHasher.hash(password);
        User user = userDAO.authenticate(username, hashedPassword);
        if (user != null && !user.isLocked()) {
            session.setAttribute("user", user);
            session.setAttribute("role", user.getRole());
            session.setAttribute("userId", user.getUserId());
            session.removeAttribute("failedAttempts");
            session.removeAttribute("isLocked");
            userDAO.updateFailedAttempts(user.getUserId(), 0);
            redirectToDashboard(user.getRole(), response);
        } else {
            failedAttempts++;
            session.setAttribute("failedAttempts", failedAttempts);
            if (failedAttempts >= 3) {
                session.setAttribute("isLocked", true);
                request.setAttribute("error", "Too many failed attempts. Locked for this session.");
            } else {
                request.setAttribute("error", "Invalid credentials. Attempts: " + failedAttempts + "/3");
            }
            request.getRequestDispatcher("/jsp/auth/login.jsp").forward(request, response);
        }
    }
    private void redirectToDashboard(String role, HttpServletResponse response) throws IOException {
        switch (role) {
            case "SUPPLIER": response.sendRedirect("supplier/dashboard"); break;
            case "PROCUREMENT_OFFICER": response.sendRedirect("officer/dashboard"); break;
            case "EVALUATION_COMMITTEE": response.sendRedirect("evaluation/dashboard"); break;
            default: response.sendRedirect("login");
        }
    }
}