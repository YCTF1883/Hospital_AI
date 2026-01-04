package org.lzr.hospital_ai.service.impl;

import org.lzr.hospital_ai.entity.Department;
import org.lzr.hospital_ai.mapper.DepartmentMapper;
import org.lzr.hospital_ai.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentServiceImpl implements DepartmentService {

    @Autowired
    private DepartmentMapper departmentMapper;

    @Override
    public List<Department> findAll() {
        return departmentMapper.findAll();
    }

    @Override
    public Department findById(Long id) {
        return departmentMapper.findById(id);
    }

    @Override
    public int addDepartment(Department department) {
        return departmentMapper.insert(department);
    }

    @Override
    public int updateDepartment(Department department) {
        return departmentMapper.update(department);
    }

    @Override
    public int deleteDepartment(Long id) {
        return departmentMapper.deleteById(id);
    }
}