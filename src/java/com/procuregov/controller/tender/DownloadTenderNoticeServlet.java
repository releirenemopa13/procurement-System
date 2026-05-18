package com.procuregov.controller.tender;

import com.procuregov.dao.TenderDAO;
import com.procuregov.dao.impl.TenderDAOImpl;
import com.procuregov.model.Tender;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;

public class DownloadTenderNoticeServlet extends HttpServlet {

    private TenderDAO tenderDAO;

    @Override
    public void init() {
        tenderDAO = new TenderDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String tenderIdParam = request.getParameter("tenderId");
        if (tenderIdParam == null || tenderIdParam.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing tender ID");
            return;
        }

        int tenderId;
        try {
            tenderId = Integer.parseInt(tenderIdParam);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid tender ID");
            return;
        }

        Tender tender = tenderDAO.getTenderById(tenderId);
        if (tender == null || tender.getNoticeFilePath() == null || tender.getNoticeFilePath().isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Tender notice not found");
            return;
        }

        String filePath = tender.getNoticeFilePath();
        File file = null;

        // Try as absolute path first
        file = new File(filePath);
        if (!file.exists()) {
            // Try using the upload directory from context param
            String uploadPath = getServletContext().getInitParameter("upload.path");
            if (uploadPath == null) {
                uploadPath = getServletContext().getRealPath("/uploads/tenders");
            }
            // Extract just the file name
            String fileName = filePath.substring(filePath.lastIndexOf('/') + 1);
            file = new File(uploadPath, fileName);
        }

        if (!file.exists()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "File not found: " + file.getAbsolutePath());
            return;
        }

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + file.getName() + "\"");
        response.setContentLength((int) file.length());

        try (FileInputStream fis = new FileInputStream(file);
             OutputStream os = response.getOutputStream()) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
        }
    }
}