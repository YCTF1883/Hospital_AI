package org.lzr.hospital_ai.service;

import org.lzr.hospital_ai.entity.Appointment;

import java.util.List;

public interface ApptService {
    int addAppointment(Appointment appt);
    List<Appointment> getMyAppointments(Long patientId);
    List<Appointment> getDoctorAppointments(Long doctorId);
    List<Appointment> getAllAppointments();
    int cancelAppointment(Long id);
    int completeAppointment(Long id);
}