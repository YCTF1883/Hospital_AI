package org.lzr.hospital_ai.mapper;

import org.apache.ibatis.annotations.*;
import org.lzr.hospital_ai.entity.Department;
import java.util.List;

@Mapper
public interface DepartmentMapper {

    // 查询所有科室
    @Select("SELECT * FROM sys_department")
    List<Department> findAll();

    // 根据ID查询科室
    @Select("SELECT * FROM sys_department WHERE id = #{id}")
    Department findById(@Param("id") Long id);

    // 添加科室
    @Insert("INSERT INTO sys_department(dept_name, description) VALUES(#{deptName}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Department department);

    // 更新科室
    @Update("UPDATE sys_department SET dept_name=#{deptName}, description=#{description} WHERE id=#{id}")
    int update(Department department);

    // 删除科室
    @Delete("DELETE FROM sys_department WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}