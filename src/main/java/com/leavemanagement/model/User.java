package com.leavemanagement.model;

import com.leavemanagement.enums.UserRole;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "users")
public class User {
    @Id
    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String profession;
    private String department;
    private UserRole role;

    // Leave tracking fields
    private int totalAnnualLeaveDays = 20;
    private int usedAnnualLeaveDays = 0;

    private LocalDateTime createdAt;

    public User() {}

    public User(String firstName, String lastName, String email, String password, UserRole role) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.profession = "Software Engineer";
        this.department = "Engineering";
        this.role = role;
        this.createdAt = LocalDateTime.now();
    }

    public User(String firstName, String lastName, String email, String password, String profession, String department, UserRole role) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.profession = profession;
        this.department = department;
        this.role = role;
        this.createdAt = LocalDateTime.now();
    }

    public User(String firstName, String lastName, String email, String password) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.profession = "Software Engineer";
        this.department = "Engineering";
        this.role = UserRole.EMPLOYEE;
        this.createdAt = LocalDateTime.now();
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

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getProfession() { return profession; }
    public void setProfession(String profession) { this.profession = profession; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }

    public int getTotalAnnualLeaveDays() { return totalAnnualLeaveDays; }
    public void setTotalAnnualLeaveDays(int totalAnnualLeaveDays) { this.totalAnnualLeaveDays = totalAnnualLeaveDays; }

    public int getUsedAnnualLeaveDays() { return usedAnnualLeaveDays; }
    public void setUsedAnnualLeaveDays(int usedAnnualLeaveDays) { this.usedAnnualLeaveDays = usedAnnualLeaveDays; }

    public int getRemainingAnnualLeaveDays() {
        return Math.max(0, totalAnnualLeaveDays - usedAnnualLeaveDays);
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}