package com.procuregov.dao.impl;

import com.procuregov.dao.TenderDAO;
import com.procuregov.model.Tender;
import com.procuregov.util.DBConnectionPool;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TenderDAOImpl implements TenderDAO {
    
    private static final Logger LOGGER = Logger.getLogger(TenderDAOImpl.class.getName());
    
    @Override
    public boolean createTender(Tender tender) {
        String sql = "INSERT INTO tender (reference_number, title, category, description, estimated_value, submission_deadline, notice_file_path, status, created_by_officer_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, tender.getReferenceNumber());
            pstmt.setString(2, tender.getTitle());
            pstmt.setString(3, tender.getCategory());
            pstmt.setString(4, tender.getDescription());
            pstmt.setBigDecimal(5, tender.getEstimatedValue());
            pstmt.setTimestamp(6, tender.getSubmissionDeadline());
            pstmt.setString(7, tender.getNoticeFilePath());
            pstmt.setString(8, tender.getStatus());
            pstmt.setInt(9, tender.getCreatedByOfficerId());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    tender.setTenderId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error creating tender", e);
        }
        return false;
    }
    
    @Override
    public Tender getTenderById(int tenderId) {
        String sql = "SELECT t.*, u.full_name as created_by_name, s.full_name as awarded_to_name FROM tender t LEFT JOIN user u ON t.created_by_officer_id = u.user_id LEFT JOIN user s ON t.awarded_to_supplier_id = s.user_id WHERE t.tender_id = ?";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, tenderId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractTenderFromResultSet(rs);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting tender by ID: " + tenderId, e);
        }
        return null;
    }
    
    @Override
    public Tender getTenderByReferenceNumber(String referenceNumber) {
        String sql = "SELECT t.*, u.full_name as created_by_name FROM tender t JOIN user u ON t.created_by_officer_id = u.user_id WHERE t.reference_number = ?";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, referenceNumber);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractTenderFromResultSet(rs);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting tender by reference: " + referenceNumber, e);
        }
        return null;
    }
    
    @Override
    public List<Tender> getAllTenders() {
        List<Tender> tenders = new ArrayList<>();
        String sql = "SELECT t.*, u.full_name as created_by_name FROM tender t JOIN user u ON t.created_by_officer_id = u.user_id ORDER BY t.created_at DESC";
        
        try (Connection conn = DBConnectionPool.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                tenders.add(extractTenderFromResultSet(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting all tenders", e);
        }
        return tenders;
    }
    
    @Override
    public List<Tender> getTendersByStatus(String status) {
        List<Tender> tenders = new ArrayList<>();
        String sql = "SELECT t.*, u.full_name as created_by_name FROM tender t JOIN user u ON t.created_by_officer_id = u.user_id WHERE t.status = ? ORDER BY t.created_at DESC";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                tenders.add(extractTenderFromResultSet(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting tenders by status: " + status, e);
        }
        return tenders;
    }
    
    @Override
    public List<Tender> getTendersByOfficer(int officerId) {
        List<Tender> tenders = new ArrayList<>();
        String sql = "SELECT * FROM tender WHERE created_by_officer_id = ? ORDER BY created_at DESC";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, officerId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                tenders.add(extractTenderFromResultSet(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting tenders by officer: " + officerId, e);
        }
        return tenders;
    }
    
    @Override
    public List<Tender> getOpenTenders() {
        List<Tender> tenders = new ArrayList<>();
        String sql = "SELECT tender_id, reference_number, title, category, description, estimated_value, submission_deadline, notice_file_path, status, created_by_officer_id, created_at, updated_at FROM tender WHERE status = 'OPEN' ORDER BY submission_deadline ASC";
        
        try (Connection conn = DBConnectionPool.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                tenders.add(extractTenderFromResultSet(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting open tenders", e);
        }
        return tenders;
    }
    
    @Override
    public boolean updateTender(Tender tender) {
        String sql = "UPDATE tender SET title = ?, category = ?, description = ?, estimated_value = ?, submission_deadline = ?, notice_file_path = ?, updated_at = CURRENT_TIMESTAMP WHERE tender_id = ?";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, tender.getTitle());
            pstmt.setString(2, tender.getCategory());
            pstmt.setString(3, tender.getDescription());
            pstmt.setBigDecimal(4, tender.getEstimatedValue());
            pstmt.setTimestamp(5, tender.getSubmissionDeadline());
            pstmt.setString(6, tender.getNoticeFilePath());
            pstmt.setInt(7, tender.getTenderId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating tender: " + tender.getTenderId(), e);
        }
        return false;
    }
    
    @Override
    public boolean updateTenderStatus(int tenderId, String status) {
        String sql = "UPDATE tender SET status = ? WHERE tender_id = ?";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            pstmt.setInt(2, tenderId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating tender status: " + tenderId, e);
        }
        return false;
    }
    
    @Override
    public boolean deleteTender(int tenderId) {
        String sql = "DELETE FROM tender WHERE tender_id = ?";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, tenderId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting tender: " + tenderId, e);
        }
        return false;
    }
    
    @Override
    public boolean awardTender(int tenderId, int supplierId, BigDecimal awardedValue, String justification) {
        String sql = "UPDATE tender SET status = 'AWARDED', awarded_to_supplier_id = ?, awarded_value = ?, awarded_date = CURRENT_TIMESTAMP, award_justification = ? WHERE tender_id = ?";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, supplierId);
            pstmt.setBigDecimal(2, awardedValue);
            pstmt.setString(3, justification);
            pstmt.setInt(4, tenderId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error awarding tender: " + tenderId, e);
        }
        return false;
    }
    
    @Override
    public String generateReferenceNumber() {
        int year = java.time.Year.now().getValue();
        String sql = "SELECT MAX(CAST(SUBSTRING(reference_number, 10) AS UNSIGNED)) FROM tender WHERE reference_number LIKE CONCAT('MPW-', YEAR(NOW()), '-%')";
        
        try (Connection conn = DBConnectionPool.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            int nextNum = 1;
            if (rs.next() && rs.getInt(1) > 0) {
                nextNum = rs.getInt(1) + 1;
            }
            return String.format("MPW-%d-%04d", year, nextNum);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error generating reference number", e);
        }
        return String.format("MPW-%d-0001", year);
    }
    
    @Override
    public List<Tender> getTendersFiltered(String status, String category) {
        List<Tender> tenders = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT t.*, u.full_name as created_by_name FROM tender t " +
            "JOIN user u ON t.created_by_officer_id = u.user_id WHERE 1=1"
        );
        
        if (status != null && !status.isEmpty()) {
            sql.append(" AND t.status = '").append(status).append("'");
        }
        if (category != null && !category.isEmpty()) {
            sql.append(" AND t.category = '").append(category).append("'");
        }
        sql.append(" ORDER BY t.created_at DESC");
        
        try (Connection conn = DBConnectionPool.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql.toString())) {
            
            while (rs.next()) {
                tenders.add(extractTenderFromResultSet(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting filtered tenders", e);
        }
        return tenders;
    }
    
    @Override
    public boolean checkAllEvaluatorsScored(int tenderId) {
        String sql = "SELECT COUNT(*) = 0 FROM (SELECT b.bid_id FROM bid b LEFT JOIN bid_score bs ON b.bid_id = bs.bid_id WHERE b.tender_id = ? AND bs.evaluator_id IS NULL) as unscored_bids";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, tenderId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getBoolean(1);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error checking evaluators scored: " + tenderId, e);
        }
        return false;
    }
    
    private Tender extractTenderFromResultSet(ResultSet rs) throws SQLException {
        Tender tender = new Tender();
        tender.setTenderId(rs.getInt("tender_id"));
        tender.setReferenceNumber(rs.getString("reference_number"));
        tender.setTitle(rs.getString("title"));
        tender.setCategory(rs.getString("category"));
        tender.setDescription(rs.getString("description"));
        tender.setEstimatedValue(rs.getBigDecimal("estimated_value"));
        tender.setSubmissionDeadline(rs.getTimestamp("submission_deadline"));
        tender.setNoticeFilePath(rs.getString("notice_file_path"));
        tender.setStatus(rs.getString("status"));
        tender.setCreatedByOfficerId(rs.getInt("created_by_officer_id"));
        tender.setCreatedAt(rs.getTimestamp("created_at"));
        tender.setUpdatedAt(rs.getTimestamp("updated_at"));
        
        // Handle optional columns that might not exist in all queries
        try {
            tender.setAwardJustification(rs.getString("award_justification"));
        } catch (SQLException e) {
            // Column might not exist
        }
        
        try {
            tender.setAwardedToSupplierId(rs.getInt("awarded_to_supplier_id"));
            if (rs.wasNull()) tender.setAwardedToSupplierId(null);
        } catch (SQLException e) {
            // Column might not exist
        }
        
        try {
            tender.setAwardedValue(rs.getBigDecimal("awarded_value"));
        } catch (SQLException e) {
            // Column might not exist
        }
        
        try {
            tender.setAwardedDate(rs.getTimestamp("awarded_date"));
        } catch (SQLException e) {
            // Column might not exist
        }
        
        try {
            tender.setCreatedByOfficerName(rs.getString("created_by_name"));
        } catch (SQLException e) {
            // Column might not exist in all queries
        }
        
        try {
            tender.setAwardedToSupplierName(rs.getString("awarded_to_name"));
        } catch (SQLException e) {
            // Column might not exist in all queries
        }
        
        return tender;
    }
    
    @Override
    public boolean closeExpiredTenders() {
        String sql = "UPDATE tender SET status = 'CLOSED', updated_at = CURRENT_TIMESTAMP WHERE status = 'OPEN' AND submission_deadline < CURRENT_TIMESTAMP";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                LOGGER.log(Level.INFO, "Automatically closed {0} expired tenders", affectedRows);
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error closing expired tenders", e);
        }
        return false;
    }
}
