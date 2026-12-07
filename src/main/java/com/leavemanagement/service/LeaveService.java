package com.leavemanagement.service;

import com.leavemanagement.dto.LeaveRequestDto;
import com.leavemanagement.dto.PendingLeaveResponseDto;
import com.leavemanagement.enums.UserRole;
import com.leavemanagement.model.LeaveRequest;
import com.leavemanagement.model.User;
import com.leavemanagement.repository.LeaveRepository;
import com.leavemanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.leavemanagement.dto.AdminStatsDto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LeaveService {

    @Autowired
    private LeaveRepository leaveRepository;

    @Autowired
    private UserRepository userRepository;

    public LeaveRequest applyLeave(String userEmail, LeaveRequestDto dto) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        LocalDate today = LocalDate.now();

        if (dto.getStartDate().isBefore(today)) {
            throw new IllegalArgumentException("Start date cannot be in the past");
        }

        if (dto.getStartDate().isAfter(dto.getEndDate())) {
            throw new IllegalArgumentException("Start date cannot be after end date");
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
                "PENDING"
        );

        return leaveRepository.save(leave);
    }

    public List<LeaveRequest> getLeavesByUserEmail(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return leaveRepository.findByUserId(user.getId());
    }

    public List<LeaveRequest> getAllLeaves() {
        return leaveRepository.findAll();
    }

    public LeaveRequest updateLeaveStatus(String leaveId, String status, String adminEmail, String comment) {
        User admin = userRepository.findByEmail(adminEmail)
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

        return leaveRepository.save(leave);
    }

    public List<User> getAllEmployees() {
        return userRepository.findAll();
    }

    public List<PendingLeaveResponseDto> getPendingLeaves() {
        List<LeaveRequest> allLeaves = leaveRepository.findAll();
        List<PendingLeaveResponseDto> pendingResponse = new java.util.ArrayList<>();

        for (LeaveRequest leave : allLeaves) {
            if ("PENDING".equals(leave.getStatus())) {
                User user = null;

                // Safe lookup: try finding by ID first, then fallback search if needed
                if (leave.getUserId() != null) {
                    user = userRepository.findById(leave.getUserId()).orElse(null);
                }

                String firstName = user != null && user.getFirstName() != null ? user.getFirstName() : "Employee";
                String lastName = user != null && user.getLastName() != null ? user.getLastName() : "";
                String email = user != null && user.getEmail() != null ? user.getEmail() : leave.getUserId();

                pendingResponse.add(new PendingLeaveResponseDto(
                        leave.getId(),
                        firstName,
                        lastName,
                        email,
                        leave.getStartDate(),
                        leave.getEndDate(),
                        leave.getReason(),
                        leave.getStatus()
                ));
            }
        }
        return pendingResponse;
    }

    public AdminStatsDto getAdminStatistics() {
        long totalEmployees = userRepository.findAll().stream()
                .filter(user -> user.getRole() == UserRole.EMPLOYEE)
                .count();

        List<LeaveRequest> allLeaves = leaveRepository.findAll();

        long pending = 0;
        long approved = 0;
        long rejected = 0;

        for (LeaveRequest leave : allLeaves) {
            if ("PENDING".equals(leave.getStatus())) {
                pending++;
            } else if ("APPROVED".equals(leave.getStatus())) {
                approved++;
            } else if ("REJECTED".equals(leave.getStatus())) {
                rejected++;
            }
        }

        return new AdminStatsDto(totalEmployees, pending, approved, rejected);
    }
}