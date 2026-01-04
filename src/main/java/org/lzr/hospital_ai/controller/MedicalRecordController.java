package org.lzr.hospital_ai.controller;

import org.lzr.hospital_ai.common.Result;
import org.lzr.hospital_ai.entity.MedicalRecord;
import org.lzr.hospital_ai.mapper.MedicalRecordMapper;
import org.lzr.hospital_ai.service.MedicalRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/record")
@CrossOrigin
public class MedicalRecordController {
    @Autowired
    private MedicalRecordService medicalRecordService;

    @GetMapping("/my/{userId}")
    public Result getMyRecords(@PathVariable Long userId) {
        return Result.success(medicalRecordService.getRecordsByPatientId(userId));
    }

    @GetMapping("/by-doctor/{doctorName}")
    public Result getRecordsByDoctor(@PathVariable String doctorName) {
        return Result.success(medicalRecordService.getRecordsByDoctorName(doctorName));
    }

    @PostMapping("/add")
    public Result addMedicalRecord(@RequestBody MedicalRecord record) {
        int result = medicalRecordService.addMedicalRecord(record);
        if (result > 0) {
            return Result.success("病历添加成功");
        } else {
            return Result.error("病历添加失败");
        }
    }

    @PutMapping("/update")
    public Result updateMedicalRecord(@RequestBody MedicalRecord record) {
        int result = medicalRecordService.updateMedicalRecord(record);
        if (result > 0) {
            return Result.success("病历更新成功");
        } else {
            return Result.error("病历更新失败");
        }
    }

    @DeleteMapping("/{id}")
    public Result deleteMedicalRecord(@PathVariable Long id) {
        int result = medicalRecordService.deleteMedicalRecord(id);
        if (result > 0) {
            return Result.success("病历删除成功");
        } else {
            return Result.error("病历删除失败");
        }
    }
}