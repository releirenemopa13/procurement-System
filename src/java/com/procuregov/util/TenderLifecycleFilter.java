package com.procuregov.util;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet filter that automatically checks and updates tender lifecycle status.
 * This filter runs on every request to ensure OPEN tenders are closed when their deadline passes.
 * Implements server-side deadline enforcement as required by the specification.
 */
@WebFilter(urlPatterns = {"/*"})
public class TenderLifecycleFilter implements Filter {
    
    private static final Logger LOGGER = Logger.getLogger(TenderLifecycleFilter.class.getName());
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        LOGGER.info("TenderLifecycleFilter initialized");
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        try {
            // Check for expired tenders and close them automatically
            TenderLifecycleManager.checkAndCloseExpiredTenders();
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error in tender lifecycle check", e);
            // Continue with the request even if lifecycle check fails
        }
        
        // Continue with the request
        chain.doFilter(request, response);
    }
    
    @Override
    public void destroy() {
        LOGGER.info("TenderLifecycleFilter destroyed");
    }
}
