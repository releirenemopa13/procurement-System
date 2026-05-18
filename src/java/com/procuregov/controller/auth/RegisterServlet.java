package com.procuregov.controller.auth;

import com.procuregov.dao.UserDAO;
import com.procuregov.dao.impl.UserDAOImpl;
import com.procuregov.model.User;
import com.procuregov.util.PasswordHasher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class RegisterServlet extends HttpServlet {
    private UserDAO userDAO;
    @Override
    public void init() { userDAO = new UserDAOImpl(); }
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/jsp/auth/register.jsp").forward(request, response);
    }
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String confirm = request.getParameter("confirmPassword");
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String address = request.getParameter("physicalAddress");
        String contact = request.getParameter("contactNumber");
        if (!password.equals(confirm)) {
            request.setAttribute("error", "Passwords do not match");
            request.getRequestDispatcher("/jsp/auth/register.jsp").forward(request, response);
            return;
        }
        if (userDAO.getUserByUsername(username) != null) {
            request.setAttribute("error", "Username already exists");
            request.getRequestDispatcher("/jsp/auth/register.jsp").forward(request, response);
            return;
        }
        if (userDAO.getUserByEmail(email) != null) {
            request.setAttribute("error", "Email already registered");
            request.getRequestDispatcher("/jsp/auth/register.jsp").forward(request, response);
            return;
        }
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(PasswordHasher.hash(password));
        user.setFullName(fullName);
        user.setEmail(email);
        user.setRole("SUPPLIER");
        user.setPhysicalAddress(address);
        user.setContactNumber(contact);
        user.setRegistrationNumber(userDAO.generateRegistrationNumber());
        if (userDAO.createUser(user)) {
            response.sendRedirect(request.getContextPath() + "/login?message=registration_success");
        } else {
            request.setAttribute("error", "Registration failed");
            request.getRequestDispatcher("/jsp/auth/register.jsp").forward(request, response);
        }
    }
}
