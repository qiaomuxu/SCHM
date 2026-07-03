package com.schm.controller;

import com.schm.config.JwtAuthenticationFilter.UserPrincipal;
import com.schm.dto.*;
import com.schm.entity.User;
import com.schm.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody LoginDTO loginDTO) {
        Map<String, Object> result = authService.login(loginDTO);
        return ApiResponse.success(result);
    }

    @PostMapping("/wechat/login")
    public ApiResponse<Map<String, Object>> wechatLogin(@RequestBody WechatLoginDTO wechatLoginDTO) {
        Map<String, Object> result = authService.wechatLogin(wechatLoginDTO);
        return ApiResponse.success(result);
    }

    @PostMapping("/register")
    public ApiResponse<Void> register(@RequestBody RegisterDTO registerDTO) {
        authService.register(registerDTO);
        return ApiResponse.success("注册成功", null);
    }

    @GetMapping("/userinfo")
    public ApiResponse<User> getUserInfo(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        User user = authService.getUserInfo(userPrincipal.getId());
        return ApiResponse.success(user);
    }

    @PutMapping("/userinfo")
    public ApiResponse<Void> updateUserInfo(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                            @RequestBody User user) {
        user.setId(userPrincipal.getId());
        authService.updateUserInfo(user);
        return ApiResponse.success("更新成功", null);
    }

    @PutMapping("/password")
    public ApiResponse<Void> updatePassword(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                             @RequestBody PasswordDTO passwordDTO) {
        authService.updatePassword(userPrincipal.getId(), passwordDTO.getOldPassword(), passwordDTO.getNewPassword());
        return ApiResponse.success("密码修改成功", null);
    }
}
