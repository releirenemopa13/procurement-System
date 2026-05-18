package com.procuregov.util;

import com.procuregov.dao.TenderDAO;
import com.procuregov.dao.impl.TenderDAOImpl;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Utility class to manage tender lifecycle transitions.
 * Handles automatic status changes based on deadlines and business rules.
 */
public class TenderLifecycleManager {
    
    private static final Logger LOGGER = Logger.getLogger(TenderLifecycleManager.class.getName());
    private static TenderDAO tenderDAO = new TenderDAOImpl();
    
    /**
     * Checks for expired OPEN tenders and automatically closes them.
     * This method should be called periodically to ensure tender lifecycle compliance.
     * 
     * @return true if any tenders were closed, false otherwise
     */
    public static boolean checkAndCloseExpiredTenders() {
        try {
            LOGGER.info("Checking for expired OPEN tenders...");
            boolean result = tenderDAO.closeExpiredTenders();
            if (result) {
                LOGGER.info("Successfully closed expired tenders");
            } else {
                LOGGER.info("No expired tenders found");
            }
            return result;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in tender lifecycle management", e);
            return false;
        }
    }
    
    /**
     * Validates if a tender is still accepting bids based on deadline.
     * This is used for server-side deadline enforcement.
     * 
     * @param tenderId the tender ID to check
     * @return true if tender is still open for bidding, false if deadline has passed
     */
    public static boolean isTenderStillOpenForBidding(int tenderId) {
        try {
            var tender = tenderDAO.getTenderById(tenderId);
            if (tender != null && "OPEN".equals(tender.getStatus())) {
                // Check if deadline has passed
                java.sql.Timestamp deadline = tender.getSubmissionDeadline();
                java.sql.Timestamp now = new java.sql.Timestamp(System.currentTimeMillis());
                
                if (deadline.before(now)) {
                    // Deadline has passed, close the tender
                    tenderDAO.updateTenderStatus(tenderId, "CLOSED");
                    LOGGER.info("Automatically closed tender " + tenderId + " due to expired deadline");
                    return false;
                }
                return true;
            }
            return false;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error checking tender status for ID: " + tenderId, e);
            return false;
        }
    }
}
