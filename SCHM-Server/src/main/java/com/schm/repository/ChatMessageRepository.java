package com.schm.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schm.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface ChatMessageRepository extends BaseMapper<ChatMessage> {
    @Select("SELECT * FROM chat_message WHERE user_id = #{userId} ORDER BY create_time ASC")
    List<ChatMessage> findByUserId(Long userId);
}
