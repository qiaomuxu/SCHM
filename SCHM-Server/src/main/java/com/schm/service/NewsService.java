package com.schm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.schm.dto.NewsDTO;
import com.schm.entity.News;
import com.schm.entity.NewsCollect;
import com.schm.enums.NewsCategory;
import com.schm.exception.BusinessException;
import com.schm.repository.NewsCollectRepository;
import com.schm.repository.NewsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class NewsService {
    @Autowired
    private NewsRepository newsRepository;
    @Autowired
    private NewsCollectRepository newsCollectRepository;

    public List<News> getAllActiveNews() {
        return newsRepository.findAllActive();
    }

    public List<News> getNewsByCategory(NewsCategory category) {
        return newsRepository.findByCategory(category);
    }

    public List<News> getTopNews(Integer limit) {
        return newsRepository.findTopActive(limit);
    }

    public News getNewsById(Long id) {
        News news = newsRepository.selectById(id);
        if (news == null) {
            throw new BusinessException("文章不存在");
        }
        return news;
    }

    public List<News> getAllNews() {
        return newsRepository.selectList(null);
    }

    public News createNews(NewsDTO newsDTO) {
        News news = new News();
        news.setTitle(newsDTO.getTitle());
        news.setCover(newsDTO.getCover());
        news.setCategory(newsDTO.getCategory());
        news.setContent(newsDTO.getContent());
        news.setStatus(1);
        news.setCreateTime(LocalDateTime.now());
        news.setUpdateTime(LocalDateTime.now());
        newsRepository.insert(news);
        return news;
    }

    public News updateNews(Long id, NewsDTO newsDTO) {
        News existing = getNewsById(id);
        existing.setTitle(newsDTO.getTitle());
        existing.setCover(newsDTO.getCover());
        existing.setCategory(newsDTO.getCategory());
        existing.setContent(newsDTO.getContent());
        existing.setUpdateTime(LocalDateTime.now());
        newsRepository.updateById(existing);
        return existing;
    }

    public void publishNews(Long id) {
        News news = getNewsById(id);
        news.setStatus(1);
        news.setUpdateTime(LocalDateTime.now());
        newsRepository.updateById(news);
    }

    public void unpublishNews(Long id) {
        News news = getNewsById(id);
        news.setStatus(0);
        news.setUpdateTime(LocalDateTime.now());
        newsRepository.updateById(news);
    }

    public void deleteNews(Long id) {
        newsRepository.deleteById(id);
    }

    public void batchDelete(List<Long> ids) {
        newsRepository.deleteBatchIds(ids);
    }

    @Transactional
    public void collectNews(Long userId, Long newsId) {
        Boolean exists = newsCollectRepository.existsByUserIdAndNewsId(userId, newsId);
        if (exists) {
            throw new BusinessException("已收藏过该文章");
        }

        NewsCollect collect = new NewsCollect();
        collect.setUserId(userId);
        collect.setNewsId(newsId);
        collect.setCreateTime(LocalDateTime.now());
        newsCollectRepository.insert(collect);
    }

    @Transactional
    public void uncollectNews(Long userId, Long newsId) {
        List<NewsCollect> collects = newsCollectRepository.findByUserId(userId);
        for (NewsCollect collect : collects) {
            if (collect.getNewsId().equals(newsId)) {
                newsCollectRepository.deleteById(collect.getId());
                break;
            }
        }
    }

    public List<NewsCollect> getCollectedNews(Long userId) {
        return newsCollectRepository.findByUserId(userId);
    }

    public List<News> searchNews(String keyword) {
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(News::getTitle, keyword).or().like(News::getContent, keyword);
        return newsRepository.selectList(wrapper);
    }
}
