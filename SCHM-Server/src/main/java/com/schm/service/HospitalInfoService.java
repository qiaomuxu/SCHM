package com.schm.service;

import com.schm.entity.HospitalInfo;
import com.schm.repository.HospitalInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class HospitalInfoService {
    @Autowired
    private HospitalInfoRepository hospitalInfoRepository;

    public HospitalInfo getHospitalInfo() {
        List<HospitalInfo> list = hospitalInfoRepository.selectList(null);
        if (list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }

    public HospitalInfo updateHospitalInfo(HospitalInfo hospitalInfo) {
        HospitalInfo existing = getHospitalInfo();
        if (existing == null) {
            hospitalInfo.setCreateTime(java.time.LocalDateTime.now());
            hospitalInfo.setUpdateTime(java.time.LocalDateTime.now());
            hospitalInfoRepository.insert(hospitalInfo);
        } else {
            existing.setName(hospitalInfo.getName());
            existing.setAddress(hospitalInfo.getAddress());
            existing.setPhone(hospitalInfo.getPhone());
            existing.setDescription(hospitalInfo.getDescription());
            existing.setWorkTime(hospitalInfo.getWorkTime());
            existing.setRegistrationRule(hospitalInfo.getRegistrationRule());
            existing.setUpdateTime(java.time.LocalDateTime.now());
            hospitalInfoRepository.updateById(existing);
        }
        return hospitalInfo;
    }
}
