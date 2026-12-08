package com.leavemanagement.dto;

import java.time.LocalDate;

public class PendingLeaveResponseDto {
    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private String status;
    private String leaveType;
    private long workingDaysCount;
    private int remainingAnnualLeaveDays;
    private String medicalCertificateUrl;

    public PendingLeaveResponseDto(String id, String firstName, String lastName, String email,
                                   LocalDate startDate, LocalDate endDate, String reason,
                                   String status, String leaveType, long workingDaysCount,
                                   int remainingAnnualLeaveDays, String medicalCertificateUrl) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
        this.status = status;
        this.leaveType = leaveType;
        this.workingDaysCount = workingDaysCount;
        this.remainingAnnualLeaveDays = remainingAnnualLeaveDays;
        this.medicalCertificateUrl = medicalCertificateUrl;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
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
    public int getRemainingAnnualLeaveDays() { return remainingAnnualLeaveDays; }
    public void setRemainingAnnualLeaveDays(int remainingAnnualLeaveDays) { this.remainingAnnualLeaveDays = remainingAnnualLeaveDays; }
    public String getMedicalCertificateUrl() { return medicalCertificateUrl; }
    public void setMedicalCertificateUrl(String medicalCertificateUrl) { this.medicalCertificateUrl = medicalCertificateUrl; }
}