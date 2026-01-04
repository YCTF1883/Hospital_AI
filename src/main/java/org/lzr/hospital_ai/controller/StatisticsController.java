package org.lzr.hospital_ai.controller;

import org.lzr.hospital_ai.common.Result;
import org.lzr.hospital_ai.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/stat")
@CrossOrigin
public class StatisticsController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private DoctorService doctorService;
    
    @Autowired
    private DepartmentService departmentService;
    
    @Autowired
    private ApptService apptService;

    @GetMapping("/dashboard")
    public Result getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 获取真实统计数据
        stats.put("totalUsers", userService.findAll().size());
        stats.put("totalDoctors", doctorService.findAll().size());
        stats.put("totalDepartments", departmentService.findAll().size());
        stats.put("totalAppointments", apptService.getAllAppointments().size()); // 获取所有预约
        
        return Result.success(stats);
    }
}