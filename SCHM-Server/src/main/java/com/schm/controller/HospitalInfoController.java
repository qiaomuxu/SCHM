package com.schm.controller;

import com.schm.dto.ApiResponse;
import com.schm.entity.HospitalInfo;
import com.schm.service.HospitalInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/hospital")
public class HospitalInfoController {
    @Autowired
    private HospitalInfoService hospitalInfoService;

    @GetMapping
    public ApiResponse<HospitalInfo> getHospitalInfo() {
        return ApiResponse.success(hospitalInfoService.getHospitalInfo());
    }

    @PutMapping
    public ApiResponse<HospitalInfo> updateHospitalInfo(@RequestBody HospitalInfo hospitalInfo) {
        return ApiResponse.success("更新成功", hospitalInfoService.updateHospitalInfo(hospitalInfo));
    }
}
