package com.procuregov.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;

public class Bid implements Serializable {
    private static final long serialVersionUID = 1L;
    private int bidId;
    private int tenderId;
    private int supplierId;
    private BigDecimal bidAmount;
    private String technicalComplianceStatement;
    private int proposedTimelineDays;
    private String supportingDocumentPath;
    private Timestamp submittedAt;
    private boolean isWinner;
    private String supplierName;
    private String tenderTitle;
    private String tenderReference;
    private String tenderStatus;
    private Double finalScore;
    private Double priceScore;
    private Double technicalScore;
    private Double timelineScore;
    private Tender tender; // Nested tender object for JSP access

    public Bid() {}
    // Getters and Setters
    public int getBidId() { return bidId; }
    public void setBidId(int bidId) { this.bidId = bidId; }
    public int getTenderId() { return tenderId; }
    public void setTenderId(int tenderId) { this.tenderId = tenderId; }
    public int getSupplierId() { return supplierId; }
    public void setSupplierId(int supplierId) { this.supplierId = supplierId; }
    public BigDecimal getBidAmount() { return bidAmount; }
    public void setBidAmount(BigDecimal bidAmount) { this.bidAmount = bidAmount; }
    public String getTechnicalComplianceStatement() { return technicalComplianceStatement; }
    public void setTechnicalComplianceStatement(String technicalComplianceStatement) { this.technicalComplianceStatement = technicalComplianceStatement; }
    public int getProposedTimelineDays() { return proposedTimelineDays; }
    public void setProposedTimelineDays(int proposedTimelineDays) { this.proposedTimelineDays = proposedTimelineDays; }
    public String getSupportingDocumentPath() { return supportingDocumentPath; }
    public void setSupportingDocumentPath(String supportingDocumentPath) { this.supportingDocumentPath = supportingDocumentPath; }
    public Timestamp getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(Timestamp submittedAt) { this.submittedAt = submittedAt; }
    public boolean isWinner() { return isWinner; }
    public void setWinner(boolean winner) { isWinner = winner; }
    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
    public String getTenderTitle() { return tenderTitle; }
    public void setTenderTitle(String tenderTitle) { this.tenderTitle = tenderTitle; }
    public String getTenderReference() { return tenderReference; }
    public void setTenderReference(String tenderReference) { this.tenderReference = tenderReference; }
    public String getTenderStatus() { return tenderStatus; }
    public void setTenderStatus(String tenderStatus) { this.tenderStatus = tenderStatus; }
    public Double getFinalScore() { return finalScore; }
    public void setFinalScore(Double finalScore) { this.finalScore = finalScore; }
    public Double getPriceScore() { return priceScore; }
    public void setPriceScore(Double priceScore) { this.priceScore = priceScore; }
    public Double getTechnicalScore() { return technicalScore; }
    public void setTechnicalScore(Double technicalScore) { this.technicalScore = technicalScore; }
    public Double getTimelineScore() { return timelineScore; }
    public void setTimelineScore(Double timelineScore) { this.timelineScore = timelineScore; }
    public Tender getTender() { return tender; }
    public void setTender(Tender tender) { this.tender = tender; }
}
