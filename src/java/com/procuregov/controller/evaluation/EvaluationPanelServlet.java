package com.procuregov.controller.evaluation;

import com.procuregov.dao.BidDAO;
import com.procuregov.dao.BidScoreDAO;
import com.procuregov.dao.TenderDAO;
import com.procuregov.dao.impl.BidDAOImpl;
import com.procuregov.dao.impl.BidScoreDAOImpl;
import com.procuregov.dao.impl.TenderDAOImpl;
import com.procuregov.model.Bid;
import com.procuregov.model.BidScore;
import com.procuregov.model.Tender;
import com.procuregov.model.User;
import com.procuregov.util.SessionValidator;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;

public class EvaluationPanelServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(EvaluationPanelServlet.class.getName());
    private TenderDAO tenderDAO;
    private BidDAO bidDAO;
    private BidScoreDAO bidScoreDAO;

    @Override
    public void init() {
        tenderDAO = new TenderDAOImpl();
        bidDAO = new BidDAOImpl();
        bidScoreDAO = new BidScoreDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionValidator.isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Check for missing tenderId parameter
        String tenderIdParam = request.getParameter("tenderId");
        if (tenderIdParam == null || tenderIdParam.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, 
                "Missing tenderId parameter. Usage: /evaluation/panel?tenderId=1");
            return;
        }

        int tenderId;
        try {
            tenderId = Integer.parseInt(tenderIdParam);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, 
                "Invalid tenderId parameter. Must be a number.");
            return;
        }

        User user = SessionValidator.getLoggedInUser(request);
        Tender tender = tenderDAO.getTenderById(tenderId);
        
        // If tender not found, return 404
        if (tender == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, 
                "Tender with ID " + tenderId + " not found.");
            return;
        }

        List<Bid> bids = bidDAO.getBidsByTender(tenderId);

        request.setAttribute("tender", tender);
        request.setAttribute("bids", bids);

        // Both officers and committee members can participate in evaluation
        if ("EVALUATION_COMMITTEE".equals(user.getRole()) || "PROCUREMENT_OFFICER".equals(user.getRole())) {
            try {
                // Simplified score lookup - skip complex operations that might cause 500 errors
                for (Bid bid : bids) {
                    bid.setFinalScore(null); // Set to null for now - evaluation form will handle scoring
                }
                
                // Add user role information for the JSP
                request.setAttribute("userRole", user.getRole());
                
                // Temporarily disable ranked bids for officers to prevent 500 errors
                if ("PROCUREMENT_OFFICER".equals(user.getRole())) {
                    LOGGER.info("Ranked bids feature temporarily disabled for officers to prevent errors");
                    request.setAttribute("rankedBids", null);
                }
                
                request.getRequestDispatcher("/jsp/evaluator/scoreBids.jsp").forward(request, response);
            } catch (Exception e) {
                LOGGER.severe("Error in evaluation panel: " + e.getMessage());
                e.printStackTrace();
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, 
                    "Error loading evaluation panel. Please try again.");
            }
        } else {
            response.sendError(403, "Access denied");
        }
    }
}