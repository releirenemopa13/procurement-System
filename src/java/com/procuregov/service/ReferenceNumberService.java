package com.procuregov.service;

import com.procuregov.dao.TenderDAO;
import com.procuregov.dao.impl.TenderDAOImpl;

public class ReferenceNumberService {
    private static TenderDAO TenderDAO = new TenderDAOImpl();
    public static String generateTenderReference() {
        return TenderDAO.generateReferenceNumber();
    }
}
