package com.procuregov.controller.evaluation;

import com.procuregov.dao.BidDAO;
import com.procuregov.dao.BidScoreDAO;
import com.procuregov.dao.TenderDAO;
import com.procuregov.dao.impl.BidDAOImpl;
import com.procuregov.dao.impl.BidScoreDAOImpl;
import com.procuregov.dao.impl.TenderDAOImpl;
import com.procuregov.model.Bid;
import com.procuregov.model.BidScore;
import com.procuregov.model.User;
import com.procuregov.service.EvaluationService;
import com.procuregov.util.SessionValidator;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

public class SubmitScoresServlet extends HttpServlet {

    private BidDAO bidDAO;
    private BidScoreDAO bidScoreDAO;
    private TenderDAO tenderDAO;

    @Override
    public void init() {
        bidDAO = new BidDAOImpl();
        bidScoreDAO = new BidScoreDAOImpl();
        tenderDAO = new TenderDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionValidator.validate(request, response, "EVALUATION_COMMITTEE")) {
            return;
        }
        
        // Redirect GET requests to evaluation panel
        String tenderId = request.getParameter("tenderId");
        if (tenderId != null && !tenderId.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/evaluation/panel?tenderId=" + tenderId);
        } else {
            response.sendRedirect(request.getContextPath() + "/evaluation/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionValidator.validate(request, response, "EVALUATION_COMMITTEE")) {
            return;
        }

        User user = SessionValidator.getLoggedInUser(request);
        int tenderId = Integer.parseInt(request.getParameter("tenderId"));

        // Get all bids for this tender
        List<Bid> allBids = bidDAO.getBidsByTender(tenderId);

        // Process scores for each bid
        for (Bid bid : allBids) {
            String techScoreParam = request.getParameter("techScore_" + bid.getBidId());
            if (techScoreParam != null && !techScoreParam.isEmpty()) {
                double technicalScore = Double.parseDouble(techScoreParam);

                // Compute all scores (price, timeline, weighted total)
                BidScore bidScore = EvaluationService.computeScore(bid, allBids, user.getUserId(), technicalScore);

                // Save to database (insert or update)
                bidScoreDAO.saveScore(bidScore);
            }
        }

        // Check if all evaluators have scored all bids
        if (tenderDAO.checkAllEvaluatorsScored(tenderId)) {
            tenderDAO.updateTenderStatus(tenderId, "EVALUATED");
        }

        response.sendRedirect(request.getContextPath() + "/evaluation/panel?tenderId=" + tenderId + "&success=scores_submitted");
    }
}