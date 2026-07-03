package com.schm.controller;

import com.schm.dto.ApiResponse;
import com.schm.entity.User;
import com.schm.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping("/all")
    public ApiResponse<List<User>> getAllUsers() {
        return ApiResponse.success(userService.getAllUsers());
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Void> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> statusMap) {
        userService.updateUserStatus(id, statusMap.get("status"));
        return ApiResponse.success("更新成功", null);
    }
}