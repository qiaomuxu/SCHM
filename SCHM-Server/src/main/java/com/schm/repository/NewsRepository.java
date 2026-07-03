package com.schm.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schm.entity.News;
import com.schm.enums.NewsCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface NewsRepository extends BaseMapper<News> {
    @Select("SELECT * FROM news WHERE status = 1 ORDER BY create_time DESC")
    List<News> findAllActive();

    @Select("SELECT * FROM news WHERE category = #{category} AND status = 1 ORDER BY create_time DESC")
    List<News> findByCategory(NewsCategory category);

    @Select("SELECT * FROM news WHERE status = 1 ORDER BY create_time DESC LIMIT #{limit}")
    List<News> findTopActive(Integer limit);
}
