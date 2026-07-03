package com.schm.service;

import com.schm.dto.ScheduleDTO;
import com.schm.entity.Schedule;
import com.schm.enums.TimeSlot;
import com.schm.exception.BusinessException;
import com.schm.repository.ScheduleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ScheduleService {
    @Autowired
    private ScheduleRepository scheduleRepository;

    public List<Schedule> getSchedulesByDoctorAndDate(Long doctorId, LocalDate date) {
        return scheduleRepository.findByDoctorIdAndDate(doctorId, date);
    }

    public List<Schedule> getSchedulesByDoctorAndDateRange(Long doctorId, LocalDate startDate, LocalDate endDate) {
        return scheduleRepository.findByDoctorIdAndDateBetween(doctorId, startDate, endDate);
    }

    public List<Schedule> getSchedulesByDate(LocalDate date) {
        return scheduleRepository.findByDate(date);
    }

    public List<Schedule> getAllSchedules(Long doctorId, LocalDate date) {
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Schedule> wrapper =
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        if (doctorId != null) {
            wrapper.eq(Schedule::getDoctorId, doctorId);
        }
        if (date != null) {
            wrapper.eq(Schedule::getDate, date);
        }
        wrapper.orderByDesc(Schedule::getDate);
        return scheduleRepository.selectList(wrapper);
    }

    @Transactional
    public Schedule createSchedule(ScheduleDTO scheduleDTO) {
        Schedule existing = scheduleRepository.findByDoctorIdAndDateAndTimeSlot(
                scheduleDTO.getDoctorId(), scheduleDTO.getDate(), scheduleDTO.getTimeSlot());

        if (existing != null) {
            throw new BusinessException("该时段排班已存在");
        }

        Schedule schedule = new Schedule();
        schedule.setDoctorId(scheduleDTO.getDoctorId());
        schedule.setDate(scheduleDTO.getDate());
        schedule.setTimeSlot(scheduleDTO.getTimeSlot());
        schedule.setTotalSlots(scheduleDTO.getTotalSlots());
        schedule.setUsedSlots(0);
        schedule.setCreateTime(LocalDateTime.now());
        schedule.setUpdateTime(LocalDateTime.now());

        scheduleRepository.insert(schedule);
        return schedule;
    }

    @Transactional
    public void batchCreateSchedules(List<ScheduleDTO> scheduleDTOs) {
        for (ScheduleDTO dto : scheduleDTOs) {
            createSchedule(dto);
        }
    }

    @Transactional
    public void clearSchedule(Long doctorId, LocalDate date) {
        List<Schedule> schedules = scheduleRepository.findByDoctorIdAndDate(doctorId, date);
        for (Schedule schedule : schedules) {
            if (schedule.getUsedSlots() == 0) {
                scheduleRepository.deleteById(schedule.getId());
            } else {
                throw new BusinessException("存在已使用号源，无法清空");
            }
        }
    }

    public Schedule getScheduleById(Long id) {
        Schedule schedule = scheduleRepository.selectById(id);
        if (schedule == null) {
            throw new BusinessException("排班不存在");
        }
        return schedule;
    }

    public boolean hasAvailableSlots(Long scheduleId) {
        Schedule schedule = getScheduleById(scheduleId);
        return schedule.getUsedSlots() < schedule.getTotalSlots();
    }

    @Transactional
    public void incrementUsedSlots(Long scheduleId) {
        Schedule schedule = getScheduleById(scheduleId);
        if (schedule.getUsedSlots() >= schedule.getTotalSlots()) {
            throw new BusinessException("该时段已满号");
        }
        scheduleRepository.incrementUsedSlots(scheduleId);
    }

    @Transactional
    public void updateSchedule(Long id, ScheduleDTO scheduleDTO) {
        Schedule schedule = getScheduleById(id);
        if (schedule.getUsedSlots() > scheduleDTO.getTotalSlots()) {
            throw new BusinessException("已用号源大于目标总号源，无法减少");
        }
        schedule.setTotalSlots(scheduleDTO.getTotalSlots());
        schedule.setUpdateTime(LocalDateTime.now());
        scheduleRepository.updateById(schedule);
    }

    @Transactional
    public void deleteSchedule(Long id) {
        Schedule schedule = getScheduleById(id);
        if (schedule.getUsedSlots() > 0) {
            throw new BusinessException("该排班已有预约，无法删除");
        }
        scheduleRepository.deleteById(id);
    }

    @Transactional
    public void batchDelete(List<Long> ids) {
        for (Long id : ids) {
            deleteSchedule(id);
        }
    }
}
