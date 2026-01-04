package org.lzr.hospital_ai.service.impl;

import org.lzr.hospital_ai.entity.Appointment;
import org.lzr.hospital_ai.mapper.ApptMapper;
import org.lzr.hospital_ai.service.ApptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApptServiceImpl implements ApptService {

    @Autowired
    private ApptMapper apptMapper;

    @Override
    public int addAppointment(Appointment appt) {
        return apptMapper.insert(appt);
    }

    @Override
    public List<Appointment> getMyAppointments(Long patientId) {
        return apptMapper.findByPatientId(patientId);
    }

    @Override
    public List<Appointment> getDoctorAppointments(Long doctorId) {
        return apptMapper.findByDoctorId(doctorId);
    }

    @Override
    public List<Appointment> getAllAppointments() {
        return apptMapper.findAll();
    }

    @Override
    public int cancelAppointment(Long id) {
        return apptMapper.cancel(id);
    }

    @Override
    public int completeAppointment(Long id) {
        return apptMapper.complete(id);
    }
}