package com.leavemanagement.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class LeaveFeedResponseDto {
    private String id;
    private String userId;
    private String firstName;
    private String lastName;
    private String email;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private String status;
    private String leaveType;
    private long workingDaysCount;
    private String adminComment;
    private LocalDateTime reviewedAt;
    private String reviewedBy;
    private LocalDateTime createdAt;
    private String medicalCertificateUrl;

    public LeaveFeedResponseDto() {}

    public LeaveFeedResponseDto(
            String id,
            String userId,
            String firstName,
            String lastName,
            String email,
            LocalDate startDate,
            LocalDate endDate,
            String reason,
            String status,
            String leaveType,
            long workingDaysCount,
            String adminComment,
            LocalDateTime reviewedAt,
            String reviewedBy,
            LocalDateTime createdAt,
            String medicalCertificateUrl) {
        this.id = id;
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
        this.status = status;
        this.leaveType = leaveType;
        this.workingDaysCount = workingDaysCount;
        this.adminComment = adminComment;
        this.reviewedAt = reviewedAt;
        this.reviewedBy = reviewedBy;
        this.createdAt = createdAt;
        this.medicalCertificateUrl = medicalCertificateUrl;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getLeaveType() { return leaveType; }
    public void setLeaveType(String leaveType) { this.leaveType = leaveType; }

    public long getWorkingDaysCount() { return workingDaysCount; }
    public void setWorkingDaysCount(long workingDaysCount) { this.workingDaysCount = workingDaysCount; }

    public String getAdminComment() { return adminComment; }
    public void setAdminComment(String adminComment) { this.adminComment = adminComment; }

    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }

    public String getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(String reviewedBy) { this.reviewedBy = reviewedBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getMedicalCertificateUrl() { return medicalCertificateUrl; }
    public void setMedicalCertificateUrl(String medicalCertificateUrl) { this.medicalCertificateUrl = medicalCertificateUrl; }
}