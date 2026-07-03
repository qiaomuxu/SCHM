package com.schm.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schm.entity.NewsCollect;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface NewsCollectRepository extends BaseMapper<NewsCollect> {
    @Select("SELECT * FROM news_collect WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<NewsCollect> findByUserId(Long userId);

    @Select("SELECT COUNT(*) > 0 FROM news_collect WHERE user_id = #{userId} AND news_id = #{newsId}")
    Boolean existsByUserIdAndNewsId(Long userId, Long newsId);
}
