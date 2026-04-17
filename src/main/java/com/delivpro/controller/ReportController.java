// controller/ReportController.java
package com.delivpro.controller;

import com.delivpro.dto.response.ApiResponse;
import com.delivpro.dto.response.ReportResponse;
import com.delivpro.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@PreAuthorize("hasRole('OWNER')")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/daily")
    public ResponseEntity<ApiResponse<ReportResponse>> daily(Authentication auth) {
        Long ownerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Daily report", reportService.getDailyReport(ownerId)));
    }

    @GetMapping("/weekly")
    public ResponseEntity<ApiResponse<ReportResponse>> weekly(Authentication auth) {
        Long ownerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Weekly report", reportService.getWeeklyReport(ownerId)));
    }

    @GetMapping("/monthly")
    public ResponseEntity<ApiResponse<ReportResponse>> monthly(Authentication auth) {
        Long ownerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Monthly report", reportService.getMonthlyReport(ownerId)));
    }

    @GetMapping("/custom")
    public ResponseEntity<ApiResponse<ReportResponse>> custom(
            Authentication auth,
            @RequestParam String from,
            @RequestParam String to) {
        Long ownerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(
                "Custom report", reportService.getCustomReport(ownerId, from, to)));
    }
}