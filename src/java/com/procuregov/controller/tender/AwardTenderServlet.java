package com.procuregov.controller.tender;

import com.procuregov.dao.BidDAO;
import com.procuregov.dao.TenderDAO;
import com.procuregov.dao.UserDAO;
import com.procuregov.dao.impl.BidDAOImpl;
import com.procuregov.dao.impl.TenderDAOImpl;
import com.procuregov.dao.impl.UserDAOImpl;
import com.procuregov.model.Bid;
import com.procuregov.model.Tender;
import com.procuregov.model.User;
import com.procuregov.service.EmailService;
import com.procuregov.util.SessionValidator;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

public class AwardTenderServlet extends HttpServlet {
    
    private TenderDAO tenderDAO;
    private BidDAO bidDAO;
    private UserDAO userDAO;
    
    @Override
    public void init() {
        tenderDAO = new TenderDAOImpl();
        bidDAO = new BidDAOImpl();
        userDAO = new UserDAOImpl();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        if (!SessionValidator.validate(request, response, "PROCUREMENT_OFFICER")) {
            return;
        }
        
        String tenderIdParam = request.getParameter("tenderId");
        if (tenderIdParam == null || tenderIdParam.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing tenderId parameter");
            return;
        }
        
        int tenderId = Integer.parseInt(tenderIdParam);
        Tender tender = tenderDAO.getTenderById(tenderId);
        
        if (tender == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Tender not found");
            return;
        }
        
        if (!"EVALUATED".equals(tender.getStatus())) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Tender must be evaluated before awarding");
            return;
        }
        
        // Get bids with scores for this tender
        List<Bid> bids = bidDAO.getBidsWithScores(tenderId);
        
        request.setAttribute("tender", tender);
        request.setAttribute("bids", bids);
        request.getRequestDispatcher("/jsp/officer/awardTender.jsp").forward(request, response);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        if (!SessionValidator.validate(request, response, "PROCUREMENT_OFFICER")) {
            return;
        }
        
        // Validate and parse parameters
        String tenderIdParam = request.getParameter("tenderId");
        String supplierIdParam = request.getParameter("supplierId");
        String awardedValueParam = request.getParameter("awardedValue");
        String justification = request.getParameter("justification");
        
        if (tenderIdParam == null || supplierIdParam == null || awardedValueParam == null || justification == null || justification.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing required parameters");
            return;
        }
        
        int tenderId, supplierId;
        BigDecimal awardedValue;
        
        try {
            tenderId = Integer.parseInt(tenderIdParam);
            supplierId = Integer.parseInt(supplierIdParam);
            awardedValue = new BigDecimal(awardedValueParam);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid parameter format");
            return;
        }
        
        // Award the tender
        if (tenderDAO.awardTender(tenderId, supplierId, awardedValue, justification)) {
            // Mark the winning bid
            List<Bid> bids = bidDAO.getBidsByTender(tenderId);
            for (Bid bid : bids) {
                if (bid.getSupplierId() == supplierId) {
                    bidDAO.markWinner(bid.getBidId());
                    break;
                }
            }
            
            // Send email notifications to all suppliers who bid
            List<User> suppliers = userDAO.getSuppliersWhoBidOnTender(tenderId);
            Tender tender = tenderDAO.getTenderById(tenderId);
            String awardNoticeLink = request.getContextPath() + "/awardNoticeView?tenderId=" + tenderId;
            
            for (User supplier : suppliers) {
                boolean isWinner = (supplier.getUserId() == supplierId);
                EmailService.sendAwardNotification(supplier, tender, isWinner, awardNoticeLink);
            }
            
            response.sendRedirect(request.getContextPath() + "/officer/dashboard?success=tender_awarded");
        } else {
            response.sendError(500, "Failed to award tender");
        }
    }
}
