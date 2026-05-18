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
 * Servlet for publishing tenders from DRAFT to OPEN status.
 * Only Procurement Officers can publish tenders.
 */
public class PublishTenderServlet extends HttpServlet {
    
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
            
            // Check if tender exists and is in DRAFT status
            var tender = tenderDAO.getTenderById(tenderId);
            if (tender == null) {
                response.sendRedirect(request.getContextPath() + "/officer/dashboard?error=tender_not_found");
                return;
            }
            
            if (!"DRAFT".equals(tender.getStatus())) {
                response.sendRedirect(request.getContextPath() + "/officer/dashboard?error=tender_not_draft");
                return;
            }
            
            // Update status to OPEN
            if (tenderDAO.updateTenderStatus(tenderId, "OPEN")) {
                response.sendRedirect(request.getContextPath() + "/officer/dashboard?success=tender_published");
            } else {
                response.sendRedirect(request.getContextPath() + "/officer/dashboard?error=publish_failed");
            }
            
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/officer/dashboard?error=invalid_tender");
        }
    }
}
