package com.procuregov.model;

import java.io.Serializable;
import java.sql.Timestamp;

public class BidScore implements Serializable {
    private static final long serialVersionUID = 1L;
    private int scoreId;
    private int bidId;
    private int evaluatorId;
    private Double priceScore;
    private Double technicalScore;
    private Double timelineScore;
    private Double weightedTotal;
    private Timestamp submittedAt;
    private String evaluatorName;
    private String supplierName;

    public BidScore() {}
    // Getters and Setters
    public int getScoreId() { return scoreId; }
    public void setScoreId(int scoreId) { this.scoreId = scoreId; }
    public int getBidId() { return bidId; }
    public void setBidId(int bidId) { this.bidId = bidId; }
    public int getEvaluatorId() { return evaluatorId; }
    public void setEvaluatorId(int evaluatorId) { this.evaluatorId = evaluatorId; }
    public Double getPriceScore() { return priceScore; }
    public void setPriceScore(Double priceScore) { this.priceScore = priceScore; }
    public Double getTechnicalScore() { return technicalScore; }
    public void setTechnicalScore(Double technicalScore) { this.technicalScore = technicalScore; }
    public Double getTimelineScore() { return timelineScore; }
    public void setTimelineScore(Double timelineScore) { this.timelineScore = timelineScore; }
    public Double getWeightedTotal() { return weightedTotal; }
    public void setWeightedTotal(Double weightedTotal) { this.weightedTotal = weightedTotal; }
    public Timestamp getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(Timestamp submittedAt) { this.submittedAt = submittedAt; }
    public String getEvaluatorName() { return evaluatorName; }
    public void setEvaluatorName(String evaluatorName) { this.evaluatorName = evaluatorName; }
    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
}
