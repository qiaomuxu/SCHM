package com.schm.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schm.entity.Appointment;
import com.schm.enums.AppointmentStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Delete;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface AppointmentRepository extends BaseMapper<Appointment> {
    @Select("SELECT * FROM appointment WHERE student_id = #{studentId} ORDER BY create_time DESC")
    List<Appointment> findByStudentId(Long studentId);

    @Select("SELECT * FROM appointment WHERE doctor_id = #{doctorId} ORDER BY create_time DESC")
    List<Appointment> findByDoctorId(Long doctorId);

    @Select("SELECT * FROM appointment WHERE status = #{status} ORDER BY create_time DESC")
    List<Appointment> findByStatus(AppointmentStatus status);

    @Select("SELECT * FROM appointment WHERE department_id = #{departmentId} ORDER BY create_time DESC")
    List<Appointment> findByDepartmentId(Long departmentId);

    @Select("SELECT * FROM appointment WHERE appointment_date = #{date} ORDER BY create_time DESC")
    List<Appointment> findByDate(LocalDate date);

    @Delete("DELETE FROM appointment WHERE doctor_id = #{doctorId}")
    int deleteByDoctorId(Long doctorId);

    @Delete("DELETE a FROM appointment a INNER JOIN schedule s ON a.schedule_id = s.id WHERE s.doctor_id = #{doctorId}")
    int deleteByDoctorSchedule(Long doctorId);

    @Delete("DELETE FROM appointment WHERE department_id = #{departmentId}")
    int deleteByDepartmentId(Long departmentId);

    @Select("SELECT COUNT(*) FROM appointment WHERE appointment_date = #{date}")
    Long countByDate(LocalDate date);

    @Select("SELECT d.name, IFNULL(a.cnt, 0) as cnt FROM department d LEFT JOIN (SELECT department_id, COUNT(*) as cnt FROM appointment GROUP BY department_id) a ON d.id = a.department_id WHERE d.status = 1")
    List<Map<String, Object>> countByDepartmentWithJoin();

    @Select("SELECT COUNT(*) FROM appointment WHERE status = #{status} AND appointment_date = #{date}")
    Long countByStatusAndDate(AppointmentStatus status, LocalDate date);

    @Update("UPDATE appointment SET status = #{status} WHERE id = #{id}")
    int updateStatus(Long id, AppointmentStatus status);
}
