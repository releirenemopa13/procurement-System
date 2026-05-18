package com.procuregov.controller.tender;

import com.procuregov.dao.BidDAO;
import com.procuregov.dao.TenderDAO;
import com.procuregov.dao.impl.BidDAOImpl;
import com.procuregov.dao.impl.TenderDAOImpl;
import com.procuregov.model.Tender;
import com.procuregov.model.User;
import com.procuregov.util.DateValidator;
import com.procuregov.util.SessionValidator;
import com.procuregov.util.TenderLifecycleManager;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class TenderDetailServlet extends HttpServlet {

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

        if (!SessionValidator.isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int tenderId = Integer.parseInt(request.getParameter("id"));
        
        // Check and update tender status based on deadline (server-side enforcement)
        TenderLifecycleManager.isTenderStillOpenForBidding(tenderId);
        
        Tender tender = tenderDAO.getTenderById(tenderId);

        if (tender == null) {
            response.sendError(404, "Tender not found");
            return;
        }

        request.setAttribute("tender", tender);
        request.setAttribute("isDeadlinePassed", DateValidator.isDeadlinePassed(tender.getSubmissionDeadline()));

        User user = SessionValidator.getLoggedInUser(request);
        
        if (user != null && "SUPPLIER".equals(user.getRole())) {
            boolean hasBid = bidDAO.hasSupplierBidOnTender(user.getUserId(), tenderId);
            request.setAttribute("hasBid", hasBid);
            request.getRequestDispatcher("/jsp/supplier/tenderDetail.jsp").forward(request, response);
        } else if (user != null && ("PROCUREMENT_OFFICER".equals(user.getRole()) || "EVALUATION_COMMITTEE".equals(user.getRole()))) {
            // For officers and evaluators, show the common tender detail view
            request.setAttribute("userRole", user.getRole());
            request.getRequestDispatcher("/jsp/common/tenderDetail.jsp").forward(request, response);
        } else {
            // Default to supplier view for other cases
            request.getRequestDispatcher("/jsp/supplier/tenderDetail.jsp").forward(request, response);
        }
    }
}
