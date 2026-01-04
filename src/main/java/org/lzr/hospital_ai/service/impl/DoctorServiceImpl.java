package org.lzr.hospital_ai.service.impl;

import org.lzr.hospital_ai.entity.Doctor;
import org.lzr.hospital_ai.mapper.DoctorMapper;
import org.lzr.hospital_ai.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DoctorServiceImpl implements DoctorService {

    @Autowired
    private DoctorMapper doctorMapper;

    @Override
    public List<Doctor> searchDoctors(String name, Long deptId) {
        return doctorMapper.searchDoctors(name, deptId);
    }

    @Override
    public Doctor findById(Long id) {
        return doctorMapper.findById(id);
    }

    @Override
    public int addDoctor(Doctor doctor) {
        return doctorMapper.insert(doctor);
    }

    @Override
    public int updateDoctor(Doctor doctor) {
        return doctorMapper.update(doctor);
    }

    @Override
    public int deleteDoctor(Long id) {
        return doctorMapper.deleteById(id);
    }

    @Override
    public List<Doctor> findAll() {
        return doctorMapper.findAll();
    }
}