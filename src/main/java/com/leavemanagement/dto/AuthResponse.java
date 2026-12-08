package com.leavemanagement.dto;

public class AuthResponse {
    private String message;
    private String email;
    private String role;
    private String firstName;
    private String lastName;
    private int remainingAnnualLeaveDays;

    public AuthResponse(String message, String email, String role, String firstName, String lastName) {
        this.message = message;
        this.email = email;
        this.role = role;
        this.firstName = firstName;
        this.lastName = lastName;
        this.remainingAnnualLeaveDays = 20; // Default fallback
    }

    public AuthResponse(String message, String email, String role, String firstName, String lastName, int remainingAnnualLeaveDays) {
        this.message = message;
        this.email = email;
        this.role = role;
        this.firstName = firstName;
        this.lastName = lastName;
        this.remainingAnnualLeaveDays = remainingAnnualLeaveDays;
    }

    // Getters and Setters
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public int getRemainingAnnualLeaveDays() { return remainingAnnualLeaveDays; }
    public void setRemainingAnnualLeaveDays(int remainingAnnualLeaveDays) { this.remainingAnnualLeaveDays = remainingAnnualLeaveDays; }
}