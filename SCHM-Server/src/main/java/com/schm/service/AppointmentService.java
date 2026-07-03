package com.schm.service;

import com.schm.dto.AppointmentDTO;
import com.schm.entity.Appointment;
import com.schm.entity.Doctor;
import com.schm.entity.Department;
import com.schm.entity.Schedule;
import com.schm.enums.AppointmentStatus;
import com.schm.exception.BusinessException;
import com.schm.repository.AppointmentRepository;
import com.schm.repository.DoctorRepository;
import com.schm.repository.DepartmentRepository;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {
    @Autowired
    private AppointmentRepository appointmentRepository;
    @Autowired
    private ScheduleService scheduleService;
    @Autowired
    private DoctorService doctorService;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private DepartmentRepository departmentRepository;

    private void populateNames(Appointment appointment) {
        if (appointment.getDoctorName() == null && appointment.getDoctorId() != null) {
            Doctor doctor = doctorRepository.selectById(appointment.getDoctorId());
            if (doctor != null) {
                appointment.setDoctorName(doctor.getName());
            }
        }
        if (appointment.getDepartmentName() == null && appointment.getDepartmentId() != null) {
            Department department = departmentRepository.selectById(appointment.getDepartmentId());
            if (department != null) {
                appointment.setDepartmentName(department.getName());
            }
        }
    }

    private void populateNames(List<Appointment> appointments) {
        for (Appointment a : appointments) {
            populateNames(a);
        }
    }

    public List<Appointment> getAppointmentsByStudent(Long studentId) {
        List<Appointment> list = appointmentRepository.findByStudentId(studentId);
        populateNames(list);
        return list;
    }

    public List<Appointment> getAppointmentsByDoctor(Long doctorId) {
        List<Appointment> list = appointmentRepository.findByDoctorId(doctorId);
        populateNames(list);
        return list;
    }

    public List<Appointment> getAppointmentsByStatus(AppointmentStatus status) {
        List<Appointment> list = appointmentRepository.findByStatus(status);
        populateNames(list);
        return list;
    }

    public List<Appointment> getAppointmentsByDepartment(Long departmentId) {
        List<Appointment> list = appointmentRepository.findByDepartmentId(departmentId);
        populateNames(list);
        return list;
    }

    public List<Appointment> getAppointmentsByDate(LocalDate date) {
        List<Appointment> list = appointmentRepository.findByDate(date);
        populateNames(list);
        return list;
    }

    public List<Appointment> getAllAppointments() {
        List<Appointment> list = appointmentRepository.selectList(null);
        populateNames(list);
        return list;
    }

    public List<Appointment> getAllAppointments(AppointmentStatus status, LocalDate date) {
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Appointment::getStatus, status);
        }
        if (date != null) {
            wrapper.eq(Appointment::getAppointmentDate, date);
        }
        wrapper.orderByDesc(Appointment::getAppointmentDate);
        List<Appointment> list = appointmentRepository.selectList(wrapper);
        populateNames(list);
        return list;
    }

    public List<Appointment> getRecentAppointments() {
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Appointment::getCreateTime);
        wrapper.last("LIMIT 10");
        List<Appointment> list = appointmentRepository.selectList(wrapper);
        populateNames(list);
        return list;
    }

    @Transactional
    public Appointment createAppointment(Long studentId, AppointmentDTO appointmentDTO) {
        Schedule schedule = scheduleService.getScheduleById(appointmentDTO.getScheduleId());

        if (!scheduleService.hasAvailableSlots(schedule.getId())) {
            throw new BusinessException("该时段已满号");
        }

        Doctor doctor = doctorService.getDoctorById(appointmentDTO.getDoctorId());

        Appointment appointment = new Appointment();
        appointment.setStudentId(studentId);
        appointment.setDoctorId(appointmentDTO.getDoctorId());
        appointment.setScheduleId(schedule.getId());
        appointment.setDepartmentId(doctor.getDepartmentId());
        appointment.setAppointmentDate(appointmentDTO.getAppointmentDate());
        appointment.setTimeSlot(appointmentDTO.getTimeSlot());
        appointment.setSymptoms(appointmentDTO.getSymptoms());
        appointment.setStatus(AppointmentStatus.PENDING);
        appointment.setCreateTime(LocalDateTime.now());
        appointment.setUpdateTime(LocalDateTime.now());

        appointmentRepository.insert(appointment);
        scheduleService.incrementUsedSlots(schedule.getId());

        return appointment;
    }

    @Transactional
    public Appointment confirmAppointment(Long appointmentId) {
        Appointment appointment = getAppointmentById(appointmentId);
        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new BusinessException("只能确认待确认状态的预约");
        }
        appointment.setStatus(AppointmentStatus.CONFIRMED);
        appointment.setUpdateTime(LocalDateTime.now());
        appointmentRepository.updateById(appointment);
        return appointment;
    }

    @Transactional
    public Appointment rejectAppointment(Long appointmentId) {
        Appointment appointment = getAppointmentById(appointmentId);
        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new BusinessException("只能拒绝待确认状态的预约");
        }
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setUpdateTime(LocalDateTime.now());
        appointmentRepository.updateById(appointment);
        return appointment;
    }

    @Transactional
    public Appointment markAsTreated(Long appointmentId) {
        Appointment appointment = getAppointmentById(appointmentId);
        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new BusinessException("只能标记已确认状态的预约");
        }
        appointment.setStatus(AppointmentStatus.TREATED);
        appointment.setUpdateTime(LocalDateTime.now());
        appointmentRepository.updateById(appointment);
        return appointment;
    }

    @Transactional
    public Appointment cancelAppointment(Long appointmentId) {
        Appointment appointment = getAppointmentById(appointmentId);
        if (appointment.getStatus() == AppointmentStatus.TREATED) {
            throw new BusinessException("已就诊的预约无法取消");
        }
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setUpdateTime(LocalDateTime.now());
        appointmentRepository.updateById(appointment);
        return appointment;
    }

    public Appointment getAppointmentById(Long id) {
        Appointment appointment = appointmentRepository.selectById(id);
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }
        populateNames(appointment);
        return appointment;
    }

    public Long countTodayAppointments() {
        return appointmentRepository.countByDate(LocalDate.now());
    }

    public Long countTodayPendingAppointments() {
        return appointmentRepository.countByStatusAndDate(AppointmentStatus.PENDING, LocalDate.now());
    }
}
