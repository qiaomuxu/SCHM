package com.schm.controller;

import com.schm.dto.ApiResponse;
import com.schm.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {
    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> getDashboardStatistics() {
        return ApiResponse.success(statisticsService.getDashboardStatistics());
    }

    @GetMapping("/admin")
    public ApiResponse<Map<String, Object>> getAdminStatistics() {
        return ApiResponse.success(statisticsService.getAdminStatistics());
    }

    @GetMapping("/department")
    public ApiResponse<Map<String, Long>> getDepartmentAppointmentStats() {
        return ApiResponse.success(statisticsService.getDepartmentAppointmentStats());
    }

    @GetMapping("/trend")
    public ApiResponse<List<Map<String, Object>>> getAppointmentTrend(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ApiResponse.success(statisticsService.getAppointmentTrend(startDate, endDate));
    }

    @GetMapping("/weekly")
    public ApiResponse<Map<String, Object>> getWeeklyStatistics() {
        return ApiResponse.success(statisticsService.getWeeklyStatistics());
    }
}
