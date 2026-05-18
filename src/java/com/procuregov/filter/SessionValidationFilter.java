package com.procuregov.filter;

import com.procuregov.model.User;
import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Filter to validate user sessions for protected pages
 * Redirects to login page if session is invalid or expired
 */
public class SessionValidationFilter implements Filter {
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Initialization code if needed
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        HttpSession session = httpRequest.getSession(false);
        
        // Check if session exists and contains valid user
        if (session == null || session.getAttribute("user") == null) {
            // Session is invalid or expired, redirect to login
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login?message=session_expired");
            return;
        }
        
        // Validate session timeout
        try {
            long lastAccessedTime = session.getLastAccessedTime();
            long currentTime = System.currentTimeMillis();
            int sessionTimeout = session.getMaxInactiveInterval() * 1000; // Convert to milliseconds
            
            if (currentTime - lastAccessedTime > sessionTimeout) {
                // Session has expired
                session.invalidate();
                httpResponse.sendRedirect(httpRequest.getContextPath() + "/login?message=session_expired");
                return;
            }
        } catch (IllegalStateException e) {
            // Session is already invalidated
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login?message=session_expired");
            return;
        }
        
        // Session is valid, continue with the request
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Cleanup code if needed
    }
}
