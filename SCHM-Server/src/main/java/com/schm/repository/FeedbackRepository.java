package com.schm.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schm.entity.Feedback;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface FeedbackRepository extends BaseMapper<Feedback> {
    @Select("SELECT COUNT(*) FROM feedback WHERE status = #{status}")
    Long countByStatus(Integer status);
}