package com.schm.service;

import com.schm.dto.MedicalRecordDTO;
import com.schm.entity.Appointment;
import com.schm.entity.Doctor;
import com.schm.entity.Department;
import com.schm.entity.MedicalRecord;
import com.schm.enums.AppointmentStatus;
import com.schm.exception.BusinessException;
import com.schm.repository.MedicalRecordRepository;
import com.schm.repository.DoctorRepository;
import com.schm.repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MedicalRecordService {
    @Autowired
    private MedicalRecordRepository medicalRecordRepository;
    @Autowired
    private AppointmentService appointmentService;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private DepartmentRepository departmentRepository;

    private void populateNames(MedicalRecord record) {
        if (record == null) return;
        if (record.getDoctorName() == null && record.getDoctorId() != null) {
            Doctor doctor = doctorRepository.selectById(record.getDoctorId());
            if (doctor != null) {
                record.setDoctorName(doctor.getName());
                record.setDepartmentName(departmentRepository.selectById(doctor.getDepartmentId()) != null
                    ? departmentRepository.selectById(doctor.getDepartmentId()).getName() : null);
            }
        }
    }

    private void populateNames(List<MedicalRecord> records) {
        for (MedicalRecord r : records) populateNames(r);
    }

    public List<MedicalRecord> getRecordsByStudent(Long studentId) {
        List<MedicalRecord> list = medicalRecordRepository.findByStudentId(studentId);
        populateNames(list);
        return list;
    }

    public List<MedicalRecord> getRecordsByDoctor(Long doctorId) {
        List<MedicalRecord> list = medicalRecordRepository.findByDoctorId(doctorId);
        populateNames(list);
        return list;
    }

    public MedicalRecord getRecordByAppointment(Long appointmentId) {
        MedicalRecord record = medicalRecordRepository.findByAppointmentId(appointmentId);
        populateNames(record);
        return record;
    }

    @Transactional
    public MedicalRecord createRecord(MedicalRecordDTO medicalRecordDTO, Long doctorId) {
        Appointment appointment = appointmentService.getAppointmentById(medicalRecordDTO.getAppointmentId());

        if (doctorId != null && appointment.getDoctorId() != doctorId) {
            throw new BusinessException("只能为自己的预约填写病历");
        }

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED && appointment.getStatus() != AppointmentStatus.TREATED) {
            throw new BusinessException("只能为已确认或已就诊的预约填写病历");
        }

        MedicalRecord existing = medicalRecordRepository.findByAppointmentId(medicalRecordDTO.getAppointmentId());
        if (existing != null) {
            throw new BusinessException("该预约已有病历记录");
        }

        // 管理员创建时用预约的医生ID，医生创建时用传入的ID
        Long recordDoctorId = doctorId != null ? doctorId : appointment.getDoctorId();

        MedicalRecord record = new MedicalRecord();
        record.setAppointmentId(medicalRecordDTO.getAppointmentId());
        record.setStudentId(appointment.getStudentId());
        record.setDoctorId(recordDoctorId);
        record.setSymptoms(medicalRecordDTO.getSymptoms());
        record.setDiagnosis(medicalRecordDTO.getDiagnosis());
        record.setTreatment(medicalRecordDTO.getTreatment());
        record.setMedication(medicalRecordDTO.getMedication());
        record.setPrescription(medicalRecordDTO.getPrescription());
        record.setAdvice(medicalRecordDTO.getAdvice());
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());

        medicalRecordRepository.insert(record);

        // 填充医生名称
        populateNames(record);

        // 如果还不是就诊状态，标记为已就诊
        if (appointment.getStatus() != AppointmentStatus.TREATED) {
            appointmentService.markAsTreated(medicalRecordDTO.getAppointmentId());
        }

        return record;
    }

    public MedicalRecord getRecordById(Long id) {
        MedicalRecord record = medicalRecordRepository.selectById(id);
        if (record == null) {
            throw new BusinessException("病历不存在");
        }
        populateNames(record);
        return record;
    }
}
