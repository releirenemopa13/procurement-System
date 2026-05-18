package com.procuregov.controller.officer;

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

public class OfficerDashboardServlet extends HttpServlet {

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

        User officer = SessionValidator.getLoggedInUser(request);
        // Get officer's tenders for management purposes
        List<Tender> myTenders = tenderDAO.getTendersByOfficer(officer.getUserId());

        request.setAttribute("tenders", myTenders);
        request.getRequestDispatcher("/jsp/officer/dashboard.jsp").forward(request, response);
    }
}