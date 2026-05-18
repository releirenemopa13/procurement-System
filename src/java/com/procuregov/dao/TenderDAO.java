package com.procuregov.dao;

import com.procuregov.model.Tender;
import java.math.BigDecimal;
import java.util.List;

public interface TenderDAO {
    boolean createTender(Tender tender);
    Tender getTenderById(int tenderId);
    Tender getTenderByReferenceNumber(String referenceNumber);
    List<Tender> getAllTenders();
    List<Tender> getTendersByStatus(String status);
    List<Tender> getTendersByOfficer(int officerId);
    List<Tender> getOpenTenders();
    boolean updateTender(Tender tender);
    boolean updateTenderStatus(int tenderId, String status);
    boolean deleteTender(int tenderId);
    boolean awardTender(int tenderId, int supplierId, BigDecimal awardedValue, String justification);
    String generateReferenceNumber();
    List<Tender> getTendersFiltered(String status, String category);
    boolean checkAllEvaluatorsScored(int tenderId);
    boolean closeExpiredTenders();
}
