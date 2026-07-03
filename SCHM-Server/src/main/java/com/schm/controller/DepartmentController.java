package com.schm.controller;

import com.schm.dto.ApiResponse;
import com.schm.entity.Department;
import com.schm.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {
    @Autowired
    private DepartmentService departmentService;

    @GetMapping
    public ApiResponse<List<Department>> getAllDepartments() {
        return ApiResponse.success(departmentService.getAllDepartments());
    }

    @GetMapping("/{id}")
    public ApiResponse<Department> getDepartment(@PathVariable Long id) {
        return ApiResponse.success(departmentService.getDepartmentById(id));
    }

    @PostMapping
    public ApiResponse<Department> createDepartment(@RequestBody Department department) {
        return ApiResponse.success("添加成功", departmentService.createDepartment(department));
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> updateDepartment(@PathVariable Long id, @RequestBody Department department) {
        departmentService.updateDepartment(id, department);
        return ApiResponse.success("更新成功", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteDepartment(@PathVariable Long id) {
        departmentService.deleteDepartment(id);
        return ApiResponse.success("删除成功", null);
    }

    @DeleteMapping("/batch")
    public ApiResponse<Void> batchDelete(@RequestBody List<Long> ids) {
        departmentService.batchDelete(ids);
        return ApiResponse.success("批量删除成功", null);
    }
}