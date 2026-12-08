package com.leavemanagement.controller;

import com.leavemanagement.dto.LeaveFeedResponseDto;
import com.leavemanagement.dto.LeaveRequestDto;
import com.leavemanagement.model.LeaveRequest;
import com.leavemanagement.repository.UserRepository;
import com.leavemanagement.service.LeaveService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    private final LeaveService leaveService;
    private final UserRepository userRepository;
    private final Path uploadDir = Paths.get("uploads");

    public LeaveController(LeaveService leaveService, UserRepository userRepository) {
        this.leaveService = leaveService;
        this.userRepository = userRepository;
    }

    @GetMapping("/employees-count")
    public ResponseEntity<Object> getEmployeesCount() {
        long count = userRepository.findAll().stream()
                .filter(user -> user.getRole() != com.leavemanagement.enums.UserRole.ADMIN)
                .count();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("totalEmployees", count);
        return ResponseEntity.ok(body);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Object> submitLeaveRequest(
            Authentication authentication,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam String reason,
            @RequestParam(defaultValue = "ANNUAL") String leaveType,
            @RequestParam(required = false) MultipartFile file) {
        try {
            String storedFilename = null;
            if (file != null && !file.isEmpty()) {
                Files.createDirectories(uploadDir);
                String cleanName = System.currentTimeMillis() + "_" + Path.of(file.getOriginalFilename()).getFileName().toString();
                Path target = uploadDir.resolve(cleanName);
                Files.copy(file.getInputStream(), target);
                storedFilename = cleanName;
            }

            LeaveRequestDto dto = new LeaveRequestDto();
            dto.setStartDate(startDate);
            dto.setEndDate(endDate);
            dto.setReason(reason);
            dto.setLeaveType(leaveType);
            dto.setMedicalCertificateUrl(storedFilename);

            LeaveRequest createdLeave = leaveService.applyLeave(authentication, dto);
            return ResponseEntity.ok(createdLeave);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Map<String, Object> err = new LinkedHashMap<>();
            err.put("message", ex.getMessage());
            return ResponseEntity.badRequest().body(err);
        } catch (Exception ex) {
            Map<String, Object> err = new LinkedHashMap<>();
            err.put("message", ex.getMessage());
            return ResponseEntity.internalServerError().body(err);
        }
    }

    @GetMapping("/feed")
    public ResponseEntity<List<LeaveFeedResponseDto>> getAllLeavesFeed() {
        return ResponseEntity.ok(leaveService.getAllLeavesFeed());
    }

    @GetMapping("/my")
    public ResponseEntity<List<LeaveRequest>> getMyLeaveRequests(Authentication authentication) {
        List<LeaveRequest> requests = leaveService.getLeavesByUser(authentication);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/files/{filename:.+}")
    public ResponseEntity<Resource> getUploadedFile(@PathVariable String filename) {
        try {
            Path filePath = uploadDir.resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } catch (Exception ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteMyLeave(Authentication authentication, @PathVariable String id) {
        try {
            leaveService.deleteMyLeaveRequest(authentication, id);
            Map<String, Object> okBody = new LinkedHashMap<>();
            okBody.put("message", "Leave request deleted");
            return ResponseEntity.ok(okBody);
        } catch (SecurityException ex) {
            Map<String, Object> err = new LinkedHashMap<>();
            err.put("message", ex.getMessage());
            return ResponseEntity.status(403).body(err);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Map<String, Object> err = new LinkedHashMap<>();
            err.put("message", ex.getMessage());
            return ResponseEntity.badRequest().body(err);
        } catch (Exception ex) {
            Map<String, Object> err = new LinkedHashMap<>();
            err.put("message", ex.getMessage());
            return ResponseEntity.internalServerError().body(err);
        }
    }
}