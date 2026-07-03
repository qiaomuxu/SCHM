package com.schm.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schm.entity.MedicalRecord;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface MedicalRecordRepository extends BaseMapper<MedicalRecord> {
    @Select("SELECT * FROM medical_record WHERE student_id = #{studentId} ORDER BY create_time DESC")
    List<MedicalRecord> findByStudentId(Long studentId);

    @Select("SELECT * FROM medical_record WHERE doctor_id = #{doctorId} ORDER BY create_time DESC")
    List<MedicalRecord> findByDoctorId(Long doctorId);

    @Select("SELECT * FROM medical_record WHERE appointment_id = #{appointmentId}")
    MedicalRecord findByAppointmentId(Long appointmentId);

    @Delete("DELETE FROM medical_record WHERE doctor_id = #{doctorId}")
    int deleteByDoctorId(Long doctorId);
}
