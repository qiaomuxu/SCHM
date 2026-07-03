package com.schm.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.schm.config.WechatConfig;
import com.schm.dto.LoginDTO;
import com.schm.dto.RegisterDTO;
import com.schm.dto.WechatLoginDTO;
import com.schm.entity.User;
import com.schm.enums.UserType;
import com.schm.exception.BusinessException;
import com.schm.repository.UserRepository;
import com.schm.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private WechatConfig wechatConfig;

    private static final String WECHAT_API_URL = "https://api.weixin.qq.com/sns/jscode2session";

    public Map<String, Object> login(LoginDTO loginDTO) {
        User user = null;

        if (loginDTO.getUserType() != null && !loginDTO.getUserType().isEmpty()) {
            UserType userType = UserType.valueOf(loginDTO.getUserType().toUpperCase());

            if (loginDTO.getUsername() != null && !loginDTO.getUsername().isEmpty()) {
                user = userRepository.findByUsernameAndUserType(loginDTO.getUsername(), userType);
            } else if (loginDTO.getPhone() != null && !loginDTO.getPhone().isEmpty()) {
                user = userRepository.findByPhoneAndUserType(loginDTO.getPhone(), userType);
            }
        } else {
            user = userRepository.findByUsername(loginDTO.getUsername());
        }

        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用");
        }

        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException("密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getUserType().name());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("userType", user.getUserType().name());

        return result;
    }

    public Map<String, Object> wechatLogin(WechatLoginDTO wechatLoginDTO) {
        String openid = getWechatOpenid(wechatLoginDTO.getCode());

        User user = userRepository.findByOpenid(openid);

        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setUsername("wx_" + openid.substring(0, 8));
            user.setPassword(passwordEncoder.encode("wechat_login_2024"));
            user.setRealName(wechatLoginDTO.getNickname() != null ? wechatLoginDTO.getNickname() : "微信用户");
            user.setAvatar(wechatLoginDTO.getAvatarUrl());
            user.setGender(wechatLoginDTO.getGender());
            user.setUserType(UserType.STUDENT);
            user.setStatus(1);
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            userRepository.insert(user);
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getUserType().name());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", Map.of(
                "userId", user.getId(),
                "username", user.getUsername(),
                "realName", user.getRealName(),
                "avatar", user.getAvatar() != null ? user.getAvatar() : "",
                "userType", user.getUserType().name(),
                "phone", user.getPhone() != null ? user.getPhone() : "",
                "studentNo", user.getStudentNo() != null ? user.getStudentNo() : "",
                "gender", user.getGender() != null ? user.getGender() : 1
        ));

        return result;
    }

    private String getWechatOpenid(String code) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            // 设置超时时间，避免微信API不可用时一直挂起
            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(5000);
            factory.setReadTimeout(5000);
            restTemplate.setRequestFactory(factory);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String url = String.format("%s?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                    WECHAT_API_URL, wechatConfig.getAppid(), wechatConfig.getSecret(), code);

            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), String.class);

            String body = response.getBody();
            if (body != null && body.contains("openid")) {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                Map<String, Object> json = mapper.readValue(body, Map.class);
                if (json.containsKey("openid")) {
                    return (String) json.get("openid");
                }
                if (json.containsKey("errmsg")) {
                    throw new BusinessException("微信登录失败：" + json.get("errmsg"));
                }
            }

            throw new BusinessException("微信登录失败：无法获取用户标识");
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("微信登录失败：" + e.getMessage());
        }
    }

    public User register(RegisterDTO registerDTO) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("phone", registerDTO.getPhone()).eq("user_type", UserType.STUDENT.name());
        Long count = userRepository.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("手机号已被注册");
        }

        User user = new User();
        user.setUsername(registerDTO.getPhone());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setRealName(registerDTO.getUsername());
        user.setPhone(registerDTO.getPhone());
        user.setStudentNo(registerDTO.getStudentNo());
        user.setGender(registerDTO.getGender());
        user.setUserType(UserType.STUDENT);
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        userRepository.insert(user);
        return user;
    }

    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepository.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        userRepository.updateById(user);
    }

    public User getUserInfo(Long userId) {
        User user = userRepository.selectById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    public void updateUserInfo(User updateUser) {
        User user = userRepository.selectById(updateUser.getId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (updateUser.getRealName() != null) {
            user.setRealName(updateUser.getRealName());
        }
        if (updateUser.getPhone() != null) {
            user.setPhone(updateUser.getPhone());
        }
        if (updateUser.getStudentNo() != null) {
            user.setStudentNo(updateUser.getStudentNo());
        }
        if (updateUser.getGender() != null) {
            user.setGender(updateUser.getGender());
        }
        if (updateUser.getAvatar() != null) {
            user.setAvatar(updateUser.getAvatar());
        }
        if (updateUser.getHeight() != null) {
            user.setHeight(updateUser.getHeight());
        }
        if (updateUser.getWeight() != null) {
            user.setWeight(updateUser.getWeight());
        }

        user.setUpdateTime(LocalDateTime.now());
        userRepository.updateById(user);
    }
}
