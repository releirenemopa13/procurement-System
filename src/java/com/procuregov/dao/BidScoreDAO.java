package com.procuregov.dao;

import com.procuregov.model.BidScore;
import java.util.List;

public interface BidScoreDAO {
    boolean saveScore(BidScore bidScore);
    BidScore getScoreByBidAndEvaluator(int bidId, int evaluatorId);
    List<BidScore> getScoresByBid(int bidId);
    List<BidScore> getScoresByEvaluator(int evaluatorId);
    List<BidScore> getScoresByTender(int tenderId);
    boolean hasEvaluatorScored(int evaluatorId, int bidId);
    boolean hasEvaluatorScoredAllBids(int evaluatorId, int tenderId);
    Double getAverageWeightedScore(int bidId);
    List<BidScore> getAllScoresForTender(int tenderId);
    boolean updateScore(BidScore bidScore);
}
