package com.schm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.schm.entity.Appointment;
import com.schm.entity.Department;
import com.schm.enums.AppointmentStatus;
import com.schm.repository.AppointmentRepository;
import com.schm.repository.DepartmentRepository;
import com.schm.repository.FeedbackRepository;
import com.schm.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatisticsService {
    @Autowired
    private AppointmentRepository appointmentRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private FeedbackRepository feedbackRepository;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public Map<String, Object> getDashboardStatistics() {
        Map<String, Object> statistics = new HashMap<>();

        Long todayAppointments = appointmentRepository.countByDate(LocalDate.now());
        statistics.put("todayAppointments", todayAppointments);

        Long totalStudents = userRepository.countStudents();
        statistics.put("totalStudents", totalStudents);

        Long todayPending = appointmentRepository.countByStatusAndDate(AppointmentStatus.PENDING, LocalDate.now());
        statistics.put("todayPending", todayPending);

        Long todayConfirmed = appointmentRepository.countByStatusAndDate(AppointmentStatus.CONFIRMED, LocalDate.now());
        statistics.put("todayConfirmed", todayConfirmed);

        return statistics;
    }

    public Map<String, Object> getAdminStatistics() {
        Map<String, Object> statistics = new HashMap<>();

        Long todayAppointments = appointmentRepository.countByDate(LocalDate.now());
        statistics.put("todayAppointments", todayAppointments);

        Long totalPatients = userRepository.countStudents();
        statistics.put("totalPatients", totalPatients);

        Long totalDoctors = departmentRepository.countDoctors();
        statistics.put("totalDoctors", totalDoctors);

        Long pendingFeedback = feedbackRepository.countByStatus(0);
        statistics.put("pendingFeedback", pendingFeedback);

        return statistics;
    }

    public Map<String, Long> getDepartmentAppointmentStats() {
        Map<String, Long> stats = new HashMap<>();
        String sql = "SELECT d.name, COALESCE(a.cnt, 0) as cnt FROM (SELECT MIN(id) as id, name FROM department WHERE status = 1 GROUP BY name) d LEFT JOIN (SELECT department_id, COUNT(*) as cnt FROM appointment GROUP BY department_id) a ON d.id = a.department_id ORDER BY d.id";
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
        for (Map<String, Object> row : rows) {
            Object nameObj = row.get("name");
            Object cntObj = row.get("cnt");
            if (nameObj != null) {
                String name = nameObj.toString();
                long count = cntObj instanceof Number ? ((Number) cntObj).longValue() :
                            cntObj instanceof String ? Long.parseLong((String) cntObj) : 0L;
                stats.put(name, count);
            }
        }
        return stats;
    }

    public List<Map<String, Object>> getAppointmentTrend(LocalDate startDate, LocalDate endDate) {
        List<Map<String, Object>> trend = new java.util.ArrayList<>();

        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", current.toString());
            dayData.put("count", appointmentRepository.countByDate(current));
            trend.add(dayData);
            current = current.plusDays(1);
        }

        return trend;
    }

    public Map<String, Object> getWeeklyStatistics() {
        Map<String, Object> stats = new HashMap<>();
        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusDays(7);

        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(Appointment::getCreateTime, weekAgo.atStartOfDay());
        wrapper.le(Appointment::getCreateTime, today.atTime(23, 59, 59));
        List<Appointment> weeklyAppointments = appointmentRepository.selectList(wrapper);

        stats.put("weeklyAppointments", weeklyAppointments.size());
        stats.put("weeklyConfirmed", weeklyAppointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.CONFIRMED).count());
        stats.put("weeklyTreated", weeklyAppointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.TREATED).count());

        return stats;
    }
}
