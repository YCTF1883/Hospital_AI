package org.lzr.hospital_ai.mapper;

import org.apache.ibatis.annotations.*;
import org.lzr.hospital_ai.entity.Appointment;
import java.util.List;

@Mapper
public interface ApptMapper {

    // 1. 提交预约 (增)
    @Insert("INSERT INTO biz_appointment(patient_id, doctor_id, appt_time, symptoms, status) " +
            "VALUES(#{patientId}, #{doctorId}, #{apptTime}, #{symptoms}, 0)")
    int insert(Appointment appt);

    // 2. 查询某个病人的预约记录 (查 + 连表显示)
    @Select("SELECT a.*, d.name as doctor_name, dept.dept_name " +
            "FROM biz_appointment a " +
            "JOIN sys_doctor d ON a.doctor_id = d.id " +
            "JOIN sys_department dept ON d.dept_id = dept.id " +
            "WHERE a.patient_id = #{patientId} ORDER BY a.id DESC")
    List<Appointment> findByPatientId(@Param("patientId") Long patientId);

    // 3. 取消预约 (改/删)
    @Update("UPDATE biz_appointment SET status = 2 WHERE id = #{id}")
    int cancel(@Param("id") Long id);

    // 4. 根据医生ID查询预约记录
    @Select("SELECT a.*, u.real_name as patient_name FROM biz_appointment a " +
            "JOIN sys_user u ON a.patient_id = u.id " +
            "WHERE a.doctor_id = #{doctorId} AND a.status = 0 ORDER BY a.id DESC")
    List<Appointment> findByDoctorId(@Param("doctorId") Long doctorId);

    // 5. 查询所有预约记录
    @Select("SELECT a.*, u.real_name as patient_name FROM biz_appointment a " +
            "JOIN sys_user u ON a.patient_id = u.id " +
            "ORDER BY a.id DESC")
    List<Appointment> findAll();

    // 5. 更新预约状态为已就诊
    @Update("UPDATE biz_appointment SET status = 1 WHERE id = #{id}")
    int complete(@Param("id") Long id);
}