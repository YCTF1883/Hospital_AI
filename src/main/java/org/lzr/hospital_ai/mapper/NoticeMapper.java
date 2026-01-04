package org.lzr.hospital_ai.mapper;

import org.apache.ibatis.annotations.*;
import org.lzr.hospital_ai.entity.Notice;
import java.util.List;

@Mapper
public interface NoticeMapper {
    @Select("SELECT * FROM sys_notice ORDER BY create_time DESC")
    List<Notice> findAll();

    @Select("SELECT * FROM sys_notice WHERE id = #{id}")
    Notice findById(@Param("id") Long id);

    @Insert("INSERT INTO sys_notice(title, content, author_id) VALUES(#{title}, #{content}, #{authorId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Notice notice);

    @Update("UPDATE sys_notice SET title=#{title}, content=#{content} WHERE id=#{id}")
    int update(Notice notice);

    @Delete("DELETE FROM sys_notice WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}