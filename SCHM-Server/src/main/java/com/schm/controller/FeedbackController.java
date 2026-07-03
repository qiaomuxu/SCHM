package com.schm.controller;

import com.schm.config.JwtAuthenticationFilter.UserPrincipal;
import com.schm.dto.ApiResponse;
import com.schm.dto.FeedbackDTO;
import com.schm.entity.Feedback;
import com.schm.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {
    @Autowired
    private FeedbackService feedbackService;

    @PostMapping
    public ApiResponse<Feedback> createFeedback(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestBody FeedbackDTO feedbackDTO) {
        return ApiResponse.success("反馈成功", feedbackService.createFeedback(userPrincipal.getId(), feedbackDTO));
    }

    @GetMapping("/admin/all")
    public ApiResponse<List<Feedback>> getAllFeedback() {
        return ApiResponse.success(feedbackService.getAllFeedback());
    }

    @GetMapping("/my")
    public ApiResponse<List<Feedback>> getMyFeedback(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        return ApiResponse.success(feedbackService.getFeedbackByUserId(userPrincipal.getId()));
    }

    @PutMapping("/{id}/process")
    public ApiResponse<Void> processFeedback(@PathVariable Long id) {
        feedbackService.processFeedback(id);
        return ApiResponse.success("处理成功", null);
    }
}
