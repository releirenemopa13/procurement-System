package com.procuregov.service;

import com.procuregov.model.Bid;
import com.procuregov.model.BidScore;
import java.math.BigDecimal;
import java.util.List;

public class EvaluationService {
    public static double calculatePriceScore(BigDecimal bidAmount, BigDecimal lowestBidAmount) {
        if (lowestBidAmount == null || lowestBidAmount.compareTo(BigDecimal.ZERO) == 0) return 0;
        return (lowestBidAmount.doubleValue() / bidAmount.doubleValue()) * 100;
    }
    public static double calculateTimelineScore(int proposedDays, int shortestDays) {
        if (shortestDays <= 0) return 0;
        return ((double) shortestDays / proposedDays) * 100;
    }
    public static double calculateWeightedTotal(double priceScore, double technicalScore, double timelineScore) {
        return (priceScore * 0.40) + (technicalScore * 0.35) + (timelineScore * 0.25);
    }
    public static BigDecimal getLowestBidAmount(List<Bid> bids) {
        if (bids == null || bids.isEmpty()) return BigDecimal.ZERO;
        return bids.stream().map(Bid::getBidAmount).min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
    }
    public static int getShortestTimeline(List<Bid> bids) {
        if (bids == null || bids.isEmpty()) return 0;
        return bids.stream().mapToInt(Bid::getProposedTimelineDays).min().orElse(0);
    }
    public static BidScore computeScore(Bid bid, List<Bid> allBids, int evaluatorId, double technicalScore) {
        BigDecimal lowestBid = getLowestBidAmount(allBids);
        int shortestTimeline = getShortestTimeline(allBids);
        double priceScore = calculatePriceScore(bid.getBidAmount(), lowestBid);
        double timelineScore = calculateTimelineScore(bid.getProposedTimelineDays(), shortestTimeline);
        double weightedTotal = calculateWeightedTotal(priceScore, technicalScore, timelineScore);
        BidScore bidScore = new BidScore();
        bidScore.setBidId(bid.getBidId());
        bidScore.setEvaluatorId(evaluatorId);
        bidScore.setPriceScore(priceScore);
        bidScore.setTechnicalScore(technicalScore);
        bidScore.setTimelineScore(timelineScore);
        bidScore.setWeightedTotal(weightedTotal);
        return bidScore;
    }
}