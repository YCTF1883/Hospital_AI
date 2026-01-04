package org.lzr.hospital_ai.service;

import org.lzr.hospital_ai.entity.MedicalRecord;

import java.util.List;

public interface MedicalRecordService {
    List<MedicalRecord> getRecordsByPatientId(Long patientId);
    List<MedicalRecord> getRecordsByDoctorName(String doctorName);
    int addMedicalRecord(MedicalRecord record);
    int updateMedicalRecord(MedicalRecord record);
    int deleteMedicalRecord(Long id);
}