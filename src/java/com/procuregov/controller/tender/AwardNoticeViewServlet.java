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
import com.procuregov.util.SessionValidator;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Servlet to display award notice for awarded tenders.
 * Shows tender information, winning supplier, and award details.
 * Accessible to all authenticated users who participated in the tender.
 */
public class AwardNoticeViewServlet extends HttpServlet {
    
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
        
        // Check if user is logged in
        if (!SessionValidator.isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        
        // Get tender ID parameter
        String tenderIdParam = request.getParameter("tenderId");
        if (tenderIdParam == null || tenderIdParam.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing tenderId parameter");
            return;
        }
        
        int tenderId;
        try {
            tenderId = Integer.parseInt(tenderIdParam);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid tenderId parameter");
            return;
        }
        
        // Get tender details
        Tender tender = tenderDAO.getTenderById(tenderId);
        if (tender == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Tender not found");
            return;
        }
        
        // Check if tender is awarded
        if (!"AWARDED".equals(tender.getStatus())) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Tender has not been awarded yet");
            return;
        }
        
        // Get current user
        User currentUser = SessionValidator.getLoggedInUser(request);
        
        // Check access permissions:
        // - Procurement Officers can view all award notices
        // - Evaluation Committee Members can view all award notices  
        // - Suppliers can only view award notices for tenders they bid on
        if ("SUPPLIER".equals(currentUser.getRole())) {
            boolean hasBid = bidDAO.hasSupplierBidOnTender(currentUser.getUserId(), tenderId);
            if (!hasBid) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "You can only view award notices for tenders you participated in");
                return;
            }
        }
        
        // Get winning bid details
        Bid winningBid = bidDAO.getWinningBid(tenderId);
        if (winningBid == null) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Winning bid information not found");
            return;
        }
        
        // Get winning supplier details
        User winningSupplier = userDAO.getUserById(winningBid.getSupplierId());
        
        // Get all bids for this tender (for context)
        List<Bid> allBids = bidDAO.getBidsWithScores(tenderId);
        
        // Set attributes for JSP
        request.setAttribute("tender", tender);
        request.setAttribute("winningBid", winningBid);
        request.setAttribute("winningSupplier", winningSupplier);
        request.setAttribute("allBids", allBids);
        request.setAttribute("currentUser", currentUser);
        
        // Forward to JSP
        request.getRequestDispatcher("/jsp/common/awardNoticeView.jsp").forward(request, response);
    }
}
