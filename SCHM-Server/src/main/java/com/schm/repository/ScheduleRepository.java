package com.schm.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schm.entity.Schedule;
import com.schm.enums.TimeSlot;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Update;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ScheduleRepository extends BaseMapper<Schedule> {
    @Select("SELECT * FROM schedule WHERE doctor_id = #{doctorId} AND date = #{date} AND time_slot = #{timeSlot}")
    Schedule findByDoctorIdAndDateAndTimeSlot(Long doctorId, LocalDate date, TimeSlot timeSlot);

    @Select("SELECT * FROM schedule WHERE doctor_id = #{doctorId} AND date = #{date}")
    List<Schedule> findByDoctorIdAndDate(Long doctorId, LocalDate date);

    @Select("SELECT * FROM schedule WHERE date = #{date}")
    List<Schedule> findByDate(LocalDate date);

    @Update("UPDATE schedule SET used_slots = used_slots + 1 WHERE id = #{id} AND used_slots < total_slots")
    int incrementUsedSlots(Long id);

    @Select("SELECT * FROM schedule WHERE doctor_id = #{doctorId} AND date BETWEEN #{startDate} AND #{endDate}")
    List<Schedule> findByDoctorIdAndDateBetween(Long doctorId, LocalDate startDate, LocalDate endDate);

    @Delete("DELETE FROM schedule WHERE doctor_id = #{doctorId}")
    int deleteByDoctorId(Long doctorId);
}
