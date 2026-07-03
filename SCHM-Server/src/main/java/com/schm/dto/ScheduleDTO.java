package com.schm.dto;

import com.schm.enums.TimeSlot;
import java.time.LocalDate;

public class ScheduleDTO {
    private Long doctorId;
    private LocalDate date;
    private TimeSlot timeSlot;
    private Integer totalSlots;

    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public TimeSlot getTimeSlot() { return timeSlot; }
    public void setTimeSlot(TimeSlot timeSlot) { this.timeSlot = timeSlot; }
    public Integer getTotalSlots() { return totalSlots; }
    public void setTotalSlots(Integer totalSlots) { this.totalSlots = totalSlots; }
}
