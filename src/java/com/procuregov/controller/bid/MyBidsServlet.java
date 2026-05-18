package com.procuregov.controller.bid;

import com.procuregov.dao.BidDAO;
import com.procuregov.dao.impl.BidDAOImpl;
import com.procuregov.model.Bid;
import com.procuregov.model.User;
import com.procuregov.util.SessionValidator;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Servlet to display all bids submitted by the current supplier.
 * Shows supplier's bid history with tender details and bid status.
 */
public class MyBidsServlet extends HttpServlet {

    private BidDAO bidDAO;

    @Override
    public void init() {
        bidDAO = new BidDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionValidator.validate(request, response, "SUPPLIER")) return;

        User user = SessionValidator.getLoggedInUser(request);
        List<Bid> myBids = bidDAO.getBidsBySupplier(user.getUserId());

        request.setAttribute("myBids", myBids);
        request.getRequestDispatcher("/jsp/supplier/myBids.jsp").forward(request, response);
    }
}
