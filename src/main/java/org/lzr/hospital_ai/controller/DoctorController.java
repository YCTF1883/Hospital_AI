package org.lzr.hospital_ai.controller;

import org.lzr.hospital_ai.common.Result;
import org.lzr.hospital_ai.entity.Appointment;
import org.lzr.hospital_ai.entity.Doctor;
import org.lzr.hospital_ai.entity.Department;
import org.lzr.hospital_ai.entity.User;
import org.lzr.hospital_ai.service.DepartmentService;
import org.lzr.hospital_ai.mapper.DoctorMapper;
import org.lzr.hospital_ai.service.ApptService;
import org.lzr.hospital_ai.service.DoctorService;
import org.lzr.hospital_ai.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctor")
@CrossOrigin
public class DoctorController {

    @Autowired
    private DoctorService doctorService;
    
    @Autowired
    private ApptService apptService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private DepartmentService departmentService;

    @GetMapping("/depts")
    public Result getDepts() {
        // 返回科室列表
        return Result.success(departmentService.findAll());
    }

    @GetMapping("/search")
    public Result search(@RequestParam(required = false) String name,
                         @RequestParam(required = false) Long deptId) {
        List<Doctor> list = doctorService.searchDoctors(name, deptId);
        return Result.success(list);
    }

    @PostMapping("/add")
    public Result add(@RequestBody Doctor doctor) {
        int result = doctorService.addDoctor(doctor);
        if (result > 0) {
            return Result.success("医生添加成功");
        } else {
            return Result.error("医生添加失败");
        }
    }

    @PutMapping("/update")
    public Result update(@RequestBody Doctor doctor) {
        int result = doctorService.updateDoctor(doctor);
        if (result > 0) {
            return Result.success("医生更新成功");
        } else {
            return Result.error("医生更新失败");
        }
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        int result = doctorService.deleteDoctor(id);
        if (result > 0) {
            return Result.success("医生删除成功");
        } else {
            return Result.error("医生删除失败");
        }
    }

    @GetMapping("/{id}")
    public Result detail(@PathVariable Long id) {
        Doctor doctor = doctorService.findById(id);
        return Result.success(doctor);
    }

    // 医生查看自己的预约（待处理）
    @GetMapping("/appointments/{doctorId}")
    public Result getDoctorAppointments(@PathVariable Long doctorId) {
        // 这里需要查询预约表，获取指定医生的预约记录
        List<Appointment> appointments = apptService.getDoctorAppointments(doctorId);
        return Result.success(appointments);
    }
    
    // 根据用户ID获取医生信息
    @GetMapping("/by-user/{userId}")
    public Result getDoctorByUserId(@PathVariable Long userId) {
        // 通过用户ID查找对应的医生信息
        User user = userService.findById(userId);
        if (user == null || !"DOCTOR".equals(user.getRole())) {
            return Result.error("用户不存在或非医生角色");
        }
        
        // 通过医生姓名查找医生信息
        List<Doctor> doctors = doctorService.searchDoctors(user.getRealName(), null);
        if (doctors != null && !doctors.isEmpty()) {
            return Result.success(doctors.get(0));
        }
        
        return Result.error("未找到对应的医生信息");
    }
}