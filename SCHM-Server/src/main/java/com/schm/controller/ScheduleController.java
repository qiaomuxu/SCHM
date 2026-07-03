package com.schm.controller;

import com.schm.config.JwtAuthenticationFilter.UserPrincipal;
import com.schm.dto.ApiResponse;
import com.schm.dto.ScheduleDTO;
import com.schm.entity.Schedule;
import com.schm.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/schedules")
public class ScheduleController {
    @Autowired
    private ScheduleService scheduleService;

    @GetMapping("/doctor/{doctorId}")
    public ApiResponse<List<Schedule>> getSchedulesByDoctorAndDate(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ApiResponse.success(scheduleService.getSchedulesByDoctorAndDate(doctorId, date));
    }

    @GetMapping("/doctor/{doctorId}/range")
    public ApiResponse<List<Schedule>> getSchedulesByDoctorAndDateRange(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ApiResponse.success(scheduleService.getSchedulesByDoctorAndDateRange(doctorId, startDate, endDate));
    }

    @GetMapping("/date/{date}")
    public ApiResponse<List<Schedule>> getSchedulesByDate(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ApiResponse.success(scheduleService.getSchedulesByDate(date));
    }

    @GetMapping("/all")
    public ApiResponse<List<Schedule>> getAllSchedules(
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ApiResponse.success(scheduleService.getAllSchedules(doctorId, date));
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> updateSchedule(@PathVariable Long id, @RequestBody ScheduleDTO scheduleDTO) {
        scheduleService.updateSchedule(id, scheduleDTO);
        return ApiResponse.success("更新成功", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteSchedule(@PathVariable Long id) {
        scheduleService.deleteSchedule(id);
        return ApiResponse.success("删除成功", null);
    }

    @DeleteMapping("/batch")
    public ApiResponse<Void> batchDelete(@RequestBody List<Long> ids) {
        scheduleService.batchDelete(ids);
        return ApiResponse.success("批量删除成功", null);
    }

    @PostMapping
    public ApiResponse<Schedule> createSchedule(@RequestBody ScheduleDTO scheduleDTO) {
        return ApiResponse.success("创建成功", scheduleService.createSchedule(scheduleDTO));
    }

    @PostMapping("/batch")
    public ApiResponse<Void> batchCreateSchedules(@RequestBody List<ScheduleDTO> scheduleDTOs) {
        scheduleService.batchCreateSchedules(scheduleDTOs);
        return ApiResponse.success("批量创建成功", null);
    }

    @DeleteMapping("/doctor/{doctorId}/date/{date}")
    public ApiResponse<Void> clearSchedule(@PathVariable Long doctorId, @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        scheduleService.clearSchedule(doctorId, date);
        return ApiResponse.success("清空成功", null);
    }
}
