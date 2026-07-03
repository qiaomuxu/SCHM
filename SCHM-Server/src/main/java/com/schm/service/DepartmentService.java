package com.schm.service;

import com.schm.entity.Department;
import com.schm.entity.Doctor;
import com.schm.exception.BusinessException;
import com.schm.repository.DepartmentRepository;
import com.schm.repository.DoctorRepository;
import com.schm.repository.ScheduleRepository;
import com.schm.repository.AppointmentRepository;
import com.schm.repository.MedicalRecordRepository;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DepartmentService {
    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private ScheduleRepository scheduleRepository;
    @Autowired
    private AppointmentRepository appointmentRepository;
    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    public List<Department> getAllDepartments() {
        return departmentRepository.selectList(null);
    }

    public Department getDepartmentById(Long id) {
        Department department = departmentRepository.selectById(id);
        if (department == null) {
            throw new BusinessException("科室不存在");
        }
        return department;
    }

    public Department createDepartment(Department department) {
        department.setCreateTime(LocalDateTime.now());
        department.setUpdateTime(LocalDateTime.now());
        department.setStatus(1);
        departmentRepository.insert(department);
        return department;
    }

    public Department updateDepartment(Long id, Department department) {
        Department existing = getDepartmentById(id);
        existing.setName(department.getName());
        existing.setDescription(department.getDescription());
        existing.setStatus(department.getStatus());
        existing.setUpdateTime(LocalDateTime.now());
        departmentRepository.updateById(existing);
        return existing;
    }

    private List<Long> getDoctorIdsByDepartment(Long departmentId) {
        LambdaQueryWrapper<Doctor> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Doctor::getDepartmentId, departmentId);
        return doctorRepository.selectList(wrapper).stream().map(Doctor::getId).toList();
    }

    @Transactional
    public void deleteDepartment(Long id) {
        List<Long> doctorIds = getDoctorIdsByDepartment(id);
        if (!doctorIds.isEmpty()) {
            for (Long docId : doctorIds) {
                medicalRecordRepository.deleteByDoctorId(docId);
            }
            appointmentRepository.deleteByDepartmentId(id);
            for (Long docId : doctorIds) {
                scheduleRepository.deleteByDoctorId(docId);
            }
            doctorRepository.delete(new LambdaQueryWrapper<Doctor>().eq(Doctor::getDepartmentId, id));
        }
        departmentRepository.deleteById(id);
    }

    @Transactional
    public void batchDelete(List<Long> ids) {
        for (Long id : ids) {
            deleteDepartment(id);
        }
    }
}
