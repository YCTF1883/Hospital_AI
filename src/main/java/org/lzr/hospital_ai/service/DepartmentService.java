package org.lzr.hospital_ai.service;

import org.lzr.hospital_ai.entity.Department;

import java.util.List;

public interface DepartmentService {
    List<Department> findAll();
    Department findById(Long id);
    int addDepartment(Department department);
    int updateDepartment(Department department);
    int deleteDepartment(Long id);
}