package com.procuregov.controller.bid;

import com.procuregov.dao.BidDAO;
import com.procuregov.dao.TenderDAO;
import com.procuregov.dao.impl.BidDAOImpl;
import com.procuregov.dao.impl.TenderDAOImpl;
import com.procuregov.model.Bid;
import com.procuregov.model.Tender;
import com.procuregov.model.User;
import com.procuregov.util.DateValidator;
import com.procuregov.util.SessionValidator;
import com.procuregov.util.TenderLifecycleManager;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,
    maxFileSize = 1024 * 1024 * 10,
    maxRequestSize = 1024 * 1024 * 15
)
public class SubmitBidServlet extends HttpServlet {
    private BidDAO bidDAO;
    private TenderDAO tenderDAO;
    @Override
    public void init() {
        bidDAO = new BidDAOImpl();
        tenderDAO = new TenderDAOImpl();
    }
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!SessionValidator.validate(request, response, "SUPPLIER")) return;
        User user = SessionValidator.getLoggedInUser(request);
        int tenderId = Integer.parseInt(request.getParameter("tenderId"));
        
        // Check if tender is still open for bidding (server-side deadline enforcement)
        if (!TenderLifecycleManager.isTenderStillOpenForBidding(tenderId)) {
            request.setAttribute("error", "Bidding deadline has passed and tender is now closed.");
            request.getRequestDispatcher("/jsp/supplier/tenderDetail.jsp?id=" + tenderId).forward(request, response);
            return;
        }
        
        Tender tender = tenderDAO.getTenderById(tenderId);
        if (tender == null || !"OPEN".equals(tender.getStatus())) {
            response.sendError(400, "Tender not open for bidding");
            return;
        }
        if (DateValidator.isDeadlinePassed(tender.getSubmissionDeadline())) {
            request.setAttribute("error", "Bidding deadline passed.");
            request.getRequestDispatcher("/jsp/supplier/tenderDetail.jsp?id=" + tenderId).forward(request, response);
            return;
        }
        if (bidDAO.hasSupplierBidOnTender(user.getUserId(), tenderId)) {
            request.setAttribute("error", "You have already submitted a bid.");
            request.getRequestDispatcher("/jsp/supplier/tenderDetail.jsp?id=" + tenderId).forward(request, response);
            return;
        }
        BigDecimal bidAmount = new BigDecimal(request.getParameter("bidAmount"));
        String techStatement = request.getParameter("technicalStatement");
        int timeline = Integer.parseInt(request.getParameter("timelineDays"));
        Part filePart = request.getPart("supportingDocument");
        String fileName = null;
        if (filePart != null && filePart.getSize() > 0) {
            String uploadPath = getServletContext().getInitParameter("upload.path");
            if (uploadPath == null) uploadPath = getServletContext().getRealPath("/uploads");
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) uploadDir.mkdirs();
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            fileName = "bid_" + user.getUserId() + "_" + tenderId + "_" + timestamp + "_" + filePart.getSubmittedFileName();
            filePart.write(uploadPath + File.separator + fileName);
        }
        Bid bid = new Bid();
        bid.setTenderId(tenderId);
        bid.setSupplierId(user.getUserId());
        bid.setBidAmount(bidAmount);
        bid.setTechnicalComplianceStatement(techStatement);
        bid.setProposedTimelineDays(timeline);
        bid.setSupportingDocumentPath(fileName);
        if (bidDAO.submitBid(bid)) {
            response.sendRedirect(request.getContextPath() + "/supplier/dashboard?success=bid_submitted");
        } else {
            request.setAttribute("error", "Submission failed.");
            request.getRequestDispatcher("/jsp/supplier/tenderDetail.jsp?id=" + tenderId).forward(request, response);
        }
    }
}