package com.schm.controller;

import com.schm.config.JwtAuthenticationFilter.UserPrincipal;
import com.schm.dto.ApiResponse;
import com.schm.dto.NewsDTO;
import com.schm.entity.News;
import com.schm.entity.NewsCollect;
import com.schm.enums.NewsCategory;
import com.schm.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/news")
public class NewsController {
    @Autowired
    private NewsService newsService;

    @GetMapping
    public ApiResponse<List<News>> getAllActiveNews() {
        return ApiResponse.success(newsService.getAllActiveNews());
    }

    @GetMapping("/category/{category}")
    public ApiResponse<List<News>> getNewsByCategory(@PathVariable NewsCategory category) {
        return ApiResponse.success(newsService.getNewsByCategory(category));
    }

    @GetMapping("/top/{limit}")
    public ApiResponse<List<News>> getTopNews(@PathVariable Integer limit) {
        return ApiResponse.success(newsService.getTopNews(limit));
    }

    @GetMapping("/{id}")
    public ApiResponse<News> getNewsById(@PathVariable Long id) {
        return ApiResponse.success(newsService.getNewsById(id));
    }

    @GetMapping("/admin/all")
    public ApiResponse<List<News>> getAllNews() {
        return ApiResponse.success(newsService.getAllNews());
    }

    @PostMapping
    public ApiResponse<News> createNews(@RequestBody NewsDTO newsDTO) {
        return ApiResponse.success("创建成功", newsService.createNews(newsDTO));
    }

    @PutMapping("/{id}")
    public ApiResponse<News> updateNews(@PathVariable Long id, @RequestBody NewsDTO newsDTO) {
        return ApiResponse.success("更新成功", newsService.updateNews(id, newsDTO));
    }

    @PutMapping("/{id}/publish")
    public ApiResponse<Void> publishNews(@PathVariable Long id) {
        newsService.publishNews(id);
        return ApiResponse.success("发布成功", null);
    }

    @PutMapping("/{id}/unpublish")
    public ApiResponse<Void> unpublishNews(@PathVariable Long id) {
        newsService.unpublishNews(id);
        return ApiResponse.success("下架成功", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteNews(@PathVariable Long id) {
        newsService.deleteNews(id);
        return ApiResponse.success("删除成功", null);
    }

    @DeleteMapping("/batch")
    public ApiResponse<Void> batchDelete(@RequestBody List<Long> ids) {
        newsService.batchDelete(ids);
        return ApiResponse.success("批量删除成功", null);
    }

    @GetMapping("/search")
    public ApiResponse<List<News>> searchNews(@RequestParam String keyword) {
        return ApiResponse.success(newsService.searchNews(keyword));
    }

    @PostMapping("/{id}/collect")
    public ApiResponse<Void> collectNews(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id) {
        newsService.collectNews(userPrincipal.getId(), id);
        return ApiResponse.success("收藏成功", null);
    }

    @DeleteMapping("/{id}/collect")
    public ApiResponse<Void> uncollectNews(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id) {
        newsService.uncollectNews(userPrincipal.getId(), id);
        return ApiResponse.success("取消收藏成功", null);
    }

    @GetMapping("/collect")
    public ApiResponse<List<NewsCollect>> getCollectedNews(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        return ApiResponse.success(newsService.getCollectedNews(userPrincipal.getId()));
    }
}
