package com.schm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.schm.entity.User;
import com.schm.enums.UserType;
import com.schm.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    public List<User> getAllUsers() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUserType, UserType.STUDENT);
        wrapper.orderByDesc(User::getCreateTime);
        return userRepository.selectList(wrapper);
    }

    public void updateUserStatus(Long id, Integer status) {
        User user = userRepository.selectById(id);
        if (user != null) {
            user.setStatus(status);
            userRepository.updateById(user);
        }
    }
}