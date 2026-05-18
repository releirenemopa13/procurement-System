package com.procuregov.controller.tender;

import com.procuregov.dao.TenderDAO;
import com.procuregov.dao.impl.TenderDAOImpl;
import com.procuregov.model.Tender;
import com.procuregov.model.User;
import com.procuregov.service.ReferenceNumberService;
import com.procuregov.util.SessionValidator;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,
    maxFileSize = 1024 * 1024 * 5,
    maxRequestSize = 1024 * 1024 * 10
)
public class CreateTenderServlet extends HttpServlet {
    private TenderDAO tenderDAO;
    @Override
    public void init() { tenderDAO = new TenderDAOImpl(); }
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!SessionValidator.validate(request, response, "PROCUREMENT_OFFICER")) return;
        request.getRequestDispatcher("/jsp/officer/createTender.jsp").forward(request, response);
    }
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!SessionValidator.validate(request, response, "PROCUREMENT_OFFICER")) return;
        User user = SessionValidator.getLoggedInUser(request);
        String title = request.getParameter("title");
        String category = request.getParameter("category");
        String description = request.getParameter("description");
        BigDecimal estValue = new BigDecimal(request.getParameter("estimatedValue"));
        String deadlineStr = request.getParameter("submissionDeadline");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        LocalDateTime deadline = LocalDateTime.parse(deadlineStr, formatter);
        Timestamp deadlineTs = Timestamp.valueOf(deadline);
        Part filePart = request.getPart("noticeFile");
        String fileName = null;
        if (filePart != null && filePart.getSize() > 0) {
            String uploadPath = getServletContext().getInitParameter("upload.path");
            if (uploadPath == null) uploadPath = getServletContext().getRealPath("/uploads/tenders");
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) uploadDir.mkdirs();
            String ref = ReferenceNumberService.generateTenderReference();
            fileName = ref + "_" + filePart.getSubmittedFileName();
            filePart.write(uploadPath + File.separator + fileName);
        }
        Tender tender = new Tender();
        tender.setReferenceNumber(ReferenceNumberService.generateTenderReference());
        tender.setTitle(title);
        tender.setCategory(category);
        tender.setDescription(description);
        tender.setEstimatedValue(estValue);
        tender.setSubmissionDeadline(deadlineTs);
        tender.setNoticeFilePath(fileName);
        tender.setStatus("DRAFT");
        tender.setCreatedByOfficerId(user.getUserId());
        if (tenderDAO.createTender(tender)) {
            response.sendRedirect(request.getContextPath() + "/officer/dashboard?success=tender_created");
        } else {
            request.setAttribute("error", "Failed to create tender");
            request.getRequestDispatcher("/jsp/officer/createTender.jsp").forward(request, response);
        }
    }
}