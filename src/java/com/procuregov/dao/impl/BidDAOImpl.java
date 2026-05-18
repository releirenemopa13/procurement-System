package com.procuregov.dao.impl;

import com.procuregov.dao.BidDAO;
import com.procuregov.dao.BidScoreDAO;
import com.procuregov.model.Bid;
import com.procuregov.model.BidScore;
import com.procuregov.model.Tender;
import com.procuregov.util.DBConnectionPool;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BidDAOImpl implements BidDAO {
    
    private static final Logger LOGGER = Logger.getLogger(BidDAOImpl.class.getName());
    
    @Override
    public boolean submitBid(Bid bid) {
        String sql = "INSERT INTO bid (tender_id, supplier_id, bid_amount, technical_compliance_statement, proposed_timeline_days, supporting_document_path) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, bid.getTenderId());
            pstmt.setInt(2, bid.getSupplierId());
            pstmt.setBigDecimal(3, bid.getBidAmount());
            pstmt.setString(4, bid.getTechnicalComplianceStatement());
            pstmt.setInt(5, bid.getProposedTimelineDays());
            pstmt.setString(6, bid.getSupportingDocumentPath());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    bid.setBidId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error submitting bid", e);
        }
        return false;
    }
    
    @Override
    public Bid getBidById(int bidId) {
        String sql = "SELECT b.*, u.full_name as supplier_name, t.title as tender_title, t.reference_number as tender_reference FROM bid b JOIN user u ON b.supplier_id = u.user_id JOIN tender t ON b.tender_id = t.tender_id WHERE b.bid_id = ?";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, bidId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractBidFromResultSet(rs);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting bid by ID: " + bidId, e);
        }
        return null;
    }
    
    @Override
    public List<Bid> getBidsByTender(int tenderId) {
        List<Bid> bids = new ArrayList<>();
        String sql = "SELECT b.*, u.full_name as supplier_name FROM bid b JOIN user u ON b.supplier_id = u.user_id WHERE b.tender_id = ? ORDER BY b.bid_amount ASC";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, tenderId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                bids.add(extractBidFromResultSet(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting bids by tender: " + tenderId, e);
        }
        return bids;
    }
    
    @Override
    public List<Bid> getBidsBySupplier(int supplierId) {
        List<Bid> bids = new ArrayList<>();
        String sql = "SELECT b.*, u.full_name as supplier_name, u.registration_number, t.reference_number as tender_reference, t.title as tender_title, t.status as tender_status FROM bid b JOIN user u ON b.supplier_id = u.user_id JOIN tender t ON b.tender_id = t.tender_id WHERE b.supplier_id = ? ORDER BY b.submitted_at DESC";
        
        System.out.println("DEBUG: Getting bids for supplierId: " + supplierId);
        System.out.println("DEBUG: SQL: " + sql);
        
        // First, let's check what supplier_ids actually exist in bid table
        try (Connection conn = DBConnectionPool.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT DISTINCT supplier_id FROM bid ORDER BY supplier_id")) {
            
            System.out.print("DEBUG: Existing supplier_ids in bid table: ");
            while (rs.next()) {
                System.out.print(rs.getInt("supplier_id") + " ");
            }
            System.out.println();
        } catch (SQLException e) {
            System.out.println("DEBUG: Error checking supplier_ids: " + e.getMessage());
        }
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, supplierId);
            ResultSet rs = pstmt.executeQuery();
            System.out.println("DEBUG: Query executed, processing results...");
            
            while (rs.next()) {
                bids.add(extractBidFromResultSet(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting bids by supplier: " + supplierId, e);
        }
        return bids;
    }
    
    @Override
    public List<Bid> getBidsBySupplierAndTender(int supplierId, int tenderId) {
        List<Bid> bids = new ArrayList<>();
        String sql = "SELECT b.*, u.full_name as supplier_name, u.registration_number, t.reference_number as tender_reference, t.title as tender_title FROM bid b JOIN user u ON b.supplier_id = u.user_id JOIN tender t ON b.tender_id = t.tender_id WHERE b.supplier_id = ? AND b.tender_id = ?";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, supplierId);
            pstmt.setInt(2, tenderId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                bids.add(extractBidFromResultSet(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting bids by supplier and tender", e);
        }
        return bids;
    }
    
    @Override
    public boolean hasSupplierBidOnTender(int supplierId, int tenderId) {
        String sql = "SELECT COUNT(*) FROM bid WHERE tender_id = ? AND supplier_id = ?";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, tenderId);
            pstmt.setInt(2, supplierId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error checking if supplier has bid", e);
        }
        return false;
    }
    
    @Override
    public boolean updateBid(Bid bid) {
        String sql = "UPDATE bid SET bid_amount = ?, technical_compliance_statement = ?, proposed_timeline_days = ?, supporting_document_path = ? WHERE bid_id = ?";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setBigDecimal(1, bid.getBidAmount());
            pstmt.setString(2, bid.getTechnicalComplianceStatement());
            pstmt.setInt(3, bid.getProposedTimelineDays());
            pstmt.setString(4, bid.getSupportingDocumentPath());
            pstmt.setInt(5, bid.getBidId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating bid: " + bid.getBidId(), e);
        }
        return false;
    }
    
    @Override
    public List<Bid> getBidsWithScores(int tenderId) {
        List<Bid> bids = new ArrayList<>();
        String sql = "SELECT b.*, u.full_name as supplier_name, u.registration_number, t.reference_number as tender_reference, t.title as tender_title, AVG(bs.weighted_total) as final_score, AVG(bs.price_score) as price_score, AVG(bs.technical_score) as technical_score, AVG(bs.timeline_score) as timeline_score FROM bid b JOIN user u ON b.supplier_id = u.user_id JOIN tender t ON b.tender_id = t.tender_id LEFT JOIN bid_score bs ON b.bid_id = bs.bid_id WHERE b.tender_id = ? GROUP BY b.bid_id ORDER BY final_score DESC";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, tenderId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Bid bid = extractBidFromResultSet(rs);
                
                // Extract score fields
                double finalScore = rs.getDouble("final_score");
                double priceScore = rs.getDouble("price_score");
                double technicalScore = rs.getDouble("technical_score");
                double timelineScore = rs.getDouble("timeline_score");
                
                if (!rs.wasNull()) {
                    bid.setFinalScore(finalScore);
                    bid.setPriceScore(priceScore);
                    bid.setTechnicalScore(technicalScore);
                    bid.setTimelineScore(timelineScore);
                }
                
                bids.add(bid);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting bids with scores", e);
        }
        return bids;
    }
    
    @Override
    public List<Bid> getRankedBids(int tenderId) {
        List<Bid> bids = new ArrayList<>();
        // Simplified query to avoid 500 errors - just get bids with basic info
        String sql = "SELECT b.*, u.full_name as supplier_name " +
                     "FROM bid b " +
                     "JOIN user u ON b.supplier_id = u.user_id " +
                     "WHERE b.tender_id = ? " +
                     "ORDER BY b.bid_amount ASC";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, tenderId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Bid bid = new Bid();
                bid.setBidId(rs.getInt("bid_id"));
                bid.setTenderId(rs.getInt("tender_id"));
                bid.setSupplierId(rs.getInt("supplier_id"));
                bid.setSupplierName(rs.getString("supplier_name"));
                bid.setBidAmount(rs.getBigDecimal("bid_amount"));
                bid.setProposedTimelineDays(rs.getInt("proposed_timeline_days"));
                // Set final score to null for now - rankings can be calculated separately
                bid.setFinalScore(null);
                bids.add(bid);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting ranked bids", e);
        }
        return bids;
    }
    
    @Override
    public Bid getWinningBid(int tenderId) {
        String sql = "SELECT b.*, u.full_name as supplier_name FROM bid b " +
                     "JOIN user u ON b.supplier_id = u.user_id " +
                     "WHERE b.tender_id = ? AND b.is_winner = TRUE LIMIT 1";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, tenderId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractBidFromResultSet(rs);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting winning bid", e);
        }
        return null;
    }
    
    @Override
    public boolean markWinner(int bidId) {
        String sql = "UPDATE bid SET is_winner = TRUE WHERE bid_id = ?";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, bidId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error marking winner", e);
        }
        return false;
    }
    
    private Bid extractBidFromResultSet(ResultSet rs) throws SQLException {
        Bid bid = new Bid();
        bid.setBidId(rs.getInt("bid_id"));
        bid.setTenderId(rs.getInt("tender_id"));
        bid.setSupplierId(rs.getInt("supplier_id"));
        bid.setBidAmount(rs.getBigDecimal("bid_amount"));
        bid.setTechnicalComplianceStatement(rs.getString("technical_compliance_statement"));
        bid.setProposedTimelineDays(rs.getInt("proposed_timeline_days"));
        bid.setSupportingDocumentPath(rs.getString("supporting_document_path"));
        bid.setSubmittedAt(rs.getTimestamp("submitted_at"));
        bid.setWinner(rs.getBoolean("is_winner"));
        
        try {
            bid.setSupplierName(rs.getString("supplier_name"));
            bid.setTenderTitle(rs.getString("tender_title"));
            bid.setTenderReference(rs.getString("tender_reference"));
            bid.setTenderStatus(rs.getString("tender_status"));
            
            // Create Tender object for nested access
            Tender tender = new Tender();
            tender.setTenderId(rs.getInt("tender_id"));
            tender.setTitle(rs.getString("tender_title"));
            tender.setReferenceNumber(rs.getString("tender_reference"));
            tender.setStatus(rs.getString("tender_status"));
            bid.setTender(tender);
        } catch (SQLException e) {
            // Column might not exist
        }
        
        return bid;
    }
}
