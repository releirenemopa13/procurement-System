package com.procuregov.controller.tender;

import com.procuregov.dao.TenderDAO;
import com.procuregov.dao.impl.TenderDAOImpl;
import com.procuregov.util.SessionValidator;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Servlet for closing tenders from OPEN to CLOSED status.
 * This can be triggered manually by Procurement Officers or automatically by the system
 * when the submission deadline passes.
 */
public class CloseTenderServlet extends HttpServlet {
    
    private TenderDAO tenderDAO;
    
    @Override
    public void init() {
        tenderDAO = new TenderDAOImpl();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        if (!SessionValidator.validate(request, response, "PROCUREMENT_OFFICER")) {
            return;
        }
        
        String tenderIdStr = request.getParameter("tenderId");
        if (tenderIdStr == null || tenderIdStr.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/officer/dashboard?error=invalid_tender");
            return;
        }
        
        try {
            int tenderId = Integer.parseInt(tenderIdStr);
            
            // Check if tender exists and is in OPEN status
            var tender = tenderDAO.getTenderById(tenderId);
            if (tender == null) {
                response.sendRedirect(request.getContextPath() + "/officer/dashboard?error=tender_not_found");
                return;
            }
            
            if (!"OPEN".equals(tender.getStatus())) {
                response.sendRedirect(request.getContextPath() + "/officer/dashboard?error=tender_not_open");
                return;
            }
            
            // Update status to CLOSED
            if (tenderDAO.updateTenderStatus(tenderId, "CLOSED")) {
                response.sendRedirect(request.getContextPath() + "/officer/dashboard?success=tender_closed");
            } else {
                response.sendRedirect(request.getContextPath() + "/officer/dashboard?error=close_failed");
            }
            
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/officer/dashboard?error=invalid_tender");
        }
    }
}
