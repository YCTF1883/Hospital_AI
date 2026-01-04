package org.lzr.hospital_ai.service.impl;

import org.lzr.hospital_ai.entity.MedicalRecord;
import org.lzr.hospital_ai.mapper.MedicalRecordMapper;
import org.lzr.hospital_ai.service.MedicalRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MedicalRecordServiceImpl implements MedicalRecordService {

    @Autowired
    private MedicalRecordMapper medicalRecordMapper;

    @Override
    public List<MedicalRecord> getRecordsByPatientId(Long patientId) {
        return medicalRecordMapper.findByPatientId(patientId);
    }
    
    @Override
    public List<MedicalRecord> getRecordsByDoctorName(String doctorName) {
        return medicalRecordMapper.findByDoctorName(doctorName);
    }

    @Override
    public int addMedicalRecord(MedicalRecord record) {
        return medicalRecordMapper.insert(record);
    }

    @Override
    public int updateMedicalRecord(MedicalRecord record) {
        return medicalRecordMapper.update(record);
    }

    @Override
    public int deleteMedicalRecord(Long id) {
        return medicalRecordMapper.deleteById(id);
    }
}