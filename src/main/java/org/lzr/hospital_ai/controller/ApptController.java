package org.lzr.hospital_ai.controller;

import org.lzr.hospital_ai.common.Result;
import org.lzr.hospital_ai.entity.Appointment;
import org.lzr.hospital_ai.mapper.ApptMapper;
import org.lzr.hospital_ai.service.ApptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appt")
@CrossOrigin
public class ApptController {

    @Autowired
    private ApptService apptService;

    @PostMapping("/add")
    public Result add(@RequestBody Appointment appt) {
        int result = apptService.addAppointment(appt);
        if (result > 0) {
            return Result.success("预约成功");
        } else {
            return Result.error("预约失败");
        }
    }

    @GetMapping("/my/{userId}")
    public Result myList(@PathVariable Long userId) {
        List<Appointment> appointments = apptService.getMyAppointments(userId);
        return Result.success(appointments);
    }

    @GetMapping("/doctor/{doctorId}")
    public Result getDoctorAppointments(@PathVariable Long doctorId) {
        List<Appointment> appointments = apptService.getDoctorAppointments(doctorId);
        return Result.success(appointments);
    }

    @PutMapping("/cancel/{id}")
    public Result cancel(@PathVariable Long id) {
        int result = apptService.cancelAppointment(id);
        if (result > 0) {
            return Result.success("取消预约成功");
        } else {
            return Result.error("取消预约失败");
        }
    }

    @PutMapping("/complete/{id}")
    public Result complete(@PathVariable Long id) {
        int result = apptService.completeAppointment(id);
        if (result > 0) {
            return Result.success("完成预约成功");
        } else {
            return Result.error("完成预约失败");
        }
    }
}