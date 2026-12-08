package com.leavemanagement.dto;

public class AdminStatsDto {
    private long totalEmployees;
    private long pendingRequests;
    private long approvedRequests;
    private long rejectedRequests;
    private long annualLeaveCount;
    private long medicalLeaveCount;

    public AdminStatsDto(long totalEmployees, long pendingRequests, long approvedRequests, long rejectedRequests, long annualLeaveCount, long medicalLeaveCount) {
        this.totalEmployees = totalEmployees;
        this.pendingRequests = pendingRequests;
        this.approvedRequests = approvedRequests;
        this.rejectedRequests = rejectedRequests;
        this.annualLeaveCount = annualLeaveCount;
        this.medicalLeaveCount = medicalLeaveCount;
    }

    // Getters and Setters
    public long getTotalEmployees() {
        return totalEmployees;
    }

    public void setTotalEmployees(long totalEmployees) {
        this.totalEmployees = totalEmployees;
    }

    public long getPendingRequests() {
        return pendingRequests;
    }

    public void setPendingRequests(long pendingRequests) {
        this.pendingRequests = pendingRequests;
    }

    public long getApprovedRequests() {
        return approvedRequests;
    }

    public void setApprovedRequests(long approvedRequests) {
        this.approvedRequests = approvedRequests;
    }

    public long getRejectedRequests() {
        return rejectedRequests;
    }

    public void setRejectedRequests(long rejectedRequests) {
        this.rejectedRequests = rejectedRequests;
    }

    public long getAnnualLeaveCount() {
        return annualLeaveCount;
    }

    public void setAnnualLeaveCount(long annualLeaveCount) {
        this.annualLeaveCount = annualLeaveCount;
    }

    public long getMedicalLeaveCount() {
        return medicalLeaveCount;
    }

    public void setMedicalLeaveCount(long medicalLeaveCount) {
        this.medicalLeaveCount = medicalLeaveCount;
    }
}