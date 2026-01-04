package org.lzr.hospital_ai.mapper;

import org.apache.ibatis.annotations.*;
import org.lzr.hospital_ai.entity.MedicalRecord;

import java.util.List;
import java.util.Map;

@Mapper
public interface MedicalRecordMapper {
    // 根据患者ID查询病历
    @Select("SELECT * FROM biz_medical_record WHERE patient_id = #{patientId} ORDER BY create_time DESC")
    List<MedicalRecord> findByPatientId(@Param("patientId") Long patientId);
    
    // 根据医生姓名查询病历（医生查看自己开出的病历）
    @Select("SELECT * FROM biz_medical_record WHERE doctor_name = #{doctorName} ORDER BY create_time DESC")
    List<MedicalRecord> findByDoctorName(@Param("doctorName") String doctorName);

    // 添加病历
    @Insert("INSERT INTO biz_medical_record(patient_id, doctor_name, diagnosis, suggestion, create_time) " +
            "VALUES(#{patientId}, #{doctorName}, #{diagnosis}, #{suggestion}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(MedicalRecord record);

    // 更新病历
    @Update("UPDATE biz_medical_record SET diagnosis=#{diagnosis}, suggestion=#{suggestion} WHERE id=#{id}")
    int update(MedicalRecord record);

    // 根据ID删除病历
    @Delete("DELETE FROM biz_medical_record WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
