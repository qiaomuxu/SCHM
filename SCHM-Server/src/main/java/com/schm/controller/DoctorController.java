package com.schm.controller;

import com.schm.dto.ApiResponse;
import com.schm.entity.Doctor;
import com.schm.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {
    @Autowired
    private DoctorService doctorService;

    @GetMapping
    public ApiResponse<List<Doctor>> getAllDoctors() {
        return ApiResponse.success(doctorService.getAllDoctors());
    }

    @GetMapping("/active")
    public ApiResponse<List<Doctor>> getActiveDoctors() {
        return ApiResponse.success(doctorService.getActiveDoctors());
    }

    @GetMapping("/department/{departmentId}")
    public ApiResponse<List<Doctor>> getDoctorsByDepartment(@PathVariable Long departmentId) {
        return ApiResponse.success(doctorService.getDoctorsByDepartment(departmentId));
    }

    @GetMapping("/{id}")
    public ApiResponse<Doctor> getDoctorById(@PathVariable Long id) {
        return ApiResponse.success(doctorService.getDoctorById(id));
    }

    @PostMapping
    public ApiResponse<Doctor> createDoctor(@RequestBody Doctor doctor) {
        return ApiResponse.success("创建成功", doctorService.createDoctor(doctor));
    }

    @PutMapping("/{id}")
    public ApiResponse<Doctor> updateDoctor(@PathVariable Long id, @RequestBody Doctor doctor) {
        return ApiResponse.success("更新成功", doctorService.updateDoctor(id, doctor));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteDoctor(@PathVariable Long id) {
        doctorService.deleteDoctor(id);
        return ApiResponse.success("删除成功", null);
    }

    @DeleteMapping("/batch")
    public ApiResponse<Void> batchDelete(@RequestBody List<Long> ids) {
        doctorService.batchDelete(ids);
        return ApiResponse.success("批量删除成功", null);
    }

    @PutMapping("/{id}/enable")
    public ApiResponse<Void> enableDoctor(@PathVariable Long id) {
        doctorService.enableDoctor(id);
        return ApiResponse.success("启用成功", null);
    }

    @PutMapping("/{id}/disable")
    public ApiResponse<Void> disableDoctor(@PathVariable Long id) {
        doctorService.disableDoctor(id);
        return ApiResponse.success("禁用成功", null);
    }
}
