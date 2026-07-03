package com.schm.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schm.entity.Doctor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface DoctorRepository extends BaseMapper<Doctor> {
    @Select("SELECT * FROM doctor WHERE department_id = #{departmentId} AND status = 1")
    List<Doctor> findByDepartmentId(Long departmentId);

    @Select("SELECT * FROM doctor WHERE status = 1")
    List<Doctor> findAllActive();
}
