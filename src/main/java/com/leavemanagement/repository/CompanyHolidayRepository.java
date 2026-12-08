package com.leavemanagement.repository;

import com.leavemanagement.model.CompanyHoliday;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface CompanyHolidayRepository extends MongoRepository<CompanyHoliday, String> {
    Optional<CompanyHoliday> findByHolidayDate(LocalDate holidayDate);
}