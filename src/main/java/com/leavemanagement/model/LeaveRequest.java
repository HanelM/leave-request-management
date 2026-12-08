package com.leavemanagement.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Document(collection = "leaves")
public class LeaveRequest {
    @Id
    private String id;
    private String userId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private String leaveType; // "ANNUAL" or "MEDICAL"
    private String status; // PENDING, APPROVED, REJECTED
    private long workingDaysCount;
    private String medicalCertificateUrl; // File reference

    private LocalDateTime reviewedAt;
    private String reviewedBy;
    private String adminComment;

    public LeaveRequest() {}

    public LeaveRequest(String userId, LocalDate startDate, LocalDate endDate, String reason, String leaveType, String status, long workingDaysCount, String medicalCertificateUrl) {
        this.userId = userId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
        this.leaveType = leaveType != null ? leaveType : "ANNUAL";
        this.status = status;
        this.workingDaysCount = workingDaysCount;
        this.medicalCertificateUrl = medicalCertificateUrl;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getLeaveType() { return leaveType; }
    public void setLeaveType(String leaveType) { this.leaveType = leaveType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getWorkingDaysCount() { return workingDaysCount; }
    public void setWorkingDaysCount(long workingDaysCount) { this.workingDaysCount = workingDaysCount; }

    public String getMedicalCertificateUrl() { return medicalCertificateUrl; }
    public void setMedicalCertificateUrl(String medicalCertificateUrl) { this.medicalCertificateUrl = medicalCertificateUrl; }

    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }

    public String getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(String reviewedBy) { this.reviewedBy = reviewedBy; }

    public String getAdminComment() { return adminComment; }
    public void setAdminComment(String adminComment) { this.adminComment = adminComment; }
}