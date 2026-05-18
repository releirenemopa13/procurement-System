package com.procuregov.controller.evaluation;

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

public class EvaluatorDashboardServlet extends HttpServlet {

    private TenderDAO tenderDAO;

    @Override
    public void init() {
        tenderDAO = new TenderDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionValidator.validate(request, response, "EVALUATION_COMMITTEE")) {
            return;
        }

        // Get tenders that are ready for evaluation (CLOSED, UNDER_EVALUATION, or OPEN with bids)
        List<Tender> closedTenders = tenderDAO.getTendersByStatus("CLOSED");
        List<Tender> underEvaluationTenders = tenderDAO.getTendersByStatus("UNDER_EVALUATION");
        List<Tender> openTenders = tenderDAO.getTendersByStatus("OPEN");

        request.setAttribute("closedTenders", closedTenders);
        request.setAttribute("underEvaluationTenders", underEvaluationTenders);
        request.setAttribute("openTenders", openTenders);

        request.getRequestDispatcher("/jsp/evaluator/dashboard.jsp").forward(request, response);
    }
}
