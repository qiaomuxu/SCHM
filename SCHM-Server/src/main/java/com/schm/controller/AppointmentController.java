package com.schm.controller;

import com.schm.config.JwtAuthenticationFilter.UserPrincipal;
import com.schm.dto.ApiResponse;
import com.schm.dto.AppointmentDTO;
import com.schm.dto.MedicalRecordDTO;
import com.schm.entity.Appointment;
import com.schm.enums.AppointmentStatus;
import com.schm.service.AppointmentService;
import com.schm.service.MedicalRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    @Autowired
    private AppointmentService appointmentService;
    @Autowired
    private MedicalRecordService medicalRecordService;

    @GetMapping("/student")
    public ApiResponse<List<Appointment>> getStudentAppointments(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        return ApiResponse.success(appointmentService.getAppointmentsByStudent(userPrincipal.getId()));
    }

    @GetMapping("/doctor")
    public ApiResponse<List<Appointment>> getDoctorAppointments(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        return ApiResponse.success(appointmentService.getAppointmentsByDoctor(userPrincipal.getId()));
    }

    @GetMapping("/status/{status}")
    public ApiResponse<List<Appointment>> getAppointmentsByStatus(@PathVariable AppointmentStatus status) {
        return ApiResponse.success(appointmentService.getAppointmentsByStatus(status));
    }

    @GetMapping("/department/{departmentId}")
    public ApiResponse<List<Appointment>> getAppointmentsByDepartment(@PathVariable Long departmentId) {
        return ApiResponse.success(appointmentService.getAppointmentsByDepartment(departmentId));
    }

    @GetMapping("/date/{date}")
    public ApiResponse<List<Appointment>> getAppointmentsByDate(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ApiResponse.success(appointmentService.getAppointmentsByDate(date));
    }

    @GetMapping
    public ApiResponse<List<Appointment>> getAllAppointments(
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ApiResponse.success(appointmentService.getAllAppointments(status, date));
    }

    @GetMapping("/recent")
    public ApiResponse<List<Appointment>> getRecentAppointments() {
        return ApiResponse.success(appointmentService.getRecentAppointments());
    }

    @GetMapping("/{id}")
    public ApiResponse<Appointment> getAppointmentById(@PathVariable Long id) {
        return ApiResponse.success(appointmentService.getAppointmentById(id));
    }

    @PostMapping
    public ApiResponse<Appointment> createAppointment(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestBody AppointmentDTO appointmentDTO) {
        return ApiResponse.success("预约成功", appointmentService.createAppointment(userPrincipal.getId(), appointmentDTO));
    }

    @PutMapping("/{id}/confirm")
    public ApiResponse<Appointment> confirmAppointment(@PathVariable Long id) {
        return ApiResponse.success("确认成功", appointmentService.confirmAppointment(id));
    }

    @PutMapping("/{id}/reject")
    public ApiResponse<Appointment> rejectAppointment(@PathVariable Long id) {
        return ApiResponse.success("拒绝成功", appointmentService.rejectAppointment(id));
    }

    @PutMapping("/{id}/treat")
    public ApiResponse<Appointment> treatAppointment(@PathVariable Long id) {
        return ApiResponse.success("标记成功", appointmentService.markAsTreated(id));
    }

    @PutMapping("/{id}/cancel")
    public ApiResponse<Appointment> cancelAppointment(@PathVariable Long id) {
        return ApiResponse.success("取消成功", appointmentService.cancelAppointment(id));
    }

    @PostMapping("/{id}/record")
    public ApiResponse<com.schm.entity.MedicalRecord> createRecordByAdmin(
            @PathVariable Long id,
            @RequestBody MedicalRecordDTO medicalRecordDTO) {
        medicalRecordDTO.setAppointmentId(id);
        return ApiResponse.success("病历创建成功", medicalRecordService.createRecord(medicalRecordDTO, null));
    }
}
