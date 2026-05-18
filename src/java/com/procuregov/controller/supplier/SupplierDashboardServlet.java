package com.procuregov.controller.supplier;

import com.procuregov.dao.BidDAO;
import com.procuregov.dao.TenderDAO;
import com.procuregov.dao.impl.BidDAOImpl;
import com.procuregov.dao.impl.TenderDAOImpl;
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

public class SupplierDashboardServlet extends HttpServlet {
    private TenderDAO tenderDAO;
    private BidDAO bidDAO;
    
    @Override
    public void init() {
        tenderDAO = new TenderDAOImpl();
        bidDAO = new BidDAOImpl();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Validate user session
        if (!SessionValidator.validate(request, response, "SUPPLIER")) {
            return;
        }
        
        User user = SessionValidator.getLoggedInUser(request);
        
        try {
            // Get open tenders
            List<Tender> openTenders = tenderDAO.getOpenTenders();
            request.setAttribute("openTenders", openTenders);
            
            // Get bids for this supplier
            List<Bid> myBids = bidDAO.getBidsBySupplier(user.getUserId());
            request.setAttribute("myBids", myBids);
            
            // Debug information
            System.out.println("=== SUPPLIER DASHBOARD DEBUG ===");
            System.out.println("User ID: " + user.getUserId());
            System.out.println("Username: " + user.getUsername());
            System.out.println("Open tenders: " + openTenders.size());
            System.out.println("My bids: " + myBids.size());
            
            if (myBids.size() > 0) {
                System.out.println("First bid details:");
                Bid firstBid = myBids.get(0);
                System.out.println("  - Bid ID: " + firstBid.getBidId());
                System.out.println("  - Tender ID: " + firstBid.getTenderId());
                System.out.println("  - Supplier ID: " + firstBid.getSupplierId());
                System.out.println("  - Amount: " + firstBid.getBidAmount());
                System.out.println("  - Tender Title: " + firstBid.getTenderTitle());
            }
            System.out.println("=== END DEBUG ===");
            
            // Forward to JSP
            request.getRequestDispatcher("/jsp/supplier/dashboard.jsp").forward(request, response);
            
        } catch (Exception e) {
            System.err.println("Error in supplier dashboard: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("error", "Error loading dashboard: " + e.getMessage());
            request.getRequestDispatcher("/jsp/common/error500.jsp").forward(request, response);
        }
    }
}
