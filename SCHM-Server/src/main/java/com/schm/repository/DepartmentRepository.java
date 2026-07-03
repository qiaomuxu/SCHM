package com.schm.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schm.entity.Department;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface DepartmentRepository extends BaseMapper<Department> {
    @Select("SELECT COUNT(*) FROM doctor WHERE status = 1")
    Long countDoctors();
}