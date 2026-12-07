package com.leavemanagement.controller;

import com.leavemanagement.dto.LeaveRequestDto;
import com.leavemanagement.model.LeaveRequest;
import com.leavemanagement.service.LeaveService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    @Autowired
    private LeaveService leaveService;

    // Employee: Submit a new leave request
    @PostMapping
    public ResponseEntity<LeaveRequest> submitLeaveRequest(
            Principal principal,
            @Valid @RequestBody LeaveRequestDto dto) {
        String userEmail = principal.getName();
        LeaveRequest createdLeave = leaveService.applyLeave(userEmail, dto);
        return ResponseEntity.ok(createdLeave);
    }

    // Employee: Get their own requests
    @GetMapping("/my")
    public ResponseEntity<List<LeaveRequest>> getMyLeaveRequests(Principal principal) {
        String userEmail = principal.getName();
        List<LeaveRequest> requests = leaveService.getLeavesByUserEmail(userEmail);
        return ResponseEntity.ok(requests);
    }
}