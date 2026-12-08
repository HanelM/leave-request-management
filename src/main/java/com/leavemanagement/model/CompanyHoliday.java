package com.leavemanagement.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDate;

@Document(collection = "company_holidays")
public class CompanyHoliday {
    @Id
    private String id;
    private String holidayName;
    private LocalDate holidayDate;
    private String holidayType;

    public CompanyHoliday() {}

    public CompanyHoliday(String holidayName, LocalDate holidayDate) {
        this.holidayName = holidayName;
        this.holidayDate = holidayDate;
    }

    public CompanyHoliday(String holidayName, LocalDate holidayDate, String holidayType) {
        this.holidayName = holidayName;
        this.holidayDate = holidayDate;
        this.holidayType = holidayType;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getHolidayName() { return holidayName; }
    public void setHolidayName(String holidayName) { this.holidayName = holidayName; }
    public LocalDate getHolidayDate() { return holidayDate; }
    public void setHolidayDate(LocalDate holidayDate) { this.holidayDate = holidayDate; }
    public String getHolidayType() { return holidayType; }
    public void setHolidayType(String holidayType) { this.holidayType = holidayType; }
}