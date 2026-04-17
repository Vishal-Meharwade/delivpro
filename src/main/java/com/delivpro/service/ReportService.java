// service/ReportService.java
package com.delivpro.service;

import com.delivpro.dto.response.ReportResponse;

public interface ReportService {
    ReportResponse getDailyReport(Long ownerId);
    ReportResponse getWeeklyReport(Long ownerId);
    ReportResponse getMonthlyReport(Long ownerId);
    ReportResponse getCustomReport(Long ownerId, String from, String to);
}