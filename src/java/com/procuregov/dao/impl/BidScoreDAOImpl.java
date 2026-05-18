package com.procuregov.dao.impl;

import com.procuregov.dao.BidScoreDAO;
import com.procuregov.model.BidScore;
import com.procuregov.util.DBConnectionPool;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BidScoreDAOImpl implements BidScoreDAO {
    
    private static final Logger LOGGER = Logger.getLogger(BidScoreDAOImpl.class.getName());
    
    @Override
    public boolean saveScore(BidScore bidScore) {
        String sql = "INSERT INTO bid_score (bid_id, evaluator_id, price_score, technical_score, timeline_score, weighted_total) VALUES (?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE price_score = ?, technical_score = ?, timeline_score = ?, weighted_total = ?";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, bidScore.getBidId());
            pstmt.setInt(2, bidScore.getEvaluatorId());
            pstmt.setDouble(3, bidScore.getPriceScore());
            pstmt.setDouble(4, bidScore.getTechnicalScore());
            pstmt.setDouble(5, bidScore.getTimelineScore());
            pstmt.setDouble(6, bidScore.getWeightedTotal());
            pstmt.setDouble(7, bidScore.getPriceScore());
            pstmt.setDouble(8, bidScore.getTechnicalScore());
            pstmt.setDouble(9, bidScore.getTimelineScore());
            pstmt.setDouble(10, bidScore.getWeightedTotal());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saving score", e);
        }
        return false;
    }
    
    @Override
    public BidScore getScoreByBidAndEvaluator(int bidId, int evaluatorId) {
        String sql = "SELECT bs.*, u.full_name as evaluator_name, s.full_name as supplier_name " +
                     "FROM bid_score bs " +
                     "JOIN user u ON bs.evaluator_id = u.user_id " +
                     "JOIN bid b ON bs.bid_id = b.bid_id " +
                     "JOIN user s ON b.supplier_id = s.user_id " +
                     "WHERE bs.bid_id = ? AND bs.evaluator_id = ?";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, bidId);
            pstmt.setInt(2, evaluatorId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractBidScoreFromResultSet(rs);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting score by bid and evaluator", e);
        }
        return null;
    }
    
    @Override
    public List<BidScore> getScoresByBid(int bidId) {
        List<BidScore> scores = new ArrayList<>();
        String sql = "SELECT bs.*, u.full_name as evaluator_name " +
                     "FROM bid_score bs " +
                     "JOIN user u ON bs.evaluator_id = u.user_id " +
                     "WHERE bs.bid_id = ?";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, bidId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                scores.add(extractBidScoreFromResultSet(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting scores by bid", e);
        }
        return scores;
    }
    
    @Override
    public List<BidScore> getScoresByEvaluator(int evaluatorId) {
        List<BidScore> scores = new ArrayList<>();
        String sql = "SELECT bs.*, b.supplier_id, u.full_name as supplier_name " +
                     "FROM bid_score bs " +
                     "JOIN bid b ON bs.bid_id = b.bid_id " +
                     "JOIN user u ON b.supplier_id = u.user_id " +
                     "WHERE bs.evaluator_id = ?";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, evaluatorId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                scores.add(extractBidScoreFromResultSet(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting scores by evaluator", e);
        }
        return scores;
    }
    
    @Override
    public List<BidScore> getScoresByTender(int tenderId) {
        List<BidScore> scores = new ArrayList<>();
        String sql = "SELECT bs.*, u.full_name as evaluator_name, s.full_name as supplier_name, " +
                     "b.bid_amount, b.proposed_timeline_days " +
                     "FROM bid_score bs " +
                     "JOIN bid b ON bs.bid_id = b.bid_id " +
                     "JOIN user u ON bs.evaluator_id = u.user_id " +
                     "JOIN user s ON b.supplier_id = s.user_id " +
                     "WHERE b.tender_id = ?";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, tenderId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                scores.add(extractBidScoreFromResultSet(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting scores by tender", e);
        }
        return scores;
    }
    
    @Override
    public boolean hasEvaluatorScored(int evaluatorId, int bidId) {
        String sql = "SELECT COUNT(*) FROM bid_score WHERE evaluator_id = ? AND bid_id = ?";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, evaluatorId);
            pstmt.setInt(2, bidId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error checking if evaluator scored", e);
        }
        return false;
    }
    
    @Override
    public boolean hasEvaluatorScoredAllBids(int evaluatorId, int tenderId) {
        String sql = "SELECT COUNT(DISTINCT b.bid_id) as total_bids, " +
                     "COUNT(DISTINCT bs.bid_id) as scored_bids " +
                     "FROM bid b " +
                     "LEFT JOIN bid_score bs ON b.bid_id = bs.bid_id AND bs.evaluator_id = ? " +
                     "WHERE b.tender_id = ?";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, evaluatorId);
            pstmt.setInt(2, tenderId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                int totalBids = rs.getInt("total_bids");
                int scoredBids = rs.getInt("scored_bids");
                return totalBids > 0 && totalBids == scoredBids;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error checking if evaluator scored all bids", e);
        }
        return false;
    }
    
    @Override
    public Double getAverageWeightedScore(int bidId) {
        String sql = "SELECT AVG(weighted_total) as avg_score FROM bid_score WHERE bid_id = ?";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, bidId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("avg_score");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting average weighted score", e);
        }
        return null;
    }
    
    @Override
    public List<BidScore> getAllScoresForTender(int tenderId) {
        List<BidScore> scores = new ArrayList<>();
        String sql = "SELECT bs.*, u.full_name as evaluator_name, s.full_name as supplier_name, " +
                     "b.bid_amount, b.proposed_timeline_days " +
                     "FROM bid_score bs " +
                     "JOIN bid b ON bs.bid_id = b.bid_id " +
                     "JOIN user u ON bs.evaluator_id = u.user_id " +
                     "JOIN user s ON b.supplier_id = s.user_id " +
                     "WHERE b.tender_id = ?";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, tenderId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                scores.add(extractBidScoreFromResultSet(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting all scores for tender", e);
        }
        return scores;
    }
    
    @Override
    public boolean updateScore(BidScore bidScore) {
        String sql = "UPDATE bid_score SET price_score = ?, technical_score = ?, " +
                     "timeline_score = ?, weighted_total = ? WHERE bid_id = ? AND evaluator_id = ?";
        
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDouble(1, bidScore.getPriceScore());
            pstmt.setDouble(2, bidScore.getTechnicalScore());
            pstmt.setDouble(3, bidScore.getTimelineScore());
            pstmt.setDouble(4, bidScore.getWeightedTotal());
            pstmt.setInt(5, bidScore.getBidId());
            pstmt.setInt(6, bidScore.getEvaluatorId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating score", e);
        }
        return false;
    }
    
    private BidScore extractBidScoreFromResultSet(ResultSet rs) throws SQLException {
        BidScore bidScore = new BidScore();
        bidScore.setScoreId(rs.getInt("score_id"));
        bidScore.setBidId(rs.getInt("bid_id"));
        bidScore.setEvaluatorId(rs.getInt("evaluator_id"));
        bidScore.setPriceScore(rs.getDouble("price_score"));
        bidScore.setTechnicalScore(rs.getDouble("technical_score"));
        bidScore.setTimelineScore(rs.getDouble("timeline_score"));
        bidScore.setWeightedTotal(rs.getDouble("weighted_total"));
        bidScore.setSubmittedAt(rs.getTimestamp("submitted_at"));
        
        try {
            bidScore.setEvaluatorName(rs.getString("evaluator_name"));
            bidScore.setSupplierName(rs.getString("supplier_name"));
        } catch (SQLException e) {
            // Column might not exist
        }
        
        return bidScore;
    }
}
