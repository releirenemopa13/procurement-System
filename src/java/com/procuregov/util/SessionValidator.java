package com.procuregov.util;

import com.procuregov.model.User;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class SessionValidator {

    public static boolean validate(HttpServletRequest request,
                                   HttpServletResponse response,
                                   String requiredRole) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login?error=session_expired");
            return false;
        }

        String userRole = (String) session.getAttribute("role");
        if (requiredRole != null && !userRole.equals(requiredRole)) {
            response.sendRedirect(request.getContextPath() + "/jsp/common/accessDenied.jsp");
            return false;
        }
        return true;
    }

    public static User getLoggedInUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            return (User) session.getAttribute("user");
        }
        return null;
    }

    public static boolean isLoggedIn(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute("user") != null;
    }
}