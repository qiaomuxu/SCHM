package com.schm.controller;

import com.schm.config.JwtAuthenticationFilter.UserPrincipal;
import com.schm.dto.ApiResponse;
import com.schm.dto.MedicalRecordDTO;
import com.schm.entity.MedicalRecord;
import com.schm.service.MedicalRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/medical-records")
public class MedicalRecordController {
    @Autowired
    private MedicalRecordService medicalRecordService;

    @GetMapping("/student")
    public ApiResponse<List<MedicalRecord>> getStudentRecords(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        return ApiResponse.success(medicalRecordService.getRecordsByStudent(userPrincipal.getId()));
    }

    @GetMapping("/doctor")
    public ApiResponse<List<MedicalRecord>> getDoctorRecords(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        return ApiResponse.success(medicalRecordService.getRecordsByDoctor(userPrincipal.getId()));
    }

    @GetMapping("/appointment/{appointmentId}")
    public ApiResponse<MedicalRecord> getRecordByAppointment(@PathVariable Long appointmentId) {
        return ApiResponse.success(medicalRecordService.getRecordByAppointment(appointmentId));
    }

    @GetMapping("/{id}")
    public ApiResponse<MedicalRecord> getRecordById(@PathVariable Long id) {
        return ApiResponse.success(medicalRecordService.getRecordById(id));
    }

    @PostMapping
    public ApiResponse<MedicalRecord> createRecord(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestBody MedicalRecordDTO medicalRecordDTO) {
        return ApiResponse.success("病历创建成功", medicalRecordService.createRecord(medicalRecordDTO, userPrincipal.getId()));
    }
}
