package com.procuregov.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;

public class Tender implements Serializable {
    private static final long serialVersionUID = 1L;
    private int tenderId;
    private String referenceNumber;
    private String title;
    private String category;
    private String description;
    private BigDecimal estimatedValue;
    private Timestamp submissionDeadline;
    private String noticeFilePath;
    private String status;
    private String awardJustification;
    private Integer awardedToSupplierId;
    private BigDecimal awardedValue;
    private Timestamp awardedDate;
    private int createdByOfficerId;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private String awardedToSupplierName;
    private String createdByOfficerName;

    public Tender() {}
    // Getters and Setters (same as before)
    public int getTenderId() { return tenderId; }
    public void setTenderId(int tenderId) { this.tenderId = tenderId; }
    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getEstimatedValue() { return estimatedValue; }
    public void setEstimatedValue(BigDecimal estimatedValue) { this.estimatedValue = estimatedValue; }
    public Timestamp getSubmissionDeadline() { return submissionDeadline; }
    public void setSubmissionDeadline(Timestamp submissionDeadline) { this.submissionDeadline = submissionDeadline; }
    public String getNoticeFilePath() { return noticeFilePath; }
    public void setNoticeFilePath(String noticeFilePath) { this.noticeFilePath = noticeFilePath; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAwardJustification() { return awardJustification; }
    public void setAwardJustification(String awardJustification) { this.awardJustification = awardJustification; }
    public Integer getAwardedToSupplierId() { return awardedToSupplierId; }
    public void setAwardedToSupplierId(Integer awardedToSupplierId) { this.awardedToSupplierId = awardedToSupplierId; }
    public BigDecimal getAwardedValue() { return awardedValue; }
    public void setAwardedValue(BigDecimal awardedValue) { this.awardedValue = awardedValue; }
    public Timestamp getAwardedDate() { return awardedDate; }
    public void setAwardedDate(Timestamp awardedDate) { this.awardedDate = awardedDate; }
    public int getCreatedByOfficerId() { return createdByOfficerId; }
    public void setCreatedByOfficerId(int createdByOfficerId) { this.createdByOfficerId = createdByOfficerId; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
    public String getAwardedToSupplierName() { return awardedToSupplierName; }
    public void setAwardedToSupplierName(String awardedToSupplierName) { this.awardedToSupplierName = awardedToSupplierName; }
    public String getCreatedByOfficerName() { return createdByOfficerName; }
    public void setCreatedByOfficerName(String createdByOfficerName) { this.createdByOfficerName = createdByOfficerName; }
}
