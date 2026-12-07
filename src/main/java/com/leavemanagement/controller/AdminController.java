package com.leavemanagement.controller;

import com.leavemanagement.dto.AdminStatsDto;
import com.leavemanagement.dto.PendingLeaveResponseDto;
import com.leavemanagement.model.LeaveRequest;
import com.leavemanagement.model.User;
import com.leavemanagement.service.LeaveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private LeaveService leaveService;

    @GetMapping("/stats")
    public ResponseEntity<AdminStatsDto> getStats() {
        return ResponseEntity.ok(leaveService.getAdminStatistics());
    }

    @GetMapping("/leaves")
    public ResponseEntity<List<LeaveRequest>> getAllLeaves() {
        return ResponseEntity.ok(leaveService.getAllLeaves());
    }

    @GetMapping("/leaves/pending")
    public ResponseEntity<List<PendingLeaveResponseDto>> getPendingLeaves() {
        return ResponseEntity.ok(leaveService.getPendingLeaves());
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllEmployees() {
        return ResponseEntity.ok(leaveService.getAllEmployees());
    }

    @PatchMapping("/leaves/{id}/{action}")
    public ResponseEntity<LeaveRequest> reviewLeave(
            @PathVariable String id,
            @PathVariable String action,
            @RequestParam(required = false) String comment,
            Principal principal) {
        String status = "approve".equalsIgnoreCase(action) ? "APPROVED" : "REJECTED";
        LeaveRequest updated = leaveService.updateLeaveStatus(id, status, principal.getName(), comment);
        return ResponseEntity.ok(updated);
    }
}