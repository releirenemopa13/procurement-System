package com.procuregov.controller.tender;

import com.procuregov.dao.TenderDAO;
import com.procuregov.dao.impl.TenderDAOImpl;
import com.procuregov.model.Tender;
import com.procuregov.model.User;
import com.procuregov.util.SessionValidator;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

public class TenderListServlet extends HttpServlet {

    private TenderDAO tenderDAO;

    @Override
    public void init() {
        tenderDAO = new TenderDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionValidator.isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = SessionValidator.getLoggedInUser(request);
        String role = user.getRole();

        // Determine which tenders to show based on role
        List<Tender> tenders;
        if ("PROCUREMENT_OFFICER".equals(role)) {
            // Officer sees all tenders (or filter by status)
            tenders = tenderDAO.getAllTenders();
        } else if ("SUPPLIER".equals(role)) {
            // Supplier sees only OPEN tenders (for bidding)
            tenders = tenderDAO.getOpenTenders();
        } else {
            // Evaluation Committee sees CLOSED or UNDER_EVALUATION tenders
            // For simplicity, show all (you can filter later)
            tenders = tenderDAO.getAllTenders();
        }

        request.setAttribute("tenders", tenders);
        request.setAttribute("role", role);
        request.getRequestDispatcher("/jsp/common/tenderList.jsp").forward(request, response);
    }
}
