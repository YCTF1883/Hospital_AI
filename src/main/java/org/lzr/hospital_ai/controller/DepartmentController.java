package org.lzr.hospital_ai.controller;

import org.lzr.hospital_ai.common.Result;
import org.lzr.hospital_ai.entity.Department;
import org.lzr.hospital_ai.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/department")
@CrossOrigin
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @GetMapping("/list")
    public Result list() {
        List<Department> departments = departmentService.findAll();
        return Result.success(departments);
    }

    @GetMapping("/{id}")
    public Result detail(@PathVariable Long id) {
        Department department = departmentService.findById(id);
        return Result.success(department);
    }

    @PostMapping("/add")
    public Result add(@RequestBody Department department) {
        int result = departmentService.addDepartment(department);
        if (result > 0) {
            return Result.success("科室添加成功");
        } else {
            return Result.error("科室添加失败");
        }
    }

    @PutMapping("/update")
    public Result update(@RequestBody Department department) {
        int result = departmentService.updateDepartment(department);
        if (result > 0) {
            return Result.success("科室更新成功");
        } else {
            return Result.error("科室更新失败");
        }
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        int result = departmentService.deleteDepartment(id);
        if (result > 0) {
            return Result.success("科室删除成功");
        } else {
            return Result.error("科室删除失败");
        }
    }
}