package com.leavemanagement.dto;

public class ProfileUpdateRequest {
    private String profession;
    private String department;

    public String getProfession() { return profession; }
    public void setProfession(String profession) { this.profession = profession; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
}