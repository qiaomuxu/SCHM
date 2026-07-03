package com.schm.service;

import com.schm.entity.Doctor;
import com.schm.exception.BusinessException;
import com.schm.repository.DoctorRepository;
import com.schm.repository.ScheduleRepository;
import com.schm.repository.AppointmentRepository;
import com.schm.repository.MedicalRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DoctorService {
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private ScheduleRepository scheduleRepository;
    @Autowired
    private AppointmentRepository appointmentRepository;
    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    public List<Doctor> getAllDoctors() {
        return doctorRepository.selectList(null);
    }

    public List<Doctor> getDoctorsByDepartment(Long departmentId) {
        return doctorRepository.findByDepartmentId(departmentId);
    }

    public List<Doctor> getActiveDoctors() {
        return doctorRepository.findAllActive();
    }

    public Doctor getDoctorById(Long id) {
        Doctor doctor = doctorRepository.selectById(id);
        if (doctor == null) {
            throw new BusinessException("医生不存在");
        }
        return doctor;
    }

    public Doctor createDoctor(Doctor doctor) {
        doctor.setCreateTime(LocalDateTime.now());
        doctor.setUpdateTime(LocalDateTime.now());
        doctor.setStatus(1);
        doctorRepository.insert(doctor);
        return doctor;
    }

    public Doctor updateDoctor(Long id, Doctor doctor) {
        Doctor existing = getDoctorById(id);
        existing.setName(doctor.getName());
        existing.setTitle(doctor.getTitle());
        existing.setDepartmentId(doctor.getDepartmentId());
        existing.setExpertise(doctor.getExpertise());
        existing.setAvatar(doctor.getAvatar());
        existing.setStatus(doctor.getStatus());
        existing.setUpdateTime(LocalDateTime.now());
        doctorRepository.updateById(existing);
        return existing;
    }

    @Transactional
    public void deleteDoctor(Long id) {
        medicalRecordRepository.deleteByDoctorId(id);
        // 先通过排班ID删除预约（避免 schedule_id 外键冲突）
        appointmentRepository.deleteByDoctorSchedule(id);
        scheduleRepository.deleteByDoctorId(id);
        doctorRepository.deleteById(id);
    }

    @Transactional
    public void batchDelete(List<Long> ids) {
        for (Long id : ids) {
            deleteDoctor(id);
        }
    }

    public void enableDoctor(Long id) {
        Doctor doctor = getDoctorById(id);
        doctor.setStatus(1);
        doctor.setUpdateTime(LocalDateTime.now());
        doctorRepository.updateById(doctor);
    }

    public void disableDoctor(Long id) {
        Doctor doctor = getDoctorById(id);
        doctor.setStatus(0);
        doctor.setUpdateTime(LocalDateTime.now());
        doctorRepository.updateById(doctor);
    }
}
