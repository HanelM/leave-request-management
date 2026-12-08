package com.leavemanagement.service;

import com.leavemanagement.dto.AdminStatsDto;
import com.leavemanagement.dto.LeaveFeedResponseDto;
import com.leavemanagement.dto.LeaveRequestDto;
import com.leavemanagement.dto.PendingLeaveResponseDto;
import com.leavemanagement.enums.UserRole;
import com.leavemanagement.model.CompanyHoliday;
import com.leavemanagement.model.LeaveRequest;
import com.leavemanagement.model.User;
import com.leavemanagement.repository.CompanyHolidayRepository;
import com.leavemanagement.repository.LeaveRepository;
import com.leavemanagement.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class LeaveService {

    private final LeaveRepository leaveRepository;
    private final UserRepository userRepository;
    private final CompanyHolidayRepository companyHolidayRepository;

    public LeaveService(
            LeaveRepository leaveRepository,
            UserRepository userRepository,
            CompanyHolidayRepository companyHolidayRepository) {
        this.leaveRepository = leaveRepository;
        this.userRepository = userRepository;
        this.companyHolidayRepository = companyHolidayRepository;
    }

    private User resolveUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("User not found");
        }

        String email = null;
        String principalName = authentication.getName();

        if (authentication.getPrincipal() instanceof OAuth2User oauthUser) {
            Object emailAttr = oauthUser.getAttribute("email");
            if (emailAttr != null) {
                email = emailAttr.toString().trim().toLowerCase();
            }
        }

        if (email == null && principalName != null && principalName.contains("@")) {
            email = principalName.trim().toLowerCase();
        }

        if (email != null) {
            var byEmail = userRepository.findByEmail(email);
            if (byEmail.isPresent()) {
                return byEmail.get();
            }
        }

        if (principalName != null) {
            var byId = userRepository.findById(principalName);
            if (byId.isPresent()) {
                return byId.get();
            }
            var byNameEmail = userRepository.findByEmail(principalName.trim().toLowerCase());
            if (byNameEmail.isPresent()) {
                return byNameEmail.get();
            }
        }

        throw new RuntimeException("User not found");
    }

    public long calculateWorkingDays(LocalDate startDate, LocalDate endDate, List<LocalDate> companyHolidays) {
        long businessDays = 0;
        LocalDate current = startDate;

        while (!current.isAfter(endDate)) {
            boolean isWeekend = current.getDayOfWeek().getValue() >= 6;
            boolean isHoliday = companyHolidays != null && companyHolidays.contains(current);

            if (!isWeekend && !isHoliday) {
                businessDays++;
            }
            current = current.plusDays(1);
        }
        return businessDays;
    }

    private List<LocalDate> getCompanyHolidayDates() {
        return companyHolidayRepository.findAll().stream()
                .map(CompanyHoliday::getHolidayDate)
                .filter(Objects::nonNull)
                .toList();
    }

    public LeaveRequest applyLeave(Authentication authentication, LeaveRequestDto dto) {
        User user = resolveUser(authentication);

        LocalDate today = LocalDate.now();

        if (dto.getStartDate().isBefore(today)) {
            throw new IllegalArgumentException("Start date cannot be in the past");
        }

        if (dto.getStartDate().isAfter(dto.getEndDate())) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }

        List<LocalDate> holidayDates = getCompanyHolidayDates();
        long requestedDays = calculateWorkingDays(dto.getStartDate(), dto.getEndDate(), holidayDates);
        if (requestedDays == 0) {
            throw new IllegalArgumentException("Selected dates fall entirely on weekends or company holidays. No leave required!");
        }

        String type = (dto.getLeaveType() != null && dto.getLeaveType().equalsIgnoreCase("MEDICAL")) ? "MEDICAL" : "ANNUAL";

        if ("ANNUAL".equals(type)) {
            int remaining = user.getRemainingAnnualLeaveDays();
            if (requestedDays > remaining) {
                throw new IllegalArgumentException("You only have " + remaining + " annual leave days left. You requested " + requestedDays + " days.");
            }
        }

        List<LeaveRequest> existingLeaves = leaveRepository.findByUserId(user.getId());
        for (LeaveRequest leave : existingLeaves) {
            if ("REJECTED".equals(leave.getStatus())) {
                continue;
            }

            boolean isOverlap = !(dto.getEndDate().isBefore(leave.getStartDate()) ||
                    dto.getStartDate().isAfter(leave.getEndDate()));

            if (isOverlap) {
                throw new IllegalStateException("You already have a leave request overlapping with these dates.");
            }
        }

        LeaveRequest leave = new LeaveRequest(
                user.getId(),
                dto.getStartDate(),
                dto.getEndDate(),
                dto.getReason(),
                type,
                "PENDING",
                requestedDays,
                dto.getMedicalCertificateUrl()
        );

        return leaveRepository.save(leave);
    }

    public List<PendingLeaveResponseDto> getPendingLeaves() {
        List<LeaveRequest> allLeaves = leaveRepository.findAll();
        List<PendingLeaveResponseDto> pendingResponse = new ArrayList<>();

        for (LeaveRequest leave : allLeaves) {
            if ("PENDING".equals(leave.getStatus())) {
                User user = null;
                if (leave.getUserId() != null) {
                    user = userRepository.findById(leave.getUserId()).orElse(null);
                }

                String firstName = user != null && user.getFirstName() != null ? user.getFirstName() : "Employee";
                String lastName = user != null && user.getLastName() != null ? user.getLastName() : "";
                String email = user != null && user.getEmail() != null ? user.getEmail() : leave.getUserId();
                int remainingDays = user != null ? user.getRemainingAnnualLeaveDays() : 20;

                pendingResponse.add(new PendingLeaveResponseDto(
                        leave.getId(),
                        firstName,
                        lastName,
                        email,
                        leave.getStartDate(),
                        leave.getEndDate(),
                        leave.getReason(),
                        leave.getStatus(),
                        leave.getLeaveType(),
                        leave.getWorkingDaysCount(),
                        remainingDays,
                        leave.getMedicalCertificateUrl()
                ));
            }
        }
        return pendingResponse;
    }

    public List<LeaveFeedResponseDto> getAllLeavesFeed() {
        List<LeaveRequest> allLeaves = leaveRepository.findAll();
        Map<String, User> userCache = new HashMap<>();

        for (User u : userRepository.findAll()) {
            if (u.getId() != null) {
                userCache.put(u.getId(), u);
            }
        }

        List<LeaveFeedResponseDto> feed = new ArrayList<>();
        for (LeaveRequest leave : allLeaves) {
            User user = leave.getUserId() != null ? userCache.get(leave.getUserId()) : null;
            String firstName = (user != null && user.getFirstName() != null) ? user.getFirstName() : "";
            String lastName = (user != null && user.getLastName() != null) ? user.getLastName() : "";
            String email = (user != null && user.getEmail() != null) ? user.getEmail() : (leave.getUserId() != null ? leave.getUserId() : "");

            feed.add(new LeaveFeedResponseDto(
                    leave.getId(),
                    leave.getUserId(),
                    firstName,
                    lastName,
                    email,
                    leave.getStartDate(),
                    leave.getEndDate(),
                    leave.getReason(),
                    leave.getStatus(),
                    leave.getLeaveType(),
                    leave.getWorkingDaysCount(),
                    leave.getAdminComment(),
                    leave.getReviewedAt(),
                    leave.getReviewedBy(),
                    null,
                    leave.getMedicalCertificateUrl()
            ));
        }
        return feed;
    }

    public List<LeaveRequest> getLeavesByUser(Authentication authentication) {
        User user = resolveUser(authentication);
        return leaveRepository.findByUserId(user.getId());
    }

    public List<LeaveRequest> getAllLeaves() {
        return leaveRepository.findAll();
    }

    public LeaveRequest updateLeaveStatus(String leaveId, String status, String adminEmail, String comment) {
        User admin = userRepository.findByEmail(adminEmail.trim().toLowerCase())
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        LeaveRequest leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new RuntimeException("Leave request not found"));

        if (!"PENDING".equals(leave.getStatus())) {
            throw new IllegalStateException("Only PENDING requests can be reviewed.");
        }

        leave.setStatus(status);
        leave.setReviewedAt(LocalDateTime.now());
        leave.setReviewedBy(admin.getId());
        if (comment != null) {
            leave.setAdminComment(comment);
        }

        if ("APPROVED".equals(status) && "ANNUAL".equals(leave.getLeaveType())) {
            User employee = userRepository.findById(leave.getUserId()).orElse(null);
            if (employee != null) {
                employee.setUsedAnnualLeaveDays(employee.getUsedAnnualLeaveDays() + (int) leave.getWorkingDaysCount());
                userRepository.save(employee);
            }
        }

        return leaveRepository.save(leave);
    }

    public List<User> getAllEmployees() {
        return userRepository.findAll();
    }

    public AdminStatsDto getAdminStatistics() {
        long totalEmployees = userRepository.findAll().stream()
                .filter(user -> user.getRole() != UserRole.ADMIN)
                .count();

        List<LeaveRequest> allLeaves = leaveRepository.findAll();

        long pending = 0;
        long approved = 0;
        long rejected = 0;
        long annualCount = 0;
        long medicalCount = 0;

        for (LeaveRequest leave : allLeaves) {
            if ("PENDING".equals(leave.getStatus())) {
                pending++;
            } else if ("APPROVED".equals(leave.getStatus())) {
                approved++;
            } else if ("REJECTED".equals(leave.getStatus())) {
                rejected++;
            }

            if ("MEDICAL".equals(leave.getLeaveType())) {
                medicalCount++;
            } else {
                annualCount++;
            }
        }

        return new AdminStatsDto(totalEmployees, pending, approved, rejected, annualCount, medicalCount);
    }

    public void deleteMyLeaveRequest(Authentication authentication, String leaveId) {
        User user = resolveUser(authentication);

        LeaveRequest leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new IllegalArgumentException("Leave request not found"));

        if (leave.getUserId() == null || !leave.getUserId().equals(user.getId())) {
            throw new SecurityException("You can only delete your own leave requests");
        }

        String status = leave.getStatus() != null ? leave.getStatus().toUpperCase() : "";
        if ("APPROVED".equals(status)) {
            throw new IllegalStateException("Approved leave requests cannot be deleted");
        }

        if (!"PENDING".equals(status) && !"REJECTED".equals(status)) {
            throw new IllegalStateException("Only PENDING or REJECTED leave requests can be deleted");
        }

        leaveRepository.deleteById(leaveId);
    }

    public void deleteLeaveAsAdmin(String leaveId) {
        if (!leaveRepository.existsById(leaveId)) {
            throw new IllegalArgumentException("Leave request not found");
        }
        leaveRepository.deleteById(leaveId);
    }

    public void deleteEmployeeAsAdmin(String employeeId, String currentAdminEmail) {
        User targetUser = userRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));

        if (currentAdminEmail != null
                && targetUser.getEmail() != null
                && targetUser.getEmail().trim().equalsIgnoreCase(currentAdminEmail.trim())) {
            throw new IllegalStateException("You cannot delete your own admin account");
        }

        leaveRepository.deleteByUserId(employeeId);
        userRepository.deleteById(employeeId);
    }
}