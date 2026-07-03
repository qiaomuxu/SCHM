package com.schm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.schm.dto.FeedbackDTO;
import com.schm.entity.Feedback;
import com.schm.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FeedbackService {
    @Autowired
    private FeedbackRepository feedbackRepository;

    public Feedback createFeedback(Long userId, FeedbackDTO feedbackDTO) {
        Feedback feedback = new Feedback();
        feedback.setUserId(userId);
        feedback.setType(feedbackDTO.getType());
        feedback.setContent(feedbackDTO.getContent());
        feedback.setContact(feedbackDTO.getContact());
        feedback.setStatus(0);
        feedback.setCreateTime(LocalDateTime.now());
        feedback.setUpdateTime(LocalDateTime.now());
        feedbackRepository.insert(feedback);
        return feedback;
    }

    public List<Feedback> getAllFeedback() {
        return feedbackRepository.selectList(null);
    }

    public List<Feedback> getFeedbackByUserId(Long userId) {
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Feedback::getUserId, userId);
        return feedbackRepository.selectList(wrapper);
    }

    public void processFeedback(Long id) {
        Feedback feedback = feedbackRepository.selectById(id);
        if (feedback != null) {
            feedback.setStatus(1);
            feedback.setUpdateTime(LocalDateTime.now());
            feedbackRepository.updateById(feedback);
        }
    }
}
