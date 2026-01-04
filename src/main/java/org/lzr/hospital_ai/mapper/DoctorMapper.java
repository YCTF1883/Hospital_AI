package org.lzr.hospital_ai.mapper;

import org.apache.ibatis.annotations.*;
import org.lzr.hospital_ai.entity.Doctor;
import org.lzr.hospital_ai.entity.Department;
import java.util.List;

@Mapper
public interface DoctorMapper {

    // 查询所有科室（用于下拉框）
    @Select("SELECT * FROM sys_department")
    List<Department> findAllDepts();

    // 多条件搜索医生 (满足要求 4.3)
    @Select("<script>" +
            "SELECT d.*, dept.dept_name FROM sys_doctor d " +
            "JOIN sys_department dept ON d.dept_id = dept.id " +
            "WHERE 1=1 " +
            "<if test='name != null and name != \"\"'> AND d.name LIKE CONCAT('%',#{name},'%') </if>" +
            "<if test='deptId != null'> AND d.dept_id = #{deptId} </if>" +
            "</script>")
    List<Doctor> searchDoctors(@Param("name") String name, @Param("deptId") Long deptId);

    // 根据ID查询医生
    @Select("SELECT * FROM sys_doctor WHERE id = #{id}")
    Doctor findById(@Param("id") Long id);

    // 添加医生
    @Insert("INSERT INTO sys_doctor(dept_id, name, title, specialty, fee) " +
            "VALUES(#{deptId}, #{name}, #{title}, #{specialty}, #{fee})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Doctor doctor);

    // 更新医生信息
    @Update("UPDATE sys_doctor SET dept_id=#{deptId}, name=#{name}, title=#{title}, " +
            "specialty=#{specialty}, fee=#{fee} WHERE id=#{id}")
    int update(Doctor doctor);

    // 删除医生
    @Delete("DELETE FROM sys_doctor WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    // 获取所有医生
    @Select("SELECT * FROM sys_doctor")
    List<Doctor> findAll();
}