package org.lzr.hospital_ai.service;

import org.lzr.hospital_ai.entity.Doctor;

import java.util.List;

public interface DoctorService {
    List<Doctor> searchDoctors(String name, Long deptId);
    Doctor findById(Long id);
    int addDoctor(Doctor doctor);
    int updateDoctor(Doctor doctor);
    int deleteDoctor(Long id);
    List<Doctor> findAll();
}