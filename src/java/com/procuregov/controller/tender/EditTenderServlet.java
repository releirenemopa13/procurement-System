package com.procuregov.controller.tender;

import com.procuregov.dao.TenderDAO;
import com.procuregov.dao.impl.TenderDAOImpl;
import com.procuregov.model.Tender;
import com.procuregov.util.SessionValidator;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Servlet for editing existing tenders that are in DRAFT status.
 * Only Procurement Officers can edit tenders, and only while they are in DRAFT status.
 */
public class EditTenderServlet extends HttpServlet {
    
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
            Tender tender = tenderDAO.getTenderById(tenderId);
            
            if (tender == null) {
                response.sendRedirect(request.getContextPath() + "/officer/dashboard?error=tender_not_found");
                return;
            }
            
            // Only allow editing if tender is in DRAFT status
            if (!"DRAFT".equals(tender.getStatus())) {
                response.sendRedirect(request.getContextPath() + "/officer/dashboard?error=tender_not_editable");
                return;
            }
            
            request.setAttribute("tender", tender);
            request.getRequestDispatcher("/jsp/officer/editTender.jsp").forward(request, response);
            
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/officer/dashboard?error=invalid_tender");
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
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
            Tender tender = tenderDAO.getTenderById(tenderId);
            
            if (tender == null || !"DRAFT".equals(tender.getStatus())) {
                response.sendRedirect(request.getContextPath() + "/officer/dashboard?error=tender_not_editable");
                return;
            }
            
            // Update tender details
            tender.setTitle(request.getParameter("title"));
            tender.setCategory(request.getParameter("category"));
            tender.setDescription(request.getParameter("description"));
            tender.setEstimatedValue(new java.math.BigDecimal(request.getParameter("estimatedValue")));
            
            // Parse deadline
            String deadlineStr = request.getParameter("submissionDeadline");
            java.time.format.DateTimeFormatter formatter = 
                java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
            java.time.LocalDateTime deadline = java.time.LocalDateTime.parse(deadlineStr, formatter);
            tender.setSubmissionDeadline(java.sql.Timestamp.valueOf(deadline));
            
            if (tenderDAO.updateTender(tender)) {
                response.sendRedirect(request.getContextPath() + "/officer/dashboard?success=tender_updated");
            } else {
                request.setAttribute("error", "Failed to update tender");
                request.setAttribute("tender", tender);
                request.getRequestDispatcher("/jsp/officer/editTender.jsp").forward(request, response);
            }
            
        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/officer/dashboard?error=update_failed");
        }
    }
}
